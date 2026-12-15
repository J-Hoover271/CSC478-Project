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
    /**
     * The user pressed Start on the start screen.
     *
     * @param players the human first, then the 1 to 3 computer opponents chosen
     */
    // Requirement 1.1.0: start a game with the chosen number of computer opponents.
    void onNewGameClick(List<Player> players);

    /**
     * The user pressed Quit during a game.
     */
    // Requirement 7.3.0: Quit buttons return to the start screen.
    void onQuitFromGame();

    /**
     * The user pressed Quit on the end-of-round screen.
     */
    void onQuitFromNextRoundMenu();

    /**
     * The user pressed Quit on the end-of-game screen.
     */
    void onQuitFromGameOverMenu();

    /**
     * The user pressed Next Round on the end-of-round screen.
     */
    void onNextRoundClick();

    /**
     * The user pressed New Game on the end-of-game screen.
     */
    // Requirement 7.4.0: play again.
    void onResetGameClick();

    /**
     * The user clicked a card in their hand, or chose Play on the play-or-keep prompt.
     *
     * @param card the card to play
     */
    // Requirement 2.1.0: the player plays a card from their hand.
    void onClickCard(Card card);

    /**
     * The user clicked the draw pile.
     */
    // Requirement 2.3.0: draw one card instead of playing.
    void onClickDrawPile();

    /**
     * The user chose to keep the playable card they drew.
     */
    // Requirement 7.7.0: keep the playable drawn card.
    void onClickPass();

    /**
     * The user picked a color after playing a wild.
     *
     * @param color the chosen color
     */
    // Requirement 7.6.0: choose one of the four colors after a Wild.
    void onClickChooseColor(CardColor color);

    /**
     * The user pressed the UNO button: to call UNO for themselves, or to catch an opponent who didn't.
     */
    // Requirements 4.1.0, 4.2.0: call UNO, or catch a player who didn't.
    void onUnoClick();
}
