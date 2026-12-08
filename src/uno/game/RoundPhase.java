package uno.game;

/**
 * The states of a {@link Round}. Each state allows only certain actions; see
 * {@code TurnStates.puml} for the full state diagram.
 */
public enum RoundPhase {
    /** The current player must play a legal card or draw. */
    AWAITING_PLAY,
    /** The current player drew a playable card and must either play it or pass. */
    DRAWN_CARD,
    /** The current player played a wild card and must choose the next color. */
    CHOOSING_COLOR,
    /** A player has emptied their hand. Every action is rejected. */
    ROUND_OVER
}
