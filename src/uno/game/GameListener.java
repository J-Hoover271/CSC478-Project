package uno.game;

import uno.player.Player;

/**
 * Receives notifications from a {@link Game}.
 * <p>
 * The Controller implements this interface and registers with {@link Game#addListener}. The model
 * only calls these methods; it never imports any user-interface code. The notifications carry no
 * game state, so the listener reads what it needs from {@link Game} and {@link Game#getCurrentRound()}.
 * <p>
 * All calls are made on the thread that performed the action.
 */
public interface GameListener {
    /**
     * The game changed: a round started, a card was played or drawn, a color was chosen, or the
     * turn passed. The View should redraw from the model's getters.
     */
    void onStateChanged();

    /**
     * A round has ended. The scores have already been updated when this is called.
     *
     * @param winner    the player who emptied their hand
     * @param pointsWon the points the winner earned this round
     */
    void onRoundOver(Player winner, int pointsWon);

    /**
     * A player has reached the target score. Called right after
     * {@link #onRoundOver(Player, int)} for the round that decided the game.
     *
     * @param winner the player who won the game
     */
    void onGameOver(Player winner);
}
