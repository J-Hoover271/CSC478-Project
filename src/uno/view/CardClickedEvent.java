package uno.view;

import javafx.event.Event;
import javafx.event.EventType;
import uno.cards.Card;

public class CardClickedEvent extends Event {
    public static final EventType<CardClickedEvent> CARD_CLICKED =
            new EventType<>(Event.ANY, "CARD_CLICKED");

    private final Card card;

    public CardClickedEvent(Card card) {
        super(CARD_CLICKED);
        this.card = card;
    }

    public Card getCard() {
        return card;
    }
}