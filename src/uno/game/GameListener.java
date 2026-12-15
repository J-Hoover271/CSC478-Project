package uno.game;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.player.Player;

/**
 * Receives notifications from a {@link Game}.
 * <p>
 * The Controller implements this interface and registers with {@link Game#addListener}. The model
 * only calls these methods; it never imports any user-interface code. Only the first three methods
 * must be implemented; the others are optional (they do nothing by default).
 * <p>
 * <b>Order.</b> After each action that succeeds, {@link Game} calls:
 * <ol>
 *   <li>the specific events, in the order they happened ({@link #onCardDealt}, {@link #onTopCardFlipped},
 *       {@link #onCardDrawn}, {@link #onCardPlayed}, {@link #onCardPenalty}, {@link #onAwaitingColor}, {@link #onColorChosen}, {@link #onAwaitingPlayOrPass},
 *       {@link #onUnoCalled}, {@link #onUnoCaught}, {@link #onTurnChanged});</li>
 *   <li>{@link #onStateChanged()} once;</li>
 *   <li>{@link #onRoundOver} and then {@link #onGameOver}, if the action ended the round or game.</li>
 * </ol>
 * The events are sent after the action has finished, so the model is in a consistent state when
 * they arrive. They carry the player and card involved, because the model may have moved on since
 * (for example, the turn has already passed). During {@link Game#takeAITurn()} several events can
 * arrive together, and the AI has already answered any {@code onAwaiting...} event by then:
 * show the color picker or the play/pass buttons only when {@code player.isHuman()}.
 * <p>
 * <b>Timing.</b> The model has no delays. The Controller decides how long to wait before
 * {@link Game#takeAITurn()}, and that wait is also the human's time to call UNO (or to catch an AI).
 * Use {@code javafx.animation.PauseTransition}, not {@code Thread.sleep} or {@code Object.wait}:
 * those block the JavaFX application thread and freeze the window.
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

    /**
     * A card was dealt at the start of a round. Called once per card, in deal order, before the
     * first {@link #onTurnChanged}.
     *
     * @param player the player who received the card
     * @param card   the card dealt; show its face only if {@code player} is human
     */
    default void onCardDealt(Player player, Card card) {}

    /**
     * A card was discarded from the deck at the start of a round. Called once at the start of the round,
     * before the first {@link #onTurnChanged}
     * @param card  the card flipped
     */
    default void onTopCardFlipped(Card card) {}

    /**
     * A player chose to draw a card. Not called for penalty cards (Draw Two, Wild Draw Four, or
     * being caught not calling UNO); those are reported through {@link #onCardPenalty}.
     *
     * @param player the player who drew
     * @param card   the card drawn; show its face only if {@code player} is human
     */
    default void onCardDrawn(Player player, Card card) {}

    /**
     * A card was played onto the discard pile. For a wild, this comes before the color is chosen.
     *
     * @param player the player who played it
     * @param card   the card played
     */
    default void onCardPlayed(Player player, Card card) {}

    /**
     * A card/cards was given to a player, either through Draw Two, Wild Draw Four, or being caught by
     * not calling UNO
     *
     * @param player the player who receives the card/cards
     * @param card the card given
     */
    default void onCardPenalty(Player player, Card card) {}

    /**
     * A wild was played and the round is waiting for {@link Game#chooseColor}. For a human,
     * show the color picker.
     *
     * @param player the player who must choose
     */
    default void onAwaitingColor(Player player) {}

    /**
     * A color was chosen after a wild, by the human through {@link Game#chooseColor} or by an AI
     * during {@link Game#takeAITurn()}. Called before the turn passes on, so it comes before
     * {@link #onTurnChanged}. Use it, for example, to announce the AI's choice.
     *
     * @param player the player who chose
     * @param color  the color chosen; never {@link CardColor#NONE}
     */
    default void onColorChosen(Player player, CardColor color) {}

    /**
     * A player drew a card they can play, and the round is waiting for them to play it
     * ({@link Game#playCard}) or keep it ({@link Game#pass()}). For a human, show both options.
     *
     * @param player the player who drew
     * @param drawn  the playable card that was drawn
     */
    default void onAwaitingPlayOrPass(Player player, Card drawn) {}

    /**
     * A player called UNO.
     *
     * @param player the player who called
     */
    default void onUnoCalled(Player player) {}

    /**
     * A player was caught not calling UNO and has already drawn {@link Round#UNO_PENALTY} cards.
     *
     * @param caught  the player who forgot to call
     * @param catcher the player who caught them
     */
    default void onUnoCaught(Player caught, Player catcher) {}

    /**
     * It is now a new player's turn: at the start of a round, and each time a turn ends. Skipped
     * players are not reported. In a two-player game a Skip or Reverse reports the same player
     * again. Not called once the round is over.
     *
     * @param current the player whose turn it is now
     */
    default void onTurnChanged(Player current) {}
}
