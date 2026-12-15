package uno.view;

/**
 * The discard pile. It shows the card most recently played (or flipped at the start of a round).
 */
public class DiscardView extends PileView {
    /**
     * Creates the discard pile, labelled "Discard Pile", showing a blank card.
     */
    DiscardView() {
        super("Discard Pile");
    }

    /**
     * Puts a card view on top of the pile, face up, in place of the one shown before.
     *
     * @param newCardView the card view to show on top
     */
    public void setTopCard(CardView newCardView) {
        newCardView.showCard();
        this.getChildren().removeFirst();
        this.getChildren().add(0, newCardView);
    }
}
