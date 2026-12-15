package uno.player;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.CardValue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * A computer-controlled player with a simple strategy that always makes legal moves.
 * <p>
 * This class only makes decisions. {@code uno.game.Game#takeAITurn()} asks it what to do and
 * then carries out the move.
 */
public class AIPlayer extends Player {
    /** How often the AI remembers to call UNO when it is down to one card. */
    // Requirement 4.3.0: computer players call UNO 50% of the time.
    public static final double CALL_UNO_CHANCE = 0.50;

    private final Random random;

    /**
     * Creates an AI player with an empty hand.
     *
     * @param name the name shown in the user interface
     */
    public AIPlayer(String name) {
        this(name, new Random());
    }

    /**
     * Creates an AI player whose random choices come from the given source, so tests can make
     * them predictable.
     *
     * @param name   the name shown in the user interface
     * @param random the source of randomness, used by {@link #shouldCallUno()}
     */
    public AIPlayer(String name, Random random) {
        super(name);
        this.random = random;
    }

    /**
     * Returns {@code false}: AI players are never human.
     *
     * @return {@code false}: AI players are never human
     */
    @Override
    public boolean isHuman() {
        return false;
    }

    /**
     * Picks a card to play from the cards that are currently playable.
     * <p>
     * Priority: an action card (Skip, Reverse, Draw Two) first, then a number card (including 0),
     * and a wild card only if nothing else is playable. Within a group, the first card in the list wins.
     *
     * @param playableCards the cards the AI may legally play this turn, in hand order
     * @return the card to play, or {@code null} if {@code playableCards} is empty
     */
    // Requirement 6.1.0: the computer picks only from cards that are already legal.
    public Card chooseCard(List<Card> playableCards) {
        for (Card card : playableCards) {
            if (CardValue.ACTIONS.contains(card.getValue())) {
                return card;
            }
        }

        for (Card card : playableCards) {
            CardValue value = card.getValue();
            if (CardValue.NUMBERS.contains(value) || value == CardValue.ZERO) {
                return card;
            }
        }

        for (Card card : playableCards) {
            if (CardValue.WILDS.contains(card.getValue())) {
                return card;
            }
        }
        return null;
    }

    /**
     * Chooses the color to switch to after playing a wild card: the color the AI holds the most
     * cards of. Wild cards in the hand are not counted. A tie goes to the color listed first in
     * {@link CardColor#COLORS} (Red, Yellow, Blue, Green).
     *
     * @return the chosen color; {@link CardColor#RED} if the hand holds no colored cards. Never {@link CardColor#NONE}.
     */
    // Requirement 6.2.0: after a Wild, the computer chooses the color it holds most.
    public CardColor chooseWildColor() {
        Map<CardColor, Integer> colorCounts = new EnumMap<>(CardColor.class);
        for (Card card : getHand().getCards()) {
            if (!card.isWild() && card.getColor() != CardColor.NONE) {
                colorCounts.merge(card.getColor(), 1, Integer::sum);
            }
        }

        CardColor best = CardColor.RED;
        int bestCount = 0;
        for (CardColor color : CardColor.COLORS) {
            int count = colorCounts.getOrDefault(color, 0);
            if (count > bestCount) {
                best = color;
                bestCount = count;
            }
        }
        return best;
    }

    /**
     * Decides whether to play a card the AI just drew that turned out to be playable.
     *
     * @param drawnCard the card that was drawn
     * @return {@code true}: this strategy always plays it
     */
    public boolean shouldPlayDrawnCard(Card drawnCard) {
        return true;
    }

    /**
     * Decides whether the AI remembers to call UNO after going down to one card. It forgets
     * some of the time, so the human has a chance to catch it.
     *
     * @return {@code true} with probability {@link #CALL_UNO_CHANCE}
     */
    // Requirement 4.3.0: the computer sometimes forgets to call UNO.
    public boolean shouldCallUno() {
        return random.nextDouble() < CALL_UNO_CHANCE;
    }
}
