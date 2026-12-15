package uno.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.cards.*;
import uno.player.Player;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScoreBoardTest {

    private ScoreBoard board;
    private Player winner;
    private Player loser1;
    private Player loser2;
    private List<Player> players;

    @BeforeEach
    void setUp() {
        board = new ScoreBoard();
        winner = new Player("Winner");
        loser1 = new Player("Loser 1");
        loser2 = new Player("Loser 2");
        players = List.of(winner, loser1, loser2);
    }

    private static void give(Player player, Card... cards) {
        player.getHand().clear();
        for (Card card : cards) {
            player.getHand().add(card);
        }
    }

    @Test
    void unknownPlayerHasZero() {
        assertEquals(0, board.getScore(new Player("Nobody")));
        assertFalse(board.hasWinner());
        assertNull(board.getWinner());
    }

    @Test
    void winnerGetsTheOtherPlayersPoints() {
        give(loser1, new NumberCard(CardColor.RED, CardValue.SEVEN), new SkipCard(CardColor.BLUE));
        give(loser2, new WildCard());

        int points = board.addPoints(winner, players);

        assertEquals(7 + 20 + 50, points);
        assertEquals(77, board.getScore(winner));
        assertEquals(0, board.getScore(loser1));
        assertEquals(0, board.getScore(loser2));
    }

    // Requirement 5.2.0
    @Test
    @DisplayName("WB-09: winnersOwnCardsAreNotCounted")
    void winnersOwnCardsAreNotCounted() {
        give(winner, new WildCard());
        give(loser1, new NumberCard(CardColor.RED, CardValue.THREE));
        assertEquals(3, board.addPoints(winner, players));
    }

    @Test
    void pointsAddUpOverSeveralRounds() {
        give(loser1, new NumberCard(CardColor.RED, CardValue.FOUR));
        board.addPoints(winner, players);
        board.addPoints(winner, players);
        assertEquals(8, board.getScore(winner));

        give(winner, new NumberCard(CardColor.RED, CardValue.NINE));
        give(loser1);
        board.addPoints(loser1, players);
        assertEquals(9, board.getScore(loser1));
        assertEquals(8, board.getScore(winner));
    }

    // Requirement 5.3.0
    @Test
    @DisplayName("WB-11: reachingTheTargetWinsTheGame")
    void reachingTheTargetWinsTheGame() {
        // 9 wilds (450) + 2 skips (40) + a 9 = 499: one point short.
        give(loser1, new WildCard(), new WildCard(), new WildCard(), new WildCard(), new WildCard(),
                new WildCard(), new WildCard(), new WildCard(), new WildCard(),
                new SkipCard(CardColor.RED), new SkipCard(CardColor.BLUE),
                new NumberCard(CardColor.GREEN, CardValue.NINE));
        board.addPoints(winner, players);
        assertEquals(ScoreBoard.TARGET_SCORE - 1, board.getScore(winner));
        assertFalse(board.hasWinner());
        assertNull(board.getWinner());

        give(loser1, new NumberCard(CardColor.GREEN, CardValue.ONE));
        board.addPoints(winner, players);
        assertEquals(ScoreBoard.TARGET_SCORE, board.getScore(winner));
        assertTrue(board.hasWinner());
        assertSame(winner, board.getWinner());
    }

    @Test
    void resetScoresClearsEverything() {
        give(loser1, new WildCard());
        board.addPoints(winner, players);
        board.resetScores();
        assertEquals(0, board.getScore(winner));
        assertFalse(board.hasWinner());
    }

    // Requirement 5.2.0
    @Test
    @DisplayName("WB-10: nullWinnerIsRejected")
    void nullWinnerIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> board.addPoints(null, players));
    }
}
