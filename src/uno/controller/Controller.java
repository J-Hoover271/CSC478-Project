package uno.controller;

import uno.cards.CardColor;
import uno.game.Game;
import uno.game.GameListener;
import uno.view.ViewListener;
import uno.view.View;
import uno.player.Player;
import uno.cards.Card;
import uno.player.Player;
import uno.rules.ScoreBoard;

import java.util.ArrayList;
import java.util.List;

/**
 * Connects the model and the screen. It listens to the {@link Game} as a {@link GameListener}
 * and turns each event into a {@link ControllerListener} call on the View; it listens to the View as
 * a {@link ViewListener} and turns each click into a {@link Game} call. A rejected action is shown to
 * the user through {@link ControllerListener#showError}.
 * <p>
 * Computer players move as soon as their turn starts: {@link #onTurnChanged} calls
 * {@link Game#takeAITurn()}.
 */
// Requirement 8.4.0: the Controller connects the model (Game) and the screen (View), keeping game logic out of the UI.
public class Controller implements GameListener, ViewListener {
    private Game game;
    final private ControllerListener view;

    /**
     * Creates the View and registers with it. No game exists until the user presses Start
     * ({@link #onNewGameClick}).
     */
    public Controller() {
        // instantiate the view first, then wait for
        // it to start the game
        this.view = new View();
        view.addListener(this);

        // wait for UI to start gameF
        game = null;
    }

    private void destructGame() {
        this.game = null;
    }

    // Requirement 7.3.0: Quit returns to the start screen.
    private void quitToMainMenu() {
        view.showMainMenu();
        destructGame();
    }

    /**
     * Returns the View this controller drives, so {@code App} can show it.
     *
     * @return the view
     */
    public View getView() {
        return (View) view;
    }

    // ---------------------------------------------------------
    // Game Listener Methods
    // ---------------------------------------------------------
    /**
     * Not used: the View is updated through the specific events instead.
     */
    public void onStateChanged() {
        // unused at the moment
    }
    /**
     * Shows the round winner's new total score and the end-of-round screen.
     *
     * @param winner    the player who emptied their hand
     * @param pointsWon the points they scored this round
     */
    // Requirements 7.1.0, 7.5.0: update the scores and show them when the round ends.
    public void onRoundOver(Player winner, int pointsWon) {
        int winnerScore = game.getScoreBoard().getScore(winner);
        view.updateScore(winner, winnerScore);
        view.showRoundOver(winner, pointsWon);
    }

    /**
     * Shows the end-of-game screen.
     *
     * @param winner the player who reached the target score
     */
    // Requirement 7.4.0: the game-over screen offers to play again.
    public void onGameOver(Player winner) {
        view.showGameOver(winner);
    }

    /**
     * Adds a dealt card to the player's hand on screen.
     *
     * @param player the player who received it
     * @param card   the card dealt
     */
    // Requirement 7.1.0: keep the player's hand and both piles on screen up to date.
    public void onCardDealt(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    /**
     * Shows the card flipped from the deck onto the discard pile at the start of a round.
     *
     * @param card the starting card
     */
    public void onTopCardFlipped(Card card) {
        view.handToDiscard(null, card);
    }

    /**
     * Adds a drawn card to the player's hand on screen.
     *
     * @param player the player who drew
     * @param card   the card drawn
     */
    public void onCardDrawn(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    /**
     * Moves the played card to the discard pile and, for a computer player, says what they played.
     *
     * @param player the player who played it
     * @param card   the card played
     */
    public void onCardPlayed(Player player, Card card) {
        view.handToDiscard(player, card);
        if (!player.isHuman()) {
            view.showCardPlayed(player, card);
        }
    }

    /**
     * Adds a penalty card (Draw Two, Wild Draw Four or a missed UNO call) to the player's hand on screen.
     *
     * @param player the player who received it
     * @param card   the card given
     */
    public void onCardPenalty(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    /**
     * Shows the color prompt if the human played the wild. Computer players choose on their own.
     *
     * @param player the player who must choose
     */
    // Requirement 7.6.0: after a Wild, the screen offers the four colors.
    public void onAwaitingColor(Player player) {
        if (player.isHuman()) {
            view.showColorPrompt();
        }
    }

    /**
     * Shows the color chosen after a wild.
     *
     * @param player the player who chose
     * @param color  the chosen color
     */
    // Requirement 7.1.0: show the active color.
    public void onColorChosen(Player player, CardColor color) {
        // hiding the color prompt handled by onClickChooseColor
        view.showChosenColor(color); // Will be hidden after a time delay by the view
    }

    /**
     * Shows the play-or-keep prompt if the human drew a playable card. Computer players decide on
     * their own.
     *
     * @param player the player who drew
     * @param drawn  the playable card drawn
     */
    // Requirement 7.7.0: after a playable card is drawn, the screen offers to play or keep it.
    public void onAwaitingPlayOrPass(Player player, Card drawn) {
        if (player.isHuman()) {
            view.showPassPrompt(drawn);
        }
        // could also show the AI thinking here
        // something like view.showAIPlayOrPass() with a time delay
    }

    /**
     * Announces that a player called UNO.
     *
     * @param player the player who called
     */
    public void onUnoCalled(Player player) {
        view.showUnoCalled(player); // assumed to not need to be hidden
    }

    /**
     * Announces that a player was caught not calling UNO.
     *
     * @param caught  the player who forgot to call
     * @param catcher the player who caught them
     */
    public void onUnoCaught(Player caught, Player catcher) {
        view.showUnoCaught(caught, catcher); // assumed not to need to be hidden
    }

    /**
     * Marks whose turn it is and, if it is a computer player's, plays their turn.
     *
     * @param current the player whose turn it is now
     */
    // Requirement 7.1.0: show whose turn it is.
    public void onTurnChanged(Player current) {
        view.updateTurn(current);
        if (!current.isHuman()) {
            game.takeAITurn();
        }
    }

    // ---------------------------------------------------------
    // View Listener Methods
    // ---------------------------------------------------------
    /**
     * Shows a new table, then creates and starts a {@link Game} for the chosen players. The View is
     * set up first so it does not miss the deal.
     *
     * @param players the human first, then the computer opponents
     */
    // Requirement 1.1.0: the start screen passes in the human and the 1 to 3 computer opponents the player chose.
    public void onNewGameClick(List<Player> players) {
        players = List.copyOf(players);
        view.showNewGameState(players); // view should go first so that it doesn't miss any updates
        game = new Game(players);
        game.addListener(this);
        game.start();
    }

    /**
     * Returns to the start screen and discards the game.
     */
    public void onQuitFromGame() {
        quitToMainMenu();
    }

    /**
     * Closes the end-of-round screen, returns to the start screen and discards the game.
     */
    public void onQuitFromNextRoundMenu() {
        view.hideRoundOver();
        quitToMainMenu();
    }

    /**
     * Closes the end-of-game screen, returns to the start screen and discards the game.
     */
    public void onQuitFromGameOverMenu() {
        view.hideGameOver();
        quitToMainMenu();
    }


    /**
     * Closes the end-of-round screen, clears the table and deals the next round.
     */
    public void onNextRoundClick() {
        try {
            view.hideRoundOver();
            view.showNewRoundState();
            game.startNextRound();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Resets the scores, closes the end-of-game screen and shows a new table for the same players.
     */
    // Requirement 7.4.0: play again when the game ends.
    public void onResetGameClick() {
        try {
            game.newGame();
            view.hideGameOver();
            view.showNewGameState(game.getPlayers());
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Plays the clicked card, or shows why it can't be played.
     *
     * @param card the card to play
     */
    // Requirement 2.2.0: an illegal play is rejected and the player is told why.
    public void onClickCard(Card card) {
        try {
            game.playCard(card);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Draws a card for the human, or shows why they can't.
     */
    // Requirement 2.3.0: the player may draw one card instead of playing.
    public void onClickDrawPile() {
        try {
            game.drawCard();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Keeps the playable card the human drew and closes the prompt.
     */
    // Requirements 2.3.1, 7.7.0: the player keeps the playable card they drew.
    public void onClickPass() {
        try {
            game.pass();
            view.hidePassPrompt();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Applies the color the human chose after a wild and closes the prompt.
     *
     * @param color the chosen color
     */
    // Requirements 3.4.0, 7.6.0: the player picks one of the four offered colors.
    public void onClickChooseColor(CardColor color) {
        try {
            game.chooseColor(color);
            view.hideColorPrompt();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    /**
     * Handles the UNO button. If the human is the one at risk, calls UNO for them; then tries to
     * catch whoever is at risk, which does nothing if they already called. Shows an error if no one
     * is at risk.
     */
    // Requirements 4.1.0, 4.2.0: the human calls UNO, or catches a computer that didn't.
    public void onUnoClick() {
        Player unoAtRisk = game.getCurrentRound().getUnoAtRisk();
        if (unoAtRisk == null) {
            view.showError("No one has uno right now D:");
            return;
        }
        Player human = game.getHumanPlayer();

        try {
            if (unoAtRisk.isHuman()) {
                game.callUno(human);
            }
            game.catchUno(human);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }
}