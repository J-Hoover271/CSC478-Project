package uno.cards;

/**
 * A colored Skip card: the next player loses their turn.
 */
public class SkipCard extends Card {

    /**
     * Creates a Skip card.
     *
     * @param color the card's color; one of {@link CardColor#COLORS}
     */
    public SkipCard(CardColor color) {
        super(color, CardValue.SKIP);
    }

    /**
     * Skips the next player.
     *
     * @param ctx the round to apply the effect to
     */
    // Requirement 3.1.0: Skip makes the next player lose a turn.
    @Override
    public void play(CardEffectContext ctx) {
        ctx.skipNextPlayer();
    }
}
