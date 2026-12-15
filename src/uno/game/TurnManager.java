package uno.game;

import uno.player.Player;

import java.util.List;

/**
 * Keeps track of whose turn it is, the direction of play, and any pending skips.
 * <p>
 * Skips and reverses take effect when the turn ends: {@link #skip()} only records a skip, and
 * {@link #endTurn()} then moves past that many extra players.
 */
public class TurnManager {
    private final List<Player> players;
    private int currentIndex;
    private Direction direction;
    private int skips;

    /**
     * Creates a turn manager, starting clockwise.
     *
     * @param players    the players in seating order; at least two
     * @param startIndex the seat of the first player; wraps around if it is out of range
     * @throws IllegalArgumentException if there are fewer than two players
     */
    public TurnManager(List<Player> players, int startIndex) {
        if (players.size() < 2) {
            throw new IllegalArgumentException("There must be at least two players");
        }
        this.players = List.copyOf(players);
        this.currentIndex = Math.floorMod(startIndex, players.size());
        this.direction = Direction.CLOCKWISE;
        this.skips = 0;
    }

    /**
     * Creates a turn manager where the first player in the list goes first, clockwise.
     *
     * @param players the players in seating order; at least two
     * @throws IllegalArgumentException if there are fewer than two players
     */
    // Requirement 1.5.0: the first seat takes the first turn, so the human must be seated first.
    public TurnManager(List<Player> players) {
        this(players, 0);
    }

    /**
     * Returns the player whose turn it is.
     *
     * @return the player whose turn it is
     */
    public Player getCurrentPlayer() {
        return players.get(currentIndex);
    }

    /**
     * Returns the player directly after the current one in the current direction. Pending skips
     * are ignored, so this is the player a Draw Two or Wild Draw Four hits.
     *
     * @return the next player in turn order
     */
    public Player getNextPlayer() {
        return players.get(nextSeat(currentIndex, 1));
    }

    /**
     * Returns the current direction of play.
     *
     * @return the current direction of play
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Reverses the direction of play. With exactly two players, a reverse also skips the other
     * player, so the same player goes again (official UNO rule).
     */
    // Requirement 3.2.0: Reverse changes the direction of play, and acts as a Skip with two players.
    public void reverse() {
        direction = (direction == Direction.CLOCKWISE) ? Direction.COUNTER_CLOCKWISE : Direction.CLOCKWISE;
        if (players.size() == 2) {
            skip();
        }
    }

    /**
     * Records that one more player will be skipped when the turn ends.
     */
    public void skip() {
        skips++;
    }

    /**
     * Ends the current turn: moves to the next player in the current direction, past any players
     * being skipped, and clears the pending skips.
     */
    // Requirements 3.1.0, 3.3.0, 3.5.0: skipped players lose their turn here.
    public void endTurn() {
        currentIndex = nextSeat(currentIndex, 1 + skips);
        skips = 0;
    }

    /**
     * Works out which seat is a number of steps away in the current direction, wrapping around the table.
     *
     * @param currentSeat the starting seat index
     * @param steps       how many seats to move (1 = the next player)
     * @return the seat index, always between 0 and the number of players minus 1
     */
    public int nextSeat(int currentSeat, int steps) {
        int sign = (direction == Direction.CLOCKWISE) ? 1 : -1;
        // floorMod (not %) keeps the result positive when moving counter-clockwise past seat 0.
        return Math.floorMod(currentSeat + steps * sign, players.size());
    }
}
