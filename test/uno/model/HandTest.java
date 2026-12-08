package uno.model;

import org.junit.jupiter.api.Test;
import uno.cards.*;

import static org.junit.jupiter.api.Assertions.*;

class HandTest {

    @Test
    void newHandIsEmpty() {
        Hand hand = new Hand();
        assertTrue(hand.isEmpty());
        assertEquals(0, hand.size());
        assertEquals(0, hand.getTotalPoints());
    }

    @Test
    void addAndRemoveCards() {
        Hand hand = new Hand();
        Card red5 = new NumberCard(CardColor.RED, CardValue.FIVE);
        Card wild = new WildCard();
        hand.add(red5);
        hand.add(wild);
        assertEquals(2, hand.size());

        hand.remove(red5);
        assertEquals(1, hand.size());
        assertSame(wild, hand.getCards().get(0));
    }

    @Test
    void removeTakesOutThatExactCard() {
        Hand hand = new Hand();
        Card first = new NumberCard(CardColor.RED, CardValue.FIVE);
        Card duplicate = new NumberCard(CardColor.RED, CardValue.FIVE);
        hand.add(first);
        hand.add(duplicate);

        hand.remove(duplicate);
        assertEquals(1, hand.size());
        assertSame(first, hand.getCards().get(0));
    }

    @Test
    void removingACardNotInTheHandDoesNothing() {
        Hand hand = new Hand();
        hand.add(new WildCard());
        hand.remove(new WildCard());
        assertEquals(1, hand.size());
    }

    @Test
    void totalPointsAddsUpEveryCard() {
        Hand hand = new Hand();
        hand.add(new NumberCard(CardColor.RED, CardValue.SEVEN));
        hand.add(new SkipCard(CardColor.BLUE));
        hand.add(new WildDrawFourCard());
        assertEquals(7 + 20 + 50, hand.getTotalPoints());
    }

    @Test
    void clearEmptiesTheHand() {
        Hand hand = new Hand();
        hand.add(new WildCard());
        hand.clear();
        assertTrue(hand.isEmpty());
    }

    @Test
    void getCardsCannotBeModified() {
        Hand hand = new Hand();
        hand.add(new WildCard());
        assertThrows(UnsupportedOperationException.class, () -> hand.getCards().add(new WildCard()));
        assertThrows(UnsupportedOperationException.class, () -> hand.getCards().clear());
    }

    @Test
    void toStringListsCards() {
        Hand hand = new Hand();
        hand.add(new NumberCard(CardColor.RED, CardValue.FIVE));
        hand.add(new WildCard());
        assertEquals("Red 5, Wild", hand.toString());
        assertEquals("", new Hand().toString());
    }
}
