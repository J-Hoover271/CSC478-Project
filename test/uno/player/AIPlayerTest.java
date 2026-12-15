package uno.player;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uno.cards.*;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class AIPlayerTest {

    private final AIPlayer ai = new AIPlayer("Bot");

    private final Card red5 = new NumberCard(CardColor.RED, CardValue.FIVE);
    private final Card redZero = new NumberCard(CardColor.RED, CardValue.ZERO);
    private final Card blueSkip = new SkipCard(CardColor.BLUE);
    private final Card wild = new WildCard();
    private final Card wildDrawFour = new WildDrawFourCard();

    private void give(Card... cards) {
        ai.getHand().clear();
        for (Card card : cards) {
            ai.getHand().add(card);
        }
    }

    // Requirement 6.1.0
    @Test
    @DisplayName("WB-26: prefersActionCards")
    void prefersActionCards() {
        assertSame(blueSkip, ai.chooseCard(List.of(wild, red5, blueSkip)));
    }

    // Requirement 6.1.0
    @Test
    @DisplayName("WB-26: prefersNumberCardsOverWilds")
    void prefersNumberCardsOverWilds() {
        assertSame(red5, ai.chooseCard(List.of(wildDrawFour, red5)));
    }

    @Test
    void playsAWildOnlyWhenNothingElseIsPlayable() {
        assertSame(wild, ai.chooseCard(List.of(wild, wildDrawFour)));
    }

    @Test
    void choosesAZeroWhenItIsTheOnlyPlayableCard() {
        assertSame(redZero, ai.chooseCard(List.of(redZero)));
    }

    // Requirement 6.1.0
    @Test
    @DisplayName("WB-26: returnsNullWhenNothingIsPlayable")
    void returnsNullWhenNothingIsPlayable() {
        assertNull(ai.chooseCard(List.of()));
    }

    // Requirement 6.2.0
    @Test
    @DisplayName("WB-25: choosesTheMostCommonColor")
    void choosesTheMostCommonColor() {
        give(new NumberCard(CardColor.BLUE, CardValue.ONE), new SkipCard(CardColor.BLUE),
                new NumberCard(CardColor.GREEN, CardValue.TWO), wild, wildDrawFour);
        assertEquals(CardColor.BLUE, ai.chooseWildColor());
    }

    @Test
    void wildCardsAreNotCountedAsAColor() {
        give(new NumberCard(CardColor.YELLOW, CardValue.ONE), wild, new WildCard(), new WildCard());
        assertEquals(CardColor.YELLOW, ai.chooseWildColor());
    }

    @Test
    void choosesRedWhenTheHandHasOnlyWilds() {
        give(wild, wildDrawFour);
        assertEquals(CardColor.RED, ai.chooseWildColor());
        give();
        assertEquals(CardColor.RED, ai.chooseWildColor());
    }

    // Requirement 6.2.0
    @Test
    @DisplayName("WB-25: aTieGoesToTheColorListedFirst")
    void aTieGoesToTheColorListedFirst() {
        give(new NumberCard(CardColor.GREEN, CardValue.ONE), new NumberCard(CardColor.YELLOW, CardValue.ONE));
        assertEquals(CardColor.YELLOW, ai.chooseWildColor());
    }

    @Test
    void alwaysPlaysADrawnCard() {
        assertTrue(ai.shouldPlayDrawnCard(red5));
    }

    // A Random that always returns the given number from nextDouble().
    private static Random fixed(double roll) {
        return new Random() {
            @Override
            public double nextDouble() {
                return roll;
            }
        };
    }

    @Test
    void callsUnoWhenTheRollIsUnderTheChance() {
        assertTrue(new AIPlayer("Bot", fixed(0.0)).shouldCallUno());
        assertTrue(new AIPlayer("Bot", fixed(AIPlayer.CALL_UNO_CHANCE - 0.01)).shouldCallUno());
    }

    @Test
    void forgetsToCallUnoWhenTheRollIsAtOrOverTheChance() {
        assertFalse(new AIPlayer("Bot", fixed(AIPlayer.CALL_UNO_CHANCE)).shouldCallUno());
        assertFalse(new AIPlayer("Bot", fixed(0.99)).shouldCallUno());
    }

    @Test
    void sometimesCallsAndSometimesForgets() {
        AIPlayer seeded = new AIPlayer("Bot", new Random(42));
        int calls = 0;
        for (int i = 0; i < 1000; i++) {
            if (seeded.shouldCallUno()) {
                calls++;
            }
        }
        assertTrue(calls > 300 && calls < 600, "expected about 500 calls, got " + calls);
    }
}
