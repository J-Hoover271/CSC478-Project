package uno.controller;

import uno.player.Player;

/**
 * Receives notifications from a {@link Controller}.
 * <p>
 * The View implements this interface and the controller adds it to its listeners itself. The Controller
 * only calls these methods.
 * <p>
 * All calls are made on the thread that performed the action.
 */
public interface ControllerListener {
    void showNewGameState();

    void showMainMenu();












    void addCardToHand(Card card, Player player);

    void removeCardFromHand(Card card, Player player);

    void setDiscardPile(Card card);

    void mainMenu();

    void showNewGame();

    // This doesn't necessarily need to be implemented on the controller side?
    // We just need to make sure that there aren't problems
    // When the game state is updated while it's open
    void showRules();

    // This doesn't necessarily need to be implemented on the controller side?
    // We just need to make sure that there aren't problems
    // When the game state is updated while it's open
    void hideRules();

    void showUnoButton();

    void hideUnoButton();

    void displayError();
}