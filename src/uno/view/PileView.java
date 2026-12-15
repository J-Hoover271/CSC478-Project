package uno.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class PileView extends VBox {
    protected final ImageView pileImage;

    PileView(String name, Image initialImage) {
        ImageView image = new ImageView(initialImage);
        Label label = new Label(name);
        label.getStyleClass().add("regular-label");
        image.setFitWidth(75);
        image.setPreserveRatio(true);
        image.setSmooth(true);
        StackPane slot = new StackPane(image);
        slot.setPrefSize(75, 117);
        slot.setMinSize(75, 117);
        super(10, slot, label);
        this.pileImage = image;
        this.setAlignment(Pos.CENTER);
    }

    protected void setPileImage(Image image) {
        this.pileImage.setImage(image);
    }
}
