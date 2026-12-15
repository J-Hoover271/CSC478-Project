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

/**
 * The cards in one player's hand, laid out in a row (top and bottom seats) or a column
 * (left and right seats) with the cards overlapping.
 */
public class HandView extends Region {
    private final Pane layout;

    /**
     * Creates a hand that lays its cards out in the given pane.
     *
     * @param layout an {@link HBox} for a row of cards or a {@link VBox} for a column
     */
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

    /**
     * Stretches the card layout to fill this region.
     */
    @Override
    protected void layoutChildren() {
        layout.resizeRelocate(0, 0, getWidth(), getHeight());
    }

    /**
     * Adds a card to the end of the hand.
     *
     * @param card    the card to add
     * @param visible {@code true} to show it face up (the human's cards), {@code false} for face down
     */
    public void addCardToHand(Card card, boolean visible) {
        CardView cardView = new CardView(card);
        if (visible) cardView.showCard();
        layout.getChildren().add(cardView);
    }

    /**
     * Removes a card from the hand.
     *
     * @param card the card to remove
     * @return the card view that was removed
     * @throws IllegalArgumentException if the card is not in this hand
     */
    public CardView removeCardFromHand(Card card) {
        CardView cardView = getCardView(card);
        layout.getChildren().remove(cardView);
        return cardView;
    }

    /**
     * Removes every card from the hand, e.g. at the start of a new round.
     */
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
