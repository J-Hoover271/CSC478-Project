package uno.view;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.CardValue;

/**
 * One card on screen: a white rectangle that shows the card's color and value when face up.
 * Clicking it fires a {@link CardClickedEvent}.
 */
public class CardView extends StackPane {
    Card card;
    Rectangle rectangle;
    Text text;

    /**
     * Creates a face-down view of the given card.
     *
     * @param card the card to show
     */
    CardView(Card card) {
        super();
        this.card = card;

        rectangle = new Rectangle(50, 80);
        rectangle.setStroke(Color.BLACK);
        rectangle.setStrokeWidth(4);
        rectangle.setFill(Color.WHITE);

        text = new Text(card.getValue().getLabel());
        text.setVisible(false);

        this.getChildren().addAll(rectangle, text);
        this.setOnMouseClicked(e -> {
            fireEvent(new CardClickedEvent(card));
        });
    }

    /**
     * Creates a blank card with no card behind it, used as the placeholder on an empty pile.
     */
    CardView() {
        super();
        this.card = null;
        text = null;

        rectangle = new Rectangle(50, 80);
        rectangle.setStroke(Color.BLACK);
        rectangle.setStrokeWidth(4);
        rectangle.setFill(Color.WHITE);

        this.getChildren().addAll(rectangle);
    }

    /**
     * Fills the card with the given color; {@link CardColor#NONE} fills it white. Also used to show
     * the color chosen for a wild on the discard pile.
     *
     * @param cardColor the color to fill the card with
     */
    public void setColor(CardColor cardColor) {
        switch (cardColor) {
            case NONE -> rectangle.setFill(Color.WHITE);
            case RED -> rectangle.setFill(Color.RED);
            case BLUE -> rectangle.setFill(Color.BLUE);
            case GREEN -> rectangle.setFill(Color.GREEN);
            case YELLOW -> rectangle.setFill(Color.YELLOW);
        }
    }

    /**
     * Turns the card face up: fills it with the card's color and shows its value.
     */
    public void showCard() {
        setColor(card.getColor());
        text.setVisible(true);
    }

    /**
     * Turns the card face down: fills it white and hides its value.
     */
    public void hideCard() {
        setColor(CardColor.NONE);
        text.setVisible(false);
    }

    /**
     * Returns the card this view shows.
     *
     * @return the card, or {@code null} for a blank card
     */
    public Card getCard() {
        return card;
    }

    /**
     * Returns whether the card's face is showing. A blank card (no card) is never face up.
     *
     * @return {@code true} if the card's face is showing
     */
    public boolean isFaceUp() {
        return text != null && text.isVisible();
    }

    /**
     * Debug description, e.g. {@code CardView[Red 7, face up]} or {@code CardView[blank]}.
     */
    @Override
    public String toString() {
        if (card == null) {
            return "CardView[blank]";
        }
        return "CardView[" + card + ", " + (isFaceUp() ? "face up" : "face down") + "]";
    }
}
