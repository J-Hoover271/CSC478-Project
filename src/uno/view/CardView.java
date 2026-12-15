package uno.view;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.CardValue;

public class CardView extends StackPane {
    Card card;
    Rectangle rectangle;
    Text text;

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

    private void colorRectangle(CardColor cardColor) {
        switch (cardColor) {
            case NONE -> rectangle.setFill(Color.WHITE);
            case RED -> rectangle.setFill(Color.RED);
            case BLUE -> rectangle.setFill(Color.BLUE);
            case GREEN -> rectangle.setFill(Color.GREEN);
            case YELLOW -> rectangle.setFill(Color.YELLOW);
        }
    }

    public void showCard() {
        colorRectangle(card.getColor());
        text.setVisible(true);
    }

    public void hideCard() {
        colorRectangle(CardColor.NONE);
        text.setVisible(false);
    }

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
