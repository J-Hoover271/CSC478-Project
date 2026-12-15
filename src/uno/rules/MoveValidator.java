package uno.rules;

import uno.cards.Card;
import uno.cards.CardColor;
import uno.model.Hand;

import java.util.ArrayList;
import java.util.List;

/**
 * Decides whether a card may be played on the discard pile.
 * <p>
 * A card is legal if it is wild, if it matches the <i>active color</i>, or if it has the same
 * value as the top card (for example a Blue 7 on a Red 7, or a Green Skip on a Yellow Skip).
 * This class only looks at cards; whose turn it is and the phase are checked by {@code Round}.
 */
public class MoveValidator {

    /**
     * Creates a validator for the standard UNO matching rules.
     */
    public MoveValidator() {
    }

    /**
     * Checks whether a single card may be played.
     *
     * @param card        the card the player wants to play
     * @param topCard     the card currently on top of the discard pile
     * @param activeColor the color to match (the chosen color if the top card is wild)
     * @return {@code true} if the card is wild, matches {@code activeColor}, or has the same value as {@code topCard}
     */
    // Requirement 2.1.0: playable if Wild, matches the active color, or matches the top card's number or symbol.
    public boolean isLegalPlay(Card card, Card topCard, CardColor activeColor) {
        return card.isWild() || card.getColor() == activeColor || card.getValue() == topCard.getValue();
    }

    /**
     * Checks whether any card in a hand may be played.
     *
     * @param hand        the hand to check
     * @param top         the card currently on top of the discard pile
     * @param activeColor the color to match
     * @return {@code true} if at least one card in {@code hand} is legal
     */
    public boolean hasPlayableCard(Hand hand, Card top, CardColor activeColor) {
        for (Card card : hand.getCards()) {
            if (isLegalPlay(card, top, activeColor)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Lists the legal cards in a hand.
     *
     * @param hand        the hand to check
     * @param top         the card currently on top of the discard pile
     * @param activeColor the color to match
     * @return a new list of the legal cards, in hand order; empty if none are legal
     */
    public List<Card> getPlayableCards(Hand hand, Card top, CardColor activeColor) {
        List<Card> playableCards = new ArrayList<>();
        for (Card card : hand.getCards()) {
            if (isLegalPlay(card, top, activeColor)) {
                playableCards.add(card);
            }
        }
        return playableCards;
    }
}
