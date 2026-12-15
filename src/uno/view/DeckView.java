package uno.view;

import javafx.event.Event;

/**
 * The draw pile. Clicking it fires {@link ViewEvent#DECK_CLICKED}.
 */
public class DeckView extends PileView {
    /**
     * Creates the draw pile, labelled "Draw Pile".
     */
    DeckView() {
        super("Draw Pile");

        this.setOnMouseClicked(e -> {
            // we don't want to send this event if it isn't
            // the player's turn
            // should be changed to suit that eventually
            fireEvent(new Event(ViewEvent.DECK_CLICKED));
        });
    }
}
