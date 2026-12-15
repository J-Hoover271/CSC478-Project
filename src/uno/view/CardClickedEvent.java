package uno.view;

import javafx.event.Event;
import uno.cards.Card;

public class CardClickedEvent extends Event {
    private final Card card;

    public CardClickedEvent(Card card) {
        super(ViewEvent.CARD_CLICKED);
        this.card = card;
    }

    public Card getCard() {
        return card;
    }
}