package uno.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uno.cards.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DiscardPileTest {

    private final Card red5 = new NumberCard(CardColor.RED, CardValue.FIVE);
    private final Card blue7 = new NumberCard(CardColor.BLUE, CardValue.SEVEN);
    private final Card green2 = new NumberCard(CardColor.GREEN, CardValue.TWO);

    @Test
    void startsWithTheTopCardOfTheDeck() {
        Deck deck = new Deck(List.of(blue7, red5));
        DiscardPile pile = new DiscardPile(deck);

        assertSame(red5, pile.getTopCard());
        assertEquals(CardColor.RED, pile.getActiveColor());
        assertEquals(List.of(red5), pile.getDiscardPile());
        assertEquals(1, deck.size());
    }

    // Requirement 1.4.0
    @Test
    @DisplayName("WB-03: neverStartsWithAWildCard")
    void neverStartsWithAWildCard() {
        Card wild = new WildCard();
        Deck deck = new Deck(List.of(red5, wild));
        DiscardPile pile = new DiscardPile(deck);

        assertSame(red5, pile.getTopCard());
        assertEquals(CardColor.RED, pile.getActiveColor());
        // The wild went back into the deck.
        assertEquals(1, deck.size());
        assertSame(wild, deck.draw());
    }

    @Test
    void neverStartsWithAWildFromAStandardDeck() {
        for (int i = 0; i < 200; i++) {
            Deck deck = new Deck();
            deck.shuffle();
            DiscardPile pile = new DiscardPile(deck);
            assertFalse(pile.getTopCard().isWild());
            assertNotEquals(CardColor.NONE, pile.getActiveColor());
            assertEquals(107, deck.size());
        }
    }

    @Test
    void placeChangesTheTopCardButNotTheActiveColor() {
        DiscardPile pile = new DiscardPile(new Deck(List.of(red5)));
        pile.place(blue7);
        assertSame(blue7, pile.getTopCard());
        assertEquals(CardColor.RED, pile.getActiveColor());
        assertEquals(List.of(red5, blue7), pile.getDiscardPile());
    }

    @Test
    void setActiveColor() {
        DiscardPile pile = new DiscardPile(new Deck(List.of(red5)));
        pile.setActiveColor(CardColor.GREEN);
        assertEquals(CardColor.GREEN, pile.getActiveColor());
    }

    // Requirement 2.4.0
    @Test
    @DisplayName("WB-04: refillDeckReturnsEverythingButTheTopCard")
    void refillDeckReturnsEverythingButTheTopCard() {
        DiscardPile pile = new DiscardPile(new Deck(List.of(red5)));
        pile.place(blue7);
        pile.place(green2);

        List<Card> recycled = pile.refillDeck();

        assertEquals(2, recycled.size());
        assertTrue(recycled.contains(red5));
        assertTrue(recycled.contains(blue7));
        assertSame(green2, pile.getTopCard());
        assertEquals(List.of(green2), pile.getDiscardPile());
    }

    @Test
    void refillDeckWithOnlyTheTopCardReturnsNothing() {
        DiscardPile pile = new DiscardPile(new Deck(List.of(red5)));
        assertTrue(pile.refillDeck().isEmpty());
        assertSame(red5, pile.getTopCard());
    }

    @Test
    void getDiscardPileCannotBeModified() {
        DiscardPile pile = new DiscardPile(new Deck(List.of(red5)));
        assertThrows(UnsupportedOperationException.class, () -> pile.getDiscardPile().add(blue7));
    }
}
