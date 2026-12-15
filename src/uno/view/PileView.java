package uno.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class PileView extends VBox {
    Rectangle card;

    PileView(String name) {
        Rectangle pile = new Rectangle(50, 80);
        pile.setStroke(Color.BLACK);
        pile.setStrokeWidth(4);
        pile.setFill(Color.WHITE);

        Label label = new Label(name);
        label.getStyleClass().add("regular-label");

        super(10, pile, label);

        this.setAlignment(Pos.CENTER);
    }
}
