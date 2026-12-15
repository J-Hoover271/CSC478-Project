package uno.game;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.player.AIPlayer;
import uno.player.Player;
import uno.rules.MoveValidator;
import uno.rules.ScoreBoard;

import java.util.ArrayList;
import java.util.List;

/**
 * A whole game of UNO: a series of {@link Round}s played until someone reaches
 * {@link ScoreBoard#TARGET_SCORE}.
 * <p>
 * <b>This is the class the Controller calls.</b> The action methods ({@link #playCard},
 * {@link #drawCard}, {@link #pass}, {@link #chooseColor}, {@link #callUno}, {@link #catchUno},
 * {@link #takeAITurn}) pass the move to the current round, then notify every registered
 * {@link GameListener}:
 * <ul>
 *   <li>the specific events the action caused (cards dealt, drawn or played, UNO calls, turn
 *       changes, ...), in the order they happened;</li>
 *   <li>{@link GameListener#onStateChanged()} after every action that succeeds;</li>
 *   <li>{@link GameListener#onRoundOver(Player, int)} when a round ends, after the scores are updated;</li>
 *   <li>{@link GameListener#onGameOver(Player)} when the round winner has reached the target score.</li>
 * </ul>
 * If an action throws, the game is not changed and no listener is called.
 * <p>
 * <b>UNO.</b> A player whose play leaves them one card must call UNO ({@link #callUno}) before the
 * next play or draw, or anyone can catch them ({@link #catchUno}) and they draw
 * {@link Round#UNO_PENALTY} cards. An AI catches a human who hasn't called as soon as its turn
 * starts, so the Controller's delay before {@link #takeAITurn()} is the human's time limit. An AI
 * sometimes forgets to call ({@link AIPlayer#shouldCallUno()}), and the human can catch it until
 * the next play or draw.
 * <p>
 * Typical use: create the game, call {@link #addListener}, then call {@link #start()}.
 */
// Requirement 8.4.0: the game logic lives in the model; the UI only calls this facade and listens through GameListener.
public class Game {
    private final List<Player> players;
    private final ScoreBoard scoreBoard;
    private final MoveValidator moveValidator;
    private final List<GameListener> gameListeners = new ArrayList<>();
    private Round currentRound;

    /**
     * Creates a game with a new {@link ScoreBoard} and {@link MoveValidator}.
     * No round starts until {@link #start()} is called.
     *
     * @param players 2 to 4 players in seating order
     * @throws IllegalArgumentException if there are fewer than 2 or more than 4 players
     */
    public Game(List<Player> players) {
        this(players, new ScoreBoard(), new MoveValidator());
    }

    /**
     * Creates a game that uses the given score board and validator.
     * No round starts until {@link #start()} is called.
     *
     * @param players       2 to 4 players in seating order
     * @param scoreBoard    the score board to record points on
     * @param moveValidator the rules used to decide which cards are legal
     * @throws IllegalArgumentException if there are fewer than 2 or more than 4 players
     */
    // Requirement 1.1.0: 1 to 3 computer opponents, so 2 to 4 players in all.
    public Game(List<Player> players, ScoreBoard scoreBoard, MoveValidator moveValidator) {
        if (players.size() < 2 || players.size() > 4) {
            throw new IllegalArgumentException("2-4 players required.");
        }
        this.players = List.copyOf(players);
        this.scoreBoard = scoreBoard;
        this.moveValidator = moveValidator;
    }

    /**
     * Registers a listener to be told about changes. Register before calling {@link #start()},
     * or the first notification will be missed.
     *
     * @param listener the listener to add
     */
    public void addListener(GameListener listener) {
        gameListeners.add(listener);
    }

    /**
     * Stops notifying a listener.
     *
     * @param listener the listener to remove
     */
    public void removeListener(GameListener listener) {
        gameListeners.remove(listener);
    }

    /**
     * Deals a new round (the scores are kept), then fires {@link GameListener#onCardDealt} for each
     * card, {@link GameListener#onTurnChanged} for the first player, and
     * {@link GameListener#onStateChanged()}.
     */
    public void start() {
        currentRound = new Round(players, moveValidator);
        fireRoundEvents();
        fireStateChanged();
    }

    /**
     * Starts the next round once the current one has ended.
     *
     * @throws IllegalStateException if no round has finished yet, a round is still in progress,
     *                               or the game is already over
     */
    public void startNextRound() {
        if (!isRoundOver() || isGameOver()) {
            throw new IllegalStateException("Round still in progress or game is over.");
        }
        start();
    }

    /**
     * Sets every score back to zero and starts a fresh round ("Play again").
     */
    // Requirement 7.4.0: "Play again" resets the scores and starts a new game.
    public void newGame() {
        scoreBoard.resetScores();
        start();
    }

    /**
     * The current player plays a card. See {@link Round#playCard(Card)}.
     *
     * @param card a card from the current player's hand
     * @throws IllegalStateException    if no round has started or the phase does not allow playing
     * @throws IllegalArgumentException if the card can't be played
     */
    public void playCard(Card card) {
        requireRound();
        currentRound.playCard(card);
        afterAction();
    }

    /**
     * The current player draws a card. See {@link Round#drawCard()}.
     *
     * @throws IllegalStateException if no round has started or the phase does not allow drawing
     */
    public void drawCard() {
        requireRound();
        currentRound.drawCard();
        afterAction();
    }

    /**
     * The current player keeps the card they just drew. See {@link Round#pass()}.
     *
     * @throws IllegalStateException if no round has started or the phase is not {@link RoundPhase#DRAWN_CARD}
     */
    public void pass() {
        requireRound();
        currentRound.pass();
        afterAction();
    }

    /**
     * The current player chooses the color after playing a wild. See {@link Round#chooseColor(CardColor)}.
     *
     * @param color the color to switch to; one of {@link CardColor#COLORS}
     * @throws IllegalStateException    if no round has started or the phase is not {@link RoundPhase#CHOOSING_COLOR}
     * @throws IllegalArgumentException if {@code color} is {@code null} or {@link CardColor#NONE}
     */
    public void chooseColor(CardColor color) {
        requireRound();
        currentRound.chooseColor(color);
        afterAction();
    }

    /**
     * A player calls UNO. See {@link Round#callUno(Player)}.
     *
     * @param player the player calling UNO (usually the human; AI players call during {@link #takeAITurn()})
     * @throws IllegalStateException if no round has started, the round is over, or {@code player} can't call UNO now
     */
    public void callUno(Player player) {
        requireRound();
        currentRound.callUno(player);
        afterAction();
    }

    /**
     * Catches the player who didn't call UNO. See {@link Round#catchUno(Player)}.
     *
     * @param catcher the player doing the catching (usually the human; AI players catch during {@link #takeAITurn()})
     * @throws IllegalStateException if no round has started, the round is over, nobody can be caught,
     *                               or {@code catcher} is the player at risk
     */
    public void catchUno(Player catcher) {
        requireRound();
        currentRound.catchUno(catcher);
        afterAction();
    }

    /**
     * Plays one complete turn for the current player, who must be an {@link AIPlayer}:
     * <ol>
     *   <li>play the card {@link AIPlayer#chooseCard} picks, or draw if nothing is playable;</li>
     *   <li>if the drawn card is playable, play it or pass ({@link AIPlayer#shouldPlayDrawnCard});</li>
     *   <li>if it is down to one card, call UNO if it remembers ({@link AIPlayer#shouldCallUno});</li>
     *   <li>if a wild was played, choose a color ({@link AIPlayer#chooseWildColor}).</li>
     * </ol>
     * Before any of that, if another player is down to one card without having called UNO, the AI
     * catches them. Listeners are notified once, at the end of the turn. The Controller decides when
     * to call this, for example after a short delay so the human can follow the moves and call UNO.
     *
     * @throws IllegalStateException if no round has started, the round is over, or the current player is human
     */
    // Requirement 6.3.0: a computer player takes its whole turn without input from the user.
    // Requirement 4.4.0: a computer catches a player who hasn't called UNO when its turn starts.
    // Requirement 6.1.0: the computer only chooses from the legal cards, and draws if it has none.
    // Requirement 4.3.0: the computer sometimes forgets to call UNO.
    // Requirement 6.2.0: after a Wild, the computer chooses the color it holds most.
    public void takeAITurn() {
        requireRound();
        Player player = currentRound.getCurrentPlayer();
        if (player.isHuman() || isRoundOver()) {
            throw new IllegalStateException("Not an AI player or round is over");
        }
        AIPlayer ai = (AIPlayer) player;
        Player atRisk = currentRound.getUnoAtRisk();
        if (atRisk != null && atRisk != ai) {
            currentRound.catchUno(ai);
        }
        if (currentRound.getPhase() == RoundPhase.AWAITING_PLAY) {
            Card choice = ai.chooseCard(currentRound.getPlayableCards());
            if (choice != null) {
                currentRound.playCard(choice);
            } else {
                currentRound.drawCard();
            }
        }
        if (currentRound.getPhase() == RoundPhase.DRAWN_CARD) {
            Card drawn = currentRound.getDrawnCard();
            if (ai.shouldPlayDrawnCard(drawn)) {
                currentRound.playCard(drawn);
            } else {
                currentRound.pass();
            }
        }
        if (currentRound.canCallUno(ai) && ai.shouldCallUno()) {
            currentRound.callUno(ai);
        }

        if (currentRound.getPhase() == RoundPhase.CHOOSING_COLOR) {
            currentRound.chooseColor(ai.chooseWildColor());
        }

        afterAction();
    }

    /**
     * Returns the round in progress (or the one that just ended), or {@code null} before {@link #start()}.
     *
     * @return the round in progress (or the one that just ended), or {@code null} before {@link #start()}
     */
    public Round getCurrentRound() {
        return currentRound;
    }

    /**
     * Returns the players in seating order (read-only).
     *
     * @return the players in seating order (read-only)
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Returns the score board holding every player's total score.
     *
     * @return the score board holding every player's total score
     */
    public ScoreBoard getScoreBoard() {
        return scoreBoard;
    }

    /**
     * Returns the first human player in seating order, or {@code null} if every player is an AI.
     *
     * @return the first human player in seating order, or {@code null} if every player is an AI
     */
    public Player getHumanPlayer() {
        for (Player player : players) {
            if (player.isHuman()) {
                return player;
            }
        }
        return null;
    }

    /**
     * Returns {@code true} if a round has started and has reached {@link RoundPhase#ROUND_OVER}.
     *
     * @return {@code true} if a round has started and has reached {@link RoundPhase#ROUND_OVER}
     */
    public boolean isRoundOver() {
        return currentRound != null && currentRound.getPhase() == RoundPhase.ROUND_OVER;
    }

    /**
     * Returns {@code true} once a player has reached {@link ScoreBoard#TARGET_SCORE}.
     *
     * @return {@code true} once a player has reached {@link ScoreBoard#TARGET_SCORE}
     */
    public boolean isGameOver() {
        return scoreBoard.hasWinner();
    }

    /**
     * Returns the player who won the game, or {@code null} if the game is not over.
     *
     * @return the player who won the game, or {@code null} if the game is not over
     */
    public Player getWinner() {
        return scoreBoard.getWinner();
    }

    private void afterAction() {
        fireRoundEvents();
        if (currentRound.getPhase() == RoundPhase.ROUND_OVER) {
            endRound();
        } else {
            fireStateChanged();
        }
    }

    // Order: redraw the final position, record the score, announce the round, then the game if won.
    // Requirement 5.2.0: the round winner scores the cards left in the other hands.
    // Requirement 7.5.0: listeners are told the round's result so the scores can be shown.
    // Requirement 5.3.0: the game ends when a player reaches 500 points.
    private void endRound() {
        fireStateChanged();
        Player winner = currentRound.getWinner();
        int points = scoreBoard.addPoints(winner, players);
        for (GameListener listener : gameListeners) {
            listener.onRoundOver(winner, points);
        }
        if (scoreBoard.hasWinner()) {
            for (GameListener listener : gameListeners) {
                listener.onGameOver(scoreBoard.getWinner());
            }
        }
    }

    private void requireRound() {
        if (currentRound == null) {
            throw new IllegalStateException("Round hasn't been started yet.");
        }
    }

    // Passes the events the round queued during the last action on to every listener, in order.
    private void fireRoundEvents() {
        for (RoundEvent event : currentRound.takeEvents()) {
            for (GameListener listener : gameListeners) {
                switch (event) {
                    case RoundEvent.Dealt e -> listener.onCardDealt(e.player(), e.card());
                    case RoundEvent.Drawn e -> listener.onCardDrawn(e.player(), e.card());
                    case RoundEvent.Played e -> listener.onCardPlayed(e.player(), e.card());
                    case RoundEvent.UnoCalled e -> listener.onUnoCalled(e.player());
                    case RoundEvent.UnoCaught e -> listener.onUnoCaught(e.caught(), e.catcher());
                    case RoundEvent.TurnChanged e -> listener.onTurnChanged(e.current());
                    case RoundEvent.AwaitingColor e -> listener.onAwaitingColor(e.player());
                    case RoundEvent.AwaitingPlayOrPass e -> listener.onAwaitingPlayOrPass(e.player(), e.drawn());
                    case RoundEvent.ColorChosen e -> listener.onColorChosen(e.player(), e.color());
                    case RoundEvent.Flipped e -> listener.onTopCardFlipped(e.card());
                    case RoundEvent.Penalty e -> listener.onCardPenalty(e.player(), e.card());
                }
            }
        }
    }

    private void fireStateChanged() {
        for (GameListener listener : gameListeners) {
            listener.onStateChanged();
        }
    }
}
