package uno.cards;

/**
 * Base type for every UNO card.
 * <p>
 * A card has a fixed {@link CardColor} and {@link CardValue}. What happens when it is played is
 * decided by each subclass in {@link #play(CardEffectContext)}, which works through the
 * {@link CardEffectContext} interface, so cards never depend on the game classes directly.
 * <p>
 * Cards do not override {@code equals}: two "Red 5" cards are different objects, and the model
 * matches cards by identity (for example when removing a card from a hand).
 */
abstract public class Card {
    private final CardColor color;
    private final CardValue value;

    /**
     * Creates a card. Package-private: create cards through the concrete subclasses.
     *
     * @param color the card's color, or {@link CardColor#NONE} for wild cards
     * @param value the card's face value
     */
    Card(CardColor color, CardValue value) {
        this.color = color;
        this.value = value;
    }

    /**
     * Applies this card's effect to the round after the card has been placed on the discard pile.
     *
     * @param ctx the round-level operations the card may use (skip, reverse, make the next player draw)
     */
    public abstract void play(CardEffectContext ctx);

    /**
     * Returns the printed color of this card; {@link CardColor#NONE} for wild cards.
     *
     * @return the printed color of this card; {@link CardColor#NONE} for wild cards
     */
    public CardColor getColor() {
        return color;
    }

    /**
     * Returns the face value of this card.
     *
     * @return the face value of this card
     */
    public CardValue getValue() {
        return value;
    }

    /**
     * Returns the points this card is worth when it is left in a losing player's hand.
     *
     * @return the card's point value
     * @see CardPoints
     */
    public int getPoints() {
        return CardPoints.INSTANCE.getPoints(this);
    }

    /**
     * Returns {@code true} if this is a Wild or Wild Draw Four card.
     *
     * @return {@code true} if this is a Wild or Wild Draw Four card
     */
    public boolean isWild() {
        return this.value == CardValue.WILD || this.value == CardValue.WILD_DRAW_FOUR;
    }

    /**
     * Returns a display name such as {@code "Red 5"}, {@code "Blue Skip"} or {@code "Wild"}.
     *
     * @return the card's display name
     */
    @Override
    public String toString() {
        if (color == CardColor.NONE) {
            return value.getLabel();
        }
        return color.getLabel() + " " + value.getLabel();
    }
}
