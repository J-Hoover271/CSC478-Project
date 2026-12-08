package uno.game;

import uno.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Test double for {@link GameListener}: records every notification in order.
 */
class RecordingListener implements GameListener {
    final List<String> events = new ArrayList<>();
    int stateChanges;
    Player lastRoundWinner;
    int lastPointsWon;
    int gameOverCount;
    Player gameWinner;

    @Override
    public void onStateChanged() {
        stateChanges++;
        events.add("state");
    }

    @Override
    public void onRoundOver(Player winner, int pointsWon) {
        lastRoundWinner = winner;
        lastPointsWon = pointsWon;
        events.add("round");
    }

    @Override
    public void onGameOver(Player winner) {
        gameOverCount++;
        gameWinner = winner;
        events.add("game");
    }
}
