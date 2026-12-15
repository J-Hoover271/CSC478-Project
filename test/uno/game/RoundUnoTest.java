package uno.game;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.cards.*;
import uno.player.Player;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static uno.game.RoundFixture.*;

/**
 * Calling UNO, and catching a player who didn't, at the {@link Round} level.
 */
class RoundUnoTest {

    private List<Player> players;
    private Player p0;
    private Player p1;
    private Player p2;
    private Round round;
    private Card red7;
    private Card blue1;
    private Card blue2;

    // p0 plays Red 7 onto Red 5, leaving one card. The draw pile holds three Blue cards for penalties.
    @BeforeEach
    void setUp() {
        players = players(3);
        p0 = players.get(0);
        p1 = players.get(1);
        p2 = players.get(2);
        blue1 = blue(1);
        blue2 = blue(2);
        round = round(players, red(5), blue1, blue2, blue(6));
        red7 = red(7);
        setHand(p0, red7, blue(3));
        setHand(p1, red(8), blue(4), blue(5));
        setHand(p2, green(1), green(2), green(3));
        round.takeEvents();
    }

    @Test
    void nobodyIsAtRiskAtTheStart() {
        assertNull(round.getUnoAtRisk());
        assertFalse(round.canCallUno(p0));
        assertThrows(IllegalStateException.class, () -> round.callUno(p0));
        assertThrows(IllegalStateException.class, () -> round.catchUno(p1));
    }

    @Test
    void goingDownToOneCardPutsThePlayerAtRisk() {
        round.playCard(red7);

        assertSame(p0, round.getUnoAtRisk());
        assertTrue(round.canCallUno(p0));
        assertFalse(round.canCallUno(p1));
        assertFalse(round.canCallUno(null));
    }

    @Test
    void keepingMoreThanOneCardIsNotARisk() {
        setHand(p0, red7, blue(3), blue(4));
        round.playCard(red7);
        assertNull(round.getUnoAtRisk());
    }

    @Test
    void callingUnoMakesThePlayerSafe() {
        round.playCard(red7);
        round.takeEvents();

        round.callUno(p0);

        assertNull(round.getUnoAtRisk());
        assertEquals(List.of(new RoundEvent.UnoCalled(p0)), round.takeEvents());
        assertThrows(IllegalStateException.class, () -> round.catchUno(p1));
        assertThrows(IllegalStateException.class, () -> round.callUno(p0));
        assertEquals(1, p0.getHand().size());
    }

    @Test
    void onlyThePlayerAtRiskCanCall() {
        round.playCard(red7);
        assertThrows(IllegalStateException.class, () -> round.callUno(p1));
        assertSame(p0, round.getUnoAtRisk());
    }

    // Requirement 4.2.0
    @Test
    @DisplayName("WB-23: catchingThePlayerGivesThemThePenalty")
    void catchingThePlayerGivesThemThePenalty() {
        round.playCard(red7);
        round.takeEvents();

        round.catchUno(p2);

        assertEquals(1 + Round.UNO_PENALTY, p0.getHand().size());
        assertNull(round.getUnoAtRisk());
        assertEquals(List.of(
                new RoundEvent.Penalty(p0, blue1),
                new RoundEvent.Penalty(p0, blue2),
                new RoundEvent.UnoCaught(p0, p2)
        ), round.takeEvents());
        assertThrows(IllegalStateException.class, () -> round.catchUno(p1));
        // Catching doesn't change whose turn it is.
        assertSame(p1, round.getCurrentPlayer());
    }

    // Requirement 4.2.0
    @Test
    @DisplayName("WB-23: youCannotCatchYourself")
    void youCannotCatchYourself() {
        round.playCard(red7);
        assertThrows(IllegalStateException.class, () -> round.catchUno(p0));
        assertSame(p0, round.getUnoAtRisk());
    }

    @Test
    void theNextPlayClosesTheWindow() {
        round.playCard(red7);
        Card p1Red8 = p1.getHand().getCards().getFirst();

        round.playCard(p1Red8);

        assertNull(round.getUnoAtRisk());
        assertThrows(IllegalStateException.class, () -> round.catchUno(p2));
        assertEquals(1, p0.getHand().size());
    }

    @Test
    void theNextDrawClosesTheWindow() {
        round.playCard(red7);

        round.drawCard();

        assertNull(round.getUnoAtRisk());
        assertThrows(IllegalStateException.class, () -> round.callUno(p0));
    }

    @Test
    void aWildDownToOneCardCanCallWhileChoosingTheColor() {
        Card wild = new WildCard();
        setHand(p0, wild, blue(3));

        round.playCard(wild);
        assertEquals(RoundPhase.CHOOSING_COLOR, round.getPhase());
        round.callUno(p0);
        round.chooseColor(CardColor.BLUE);

        assertNull(round.getUnoAtRisk());
        assertSame(p1, round.getCurrentPlayer());
    }

    @Test
    void nothingToCallOnceTheRoundIsOver() {
        setHand(p0, red7);
        round.playCard(red7);

        assertEquals(RoundPhase.ROUND_OVER, round.getPhase());
        assertNull(round.getUnoAtRisk());
        assertThrows(IllegalStateException.class, () -> round.callUno(p0));
        assertThrows(IllegalStateException.class, () -> round.catchUno(p1));
    }

    @Test
    void withTwoPlayersASkipLetsThePlayersOwnDrawCloseTheWindow() {
        List<Player> two = players(2);
        Player a = two.get(0);
        Round twoPlayer = round(two, red(5), blue(9));
        Card skip = new SkipCard(CardColor.RED);
        setHand(a, skip, blue(3));

        twoPlayer.playCard(skip);
        assertSame(a, twoPlayer.getCurrentPlayer());
        assertSame(a, twoPlayer.getUnoAtRisk());

        twoPlayer.drawCard();
        assertNull(twoPlayer.getUnoAtRisk());
        assertEquals(2, a.getHand().size());
    }
}
