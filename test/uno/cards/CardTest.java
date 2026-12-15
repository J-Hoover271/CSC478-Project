package uno.cards;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @ParameterizedTest
    @EnumSource(value = CardValue.class, names = {"ZERO", "ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX", "SEVEN", "EIGHT", "NINE"})
    void numberCardsAreWorthTheirFaceValue(CardValue value) {
        assertEquals(value.ordinal(), new NumberCard(CardColor.RED, value).getPoints());
    }

    // Requirement 5.2.0
    @Test
    @DisplayName("WB-05: actionCardsAreWorthTwenty")
    void actionCardsAreWorthTwenty() {
        assertEquals(20, new SkipCard(CardColor.BLUE).getPoints());
        assertEquals(20, new ReverseCard(CardColor.GREEN).getPoints());
        assertEquals(20, new DrawTwoCard(CardColor.YELLOW).getPoints());
    }

    // Requirement 5.2.0
    @Test
    @DisplayName("WB-05: wildCardsAreWorthFifty")
    void wildCardsAreWorthFifty() {
        assertEquals(50, new WildCard().getPoints());
        assertEquals(50, new WildDrawFourCard().getPoints());
    }

    // Requirement 5.2.0
    @Test
    @DisplayName("WB-05: nullCardIsWorthZero")
    void nullCardIsWorthZero() {
        assertEquals(0, CardPoints.INSTANCE.getPoints(null));
    }

    @Test
    void onlyWildCardsAreWild() {
        assertTrue(new WildCard().isWild());
        assertTrue(new WildDrawFourCard().isWild());
        assertFalse(new NumberCard(CardColor.RED, CardValue.FIVE).isWild());
        assertFalse(new SkipCard(CardColor.RED).isWild());
        assertFalse(new ReverseCard(CardColor.RED).isWild());
        assertFalse(new DrawTwoCard(CardColor.RED).isWild());
    }

    @Test
    void wildCardsHaveNoColor() {
        assertEquals(CardColor.NONE, new WildCard().getColor());
        assertEquals(CardColor.NONE, new WildDrawFourCard().getColor());
    }

    @Test
    void toStringShowsColorAndValue() {
        assertEquals("Red 5", new NumberCard(CardColor.RED, CardValue.FIVE).toString());
        assertEquals("Blue Skip", new SkipCard(CardColor.BLUE).toString());
        assertEquals("Green +2", new DrawTwoCard(CardColor.GREEN).toString());
        assertEquals("Wild", new WildCard().toString());
        assertEquals("Wild +4", new WildDrawFourCard().toString());
    }

    @Test
    void numberAndWildCardsHaveNoEffect() {
        for (Card card : List.of(new NumberCard(CardColor.RED, CardValue.ZERO), new WildCard())) {
            RecordingContext ctx = new RecordingContext();
            card.play(ctx);
            assertEquals(0, ctx.skips, card + " should not skip");
            assertEquals(0, ctx.reverses, card + " should not reverse");
            assertTrue(ctx.draws.isEmpty(), card + " should not make anyone draw");
        }
    }

    // Requirement 3.1.0
    @Test
    @DisplayName("WB-06: skipSkipsOnce")
    void skipSkipsOnce() {
        RecordingContext ctx = new RecordingContext();
        new SkipCard(CardColor.RED).play(ctx);
        assertEquals(1, ctx.skips);
        assertEquals(0, ctx.reverses);
        assertTrue(ctx.draws.isEmpty());
    }

    // Requirement 3.2.0
    @Test
    @DisplayName("WB-06: reverseReversesOnce")
    void reverseReversesOnce() {
        RecordingContext ctx = new RecordingContext();
        new ReverseCard(CardColor.RED).play(ctx);
        assertEquals(1, ctx.reverses);
        assertEquals(0, ctx.skips);
        assertTrue(ctx.draws.isEmpty());
    }

    // Requirement 3.3.0
    @Test
    @DisplayName("WB-06: drawTwoMakesNextPlayerDrawTwoAndSkipsThem")
    void drawTwoMakesNextPlayerDrawTwoAndSkipsThem() {
        RecordingContext ctx = new RecordingContext();
        new DrawTwoCard(CardColor.RED).play(ctx);
        assertEquals(List.of(2), ctx.draws);
        assertEquals(1, ctx.skips);
    }

    // Requirement 3.5.0
    @Test
    @DisplayName("WB-06: wildDrawFourMakesNextPlayerDrawFourAndSkipsThem")
    void wildDrawFourMakesNextPlayerDrawFourAndSkipsThem() {
        RecordingContext ctx = new RecordingContext();
        new WildDrawFourCard().play(ctx);
        assertEquals(List.of(4), ctx.draws);
        assertEquals(1, ctx.skips);
    }

    @Test
    void numbersListLeavesOutZero() {
        assertEquals(9, CardValue.NUMBERS.size());
        assertFalse(CardValue.NUMBERS.contains(CardValue.ZERO));
        assertFalse(CardColor.COLORS.contains(CardColor.NONE));
    }
}
