package uno.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import uno.player.Player;

/**
 * One seat at the table: the player's hand plus their name, score and a "My Turn!" marker.
 * A seat with no player shows "Not playing".
 */
public class PlayerView extends Pane {
    private final Pane layout;
    private final HandView handView;
    private final Label nameLabel;
    private final Label score = new Label("Score: 0");
    private final Label myTurn = new Label("My Turn!");
    private final Player player;
    private final PlayerPosition position;

    /**
     * Creates the seat. Left and right seats lay the hand out vertically; top and bottom, horizontally.
     *
     * @param player   the player in this seat, or {@code null} if the seat is empty
     * @param position where the seat is on the table
     */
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

    /**
     * Shows a new total score for this player.
     *
     * @param score the player's total score
     */
    public void updateScore(int score) {
        this.score.setText("Score: " + score);
    }

    /**
     * Returns the view of this player's hand.
     *
     * @return the hand view
     */
    public HandView getHandView() {
        return handView;
    }

    /**
     * Returns the player in this seat.
     *
     * @return the player, or {@code null} if the seat is empty
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns where this seat is on the table.
     *
     * @return the seat's position
     */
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

    /**
     * Stretches the seat's layout to fill this pane.
     */
    @Override
    protected void layoutChildren() {
        layout.resizeRelocate(0, 0, getWidth(), getHeight());
    }

    /**
     * Shows or hides the "My Turn!" marker.
     *
     * @param current {@code true} if it is this player's turn
     */
    public void setCurrent(boolean current) {
        myTurn.setVisible(current);
    }
}