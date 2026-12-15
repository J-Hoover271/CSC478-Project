package uno.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import uno.cards.Card;
import uno.player.Player;
import uno.view.PlayerPosition;

public class PlayerView extends VBox {
    HandView handView;
    Label nameLabel;
    Label score;
    PlayerPosition position;
    Player player;

    // player may be null
    PlayerView(Player player, PlayerPosition position) {
        this.player = player;
        this.position = position;
        super(10);
        this.setAlignment(Pos.CENTER);

        if (position == PlayerPosition.RIGHT || position == PlayerPosition.LEFT) {
            VBox hand = new VBox();
            hand.setAlignment(Pos.CENTER);
            hand.setSpacing(-40);
            handView = new HandView(new VBox());
        } else {
            HBox hand = new HBox();
            handView = new HandView(new HBox());
            hand.setAlignment(Pos.CENTER);
            hand.setSpacing(-20);
        }

        //op1 labels
        score = new Label("Score: 0");
        nameLabel = new Label(player.getName());
        nameLabel.getStyleClass().add("regular-label");
        score.getStyleClass().add("regular-label");

        VBox labelsVBox = new VBox(5, nameLabel, score);
        labelsVBox.setAlignment(Pos.CENTER);



        if (position == PlayerPosition.TOP || position == PlayerPosition.RIGHT) {
            this.getChildren().addAll(labelsVBox, handView);
        } else {
            this.getChildren().addAll(handView, labelsVBox);
        }


    }

    public void updateScore(int score) {
        this.score.setText("Score: " + score);
    }

    public HandView getHandView() {
        return handView;
    }

    public Player getPlayer() {
        return player;
    }
}
