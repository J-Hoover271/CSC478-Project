package uno.game;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.CardEffectContext;
import uno.model.Deck;
import uno.model.DiscardPile;
import uno.model.Hand;
import uno.player.Player;
import uno.rules.MoveValidator;

import java.util.ArrayList;
import java.util.List;

/**
 * One round of UNO, from the deal until a player empties their hand.
 * <p>
 * A round moves through the {@link RoundPhase} states shown in {@code TurnStates.puml}. Each action
 * method checks the phase first and throws {@link IllegalStateException} if the action isn't
 * allowed right now. Getters never throw, so the View can call them whenever it redraws.
 * <p>
 * The Controller should normally go through {@link Game}, which calls these methods and then
 * notifies listeners. {@code Round} also implements {@link CardEffectContext} so that played cards
 * can skip, reverse, and make the next player draw.
 */
public class Round implements CardEffectContext {
    /** The number of cards dealt to each player at the start of a round. */
    public static final int HAND_SIZE = 10;

    private final List<Player> players;
    private final Deck deck;
    private final DiscardPile discardPile;
    private final MoveValidator moveValidator;
    private final TurnManager turnManager;

    private Player winner;
    private RoundPhase phase;
    private Card drawnCard;
    private Card pendingWild;

    /**
     * Starts a round with a freshly shuffled standard deck: clears every hand, deals
     * {@link #HAND_SIZE} cards to each player, turns over the first non-wild discard, and gives
     * the first turn to the first player in the list.
     *
     * @param players   the players in seating order; at least two
     * @param validator the rules used to decide which cards are legal
     * @throws IllegalArgumentException if there are fewer than two players
     */
    public Round(List<Player> players, MoveValidator validator) {
        this(players, validator, shuffledStandardDeck());
    }

    /**
     * Starts a round with the given deck, <b>without shuffling it</b>. Package-private so tests can
     * set up an exact deal. Cards are dealt one at a time to each player in turn, from the end of the
     * deck's list, and then the first discard is turned over.
     *
     * @param players   the players in seating order; at least two
     * @param validator the rules used to decide which cards are legal
     * @param deck      the deck to deal from
     * @throws IllegalArgumentException if there are fewer than two players
     */
    Round(List<Player> players, MoveValidator validator, Deck deck) {
        this.players = List.copyOf(players);
        this.moveValidator = validator;
        this.deck = deck;
        this.turnManager = new TurnManager(this.players);
        deal();
        this.discardPile = new DiscardPile(deck);
        this.phase = RoundPhase.AWAITING_PLAY;
    }

    private static Deck shuffledStandardDeck() {
        Deck deck = new Deck();
        deck.shuffle();
        return deck;
    }

    /**
     * Returns the current phase, which decides which actions are allowed.
     *
     * @return the current phase, which decides which actions are allowed
     */
    public RoundPhase getPhase() {
        return phase;
    }

    /**
     * Returns the player whose turn it is. After the round ends, this is the winner.
     *
     * @return the current player
     */
    public Player getCurrentPlayer() {
        return turnManager.getCurrentPlayer();
    }

    /**
     * Returns the current direction of play.
     *
     * @return the current direction of play
     */
    public Direction getDirection() {
        return turnManager.getDirection();
    }

    /**
     * Returns the card on top of the discard pile.
     *
     * @return the card on top of the discard pile
     */
    public Card getTopCard() {
        return discardPile.getTopCard();
    }

    /**
     * Returns the color the next card must match; after a wild this is the chosen color.
     *
     * @return the color the next card must match; after a wild this is the chosen color
     */
    public CardColor getActiveColor() {
        return discardPile.getActiveColor();
    }

    /**
     * Returns the number of cards left in the draw pile.
     *
     * @return the number of cards left in the draw pile
     */
    public int getDeckSize() {
        return deck.size();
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
     * Returns the playable card the current player just drew.
     *
     * @return the drawn card, or {@code null} outside {@link RoundPhase#DRAWN_CARD}
     */
    public Card getDrawnCard() {
        return drawnCard;
    }

    /**
     * Returns the player who emptied their hand, or {@code null} before {@link RoundPhase#ROUND_OVER}.
     *
     * @return the player who emptied their hand, or {@code null} before {@link RoundPhase#ROUND_OVER}
     */
    public Player getWinner() {
        return winner;
    }

    /**
     * Checks whether the current player may play a card right now, taking the phase into account.
     * <ul>
     *   <li>{@link RoundPhase#AWAITING_PLAY}: any legal card</li>
     *   <li>{@link RoundPhase#DRAWN_CARD}: only the card that was just drawn</li>
     *   <li>any other phase: nothing</li>
     * </ul>
     *
     * @param card the card to check
     * @return {@code true} if {@link #playCard(Card)} would accept this card
     */
    public boolean isPlayable(Card card) {
        if (phase == RoundPhase.DRAWN_CARD) {
            return card == drawnCard;
        }
        if (phase == RoundPhase.AWAITING_PLAY) {
            return isLegal(card);
        }
        return false;
    }

    /**
     * Lists the cards in the current player's hand that {@link #isPlayable(Card)} accepts.
     * The View can use this to highlight cards, and the AI chooses from it.
     *
     * @return a new list of playable cards, in hand order; empty if there are none (or in a phase where nothing can be played)
     */
    public List<Card> getPlayableCards() {
        List<Card> playableCards = new ArrayList<>();
        Hand currentPlayerHand = turnManager.getCurrentPlayer().getHand();
        for (Card card : currentPlayerHand.getCards()) {
            if (isPlayable(card)) {
                playableCards.add(card);
            }
        }
        return playableCards;
    }

    /**
     * The current player plays a card from their hand.
     * <p>
     * The card goes onto the discard pile and its effect is applied. Then:
     * <ul>
     *   <li>if it was the player's last card, the round moves to {@link RoundPhase#ROUND_OVER}
     *       (a final wild needs no color choice);</li>
     *   <li>if it was a wild, the round moves to {@link RoundPhase#CHOOSING_COLOR} and its effect
     *       is applied after {@link #chooseColor(CardColor)};</li>
     *   <li>otherwise the active color becomes the card's color and the turn passes on.</li>
     * </ul>
     * Allowed in {@link RoundPhase#AWAITING_PLAY}, and in {@link RoundPhase#DRAWN_CARD} for the drawn card only.
     *
     * @param card a card from the current player's hand
     * @throws IllegalStateException    if the phase is not {@code AWAITING_PLAY} or {@code DRAWN_CARD}
     * @throws IllegalArgumentException if the card isn't legal, or in {@code DRAWN_CARD} it isn't the drawn card.
     *                                  The round is not changed.
     */
    public void playCard(Card card) {
        if (phase == RoundPhase.DRAWN_CARD) {
            if (card != drawnCard) {
                throw new IllegalArgumentException("You must play the card drawn, or pass.");
            }
        } else {
            requiredPhase(RoundPhase.AWAITING_PLAY);
        }

        if (!isLegal(card)) {
            throw new IllegalArgumentException("You can't play this card.");
        }

        Hand hand = getCurrentPlayer().getHand();
        hand.remove(card);
        discardPile.place(card);
        drawnCard = null;

        if (card.isWild() && !hand.isEmpty()) {
            pendingWild = card;
            phase = RoundPhase.CHOOSING_COLOR;
            return;
        }
        if (!card.isWild()) {
            discardPile.setActiveColor(card.getColor());
        }

        resolve(card);
    }

    /**
     * The current player draws one card. If it is playable the round moves to
     * {@link RoundPhase#DRAWN_CARD}, and the player may play it or {@link #pass()}. Otherwise the
     * turn passes on. If the draw pile is empty it is refilled from the discard pile. If there is
     * nothing left to draw at all, no card is drawn and the turn passes on.
     * Allowed in {@link RoundPhase#AWAITING_PLAY}.
     *
     * @throws IllegalStateException if the phase is not {@code AWAITING_PLAY}
     */
    public void drawCard() {
        requiredPhase(RoundPhase.AWAITING_PLAY);
        Card card = drawFromDeck();
        if (card == null) {
            finishTurn();
            return;
        }
        getCurrentPlayer().getHand().add(card);

        if (isLegal(card)) {
            drawnCard = card;
            phase = RoundPhase.DRAWN_CARD;
        } else {
            finishTurn();
        }
    }

    /**
     * The current player keeps the playable card they just drew and the turn passes on.
     * Allowed in {@link RoundPhase#DRAWN_CARD}.
     *
     * @throws IllegalStateException if the phase is not {@code DRAWN_CARD}
     */
    public void pass() {
        requiredPhase(RoundPhase.DRAWN_CARD);
        drawnCard = null;
        finishTurn();
    }

    /**
     * Sets the color after a wild card, then applies the wild's effect (Wild Draw Four makes the next
     * player draw four and skips them) and passes the turn on. Allowed in {@link RoundPhase#CHOOSING_COLOR}.
     *
     * @param color the color to switch to; must be one of {@link CardColor#COLORS}
     * @throws IllegalStateException    if the phase is not {@code CHOOSING_COLOR}
     * @throws IllegalArgumentException if {@code color} is {@code null} or {@link CardColor#NONE}
     */
    public void chooseColor(CardColor color) {
        requiredPhase(RoundPhase.CHOOSING_COLOR);
        if (color == null || color == CardColor.NONE) {
            throw new IllegalArgumentException("Choose Red, Yellow, Blue or Green.");
        }
        discardPile.setActiveColor(color);
        Card wild = pendingWild;
        pendingWild = null;
        resolve(wild);
    }

    // Clears every hand, then deals one card at a time around the table, HAND_SIZE times.
    private void deal() {
        for (Player player : players) {
            player.getHand().clear();
        }
        for (int i = 0; i < HAND_SIZE; i++) {
            for (Player player : players) {
                player.getHand().add(deck.draw());
            }
        }
    }

    private void applyEffect(Card card) {
        card.play(this);
    }

    // Applies the card's effect, then checks for a win before moving to the next player.
    // The win check comes after the effect, so a final Draw Two / Wild Draw Four still makes
    // the next player draw, and those cards count toward the winner's points.
    private void resolve(Card card) {
        applyEffect(card);
        if (getCurrentPlayer().getHand().isEmpty()) {
            winner = getCurrentPlayer();
            phase = RoundPhase.ROUND_OVER;
        } else {
            finishTurn();
        }
    }

    private void finishTurn() {
        turnManager.endTurn();
        phase = RoundPhase.AWAITING_PLAY;
    }

    private void requiredPhase(RoundPhase expectedPhase) {
        if (phase != expectedPhase) {
            throw new IllegalStateException("Expected phase " + expectedPhase + " but got " + phase);
        }
    }

    private void giveCards(Player nextPlayer, int amount) {
        for (int i = 0; i < amount; i++) {
            Card card = drawFromDeck();
            if (card == null) {
                break;
            }
            nextPlayer.getHand().add(card);
        }
    }

    // Draws from the deck, first refilling it from the discard pile if needed.
    // Returns null when there is nothing left anywhere (every card is in a hand or on top).
    private Card drawFromDeck() {
        if (deck.isEmpty()) {
            deck.restock(discardPile.refillDeck());
        }
        if (deck.isEmpty()) {
            return null;
        }
        return deck.draw();
    }

    private boolean isLegal(Card card) {
        return moveValidator.isLegalPlay(card, discardPile.getTopCard(), discardPile.getActiveColor());
    }

    /**
     * Card effect: the next player loses their turn. Called by cards, not by the Controller.
     */
    @Override
    public void skipNextPlayer() {
        turnManager.skip();
    }

    /**
     * Card effect: the direction of play reverses. Called by cards, not by the Controller.
     */
    @Override
    public void reverseDirection() {
        turnManager.reverse();
    }

    /**
     * Card effect: the next player draws cards. Called by cards, not by the Controller.
     *
     * @param count how many cards the next player draws
     */
    @Override
    public void nextPlayerDraws(int count) {
        giveCards(turnManager.getNextPlayer(), count);
    }
}
