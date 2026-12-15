package uno.game;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.WildCard;
import uno.player.AIPlayer;
import uno.player.Player;
import uno.rules.MoveValidator;
import uno.rules.ScoreBoard;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static uno.game.RoundFixture.*;

/**
 * How {@link Game} passes round events to its listeners, and the UNO call between a human and an AI.
 * <p>
 * The validator accepts every card, so tests can hand out any cards after {@link Game#start()}
 * without caring what the random first discard is.
 */
class GameEventsTest {

    private static final MoveValidator ANYTHING_GOES = new MoveValidator() {
        @Override
        public boolean isLegalPlay(Card card, Card topCard, CardColor activeColor) {
            return true;
        }
    };

    private Player human;
    private Game game;
    private RecordingListener listener;

    // An AI whose shouldCallUno() always sees the given "random" number.
    private static AIPlayer aiWithRoll(double roll) {
        return new AIPlayer("AI", new Random() {
            @Override
            public double nextDouble() {
                return roll;
            }
        });
    }

    private void startGame(AIPlayer ai) {
        human = new Player("Human");
        game = new Game(List.of(human, ai), new ScoreBoard(), ANYTHING_GOES);
        listener = new RecordingListener();
        game.addListener(listener);
        game.start();
    }

    @BeforeEach
    void setUp() {
        startGame(aiWithRoll(0.0));
    }

    private Round round() {
        return game.getCurrentRound();
    }

    // ---- Order of notifications ----

    @Test
    void startSendsTheDealThenTheFirstTurnThenState() {
        int cards = 2 * Round.HAND_SIZE;
        assertEquals(cards, listener.dealt);
        assertEquals(Collections.nCopies(cards, "dealt"), listener.events.subList(0, cards));
        assertEquals(List.of("turn", "state"), listener.events.subList(cards, listener.events.size()));
        assertEquals(List.of(human), listener.turns);
    }

    @Test
    void aPlaySendsPlayedThenTurnThenState() {
        Card red1 = red(1);
        setHand(human, red1, red(2), red(3));
        listener.clear();

        game.playCard(red1);

        assertEquals(List.of("played", "turn", "state"), listener.events);
        assertSame(human, listener.lastPlayer);
        assertSame(red1, listener.lastCard);
        assertEquals(List.of(game.getPlayers().get(1)), listener.turns);
    }

    @Test
    void aPlayableDrawWaitsForPlayOrPassWhileStillInThatPhase() {
        listener.clear();

        game.drawCard();

        // Every card is playable here, so the drawn card always is.
        assertEquals(List.of("drawn", "awaitPlayOrPass", "state"), listener.events);
        assertEquals(RoundPhase.DRAWN_CARD, round().getPhase());
        assertSame(round().getDrawnCard(), listener.lastCard);
        assertSame(human, listener.lastPlayer);
    }

    @Test
    void aWildWaitsForTheColorThenChangesTurn() {
        Card wild = new WildCard();
        setHand(human, wild, red(2), red(3));
        listener.clear();

        game.playCard(wild);
        assertEquals(List.of("played", "awaitColor", "state"), listener.events);
        assertEquals(RoundPhase.CHOOSING_COLOR, round().getPhase());

        listener.clear();
        game.chooseColor(CardColor.GREEN);
        assertEquals(List.of("colorChosen", "turn", "state"), listener.events);
        assertSame(human, listener.lastPlayer);
        assertEquals(CardColor.GREEN, listener.chosenColor);
    }

    @Test
    void anAiTurnSendsItsEventsThenExactlyOneState() {
        setHand(human, red(1), red(2), red(3));
        game.playCard(human.getHand().getCards().getFirst());
        // Number cards only, so the AI can't Skip or Reverse its way into another turn.
        setHand(game.getPlayers().get(1), blue(1), blue(2), blue(3));
        listener.clear();

        game.takeAITurn();

        assertEquals("state", listener.events.getLast());
        assertEquals(1, Collections.frequency(listener.events, "state"));
        assertTrue(listener.events.contains("played"));
        assertEquals(List.of(human), listener.turns);
    }

    @Test
    void anAiWildReportsTheColorItChose() {
        Player ai = game.getPlayers().get(1);
        setHand(human, red(1), red(2), red(3));
        game.playCard(human.getHand().getCards().getFirst());
        // Only wilds: the AI plays a wild only when nothing else is playable.
        setHand(ai, new WildCard(), new WildCard(), new WildCard());
        listener.clear();

        game.takeAITurn();

        assertEquals(List.of("played", "awaitColor", "colorChosen", "turn", "state"), listener.events);
        assertSame(ai, listener.lastPlayer);
        assertEquals(CardColor.RED, listener.chosenColor); // no colored cards left, so the AI picks Red
        assertEquals(CardColor.RED, round().getActiveColor());
    }

    @Test
    void aFailedActionSendsNothing() {
        listener.clear();

        assertThrows(IllegalStateException.class, game::pass);
        assertThrows(IllegalStateException.class, () -> game.callUno(human));
        assertThrows(IllegalStateException.class, () -> game.catchUno(human));

        assertTrue(listener.events.isEmpty());
    }

    // ---- UNO between the human and the AI ----

    // Requirement 4.4.0
    @Test
    @DisplayName("WB-24: theAiCatchesAHumanWhoDidNotCallInTime")
    void theAiCatchesAHumanWhoDidNotCallInTime() {
        Player ai = game.getPlayers().get(1);
        setHand(human, red(1), red(2));
        game.playCard(human.getHand().getCards().getFirst());
        setHand(ai, blue(1), blue(2), blue(3)); // no Draw Two to muddy the card count
        assertSame(human, round().getUnoAtRisk());
        listener.clear();

        game.takeAITurn();

        assertEquals("unoCaught", listener.events.getFirst());
        assertSame(human, listener.caught);
        assertSame(ai, listener.catcher);
        assertEquals(1 + Round.UNO_PENALTY, human.getHand().size());
    }

    @Test
    void aHumanWhoCalledUnoIsNotCaught() {
        setHand(human, red(1), red(2));
        game.playCard(human.getHand().getCards().getFirst());
        setHand(game.getPlayers().get(1), blue(1), blue(2), blue(3)); // no Draw Two to muddy the card count
        listener.clear();

        game.callUno(human);
        assertEquals(List.of("unoCalled", "state"), listener.events);
        assertSame(human, listener.unoCaller);

        game.takeAITurn();
        assertFalse(listener.events.contains("unoCaught"));
        assertEquals(1, human.getHand().size());
    }

    @Test
    void anAiThatRemembersCallsUnoOnItsOwn() {
        Player ai = game.getPlayers().get(1);
        setHand(human, red(1), red(2), red(3));
        game.playCard(human.getHand().getCards().getFirst());
        setHand(ai, blue(1), blue(2));
        listener.clear();

        game.takeAITurn();

        assertTrue(listener.events.contains("unoCalled"));
        assertSame(ai, listener.unoCaller);
        assertNull(round().getUnoAtRisk());
        assertThrows(IllegalStateException.class, () -> game.catchUno(human));
    }

    // Requirement 4.3.0
    @Test
    @DisplayName("WB-24: theHumanCanCatchAnAiThatForgot")
    void theHumanCanCatchAnAiThatForgot() {
        startGame(aiWithRoll(0.99));
        Player ai = game.getPlayers().get(1);
        setHand(human, red(1), red(2), red(3));
        game.playCard(human.getHand().getCards().getFirst());
        setHand(ai, blue(1), blue(2));

        game.takeAITurn();
        assertFalse(listener.events.contains("unoCalled"));
        assertSame(ai, round().getUnoAtRisk());
        listener.clear();

        game.catchUno(human);

        assertEquals(List.of("unoCaught", "state"), listener.events);
        assertSame(ai, listener.caught);
        assertSame(human, listener.catcher);
        assertEquals(1 + Round.UNO_PENALTY, ai.getHand().size());
    }
}
