package uno.game;

/**
 * The direction of play around the table.
 */
public enum Direction {
    /** Turns go forward through the player list (index 0, 1, 2, ...). */
    CLOCKWISE,
    /** Turns go backward through the player list. */
    COUNTER_CLOCKWISE
}
