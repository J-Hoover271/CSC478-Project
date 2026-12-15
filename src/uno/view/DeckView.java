package uno.view;

import javafx.event.Event;

public class DeckView extends PileView {
    DeckView() {
        super("Draw Pile", CardImages.getBack());

        this.setOnMouseClicked(e -> {
            // we don't want to send this event if it isn't
            // the player's turn
            // should be changed to suit that eventually
            fireEvent(new Event(ViewEvent.DECK_CLICKED));
        });
    }
}
