package uno.view;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.player.Player;

import java.util.ArrayList;

/**
 * Receives notifications from a {@link UnoView}.
 * <p>
 * The Controller implements this interface and registers with {@link UnoView#addListener}. The UnoView
 * only calls these methods; it never imports any model code.
 * <p>
 * All calls are made on the thread that performed the action.
 */
public interface ViewListener {
    void onNewGameClick(ArrayList<Player> players);

    void onQuitClick();







    void onCardClick(Card card, string name);

    void onChooseColor(CardColor color)

    void onGameStart(int numPlayers);

    void onGameQuit();

    void onDrawClick();

    void onUnoClick();


}