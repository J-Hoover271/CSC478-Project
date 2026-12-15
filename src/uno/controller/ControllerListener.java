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
    void addListener(ViewListener viewListener);

    // Requirement 7.3.0: the start screen.
    void showMainMenu();

    void showNewRoundState();

    // could add if we wanted to
    // void updateRoundNumber();

    void hideRoundOver();

    void showNewGameState(List<Player> players);

    // Requirement 7.4.0: end-of-game screen with a play-again option.
    void showGameOver(Player winner);

    void hideGameOver();

    // Requirement 7.5.0: show the scores when each round ends.
    void showRoundOver(Player winner, int pointsWon);

    // player is null at the beginning of the round when card is put
    // from discard pile to deck
    // Requirement 7.1.0: show the discard pile.
    void handToDiscard(Player player, Card card);

    // Requirement 7.6.0: offer the four colors after a Wild.
    void showColorPrompt();

    // Requirement 7.7.0: offer to play or keep a playable drawn card.
    void showPassPrompt(Card drawn);

    // Requirement 7.1.0: show the player's hand.
    void addCardToHand(Player player, Card card);

    void showCardPlayed(Player player, Card card);

    // Requirement 7.1.0: show the current turn.
    void updateTurn(Player current);

    void hidePassPrompt();

    void hideColorPrompt();

    // Requirement 7.1.0: show the active color.
    void showChosenColor(CardColor cardColor);

    // updates one score
    // Requirement 7.1.0: show all scores.
    void updateScore(Player player, int newScore);

    void showUnoCalled(Player player);

    void showUnoCaught(Player caught, Player catcher);

    // Requirement 2.2.0: tell the player why a move was rejected.
    void showError(String message);
}