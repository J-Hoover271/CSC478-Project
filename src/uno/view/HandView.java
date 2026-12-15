package uno.view;

import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import uno.cards.Card;

public class HandView extends Pane {

    HandView(HBox hbox) {
        super(hbox);
    }

    HandView(VBox vbox) {
        super(vbox);
    }

    public void addCardToHand(Card card) {
        this.getChildren().add(new CardView(card));
    }

    public void removeCardFromHand(Card card) {
        this.getChildren().remove(getCardView(card));
    }

    private CardView getCardView(Card card) {
        for (Node node : this.getChildren()) {
            CardView cardView = (CardView) node;
            if (cardView.getCard() == card) {
                return cardView;
            }
        }

        throw new IllegalArgumentException("Tried to get a CardView that wasn't in HandView");
    }
}
