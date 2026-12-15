package uno.view;

import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import uno.cards.Card;

public class HandView {
    Pane hand;

    HandView(HBox hbox) {
        this.hand = hbox;
    }

    HandView(VBox vbox) {
        this.hand = vbox;
    }

    public void addCardToHand(Card card) {
        hand.getChildren().add(new CardView(card));
    }

    public void removeCardFromHand(Card card) {
        hand.getChildren().remove(getCardView(card));
    }

    private CardView getCardView(Card card) {
        for (Node node : hand.getChildren()) {
            CardView cardView = (CardView) node;
            if (cardView.getCard() == card) {
                return cardView;
            }
        }

        throw new IllegalArgumentException("Tried to get a CardView that wasn't in HandView");
    }
}
