package uno.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import uno.cards.Card;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class HandView extends Region {
    private final Pane layout;

    HandView(Pane layout) {
        this.layout = layout;

        if (layout instanceof HBox hbox) {
            hbox.setAlignment(Pos.CENTER);
            hbox.setSpacing(-20);
        } else if (layout instanceof VBox vbox) {
            vbox.setAlignment(Pos.CENTER);
            vbox.setSpacing(-40);
        }

        getChildren().add(layout);
    }

    @Override
    protected void layoutChildren() {
        layout.resizeRelocate(0, 0, getWidth(), getHeight());
    }

    public void addCardToHand(Card card, boolean visible) {
        CardView cardView = new CardView(card);
        if (visible) cardView.showCard();
        layout.getChildren().add(cardView);
    }

    public CardView removeCardFromHand(Card card) {
        CardView cardView = getCardView(card);
        layout.getChildren().remove(cardView);
        return cardView;
    }

    public void removeAllCards() {
        layout.getChildren().clear();
    }

    private CardView getCardView(Card card) {
        for (Node node : layout.getChildren()) {
            CardView cardView = (CardView) node;
            if (cardView.getCard() == card) {
                return cardView;
            }
        }

        throw new IllegalArgumentException("Tried to get a CardView that wasn't in HandView");
    }

    /**
     * Returns the card views in this hand, in display order (read-only snapshot).
     *
     * @return the card views in this hand
     */
    public List<CardView> getCardViews() {
        List<CardView> cardViews = new ArrayList<>();
        for (Node node : layout.getChildren()) {
            if (node instanceof CardView cardView) {
                cardViews.add(cardView);
            }
        }
        return List.copyOf(cardViews);
    }

    /**
     * Debug description, e.g. {@code HandView[2 cards: Red 7 (up), Blue Skip (up)]}.
     */
    @Override
    public String toString() {
        List<CardView> cardViews = getCardViews();
        StringJoiner cards = new StringJoiner(", ");
        for (CardView cardView : cardViews) {
            cards.add(cardView.getCard() + (cardView.isFaceUp() ? " (up)" : " (down)"));
        }
        return "HandView[" + cardViews.size() + (cardViews.size() == 1 ? " card" : " cards")
                + (cardViews.isEmpty() ? "" : ": " + cards) + "]";
    }
}
