package uno.model;

import uno.cards.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The cards a player is holding.
 * <p>
 * Cards are matched by identity, so {@link #remove(Card)} removes that exact card object even
 * when the hand holds another card with the same color and value.
 */
public class Hand {
    private final List<Card> hand = new ArrayList<>();

    /**
     * Creates an empty hand.
     */
    public Hand() {
    }

    /**
     * Adds a card to the end of the hand.
     *
     * @param card the card to add
     */
    public void add(Card card) {
        hand.add(card);
    }

    /**
     * Removes the given card object from the hand. Does nothing if it isn't in the hand.
     *
     * @param card the card to remove
     */
    public void remove(Card card) {
        hand.remove(card);
    }

    /**
     * Returns a read-only view of the cards in the order they were added.
     *
     * @return a read-only view of the cards in the order they were added
     */
    public List<Card> getCards() {
        return Collections.unmodifiableList(hand);
    }

    /**
     * Adds up the point values of every card in the hand. At the end of a round, the losers'
     * totals go to the winner.
     *
     * @return the total points in this hand
     */
    public int getTotalPoints() {
        int points = 0;
        for (Card card : hand) {
            points += card.getPoints();
        }
        return points;
    }

    /**
     * Returns the number of cards in the hand.
     *
     * @return the number of cards in the hand
     */
    public int size() {
        return hand.size();
    }

    /**
     * Returns {@code true} if the hand has no cards (the player has won the round).
     *
     * @return {@code true} if the hand has no cards (the player has won the round)
     */
    public boolean isEmpty() {
        return hand.isEmpty();
    }

    /**
     * Removes every card from the hand.
     */
    public void clear() {
        hand.clear();
    }

    /**
     * Lists the cards, separated by {@code ", "}.
     *
     * @return the hand as a string, e.g. {@code "Red 5, Wild"}
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hand.size(); i++) {
            sb.append(hand.get(i));
            if (i < hand.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
}
