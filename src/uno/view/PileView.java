package uno.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * A pile on the table (draw or discard): a card with a label underneath.
 */
public class PileView extends VBox {
    CardView cardView = new CardView();

    /**
     * Creates a pile showing a blank card above the given label.
     *
     * @param name the label shown under the pile
     */
    PileView(String name) {
        Label label = new Label(name);
        label.getStyleClass().add("regular-label");

        super(10);
        this.getChildren().addAll(cardView, label);
        this.setAlignment(Pos.CENTER);
    }

    /**
     * Returns the card view currently shown on top of this pile. This is read from the scene
     * rather than the {@code cardView} field, because {@link DiscardView#setTopCard} replaces it.
     *
     * @return the card view on top of the pile
     */
    public CardView getTopCardView() {
        return (CardView) getChildren().getFirst();
    }

    /**
     * Debug description, e.g. {@code DiscardView[top=CardView[Red 7, face up]]}.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[top=" + getTopCardView() + "]";
    }
}
