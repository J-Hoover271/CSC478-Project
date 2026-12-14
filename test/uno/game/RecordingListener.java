package uno.game;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Test double for {@link GameListener}: records every notification in order.
 * <p>
 * {@link #events} holds one short name per call ({@code "dealt"}, {@code "state"}, {@code "turn"}, ...).
 * The other fields keep the arguments of the most recent call of each kind.
 */
class RecordingListener implements GameListener {
    final List<String> events = new ArrayList<>();
    final List<Player> turns = new ArrayList<>();
    int stateChanges;
    int dealt;
    Player lastRoundWinner;
    int lastPointsWon;
    int gameOverCount;
    Player gameWinner;
    Player lastPlayer;
    Card lastCard;
    CardColor chosenColor;
    Player unoCaller;
    Player caught;
    Player catcher;

    /** Clears the recorded event names, for example to ignore the deal. */
    void clear() {
        events.clear();
        turns.clear();
    }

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

    @Override
    public void onCardDealt(Player player, Card card) {
        dealt++;
        events.add("dealt");
    }

    @Override
    public void onCardDrawn(Player player, Card card) {
        record(player, card, "drawn");
    }

    @Override
    public void onCardPlayed(Player player, Card card) {
        record(player, card, "played");
    }

    @Override
    public void onAwaitingColor(Player player) {
        record(player, null, "awaitColor");
    }

    @Override
    public void onColorChosen(Player player, CardColor color) {
        chosenColor = color;
        record(player, null, "colorChosen");
    }

    @Override
    public void onAwaitingPlayOrPass(Player player, Card drawn) {
        record(player, drawn, "awaitPlayOrPass");
    }

    @Override
    public void onUnoCalled(Player player) {
        unoCaller = player;
        events.add("unoCalled");
    }

    @Override
    public void onUnoCaught(Player caught, Player catcher) {
        this.caught = caught;
        this.catcher = catcher;
        events.add("unoCaught");
    }

    @Override
    public void onTurnChanged(Player current) {
        turns.add(current);
        events.add("turn");
    }

    private void record(Player player, Card card, String name) {
        lastPlayer = player;
        lastCard = card;
        events.add(name);
    }
}
