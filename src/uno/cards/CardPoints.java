package uno.cards;

import java.util.Map;

/**
 * The scoring table: how many points each card value is worth.
 * <p>
 * Number cards are worth their face value, action cards 20, and wild cards 50.
 * This is a single-instance enum; use {@link #INSTANCE}.
 */
public enum CardPoints {
    /** The only instance. */
    INSTANCE;

    // Requirement 5.2.0: numbers at face value, action cards 20, Wilds 50.
    private final Map<CardValue, Integer> pointValues = Map.ofEntries(
            Map.entry(CardValue.ZERO, 0),
            Map.entry(CardValue.ONE, 1),
            Map.entry(CardValue.TWO, 2),
            Map.entry(CardValue.THREE, 3),
            Map.entry(CardValue.FOUR, 4),
            Map.entry(CardValue.FIVE, 5),
            Map.entry(CardValue.SIX, 6),
            Map.entry(CardValue.SEVEN, 7),
            Map.entry(CardValue.EIGHT, 8),
            Map.entry(CardValue.NINE, 9),
            Map.entry(CardValue.SKIP, 20),
            Map.entry(CardValue.REVERSE, 20),
            Map.entry(CardValue.DRAW_TWO, 20),
            Map.entry(CardValue.WILD, 50),
            Map.entry(CardValue.WILD_DRAW_FOUR, 50)
    );

    /**
     * Looks up a card's point value.
     *
     * @param card the card to score; may be {@code null}
     * @return the card's points, or {@code 0} if {@code card} is {@code null}
     */
    public int getPoints(Card card) {
        if (card == null) {
            return 0;
        }
        return pointValues.get(card.getValue());
    }
}
