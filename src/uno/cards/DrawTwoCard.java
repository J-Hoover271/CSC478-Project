package uno.cards;

/**
 * A colored Draw Two card: the next player draws two cards and loses their turn.
 */
public class DrawTwoCard extends Card {

    /**
     * Creates a Draw Two card.
     *
     * @param color the card's color; one of {@link CardColor#COLORS}
     */
    public DrawTwoCard(CardColor color) {
        super(color, CardValue.DRAW_TWO);
    }

    /**
     * Makes the next player draw two cards, then skips them.
     *
     * @param ctx the round to apply the effect to
     */
    @Override
    public void play(CardEffectContext ctx) {
        ctx.nextPlayerDraws(2);
        ctx.skipNextPlayer();
    }
}
