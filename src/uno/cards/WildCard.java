package uno.cards;

/**
 * A Wild card: can be played on anything, and the player chooses the next color.
 * The color choice is handled by the round (the {@code CHOOSING_COLOR} phase), not by the card.
 */
public class WildCard extends Card {

    /**
     * Creates a Wild card. Its printed color is {@link CardColor#NONE}.
     */
    public WildCard() {
        super(CardColor.NONE, CardValue.WILD);
    }

    /**
     * Does nothing: the only effect of a Wild is the color choice, which the round handles.
     *
     * @param ctx unused
     */
    // Requirement 3.4.0: a Wild only lets the player choose the active color (see Round.playCard and Round.chooseColor).
    @Override
    public void play(CardEffectContext ctx) { }
}
