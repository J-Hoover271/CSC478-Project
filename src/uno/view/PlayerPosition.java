package uno.view;

import uno.cards.CardColor;

import java.util.List;

/**
 * The four seats around the table. The human always sits at the bottom.
 */
public enum PlayerPosition {
    /** The human player's seat. */
    BOTTOM("You"),
    /** The first opponent's seat. */
    LEFT("Left"),
    /** The second opponent's seat. */
    TOP("Top"),
    /** The third opponent's seat. */
    RIGHT("Right");

    private final String label;

    PlayerPosition(String label) {
        this.label = label;
    }

    /**
     * Returns a short display name for the seat.
     *
     * @return the label, e.g. {@code "You"} or {@code "Left"}
     */
    public String getLabel() {
        return label;
    }

    /** Every seat, in the order players are seated: bottom, left, top, right. */
    public static final List<PlayerPosition> PLAYER_POSITIONS = List.of(BOTTOM, LEFT, TOP, RIGHT);
}
