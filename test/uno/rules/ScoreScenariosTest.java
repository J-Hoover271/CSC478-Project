package uno.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uno.cards.*;
import uno.player.Player;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The hand-calculated scoring cases BB-S01 to BB-S10 from the Testing Documentation (section 2.2).
 * Each test gives the losers the listed cards and checks the points the round winner is awarded.
 */
// Requirement 5.2.0: the round winner scores the cards left in the other hands.
class ScoreScenariosTest {

    private static final CardColor RED = CardColor.RED;
    private static final CardColor BLUE = CardColor.BLUE;
    private static final CardColor GREEN = CardColor.GREEN;
    private static final CardColor YELLOW = CardColor.YELLOW;

    private static Card number(CardColor color, CardValue value) {
        return new NumberCard(color, value);
    }

    /** Scores a round won by a player with an empty hand against losers holding the given hands. */
    private static int score(Card[]... loserHands) {
        Player winner = new Player("Winner");
        List<Player> players = new ArrayList<>();
        players.add(winner);
        for (int i = 0; i < loserHands.length; i++) {
            Player loser = new Player("Loser " + (i + 1));
            for (Card card : loserHands[i]) {
                loser.getHand().add(card);
            }
            players.add(loser);
        }
        ScoreBoard board = new ScoreBoard();
        int points = board.addPoints(winner, players);
        assertEquals(points, board.getScore(winner), "Winner's total should equal the points awarded");
        return points;
    }

    private static Card[] hand(Card... cards) {
        return cards;
    }

    @Test
    @DisplayName("BB-S01: lowest possible card value")
    void lowestCardValue() {
        assertEquals(0, score(hand(number(RED, CardValue.ZERO))));
    }

    @Test
    @DisplayName("BB-S02: highest number card")
    void highestNumberCard() {
        assertEquals(9, score(hand(number(RED, CardValue.NINE))));
    }

    @Test
    @DisplayName("BB-S03: several number cards are added")
    void severalNumberCards() {
        assertEquals(3 + 4 + 5, score(hand(
                number(RED, CardValue.THREE), number(RED, CardValue.FOUR), number(RED, CardValue.FIVE))));
    }

    @Test
    @DisplayName("BB-S04: one action card")
    void oneActionCard() {
        assertEquals(20, score(hand(new SkipCard(BLUE))));
    }

    @Test
    @DisplayName("BB-S05: two different action card types")
    void twoActionCardTypes() {
        assertEquals(20 + 20, score(hand(new ReverseCard(GREEN), new DrawTwoCard(YELLOW))));
    }

    @Test
    @DisplayName("BB-S06: one Wild card")
    void oneWildCard() {
        assertEquals(50, score(hand(new WildCard())));
    }

    @Test
    @DisplayName("BB-S07: both Wild card types together")
    void bothWildTypes() {
        assertEquals(50 + 50, score(hand(new WildDrawFourCard(), new WildCard())));
    }

    @Test
    @DisplayName("BB-S08: number, action and Wild in one hand")
    void numberActionAndWild() {
        assertEquals(8 + 20 + 50, score(hand(number(RED, CardValue.EIGHT), new SkipCard(BLUE), new WildCard())));
    }

    @Test
    @DisplayName("BB-S09: hands of two losers are combined")
    void twoLosersCombined() {
        assertEquals(3 + 27, score(
                hand(number(RED, CardValue.ONE), number(RED, CardValue.TWO)),
                hand(new DrawTwoCard(YELLOW), number(RED, CardValue.SEVEN))));
    }

    @Test
    @DisplayName("BB-S10: three losers with mixed hands, the largest case")
    void threeLosersMixed() {
        assertEquals(70 + 26 + 59, score(
                hand(new WildDrawFourCard(), new SkipCard(BLUE)),
                hand(new ReverseCard(GREEN), number(RED, CardValue.SIX)),
                hand(new WildCard(), number(RED, CardValue.NINE))));
    }
}
