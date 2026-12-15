package uno.view;

public class DiscardView extends PileView {
    CardView topCard;

    DiscardView() {
        super("Discard Pile");
    }

    public void setTopCard(CardView cardView) {
        cardView.showCard();
        topCard = cardView;
    }
}
