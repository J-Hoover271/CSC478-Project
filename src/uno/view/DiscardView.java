package uno.view;

import uno.cards.Card;

public class DiscardView extends PileView {
    DiscardView() {
        super("Discard Pile", null);
    }

    public void showTopCard(Card card) {
        setPileImage(CardImages.getFront(card));
    }
}
