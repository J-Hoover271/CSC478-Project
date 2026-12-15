package uno.app;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.game.Game;
import uno.game.GameListener;
import uno.game.Round;
import uno.game.RoundPhase;
import uno.player.AIPlayer;
import uno.player.Player;

import java.util.List;

/**
 * Console smoke test for the model: plays one round between a "human" (played automatically here)
 * and two AI players, printing each turn. The game itself starts from {@link App}; this class is
 * kept as a console test of the model and does not need JavaFX.
 */
public class main {
    private main() {
    }
    /**
     * Runs one round in the console.
     *
     * @param args unused
     */
    // Requirement 1.5.0: the human is seated first, so they take the first turn.
    public static void main(String[] args) {
        Player you = new Player("You");
        List<Player> players = List.of(you, new AIPlayer("AI 1"), new AIPlayer("AI 2"));
        Game game = new Game(players);

        game.addListener(new GameListener() {
            @Override
            public void onStateChanged() {
                Round round = game.getCurrentRound();
                System.out.printf("Top: %-10s Active: %-7s Deck: %3d | Next up: %s (%d cards)%n",
                        round.getTopCard(), round.getActiveColor(), round.getDeckSize(),
                        round.getCurrentPlayer(), round.getCurrentPlayer().getHand().size());
            }

            @Override
            public void onUnoCalled(Player player) {
                System.out.println(player + " calls UNO!");
            }

            @Override
            public void onUnoCaught(Player caught, Player catcher) {
                System.out.println(catcher + " catches " + caught + " without UNO: +"
                        + Round.UNO_PENALTY + " cards.");
            }

            @Override
            public void onRoundOver(Player winner, int pointsWon) {
                System.out.println(winner + " wins the round and scores " + pointsWon + " points.");
            }

            @Override
            public void onGameOver(Player winner) {
                System.out.println(winner + " wins the game!");
            }
        });

        game.start();
        int turns = 0;
        while (!game.isRoundOver() && turns++ < 10_000) {
            if (game.getCurrentRound().getCurrentPlayer().isHuman()) {
                playHumanTurnAutomatically(game);
            } else {
                game.takeAITurn();
            }
        }
        for (Player player : players) {
            System.out.println(player + ": " + game.getScoreBoard().getScore(player) + " points");
        }
    }

    // Stands in for the user interface: play the first playable card, otherwise draw.
    private static void playHumanTurnAutomatically(Game game) {
        Round round = game.getCurrentRound();
        Player human = game.getHumanPlayer();
        // Catch an AI that forgot to call UNO, before our own play closes the window.
        Player atRisk = round.getUnoAtRisk();
        if (atRisk != null && atRisk != human) {
            game.catchUno(human);
        }
        List<Card> playable = round.getPlayableCards();
        if (playable.isEmpty()) {
            game.drawCard();
        } else {
            game.playCard(playable.get(0));
        }
        if (round.getPhase() == RoundPhase.DRAWN_CARD) {
            game.playCard(round.getDrawnCard());
        }
        if (round.canCallUno(human)) {
            game.callUno(human);
        }
        if (round.getPhase() == RoundPhase.CHOOSING_COLOR) {
            game.chooseColor(CardColor.RED);
        }
    }
}
