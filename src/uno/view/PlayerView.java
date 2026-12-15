package uno.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import uno.player.Player;

public class PlayerView extends Pane {
    private final Pane layout;
    private final HandView handView;
    private final Label nameLabel;
    private final Label score = new Label("Score: 0");
    private final Label myTurn = new Label("My Turn!");
    private final Player player;
    private final PlayerPosition position;

    // player may be null
    PlayerView(Player player, PlayerPosition position) {
        this.player = player;
        this.position = position;

        String playerName = player == null ? "Not playing" : player.getName();

        if (position == PlayerPosition.LEFT || position == PlayerPosition.RIGHT) {
            HBox hbox = new HBox(10);
            hbox.setAlignment(Pos.CENTER);
            layout = hbox;
            handView = new HandView(new VBox());
        } else {
            VBox vbox = new VBox(10);
            vbox.setAlignment(Pos.CENTER);
            layout = vbox;
            handView = new HandView(new HBox());
        }

        layout.setMinSize(0, 0);
        layout.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        nameLabel = new Label(playerName);
        nameLabel.getStyleClass().add("regular-label");
        score.getStyleClass().add("regular-label");
        myTurn.getStyleClass().add("regular-label");
        myTurn.setVisible(false);

        VBox labels = new VBox(5, nameLabel, score, myTurn);
        labels.setAlignment(Pos.CENTER);

        if (position == PlayerPosition.TOP || position == PlayerPosition.RIGHT) {
            layout.getChildren().addAll(labels, handView);
        } else {
            layout.getChildren().addAll(handView, labels);
        }

        getChildren().add(layout);

        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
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

    public PlayerPosition getPosition() {
        return position;
    }

    /**
     * Debug description, e.g. {@code PlayerView[BOTTOM, User, Score: 0, HandView[...]]}
     * or {@code PlayerView[TOP, empty seat]}.
     */
    @Override
    public String toString() {
        if (player == null) {
            return "PlayerView[" + position + ", empty seat]";
        }
        return "PlayerView[" + position + ", " + player.getName() + ", " + score.getText() + ", " + handView + "]";
    }

    @Override
    protected void layoutChildren() {
        layout.resizeRelocate(0, 0, getWidth(), getHeight());
    }

    public void setCurrent(boolean current) {
        myTurn.setVisible(current);
    }
}