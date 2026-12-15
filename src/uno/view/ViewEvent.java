package uno.view;

import javafx.event.Event;
import javafx.event.EventType;

/**
 * The custom JavaFX event types the game screen fires. {@link View} listens for them on the
 * {@link CardTable} and turns them into {@link ViewListener} calls.
 */
public class ViewEvent {
        /** The user clicked the draw pile ({@link DeckView}). */
        public static final EventType<Event> DECK_CLICKED =
                new EventType<>(Event.ANY, "DECK_CLICKED");

        /** The user clicked a card in a hand; the event is a {@link CardClickedEvent}. */
        public static final EventType<CardClickedEvent> CARD_CLICKED =
                new EventType<>(Event.ANY, "CARD_CLICKED");

        private ViewEvent() {}
}
