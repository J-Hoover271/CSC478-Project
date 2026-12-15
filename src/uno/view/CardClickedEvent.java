package uno.view;

import javafx.event.Event;
import uno.cards.Card;

/**
 * Fired by a {@link CardView} when the user clicks it. It bubbles up to the {@link CardTable},
 * where {@link View} passes the card on to the Controller.
 */
public class CardClickedEvent extends Event {
    private final Card card;

    /**
     * Creates an event for a click on the given card.
     *
     * @param card the card that was clicked
     */
    public CardClickedEvent(Card card) {
        super(ViewEvent.CARD_CLICKED);
        this.card = card;
    }

    /**
     * Returns the card that was clicked.
     *
     * @return the clicked card
     */
    public Card getCard() {
        return card;
    }
}
