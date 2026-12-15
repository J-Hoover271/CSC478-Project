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

// Requirement 8.4.0: the Controller connects the model (Game) and the screen (View), keeping game logic out of the UI.
public class Controller implements GameListener, ViewListener {
    private Game game;
    final private ControllerListener view;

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

    public View getView() {
        return (View) view;
    }

    // ---------------------------------------------------------
    // Game Listener Methods
    // ---------------------------------------------------------
    public void onStateChanged() {
        // unused at the moment
    }
    // Requirements 7.1.0, 7.5.0: update the scores and show them when the round ends.
    public void onRoundOver(Player winner, int pointsWon) {
        int winnerScore = game.getScoreBoard().getScore(winner);
        view.updateScore(winner, winnerScore);
        view.showRoundOver(winner, pointsWon);
    }

    // Requirement 7.4.0: the game-over screen offers to play again.
    public void onGameOver(Player winner) {
        view.showGameOver(winner);
    }

    // Requirement 7.1.0: keep the player's hand and both piles on screen up to date.
    public void onCardDealt(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    public void onTopCardFlipped(Card card) {
        view.handToDiscard(null, card);
    }

    public void onCardDrawn(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    public void onCardPlayed(Player player, Card card) {
        view.handToDiscard(player, card);
        if (!player.isHuman()) {
            view.showCardPlayed(player, card);
        }
    }

    public void onCardPenalty(Player player, Card card) {
        view.addCardToHand(player, card);
    }

    // Requirement 7.6.0: after a Wild, the screen offers the four colors.
    public void onAwaitingColor(Player player) {
        if (player.isHuman()) {
            view.showColorPrompt();
        }
    }

    // Requirement 7.1.0: show the active color.
    public void onColorChosen(Player player, CardColor color) {
        // hiding the color prompt handled by onClickChooseColor
        view.showChosenColor(color); // Will be hidden after a time delay by the view
    }

    // Requirement 7.7.0: after a playable card is drawn, the screen offers to play or keep it.
    public void onAwaitingPlayOrPass(Player player, Card drawn) {
        if (player.isHuman()) {
            view.showPassPrompt(drawn);
        }
        // could also show the AI thinking here
        // something like view.showAIPlayOrPass() with a time delay
    }

    public void onUnoCalled(Player player) {
        view.showUnoCalled(player); // assumed to not need to be hidden
    }

    public void onUnoCaught(Player caught, Player catcher) {
        view.showUnoCaught(caught, catcher); // assumed not to need to be hidden
    }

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
    // Requirement 1.1.0: the start screen passes in the human and the 1 to 3 computer opponents the player chose.
    public void onNewGameClick(List<Player> players) {
        players = List.copyOf(players);
        view.showNewGameState(players); // view should go first so that it doesn't miss any updates
        game = new Game(players);
        game.addListener(this);
        game.start();
    }

    public void onQuitFromGame() {
        quitToMainMenu();
    }

    public void onQuitFromNextRoundMenu() {
        view.hideRoundOver();
        quitToMainMenu();
    }

    public void onQuitFromGameOverMenu() {
        view.hideGameOver();
        quitToMainMenu();
    }


    public void onNextRoundClick() {
        try {
            view.hideRoundOver();
            view.showNewRoundState();
            game.startNextRound();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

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

    // Requirement 2.2.0: an illegal play is rejected and the player is told why.
    public void onClickCard(Card card) {
        try {
            game.playCard(card);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    // Requirement 2.3.0: the player may draw one card instead of playing.
    public void onClickDrawPile() {
        try {
            game.drawCard();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    // Requirements 2.3.1, 7.7.0: the player keeps the playable card they drew.
    public void onClickPass() {
        try {
            game.pass();
            view.hidePassPrompt();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    // Requirements 3.4.0, 7.6.0: the player picks one of the four offered colors.
    public void onClickChooseColor(CardColor color) {
        try {
            game.chooseColor(color);
            view.hideColorPrompt();
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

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