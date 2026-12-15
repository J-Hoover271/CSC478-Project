package uno.game;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uno.player.Player;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TurnManagerTest {

    private final List<Player> four = RoundFixture.players(4);

    @Test
    void needsAtLeastTwoPlayers() {
        assertThrows(IllegalArgumentException.class, () -> new TurnManager(RoundFixture.players(1)));
        assertThrows(IllegalArgumentException.class, () -> new TurnManager(List.of()));
    }

    @Test
    void startsWithTheFirstPlayerClockwise() {
        TurnManager turns = new TurnManager(four);
        assertSame(four.get(0), turns.getCurrentPlayer());
        assertEquals(Direction.CLOCKWISE, turns.getDirection());
    }

    @Test
    void startIndexWrapsAround() {
        assertSame(four.get(1), new TurnManager(four, 5).getCurrentPlayer());
        assertSame(four.get(3), new TurnManager(four, -1).getCurrentPlayer());
    }

    @Test
    void endTurnMovesClockwiseAndWraps() {
        TurnManager turns = new TurnManager(four, 2);
        turns.endTurn();
        assertSame(four.get(3), turns.getCurrentPlayer());
        turns.endTurn();
        assertSame(four.get(0), turns.getCurrentPlayer());
    }

    @Test
    void skipSkipsOnePlayer() {
        TurnManager turns = new TurnManager(four);
        turns.skip();
        turns.endTurn();
        assertSame(four.get(2), turns.getCurrentPlayer());
        // Skips are cleared after the turn ends.
        turns.endTurn();
        assertSame(four.get(3), turns.getCurrentPlayer());
    }

    @Test
    void reverseChangesDirectionAndOrder() {
        TurnManager turns = new TurnManager(four);
        turns.reverse();
        assertEquals(Direction.COUNTER_CLOCKWISE, turns.getDirection());
        turns.endTurn();
        assertSame(four.get(3), turns.getCurrentPlayer());

        turns.reverse();
        assertEquals(Direction.CLOCKWISE, turns.getDirection());
        turns.endTurn();
        assertSame(four.get(0), turns.getCurrentPlayer());
    }

    // Requirement 3.2.0
    @Test
    @DisplayName("WB-13: reverseWithTwoPlayersActsAsASkip")
    void reverseWithTwoPlayersActsAsASkip() {
        List<Player> two = RoundFixture.players(2);
        TurnManager turns = new TurnManager(two);
        turns.reverse();
        turns.endTurn();
        assertSame(two.get(0), turns.getCurrentPlayer());
    }

    @Test
    void nextPlayerFollowsTheDirection() {
        TurnManager turns = new TurnManager(four);
        assertSame(four.get(1), turns.getNextPlayer());
        turns.reverse();
        assertSame(four.get(3), turns.getNextPlayer());
    }

    @Test
    void nextPlayerIgnoresPendingSkips() {
        TurnManager turns = new TurnManager(four);
        turns.skip();
        assertSame(four.get(1), turns.getNextPlayer());
    }

    // Requirement 3.2.0
    @Test
    @DisplayName("WB-12: nextSeatWrapsInBothDirections")
    void nextSeatWrapsInBothDirections() {
        TurnManager turns = new TurnManager(four);
        assertEquals(1, turns.nextSeat(3, 2));
        turns.reverse();
        assertEquals(3, turns.nextSeat(0, 1));
        assertEquals(2, turns.nextSeat(0, 2));
    }
}
