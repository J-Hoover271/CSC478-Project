package uno.cards;

/**
 * A colored Reverse card: the direction of play reverses.
 * With two players, the round treats it as a skip.
 */
public class ReverseCard extends Card {

    /**
     * Creates a Reverse card.
     *
     * @param color the card's color; one of {@link CardColor#COLORS}
     */
    public ReverseCard(CardColor color) {
        super(color, CardValue.REVERSE);
    }

    /**
     * Reverses the direction of play.
     *
     * @param ctx the round to apply the effect to
     */
    // Requirement 3.2.0: Reverse changes the direction of play (the two-player skip is in TurnManager.reverse).
    @Override
    public void play(CardEffectContext ctx) {
        ctx.reverseDirection();
    }
}
