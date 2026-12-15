package uno.rules;

import uno.player.Player;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Keeps each player's running score across rounds and decides when the game is won.
 * <p>
 * When a round ends, the winner gets the points left in every other player's hand. The first
 * player to reach {@link #TARGET_SCORE} wins the game.
 */
public class ScoreBoard {
    /** The score that wins the game. */
    // Requirement 5.3.0: the game ends when a player reaches 500 points.
    public static final int TARGET_SCORE = 500;

    private final Map<Player, Integer> scores = new LinkedHashMap<>();

    /**
     * Gives the round winner the points left in every other player's hand.
     *
     * @param winner  the player who emptied their hand
     * @param players every player in the game, including the winner
     * @return the points awarded this round
     * @throws IllegalArgumentException if {@code winner} is {@code null}
     */
    // Requirement 5.2.0: the round winner scores the cards left in every other hand.
    public int addPoints(Player winner, List<Player> players) {
        if (winner == null) {
            throw new IllegalArgumentException("A round winner is required.");
        }
        int sumScore = 0;
        for (Player player : players) {
            if (player != winner) {
                sumScore += player.getHand().getTotalPoints();
            }
        }
        scores.merge(winner, sumScore, Integer::sum);
        return sumScore;
    }

    /**
     * Creates a score board where every player starts at zero.
     */
    public ScoreBoard() {
    }

    /**
     * Returns a player's total score so far.
     *
     * @param player the player to look up
     * @return the player's total score; {@code 0} if they have not scored yet
     */
    public int getScore(Player player) {
        return scores.getOrDefault(player, 0);
    }

    /**
     * Returns {@code true} if any player has reached {@link #TARGET_SCORE}.
     *
     * @return {@code true} if any player has reached {@link #TARGET_SCORE}
     */
    // Requirement 5.3.0: checks whether any player has reached the target score.
    public boolean hasWinner() {
        for (int score : scores.values()) {
            if (score >= TARGET_SCORE) {
                return true;
            }
        }
        return false;
    }

    /**
     * Only the round winner gains points, so at most one player can cross the target in a round.
     *
     * @return the player who reached {@link #TARGET_SCORE}, or {@code null} if no one has yet
     */
    public Player getWinner() {
        for (Map.Entry<Player, Integer> entry : scores.entrySet()) {
            if (entry.getValue() >= TARGET_SCORE) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Sets every score back to zero for a new game.
     */
    public void resetScores() {
        scores.clear();
    }
}
