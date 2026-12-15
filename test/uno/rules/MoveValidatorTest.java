package uno.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uno.cards.*;
import uno.model.Hand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {

    private final MoveValidator validator = new MoveValidator();
    private final Card red5 = new NumberCard(CardColor.RED, CardValue.FIVE);

    // Requirement 2.1.0
    @Test
    @DisplayName("WB-07: sameColorIsLegal")
    void sameColorIsLegal() {
        assertTrue(validator.isLegalPlay(new NumberCard(CardColor.RED, CardValue.NINE), red5, CardColor.RED));
        assertTrue(validator.isLegalPlay(new SkipCard(CardColor.RED), red5, CardColor.RED));
    }

    // Requirement 2.1.0
    @Test
    @DisplayName("WB-07: sameValueDifferentColorIsLegal")
    void sameValueDifferentColorIsLegal() {
        assertTrue(validator.isLegalPlay(new NumberCard(CardColor.BLUE, CardValue.FIVE), red5, CardColor.RED));
    }

    @Test
    void sameActionDifferentColorIsLegal() {
        Card yellowSkip = new SkipCard(CardColor.YELLOW);
        assertTrue(validator.isLegalPlay(new SkipCard(CardColor.GREEN), yellowSkip, CardColor.YELLOW));
        assertTrue(validator.isLegalPlay(new DrawTwoCard(CardColor.BLUE), new DrawTwoCard(CardColor.RED), CardColor.RED));
    }

    // Requirement 2.1.0
    @Test
    @DisplayName("WB-07: wildCardsAreAlwaysLegal")
    void wildCardsAreAlwaysLegal() {
        assertTrue(validator.isLegalPlay(new WildCard(), red5, CardColor.RED));
        assertTrue(validator.isLegalPlay(new WildDrawFourCard(), red5, CardColor.RED));
    }

    // Requirement 2.2.0
    @Test
    @DisplayName("WB-08: differentColorAndValueIsIllegal")
    void differentColorAndValueIsIllegal() {
        assertFalse(validator.isLegalPlay(new NumberCard(CardColor.BLUE, CardValue.SEVEN), red5, CardColor.RED));
        assertFalse(validator.isLegalPlay(new SkipCard(CardColor.GREEN), red5, CardColor.RED));
    }

    @Test
    void afterAWildTheChosenColorMustBeMatched() {
        Card wild = new WildCard();
        assertTrue(validator.isLegalPlay(new NumberCard(CardColor.BLUE, CardValue.THREE), wild, CardColor.BLUE));
        assertFalse(validator.isLegalPlay(new NumberCard(CardColor.RED, CardValue.THREE), wild, CardColor.BLUE));
    }

    @Test
    void activeColorWinsOverTheTopCardsColor() {
        // A Red 5 is on top but the active color is Green (e.g. set by a rule elsewhere).
        assertTrue(validator.isLegalPlay(new NumberCard(CardColor.GREEN, CardValue.ONE), red5, CardColor.GREEN));
        assertFalse(validator.isLegalPlay(new NumberCard(CardColor.RED, CardValue.ONE), red5, CardColor.GREEN));
    }

    @Test
    void hasPlayableCard() {
        Hand hand = new Hand();
        hand.add(new NumberCard(CardColor.BLUE, CardValue.SEVEN));
        assertFalse(validator.hasPlayableCard(hand, red5, CardColor.RED));

        hand.add(new NumberCard(CardColor.GREEN, CardValue.FIVE));
        assertTrue(validator.hasPlayableCard(hand, red5, CardColor.RED));

        assertFalse(validator.hasPlayableCard(new Hand(), red5, CardColor.RED));
    }

    @Test
    void getPlayableCardsReturnsTheLegalCardsInHandOrder() {
        Card blue7 = new NumberCard(CardColor.BLUE, CardValue.SEVEN);
        Card wild = new WildCard();
        Card red2 = new NumberCard(CardColor.RED, CardValue.TWO);
        Card green5 = new NumberCard(CardColor.GREEN, CardValue.FIVE);
        Hand hand = new Hand();
        hand.add(blue7);
        hand.add(wild);
        hand.add(red2);
        hand.add(green5);

        assertEquals(List.of(wild, red2, green5), validator.getPlayableCards(hand, red5, CardColor.RED));
    }
}
