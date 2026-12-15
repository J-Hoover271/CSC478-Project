package uno.game;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.cards.*;
import uno.player.Player;
import uno.rules.MoveValidator;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static uno.game.RoundFixture.*;

class RoundTest {

    private List<Player> players;
    private Player p0;
    private Player p1;
    private Player p2;

    @BeforeEach
    void setUp() {
        players = players(3);
        p0 = players.get(0);
        p1 = players.get(1);
        p2 = players.get(2);
    }

    // ---- Setup ----

    // Requirements 1.3.0, 1.5.0
    @Test
    @DisplayName("WB-15: dealsHandSizeCardsToEachPlayer")
    void dealsHandSizeCardsToEachPlayer() {
        Card top = red(5);
        Round round = round(players, top, blue(1), blue(2));

        for (Player player : players) {
            assertEquals(Round.HAND_SIZE, player.getHand().size());
        }
        assertEquals(RoundPhase.AWAITING_PLAY, round.getPhase());
        assertSame(p0, round.getCurrentPlayer());
        assertSame(top, round.getTopCard());
        assertEquals(CardColor.RED, round.getActiveColor());
        assertEquals(Direction.CLOCKWISE, round.getDirection());
        assertEquals(2, round.getDeckSize());
        assertEquals(players, round.getPlayers());
    }

    @Test
    void standardRoundDealsTenCardsAndNeverStartsOnAWild() {
        for (int i = 0; i < 50; i++) {
            Round round = new Round(players, new MoveValidator());
            for (Player player : players) {
                assertEquals(Round.HAND_SIZE, player.getHand().size());
            }
            assertFalse(round.getTopCard().isWild());
            assertEquals(108 - 3 * Round.HAND_SIZE - 1, round.getDeckSize());
        }
    }

    @Test
    void needsAtLeastTwoPlayers() {
        assertThrows(IllegalArgumentException.class, () -> new Round(players(1), new MoveValidator()));
    }

    @Test
    void startingANewRoundReplacesOldHands() {
        setHand(p0, red(1), red(2));
        round(players, red(5));
        assertEquals(Round.HAND_SIZE, p0.getHand().size());
    }

    // ---- Playing cards ----

    // Requirement 2.1.0
    @Test
    @DisplayName("WB-16: playingALegalCardMovesItToTheDiscardPile")
    void playingALegalCardMovesItToTheDiscardPile() {
        Round round = round(players, red(5));
        Card red7 = red(7);
        setHand(p0, red7, blue(3));

        round.playCard(red7);

        assertFalse(p0.getHand().getCards().contains(red7));
        assertSame(red7, round.getTopCard());
        assertEquals(CardColor.RED, round.getActiveColor());
        assertSame(p1, round.getCurrentPlayer());
        assertEquals(RoundPhase.AWAITING_PLAY, round.getPhase());
    }

    @Test
    void matchingByValueChangesTheActiveColor() {
        Round round = round(players, red(5));
        Card blue5 = blue(5);
        setHand(p0, blue5, blue(3));

        round.playCard(blue5);

        assertEquals(CardColor.BLUE, round.getActiveColor());
    }

    // Requirement 2.2.0
    @Test
    @DisplayName("WB-17: playingAnIllegalCardThrowsAndChangesNothing")
    void playingAnIllegalCardThrowsAndChangesNothing() {
        Card top = red(5);
        Round round = round(players, top);
        Card blue3 = blue(3);
        setHand(p0, blue3);

        assertFalse(round.isPlayable(blue3));
        assertThrows(IllegalArgumentException.class, () -> round.playCard(blue3));

        assertTrue(p0.getHand().getCards().contains(blue3));
        assertSame(top, round.getTopCard());
        assertSame(p0, round.getCurrentPlayer());
        assertEquals(RoundPhase.AWAITING_PLAY, round.getPhase());
    }

    @Test
    void playableCardsAreTheLegalCardsInHand() {
        Round round = round(players, red(5));
        Card red2 = red(2);
        Card wild = new WildCard();
        setHand(p0, blue(3), red2, wild);

        assertEquals(List.of(red2, wild), round.getPlayableCards());
    }

    // ---- Drawing ----

    // Requirement 2.3.1
    @Test
    @DisplayName("WB-18: drawingAPlayableCardLetsThePlayerPlayIt")
    void drawingAPlayableCardLetsThePlayerPlayIt() {
        Card red8 = red(8);
        Round round = round(players, red(5), red8);
        Card red2 = red(2);
        setHand(p0, red2, blue(3));

        round.drawCard();

        assertEquals(RoundPhase.DRAWN_CARD, round.getPhase());
        assertSame(red8, round.getDrawnCard());
        assertSame(p0, round.getCurrentPlayer());
        // Only the drawn card can be played now, not the Red 2 already in hand.
        assertEquals(List.of(red8), round.getPlayableCards());
        assertFalse(round.isPlayable(red2));
        assertThrows(IllegalArgumentException.class, () -> round.playCard(red2));

        round.playCard(red8);
        assertSame(red8, round.getTopCard());
        assertNull(round.getDrawnCard());
        assertSame(p1, round.getCurrentPlayer());
    }

    @Test
    void passKeepsTheDrawnCardAndEndsTheTurn() {
        Card red8 = red(8);
        Round round = round(players, red(5), red8);
        setHand(p0, blue(3));

        round.drawCard();
        round.pass();

        assertTrue(p0.getHand().getCards().contains(red8));
        assertNull(round.getDrawnCard());
        assertSame(p1, round.getCurrentPlayer());
        assertEquals(RoundPhase.AWAITING_PLAY, round.getPhase());
    }

    // Requirement 2.3.2
    @Test
    @DisplayName("WB-19: drawingAnUnplayableCardEndsTheTurn")
    void drawingAnUnplayableCardEndsTheTurn() {
        Card green9 = green(9);
        Round round = round(players, red(5), green9);
        setHand(p0, blue(3));

        round.drawCard();

        assertTrue(p0.getHand().getCards().contains(green9));
        assertEquals(2, p0.getHand().size());
        assertNull(round.getDrawnCard());
        assertSame(p1, round.getCurrentPlayer());
        assertEquals(RoundPhase.AWAITING_PLAY, round.getPhase());
    }

    // Requirement 2.4.0
    @Test
    @DisplayName("WB-20: emptyDeckIsRefilledFromTheDiscardPile")
    void emptyDeckIsRefilledFromTheDiscardPile() {
        Card firstDiscard = red(5);
        Round round = round(players, firstDiscard);
        Card red7 = red(7);
        setHand(p0, red7, blue(1));
        setHand(p1, blue(3));
        round.playCard(red7);
        assertEquals(0, round.getDeckSize());

        round.drawCard();

        // The only card under the top card (the first discard) was recycled and drawn.
        assertSame(firstDiscard, round.getDrawnCard());
        assertTrue(p1.getHand().getCards().contains(firstDiscard));
        assertSame(red7, round.getTopCard());
    }

    // Requirement 2.4.0
    @Test
    @DisplayName("WB-20: drawingWithNothingLeftPassesTheTurn")
    void drawingWithNothingLeftPassesTheTurn() {
        Round round = round(players, red(5));
        setHand(p0, blue(3));
        assertEquals(0, round.getDeckSize());

        assertDoesNotThrow(round::drawCard);

        assertEquals(1, p0.getHand().size());
        assertSame(p1, round.getCurrentPlayer());
        assertEquals(RoundPhase.AWAITING_PLAY, round.getPhase());
    }

    @Test
    void drawTwoWithTooFewCardsLeftGivesWhatIsThere() {
        Round round = round(players, red(5));
        Card drawTwo = new DrawTwoCard(CardColor.RED);
        setHand(p0, drawTwo, blue(1));
        setHand(p1, blue(3));

        assertDoesNotThrow(() -> round.playCard(drawTwo));

        // Only the first discard could be recycled, so p1 gets one card instead of two.
        assertEquals(2, p1.getHand().size());
        assertSame(p2, round.getCurrentPlayer());
    }

    // ---- Wild cards ----

    @Test
    void wildCardWaitsForAColorChoice() {
        Round round = round(players, red(5));
        Card wild = new WildCard();
        setHand(p0, wild, blue(3));

        round.playCard(wild);

        assertEquals(RoundPhase.CHOOSING_COLOR, round.getPhase());
        assertSame(p0, round.getCurrentPlayer());
        assertSame(wild, round.getTopCard());
        assertTrue(round.getPlayableCards().isEmpty());

        round.chooseColor(CardColor.BLUE);

        assertEquals(CardColor.BLUE, round.getActiveColor());
        assertSame(p1, round.getCurrentPlayer());
        assertEquals(RoundPhase.AWAITING_PLAY, round.getPhase());
    }

    // Requirement 3.4.0
    @Test
    @DisplayName("WB-21: choosingNoColorIsRejected")
    void choosingNoColorIsRejected() {
        Round round = round(players, red(5));
        Card wild = new WildCard();
        setHand(p0, wild, blue(3));
        round.playCard(wild);

        assertThrows(IllegalArgumentException.class, () -> round.chooseColor(CardColor.NONE));
        assertThrows(IllegalArgumentException.class, () -> round.chooseColor(null));
        assertEquals(RoundPhase.CHOOSING_COLOR, round.getPhase());
    }

    @Test
    void wildDrawFourGivesFourCardsAfterTheColorIsChosen() {
        Round round = round(players, red(5), green(1), green(2), green(3), green(4), green(5));
        Card wd4 = new WildDrawFourCard();
        setHand(p0, wd4, blue(3));
        setHand(p1, blue(4));

        round.playCard(wd4);
        assertEquals(1, p1.getHand().size());

        round.chooseColor(CardColor.GREEN);

        assertEquals(5, p1.getHand().size());
        assertEquals(CardColor.GREEN, round.getActiveColor());
        assertSame(p2, round.getCurrentPlayer());
        assertEquals(1, round.getDeckSize());
    }

    // ---- Action cards ----

    @Test
    void skipSkipsTheNextPlayer() {
        Round round = round(players, red(5));
        Card skip = new SkipCard(CardColor.RED);
        setHand(p0, skip, blue(3));

        round.playCard(skip);

        assertSame(p2, round.getCurrentPlayer());
    }

    @Test
    void reverseChangesTheDirection() {
        Round round = round(players, red(5));
        Card reverse = new ReverseCard(CardColor.RED);
        setHand(p0, reverse, blue(3));

        round.playCard(reverse);

        assertEquals(Direction.COUNTER_CLOCKWISE, round.getDirection());
        assertSame(p2, round.getCurrentPlayer());
    }

    @Test
    void reverseWithTwoPlayersGivesTheSamePlayerAnotherTurn() {
        List<Player> two = players(2);
        Round round = round(two, red(5));
        Card reverse = new ReverseCard(CardColor.RED);
        setHand(two.get(0), reverse, blue(3));

        round.playCard(reverse);

        assertSame(two.get(0), round.getCurrentPlayer());
    }

    @Test
    void drawTwoGivesTheNextPlayerTwoCardsAndSkipsThem() {
        Round round = round(players, red(5), green(1), green(2), green(3));
        Card drawTwo = new DrawTwoCard(CardColor.RED);
        setHand(p0, drawTwo, blue(3));
        setHand(p1, blue(4));

        round.playCard(drawTwo);

        assertEquals(3, p1.getHand().size());
        assertSame(p2, round.getCurrentPlayer());
        assertEquals(1, round.getDeckSize());
    }

    // ---- End of round ----

    @Test
    void playingTheLastCardEndsTheRound() {
        Round round = round(players, red(5), green(1));
        Card red7 = red(7);
        setHand(p0, red7);

        round.playCard(red7);

        assertEquals(RoundPhase.ROUND_OVER, round.getPhase());
        assertSame(p0, round.getWinner());
        assertSame(p0, round.getCurrentPlayer());
        assertTrue(round.getPlayableCards().isEmpty());
        assertThrows(IllegalStateException.class, () -> round.playCard(red(1)));
        assertThrows(IllegalStateException.class, round::drawCard);
        assertThrows(IllegalStateException.class, round::pass);
        assertThrows(IllegalStateException.class, () -> round.chooseColor(CardColor.RED));
    }

    @Test
    void aWildAsTheLastCardNeedsNoColorChoice() {
        Round round = round(players, red(5));
        Card wild = new WildCard();
        setHand(p0, wild);

        round.playCard(wild);

        assertEquals(RoundPhase.ROUND_OVER, round.getPhase());
        assertSame(p0, round.getWinner());
    }

    // Requirement 3.6.0
    @Test
    @DisplayName("WB-22: aDrawTwoAsTheLastCardStillMakesTheNextPlayerDraw")
    void aDrawTwoAsTheLastCardStillMakesTheNextPlayerDraw() {
        Round round = round(players, red(5), green(1), green(2));
        Card drawTwo = new DrawTwoCard(CardColor.RED);
        setHand(p0, drawTwo);
        setHand(p1, blue(4));

        round.playCard(drawTwo);

        assertEquals(RoundPhase.ROUND_OVER, round.getPhase());
        assertEquals(3, p1.getHand().size());
    }

    // ---- Phase rules ----

    @Test
    void actionsInTheWrongPhaseThrow() {
        Round round = round(players, red(5), red(8));
        Card wild = new WildCard();
        setHand(p0, wild, blue(3));
        setHand(p1, blue(4));

        // AWAITING_PLAY: no pass, no color choice.
        assertThrows(IllegalStateException.class, round::pass);
        assertThrows(IllegalStateException.class, () -> round.chooseColor(CardColor.RED));

        // CHOOSING_COLOR: no play, draw or pass.
        round.playCard(wild);
        assertThrows(IllegalStateException.class, round::drawCard);
        assertThrows(IllegalStateException.class, round::pass);
        assertThrows(IllegalStateException.class, () -> round.playCard(blue(3)));
        round.chooseColor(CardColor.RED);

        // DRAWN_CARD: no second draw, no color choice.
        round.drawCard();
        assertEquals(RoundPhase.DRAWN_CARD, round.getPhase());
        assertThrows(IllegalStateException.class, round::drawCard);
        assertThrows(IllegalStateException.class, () -> round.chooseColor(CardColor.RED));
    }

    @Test
    void gettersNeverThrowInAnyPhase() {
        Round drawing = round(players, red(5), red(8));
        setHand(p0, blue(3));
        assertGettersWork(drawing);
        assertNull(drawing.getDrawnCard());
        assertNull(drawing.getWinner());

        drawing.drawCard();
        assertEquals(RoundPhase.DRAWN_CARD, drawing.getPhase());
        assertGettersWork(drawing);

        Round choosing = round(players, red(5));
        Card wild = new WildCard();
        setHand(p0, wild, blue(3));
        choosing.playCard(wild);
        assertEquals(RoundPhase.CHOOSING_COLOR, choosing.getPhase());
        assertGettersWork(choosing);

        Round over = round(players, red(5));
        Card red6 = red(6);
        setHand(p0, red6);
        over.playCard(red6);
        assertEquals(RoundPhase.ROUND_OVER, over.getPhase());
        assertGettersWork(over);
        assertNull(over.getDrawnCard());
    }

    private static void assertGettersWork(Round round) {
        assertDoesNotThrow(() -> {
            round.getPhase();
            round.getCurrentPlayer();
            round.getDirection();
            round.getTopCard();
            round.getActiveColor();
            round.getDeckSize();
            round.getPlayers();
            round.getDrawnCard();
            round.getWinner();
            round.getPlayableCards();
        });
    }
}
