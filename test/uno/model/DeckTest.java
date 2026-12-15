package uno.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uno.cards.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    private static List<Card> drawAll(Deck deck) {
        List<Card> cards = new ArrayList<>();
        while (!deck.isEmpty()) {
            cards.add(deck.draw());
        }
        return cards;
    }

    private static long count(List<Card> cards, CardColor color, CardValue value) {
        return cards.stream().filter(c -> c.getColor() == color && c.getValue() == value).count();
    }

    // Requirement 1.2.0
    @Test
    @DisplayName("WB-01: standardDeckHas108Cards")
    void standardDeckHas108Cards() {
        assertEquals(108, new Deck().size());
    }

    // Requirement 1.2.0
    @Test
    @DisplayName("WB-01: standardDeckHasTheRightCardsPerColor")
    void standardDeckHasTheRightCardsPerColor() {
        List<Card> cards = drawAll(new Deck());
        for (CardColor color : CardColor.COLORS) {
            assertEquals(1, count(cards, color, CardValue.ZERO), color + " 0");
            for (CardValue number : CardValue.NUMBERS) {
                assertEquals(2, count(cards, color, number), color + " " + number);
            }
            for (CardValue action : CardValue.ACTIONS) {
                assertEquals(2, count(cards, color, action), color + " " + action);
            }
        }
    }

    // Requirement 1.2.0
    @Test
    @DisplayName("WB-01: standardDeckHasFourOfEachWild")
    void standardDeckHasFourOfEachWild() {
        List<Card> cards = drawAll(new Deck());
        assertEquals(4, count(cards, CardColor.NONE, CardValue.WILD));
        assertEquals(4, count(cards, CardColor.NONE, CardValue.WILD_DRAW_FOUR));
    }

    @Test
    void shuffleKeepsEveryCard() {
        Deck deck = new Deck();
        deck.shuffle();
        assertEquals(108, deck.size());
    }

    @Test
    void drawRemovesOneCard() {
        Deck deck = new Deck();
        deck.draw();
        assertEquals(107, deck.size());
    }

    @Test
    void stackedDeckDrawsFromTheEndOfTheList() {
        Card first = new NumberCard(CardColor.RED, CardValue.ONE);
        Card last = new NumberCard(CardColor.RED, CardValue.TWO);
        Deck deck = new Deck(List.of(first, last));
        assertSame(last, deck.draw());
        assertSame(first, deck.draw());
        assertTrue(deck.isEmpty());
    }

    // Requirement 2.4.0
    @Test
    @DisplayName("WB-02: drawingFromAnEmptyDeckThrows")
    void drawingFromAnEmptyDeckThrows() {
        Deck deck = new Deck(List.of());
        assertTrue(deck.isEmpty());
        assertThrows(IllegalStateException.class, deck::draw);
    }

    @Test
    void restockAddsCards() {
        Deck deck = new Deck(List.of());
        deck.restock(List.of(new WildCard(), new SkipCard(CardColor.BLUE)));
        assertEquals(2, deck.size());
    }
}
