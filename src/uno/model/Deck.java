package uno.model;

import uno.cards.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The draw pile.
 * <p>
 * Cards are drawn from the <b>end</b> of the internal list, so for a deck built with
 * {@link #Deck(List)} the last card in the list is the first one drawn.
 */
public class Deck {
    private final List<Card> deck = new ArrayList<>();

    /**
     * Creates the standard, unshuffled 108-card UNO deck. For each of the four colors: one 0,
     * two each of 1 to 9, and two each of Skip, Reverse and Draw Two. Plus four Wild and four
     * Wild Draw Four cards.
     */
    // Requirement 1.2.0: 108-card deck; per color one 0 and two each of 1-9, Skip, Reverse, Draw Two; plus 4 Wild and 4 Wild Draw Four.
    public Deck() {
        for (CardColor color : CardColor.COLORS) {
            deck.add(new NumberCard(color, CardValue.ZERO));
            for (int i = 0; i < 2; i++) {
                for (CardValue cardValue : CardValue.NUMBERS) {
                    deck.add(new NumberCard(color, cardValue));
                }
                deck.add(new SkipCard(color));
                deck.add(new ReverseCard(color));
                deck.add(new DrawTwoCard(color));
            }
        }
        for (int i = 0; i < 4; i++) {
            deck.add(new WildCard());
            deck.add(new WildDrawFourCard());
        }
    }

    /**
     * Creates a deck holding exactly the given cards in the given order, without shuffling.
     * The <b>last</b> card in the list is drawn first. Meant for tests and set-up scenarios.
     *
     * @param cards the cards to put in the deck; the list is copied
     */
    public Deck(List<Card> cards) {
        deck.addAll(cards);
    }

    /**
     * Shuffles the remaining cards into a random order.
     */
    public void shuffle() {
        Collections.shuffle(deck);
    }

    /**
     * Removes and returns the top card.
     *
     * @return the drawn card
     * @throws IllegalStateException if the deck is empty
     */
    public Card draw() {
        if (deck.isEmpty()) {
            throw new IllegalStateException("The deck is empty.");
        }
        return deck.remove(deck.size() - 1);
    }

    /**
     * Returns {@code true} if there are no cards left to draw.
     *
     * @return {@code true} if there are no cards left to draw
     */
    public boolean isEmpty() {
        return deck.isEmpty();
    }

    /**
     * Adds cards back into the deck and shuffles it. Used to recycle the discard pile.
     *
     * @param playedCards the cards to add
     */
    // Requirement 2.4.0: the recycled discards are shuffled back into the draw pile.
    public void restock(List<Card> playedCards) {
        deck.addAll(playedCards);
        this.shuffle();
    }

    /**
     * Returns the number of cards left to draw.
     *
     * @return the number of cards left to draw
     */
    public int size() {
        return deck.size();
    }

    /**
     * Lists every card in draw-pile order, ten per line. For debugging and console output.
     *
     * @return the cards as a multi-line string
     */
    public String displayDeck() {
        int itemsPerLine = 10;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < deck.size(); i++) {
            sb.append(deck.get(i));

            if ((i + 1) % itemsPerLine == 0) {
                sb.append(System.lineSeparator());
            } else if (i < deck.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    /**
     * Lists the cards grouped by color, one line per color, then the wild cards.
     *
     * @return the grouped card list
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (CardColor color : CardColor.COLORS) {
            sb.append(color).append(": ");

            for (Card card : deck) {
                if (card.getColor() == color) {
                    sb.append(card).append(", ");
                }
            }
            sb.append(System.lineSeparator());
        }

        sb.append("WILD: ");
        for (Card card : deck) {
            if (card.getColor() == CardColor.NONE) {
                sb.append(card).append(", ");
            }
        }

        return sb.toString();
    }
}
