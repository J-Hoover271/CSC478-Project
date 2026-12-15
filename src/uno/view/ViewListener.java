package uno.view;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Receives notifications from a {@link View}.
 * <p>
 * The Controller implements this interface and registers with {@link View#addListener}. The View
 * only calls these methods; it never imports any model code.
 * <p>
 * All calls are made on the thread that performed the action.
 */
public interface ViewListener {
    void onNewGameClick(List<Player> players);
    // Requirement 1.1.0: start a game with the chosen number of computer opponents.
    void onNewGameClick(ArrayList<Player> players);

    // Requirement 7.3.0: Quit buttons return to the start screen.
    void onQuitFromGame();

    void onQuitFromNextRoundMenu();

    void onQuitFromGameOverMenu();

    void onNextRoundClick();

    // Requirement 7.4.0: play again.
    void onResetGameClick();

    // Requirement 2.1.0: the player plays a card from their hand.
    void onClickCard(Card card);

    // Requirement 2.3.0: draw one card instead of playing.
    void onClickDrawPile();

    // Requirement 7.7.0: keep the playable drawn card.
    void onClickPass();

    // Requirement 7.6.0: choose one of the four colors after a Wild.
    void onClickChooseColor(CardColor color);

    // Requirements 4.1.0, 4.2.0: call UNO, or catch a player who didn't.
    void onUnoClick();
}