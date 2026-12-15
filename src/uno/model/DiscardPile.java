package uno.model;

import uno.cards.Card;
import uno.cards.CardColor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The discard pile: the played cards, the top card, and the <i>active color</i> that the next
 * card must match.
 * <p>
 * The active color is usually the top card's color. After a wild card is played it is the
 * color the player chose instead.
 */
public class DiscardPile {
    private final List<Card> discardPile = new ArrayList<>();
    private Card topCard;
    private CardColor activeColor;

    /**
     * Starts the pile by turning over the top card of the deck. If that card is wild, it goes
     * back into the deck (which is reshuffled) and another card is drawn, until the starting card
     * is not wild. This way the round always starts with a real active color.
     *
     * @param deck the deck to draw the starting card from; must contain at least one non-wild card
     */
    // Requirement 1.4.0: the first discard is never a Wild; a wild is shuffled back and another card turned over.
    public DiscardPile(Deck deck) {
        topCard = deck.draw();
        while (topCard.isWild()) {
            deck.restock(List.of(topCard));
            topCard = deck.draw();
        }
        discardPile.add(topCard);
        activeColor = topCard.getColor();
    }

    /**
     * Puts a card on top of the pile. This does not change the active color; the round sets it
     * with {@link #setActiveColor(CardColor)}.
     *
     * @param card the card being played
     */
    public void place(Card card) {
        discardPile.add(card);
        topCard = card;
    }

    /**
     * Returns a read-only view of every card in the pile, oldest first.
     *
     * @return a read-only view of every card in the pile, oldest first
     */
    public List<Card> getDiscardPile() {
        return Collections.unmodifiableList(discardPile);
    }

    /**
     * Returns the most recently played card.
     *
     * @return the most recently played card
     */
    public Card getTopCard() {
        return topCard;
    }

    /**
     * Returns the color the next card must match (unless it matches the top card's value or is wild).
     *
     * @return the color the next card must match (unless it matches the top card's value or is wild)
     */
    public CardColor getActiveColor() {
        return activeColor;
    }

    /**
     * Sets the color the next card must match.
     *
     * @param activeColor the new active color
     */
    public void setActiveColor(CardColor activeColor) {
        this.activeColor = activeColor;
    }

    /**
     * Takes every card except the top card out of the pile so they can be shuffled back into the
     * deck. Afterwards the pile holds only the top card.
     *
     * @return the removed cards; empty if the pile held only its top card
     */
    // Requirement 2.4.0: every discard except the top card goes back to refill the draw pile.
    public List<Card> refillDeck() {
        ArrayList<Card> cards = new ArrayList<>();
        for (Card card : discardPile) {
            if (card != topCard) {
                cards.add(card);
            }
        }
        discardPile.clear();
        discardPile.add(topCard);
        return cards;
    }

    /**
     * Lists every card in the pile, oldest first, ten per line. For debugging and console output.
     *
     * @return the cards as a multi-line string
     */
    public String displayDiscardPile() {
        int itemsPerLine = 10;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < discardPile.size(); i++) {
            sb.append(discardPile.get(i));

            if ((i + 1) % itemsPerLine == 0) {
                sb.append(System.lineSeparator());
            } else if (i < discardPile.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
