package uno.controller;

import uno.cards.CardColor;
import uno.player.Player;
import uno.cards.Card;
import uno.view.ViewListener;

import java.util.ArrayList;
import java.util.List;

/**
 * Receives notifications from a {@link Controller}.
 * <p>
 * The View implements this interface and the controller adds it to its listeners itself. The Controller
 * only calls these methods.
 * <p>
 * All calls are made on the thread that performed the action.
 */
// Requirement 8.4.0: the View only receives display calls; it holds no game logic.
public interface ControllerListener {
    /**
     * Registers the object to tell about the user's clicks (the Controller).
     *
     * @param viewListener the listener to notify
     */
    void addListener(ViewListener viewListener);

    /**
     * Shows the start screen.
     */
    // Requirement 7.3.0: the start screen.
    void showMainMenu();

    /**
     * Clears the table for a new round. The new hands and starting card arrive through
     * {@link #addCardToHand} and {@link #handToDiscard} afterwards.
     */
    void showNewRoundState();

    // could add if we wanted to
    // void updateRoundNumber();

    /**
     * Closes the end-of-round screen.
     */
    void hideRoundOver();

    /**
     * Shows a new game table for the given players, with empty hands and zero scores.
     *
     * @param players the players, human first
     */
    void showNewGameState(List<Player> players);

    /**
     * Shows the end-of-game screen, which offers a new game or quitting.
     *
     * @param winner the player who reached the target score
     */
    // Requirement 7.4.0: end-of-game screen with a play-again option.
    void showGameOver(Player winner);

    /**
     * Closes the end-of-game screen.
     */
    void hideGameOver();

    /**
     * Shows the end-of-round screen, which offers the next round or quitting.
     *
     * @param winner    the player who emptied their hand
     * @param pointsWon the points the winner scored this round
     */
    // Requirement 7.5.0: show the scores when each round ends.
    void showRoundOver(Player winner, int pointsWon);

    /**
     * Moves a card from a player's hand to the top of the discard pile.
     *
     * @param player the player who played it, or {@code null} for the card flipped from the deck
     *               at the start of a round
     * @param card   the card now on top of the discard pile
     */
    // Requirement 7.1.0: show the discard pile.
    void handToDiscard(Player player, Card card);

    /**
     * Asks the human to choose a color after playing a wild.
     */
    // Requirement 7.6.0: offer the four colors after a Wild.
    void showColorPrompt();

    /**
     * Asks the human whether to play the card they just drew or keep it.
     *
     * @param drawn the playable card that was drawn
     */
    // Requirement 7.7.0: offer to play or keep a playable drawn card.
    void showPassPrompt(Card drawn);

    /**
     * Adds a card to a player's hand: dealt, drawn or given as a penalty.
     *
     * @param player the player who received it
     * @param card   the card; shown face up only in the human's hand
     */
    // Requirement 7.1.0: show the player's hand.
    void addCardToHand(Player player, Card card);

    /**
     * Tells the human which card a computer player just played.
     *
     * @param player the computer player
     * @param card   the card they played
     */
    void showCardPlayed(Player player, Card card);

    /**
     * Marks whose turn it is.
     *
     * @param current the player whose turn it is now
     */
    // Requirement 7.1.0: show the current turn.
    void updateTurn(Player current);

    /**
     * Closes the play-or-keep prompt.
     */
    void hidePassPrompt();

    /**
     * Closes the color prompt.
     */
    void hideColorPrompt();

    /**
     * Shows the color chosen after a wild, which the next card must match.
     *
     * @param cardColor the chosen color; never {@link CardColor#NONE}
     */
    // Requirement 7.1.0: show the active color.
    void showChosenColor(CardColor cardColor);

    /**
     * Shows a player's new total score.
     *
     * @param player   the player whose score changed
     * @param newScore their total score
     */
    // Requirement 7.1.0: show all scores.
    void updateScore(Player player, int newScore);

    /**
     * Announces that a player called UNO.
     *
     * @param player the player who called
     */
    void showUnoCalled(Player player);

    /**
     * Announces that a player was caught not calling UNO and drew the penalty cards.
     *
     * @param caught  the player who forgot to call
     * @param catcher the player who caught them
     */
    void showUnoCaught(Player caught, Player catcher);

    /**
     * Tells the user why their action was rejected.
     *
     * @param message the reason
     */
    // Requirement 2.2.0: tell the player why a move was rejected.
    void showError(String message);
}
