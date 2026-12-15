package uno.cards;

/**
 * A Wild Draw Four card: the player chooses the next color, and the next player draws four cards
 * and loses their turn.
 */
public class WildDrawFourCard extends Card {

    /**
     * Creates a Wild Draw Four card. Its printed color is {@link CardColor#NONE}.
     */
    public WildDrawFourCard() {
        super(CardColor.NONE, CardValue.WILD_DRAW_FOUR);
    }

    /**
     * Makes the next player draw four cards, then skips them.
     *
     * @param ctx the round to apply the effect to
     */
    // Requirement 3.5.0: Wild Draw Four makes the next player draw 4 cards and lose a turn (the color choice is in Round.chooseColor).
    @Override
    public void play(CardEffectContext ctx) {
        ctx.nextPlayerDraws(4);
        ctx.skipNextPlayer();
    }
}
