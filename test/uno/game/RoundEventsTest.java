package uno.game;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.cards.*;
import uno.player.Player;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static uno.game.RoundFixture.*;

/**
 * The events a {@link Round} queues for {@link Game} to pass on to its listeners.
 */
class RoundEventsTest {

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

    // Builds a round and throws away the deal events, so a test sees only what it causes.
    private Round freshRound(Card firstDiscard, Card... drawOrder) {
        Round round = round(players, firstDiscard, drawOrder);
        round.takeEvents();
        return round;
    }

    @Test
    void theDealQueuesEveryCardInDealOrderThenTheFlippedCardThenTheFirstTurn() {
        Card firstDiscard = red(5);
        Round round = round(players, firstDiscard);

        List<RoundEvent> events = round.takeEvents();

        assertEquals(players.size() * Round.HAND_SIZE + 2, events.size());
        for (int i = 0; i < players.size() * Round.HAND_SIZE; i++) {
            RoundEvent.Dealt dealt = assertInstanceOf(RoundEvent.Dealt.class, events.get(i));
            assertSame(players.get(i % players.size()), dealt.player());
        }
        int deals = players.size() * Round.HAND_SIZE;
        assertEquals(new RoundEvent.Flipped(firstDiscard), events.get(deals));
        assertEquals(new RoundEvent.TurnChanged(p0), events.getLast());
    }

    @Test
    void takeEventsEmptiesTheQueue() {
        Round round = round(players, red(5));
        round.takeEvents();
        assertTrue(round.takeEvents().isEmpty());
    }

    @Test
    void aPlayQueuesPlayedThenTheNextTurn() {
        Round round = freshRound(red(5));
        Card red7 = red(7);
        setHand(p0, red7, blue(3), blue(4));

        round.playCard(red7);

        assertEquals(List.of(new RoundEvent.Played(p0, red7), new RoundEvent.TurnChanged(p1)),
                round.takeEvents());
    }

    @Test
    void aSkipNamesThePlayerAfterTheSkippedOne() {
        Round round = freshRound(red(5));
        Card skip = new SkipCard(CardColor.RED);
        setHand(p0, skip, blue(3), blue(4));

        round.playCard(skip);

        assertEquals(List.of(new RoundEvent.Played(p0, skip), new RoundEvent.TurnChanged(p2)),
                round.takeEvents());
    }

    @Test
    void aWildWaitsForTheColorAndChangesTurnOnlyAfterIt() {
        Round round = freshRound(red(5));
        Card wild = new WildCard();
        setHand(p0, wild, blue(3), blue(4));

        round.playCard(wild);
        assertEquals(List.of(new RoundEvent.Played(p0, wild), new RoundEvent.AwaitingColor(p0)),
                round.takeEvents());

        round.chooseColor(CardColor.BLUE);
        assertEquals(List.of(new RoundEvent.ColorChosen(p0, CardColor.BLUE), new RoundEvent.TurnChanged(p1)),
                round.takeEvents());
    }

    @Test
    void drawingAPlayableCardWaitsForPlayOrPass() {
        Card red8 = red(8);
        Round round = freshRound(red(5), red8);
        setHand(p0, blue(3));

        round.drawCard();
        assertEquals(RoundPhase.DRAWN_CARD, round.getPhase());
        assertEquals(List.of(new RoundEvent.Drawn(p0, red8), new RoundEvent.AwaitingPlayOrPass(p0, red8)),
                round.takeEvents());

        round.pass();
        assertEquals(List.of(new RoundEvent.TurnChanged(p1)), round.takeEvents());
    }

    @Test
    void drawingAnUnplayableCardPassesTheTurn() {
        Card blue9 = blue(9);
        Round round = freshRound(red(5), blue9);
        setHand(p0, blue(3));

        round.drawCard();

        assertEquals(List.of(new RoundEvent.Drawn(p0, blue9), new RoundEvent.TurnChanged(p1)),
                round.takeEvents());
    }

    @Test
    void drawingWithNothingLeftOnlyChangesTheTurn() {
        Round round = freshRound(red(5));
        setHand(p0, blue(3));

        round.drawCard();

        assertEquals(List.of(new RoundEvent.TurnChanged(p1)), round.takeEvents());
    }

    @Test
    void penaltyCardsFromADrawTwoAreReportedAsPenaltiesNotDraws() {
        Card blue1 = blue(1);
        Card blue2 = blue(2);
        Round round = freshRound(red(5), blue1, blue2);
        Card drawTwo = new DrawTwoCard(CardColor.RED);
        setHand(p0, drawTwo, blue(3), blue(4));
        setHand(p1, blue(5));

        round.playCard(drawTwo);

        assertEquals(3, p1.getHand().size());
        assertEquals(List.of(
                new RoundEvent.Played(p0, drawTwo),
                new RoundEvent.Penalty(p1, blue1),
                new RoundEvent.Penalty(p1, blue2),
                new RoundEvent.TurnChanged(p2)
        ), round.takeEvents());
    }

    @Test
    void wildDrawFourGivesFourPenalties() {
        Card red8 = red(8);
        Card green4 = green(4);
        Card blue3 = blue(3);
        Card blue2 = blue(2);
        Round round = freshRound(green(0), red8, green4, blue3, blue2);
        Card wildFour = new WildDrawFourCard();
        setHand(p0, wildFour, blue(3), blue(4));
        setHand(p1, green(3));

        round.playCard(wildFour);

        assertEquals(1, p1.getHand().size());
        assertEquals(List.of(
                new RoundEvent.Played(p0, wildFour),
                new RoundEvent.AwaitingColor(p0)
            ), round.takeEvents());

        round.chooseColor(CardColor.BLUE);

        assertEquals(5, p1.getHand().size());
        assertEquals(List.of(
                new RoundEvent.ColorChosen(p0, CardColor.BLUE),
                new RoundEvent.Penalty(p1, red8),
                new RoundEvent.Penalty(p1, green4),
                new RoundEvent.Penalty(p1, blue3),
                new RoundEvent.Penalty(p1, blue2),
                new RoundEvent.TurnChanged(p2)
                ), round.takeEvents());
    }

    @Test
    void theWinningPlayDoesNotChangeTheTurn() {
        Round round = freshRound(red(5));
        Card red6 = red(6);
        setHand(p0, red6);

        round.playCard(red6);

        assertEquals(List.of(new RoundEvent.Played(p0, red6)), round.takeEvents());
    }

    @Test
    void aFinalWildDoesNotWaitForAColor() {
        Round round = freshRound(red(5));
        Card wild = new WildCard();
        setHand(p0, wild);

        round.playCard(wild);

        assertEquals(RoundPhase.ROUND_OVER, round.getPhase());
        assertEquals(List.of(new RoundEvent.Played(p0, wild)), round.takeEvents());
    }

    @Test
    void aRejectedPlayQueuesNothing() {
        Round round = freshRound(red(5));
        Card blue3 = blue(3);
        setHand(p0, blue3, blue(4));

        assertThrows(IllegalArgumentException.class, () -> round.playCard(blue3));

        assertTrue(round.takeEvents().isEmpty());
    }

    @Test
    void aCardFromAnotherPlayersHandIsRejected() {
        Round round = freshRound(red(5));
        Card p0Red2 = red(2);
        Card p1Red2 = red(2);
        setHand(p0, p0Red2, blue(3));
        setHand(p1, p1Red2, blue(4));

        assertThrows(IllegalArgumentException.class, () -> round.playCard(p1Red2));

        assertSame(p0, round.getCurrentPlayer());
        assertEquals(2, p0.getHand().size());
        assertEquals(2, p1.getHand().size());
        assertTrue(round.takeEvents().isEmpty());
    }
}
