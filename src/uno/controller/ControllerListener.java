package uno.controller;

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
public interface ControllerListener {
    void addListener(ViewListener viewListener);

    void showMainMenu();

    void showNewRoundState();

    // could add if we wanted to
    // void updateRoundNumber();

    void hideRoundOver();

    void showNewGameState(List<Player> players);

    void showGameOver(Player winner);

    void hideGameOver();

    void showRoundOver(Player winner, int pointsWon);

    // player is null at the beginning of the round when card is put
    // from discard pile to deck
    void handToDiscard(Player player, Card card);

    void showColorPrompt();

    void showPassPrompt();

    void addCardToHand(Player player, Card card);

    void updateTurn(Player current);

    void hidePassPrompt();

    void hideColorPrompt();

    void showChosenColor();

    // updates one score
    void updateScore(Player player, int newScore);

    void showUnoCalled(Player player);

    void showUnoCaught(Player caught, Player catcher);

    void showError(String message);

    void showTopCard(Card card);
}