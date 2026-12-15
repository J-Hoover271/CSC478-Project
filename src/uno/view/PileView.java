package uno.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class PileView extends VBox {
    CardView cardView = new CardView();

    PileView(String name) {
        Label label = new Label(name);
        label.getStyleClass().add("regular-label");

        super(10);
        this.getChildren().addAll(cardView, label);
        this.setAlignment(Pos.CENTER);
    }
}
