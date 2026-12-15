package uno.view;

public class DiscardView extends PileView {


    DiscardView() {
        super("Discard Pile");
    }

    public void setTopCard(CardView newCardView) {
        newCardView.showCard();
        this.getChildren().removeFirst();
        this.getChildren().add(0, newCardView);
    }
}
