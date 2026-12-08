package uno.cards;

/**
 * A colored number card (0 to 9). It has no effect when played.
 */
public class NumberCard extends Card {
    /**
     * Creates a number card.
     *
     * @param color     the card's color; one of {@link CardColor#COLORS}
     * @param cardValue the number, from {@link CardValue#ZERO} to {@link CardValue#NINE}
     */
    public NumberCard(CardColor color, CardValue cardValue) {
        super(color, cardValue);
    }

    /**
     * Does nothing: number cards have no effect.
     *
     * @param ctx unused
     */
    @Override
    public void play(CardEffectContext ctx) { }
}
