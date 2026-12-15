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

    void onQuitFromGame();

    void onQuitFromNextRoundMenu();

    void onQuitFromGameOverMenu();

    void onNextRoundClick();

    void onResetGameClick();

    void onClickCard(Card card);

    void onClickDrawPile();

    void onClickPass();

    void onClickChooseColor(CardColor color);

    void onUnoClick();
}