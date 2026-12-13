package uno.cards;

import java.util.List;

/**
 * The face values a card can have.
 */
public enum CardValue {
    /** Number 0. */
    ZERO("0"),
    /** Number 1. */
    ONE("1"),
    /** Number 2. */
    TWO("2"),
    /** Number 3. */
    THREE("3"),
    /** Number 4. */
    FOUR("4"),
    /** Number 5. */
    FIVE("5"),
    /** Number 6. */
    SIX("6"),
    /** Number 7. */
    SEVEN("7"),
    /** Number 8. */
    EIGHT("8"),
    /** Number 9. */
    NINE("9"),
    /** The next player loses their turn. */
    SKIP("Skip"),
    /** The direction of play reverses. */
    REVERSE("Reverse"),
    /** The next player draws two cards and loses their turn. */
    DRAW_TWO("+2"),
    /** The player chooses the next color. */
    WILD("Wild"),
    /** The player chooses the next color; the next player draws four and loses their turn. */
    WILD_DRAW_FOUR("Wild +4");

    private final String label;

    CardValue(String label) {
        this.label = label;
    }

    /**
     * Returns the display label for this value, e.g. {@code "7"}, {@code "Skip"} or {@code "+2"}.
     *
     * @return the display label for this value, e.g. {@code "7"}, {@code "Skip"} or {@code "+2"}
     */
    public String getLabel() {
        return label;
    }

    /**
     * Number values 1 to 9, the ones that appear twice per color in the deck.
     * <b>Does not include {@link #ZERO}</b>, which appears once per color.
     */
    public static final List<CardValue> NUMBERS = List.of(ONE, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE);

    /** The colored action values: Skip, Reverse and Draw Two. */
    public static final List<CardValue> ACTIONS = List.of(SKIP, REVERSE, DRAW_TWO);

    /** The wild values: Wild and Wild Draw Four. */
    public static final List<CardValue> WILDS = List.of(WILD, WILD_DRAW_FOUR);
}
