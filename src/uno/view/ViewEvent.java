package uno.view;

import javafx.event.Event;
import javafx.event.EventType;

public class ViewEvent {
        public static final EventType<Event> DECK_CLICKED =
                new EventType<>(Event.ANY, "DECK_CLICKED");

        public static final EventType<CardClickedEvent> CARD_CLICKED =
                new EventType<>(Event.ANY, "CARD_CLICKED");

        private ViewEvent() {}
}
