package uno.cards;

import java.util.List;

/**
 * The colors a card can have.
 */
public enum CardColor {
    /** Red. */
    RED("Red"),
    /** Yellow. */
    YELLOW("Yellow"),
    /** Blue. */
    BLUE("Blue"),
    /** Green. */
    GREEN("Green"),
    /** The printed color of a wild card. Never a valid choice after a wild is played. */
    NONE("");

    private final String label;

    CardColor(String label) {
        this.label = label;
    }

    /**
     * Returns the display label for this color (empty for {@link #NONE}).
     *
     * @return the display label for this color (empty for {@link #NONE})
     */
    public String getLabel() {
        return label;
    }

    /** The four playable colors, in the order used to build the deck. Excludes {@link #NONE}. */
    public static final List<CardColor> COLORS = List.of(RED, YELLOW, BLUE, GREEN);
}
