package uno.view;

import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.CardValue;

public class CardView extends StackPane {
    Card card;
    private final ImageView imageView;

    CardView(Card card) {
        super();
        this.card = card;
        imageView = new ImageView(CardImages.getBack());
        imageView.setFitWidth(50);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        this.getChildren().add(imageView);
        this.setOnMouseClicked(e -> {
            fireEvent(new CardClickedEvent(card));
        });
    }


    public void showCard() {
        imageView.setImage(CardImages.getFront(card));
    }

    public void hideCard() {
        imageView.setImage(CardImages.getBack());
    }

    public Card getCard() {
        return card;
    }
}
