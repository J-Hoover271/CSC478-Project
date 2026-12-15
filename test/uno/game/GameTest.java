package uno.game;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.WildCard;
import uno.player.AIPlayer;
import uno.player.Player;
import uno.rules.MoveValidator;
import uno.rules.ScoreBoard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private static final int TURN_LIMIT = 200_000;

    private static List<Player> aiPlayers(int count) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new AIPlayer("AI " + i));
        }
        return players;
    }

    private static List<Player> humanAndAi() {
        return List.of(new Player("Human"), new AIPlayer("AI"));
    }

    // ---- Construction ----

    // Requirement 1.1.0
    @Test
    @DisplayName("WB-14: needsTwoToFourPlayers")
    void needsTwoToFourPlayers() {
        assertThrows(IllegalArgumentException.class, () -> new Game(aiPlayers(1)));
        assertThrows(IllegalArgumentException.class, () -> new Game(aiPlayers(5)));
        assertDoesNotThrow(() -> new Game(aiPlayers(2)));
        assertDoesNotThrow(() -> new Game(aiPlayers(4)));
    }

    @Test
    void usesTheScoreBoardAndValidatorItIsGiven() {
        ScoreBoard board = new ScoreBoard();
        MoveValidator anythingGoes = new MoveValidator() {
            @Override
            public boolean isLegalPlay(Card card, Card topCard, CardColor activeColor) {
                return true;
            }
        };
        Game game = new Game(humanAndAi(), board, anythingGoes);
        game.start();

        assertSame(board, game.getScoreBoard());
        Round round = game.getCurrentRound();
        assertEquals(round.getCurrentPlayer().getHand().size(), round.getPlayableCards().size());
    }

    @Test
    void nothingHappensBeforeStart() {
        Game game = new Game(humanAndAi());
        assertNull(game.getCurrentRound());
        assertFalse(game.isRoundOver());
        assertFalse(game.isGameOver());
        assertNull(game.getWinner());

        assertThrows(IllegalStateException.class, () -> game.playCard(new WildCard()));
        assertThrows(IllegalStateException.class, game::drawCard);
        assertThrows(IllegalStateException.class, game::pass);
        assertThrows(IllegalStateException.class, () -> game.chooseColor(CardColor.RED));
        assertThrows(IllegalStateException.class, game::takeAITurn);
        assertThrows(IllegalStateException.class, game::startNextRound);
    }

    // ---- Listener notifications ----

    @Test
    void startNotifiesListeners() {
        Game game = new Game(humanAndAi());
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);

        game.start();

        assertEquals(1, listener.stateChanges);
        assertNotNull(game.getCurrentRound());
        assertEquals(RoundPhase.AWAITING_PLAY, game.getCurrentRound().getPhase());
    }

    @Test
    void eachActionNotifiesListenersOnce() {
        Game game = new Game(humanAndAi());
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);
        game.start();

        game.drawCard();

        assertEquals(2, listener.stateChanges);
    }

    @Test
    void aFailedActionDoesNotNotifyListeners() {
        Game game = new Game(humanAndAi());
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);
        game.start();

        assertThrows(IllegalStateException.class, game::pass);

        assertEquals(1, listener.stateChanges);
    }

    @Test
    void removedListenersAreNotNotified() {
        Game game = new Game(humanAndAi());
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);
        game.removeListener(listener);

        game.start();

        assertEquals(0, listener.stateChanges);
    }

    // ---- Humans and AI ----

    @Test
    void findsTheHumanPlayer() {
        List<Player> players = humanAndAi();
        assertSame(players.get(0), new Game(players).getHumanPlayer());
        assertNull(new Game(aiPlayers(3)).getHumanPlayer());
    }

    @Test
    void takeAITurnRefusesOnAHumansTurn() {
        Game game = new Game(humanAndAi());
        game.start();
        assertTrue(game.getCurrentRound().getCurrentPlayer().isHuman());
        assertThrows(IllegalStateException.class, game::takeAITurn);
    }

    @Test
    void takeAITurnFinishesTheAIsTurn() {
        Game game = new Game(aiPlayers(3));
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);
        game.start();
        Player first = game.getCurrentRound().getCurrentPlayer();

        game.takeAITurn();

        assertEquals(2, listener.stateChanges);
        Round round = game.getCurrentRound();
        assertTrue(round.getPhase() == RoundPhase.AWAITING_PLAY || round.getPhase() == RoundPhase.ROUND_OVER);
        if (round.getPhase() == RoundPhase.AWAITING_PLAY) {
            assertNotSame(first, round.getCurrentPlayer());
        }
    }

    @Test
    void startNextRoundRefusesWhileARoundIsInProgress() {
        Game game = new Game(aiPlayers(2));
        game.start();
        assertThrows(IllegalStateException.class, game::startNextRound);
    }

    // ---- Full games ----

    // Requirements 8.3.0, 5.3.0: full computer-only games reach 500 points without crashing.
    @ParameterizedTest(name = "{0} AI players")
    @ValueSource(ints = {2, 3, 4})
    void allAiGamesRunToAWinner(int playerCount) {
        for (int game = 0; game < 10; game++) {
            playOneFullGame(playerCount);
        }
    }

    private void playOneFullGame(int playerCount) {
        List<Player> players = aiPlayers(playerCount);
        Game game = new Game(players);
        ScoreChecker checker = new ScoreChecker(game);
        game.addListener(checker);

        game.start();
        int turns = 0;
        while (!game.isGameOver()) {
            assertTrue(++turns < TURN_LIMIT, "Game did not finish within " + TURN_LIMIT + " turns");
            if (game.isRoundOver()) {
                game.startNextRound();
            } else {
                game.takeAITurn();
            }
        }

        assertEquals(1, checker.gameOverCount);
        assertSame(game.getWinner(), checker.gameWinner);
        assertTrue(game.getScoreBoard().getScore(game.getWinner()) >= ScoreBoard.TARGET_SCORE);
        assertTrue(checker.rounds > 0);
        assertThrows(IllegalStateException.class, game::startNextRound);
        assertThrows(IllegalStateException.class, game::takeAITurn);
    }

    /**
     * Checks every round result as it arrives: the winner's hand is empty, the reported points
     * match the score change, and the final position was announced just before.
     */
    private static class ScoreChecker extends RecordingListener {
        private final Game game;
        private final Map<Player, Integer> lastScores = new HashMap<>();
        private boolean finalPositionAnnounced;
        int rounds;

        ScoreChecker(Game game) {
            this.game = game;
        }

        @Override
        public void onStateChanged() {
            super.onStateChanged();
            if (game.isRoundOver()) {
                finalPositionAnnounced = true;
            }
        }

        @Override
        public void onRoundOver(Player winner, int pointsWon) {
            super.onRoundOver(winner, pointsWon);
            rounds++;
            // The View is told to redraw the final position (round already over) before the result.
            assertTrue(finalPositionAnnounced, "onStateChanged should fire for the final position");
            finalPositionAnnounced = false;
            assertTrue(winner.getHand().isEmpty(), "Round winner should have no cards");
            assertSame(winner, game.getCurrentRound().getWinner());
            assertTrue(pointsWon >= 0);
            int before = lastScores.getOrDefault(winner, 0);
            assertEquals(before + pointsWon, game.getScoreBoard().getScore(winner));
            lastScores.put(winner, game.getScoreBoard().getScore(winner));
        }
    }

    @Test
    void newGameResetsTheScores() {
        Game game = new Game(aiPlayers(2));
        RecordingListener listener = new RecordingListener();
        game.addListener(listener);
        game.start();
        int turns = 0;
        while (!game.isGameOver() && ++turns < TURN_LIMIT) {
            if (game.isRoundOver()) {
                game.startNextRound();
            } else {
                game.takeAITurn();
            }
        }
        assertTrue(game.isGameOver());
        int changesBefore = listener.stateChanges;

        game.newGame();

        for (Player player : game.getPlayers()) {
            assertEquals(0, game.getScoreBoard().getScore(player));
            assertEquals(Round.HAND_SIZE, player.getHand().size());
        }
        assertFalse(game.isGameOver());
        assertFalse(game.isRoundOver());
        assertNull(game.getWinner());
        assertEquals(changesBefore + 1, listener.stateChanges);
    }
}
