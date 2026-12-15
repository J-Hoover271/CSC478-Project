package uno.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import uno.player.AIPlayer;
import uno.player.Player;
import uno.view.PlayerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The game screen: the four seats, the draw and discard piles, a header with Quit and Rules
 * buttons, and the UNO button.
 */
public class CardTable extends Scene {
    private View view;
    PlayerView top;
    PlayerView right;
    PlayerView user;
    PlayerView left;
    DiscardView discardView;

    private List<PlayerView> playerViews;
    private PlayerView currentPlayerView;

    private static final String GAME_RULES = """
        1. 108-card deck, 2 - 4 players, 10 cards dealt per hand.
        
        2. Playing a turn. On your turn, play a card that matches the top card of the discard pile \
        by color or by number/symbol, or play a Wild card. If you can't (or don't want to) play, \
        draw one card: if it can be played you may play it or keep it, otherwise your turn ends.
        
        3. Rounds. A round ends as soon as a player discards their last card. Every other player's remaining \
        cards are given to the winner and counted as points. \
        Rounds continue until a player reaches 500 points.
        
        4. The card values is as follows: Numbered card (0-9): \
        Face value, Draw Two/Skip/Reverse: 20 points each, Wild/Wild Draw Four: 50 points each
        """;

    /**
     * Builds the game screen for the given players.
     *
     * @param view    the view that owns this screen
     * @param players the players, human first; empty seats are left for games with fewer than four
     */
    public CardTable(View view, List<Player> players) {
        VBox vbox = new VBox(20);
        super(vbox, 1000, 700);

        this.view = view;
        this.playerViewsFromPlayers(players);

        discardView = new DiscardView();
        HBox cardPiles = new HBox(70, new DeckView(), discardView);
        cardPiles.setAlignment(Pos.CENTER);

        BorderPane gameArea = new BorderPane(cardPiles, top, right, user, left);

        currentPlayerView = user; // not sure about this

        BorderPane header = buildGameHeader();

        Button unoButton = new Button("UNO");
        unoButton.getStyleClass().add("simple-button");
        unoButton.setOnAction(e -> {
            view.getController().onUnoClick();
        });
        HBox footer = new HBox(unoButton);
        footer.setAlignment(Pos.CENTER);

        vbox.getChildren().addAll(header, gameArea, footer);
        vbox.getStyleClass().add("red-background");
        VBox.setVgrow(header, Priority.NEVER);
        VBox.setVgrow(gameArea, Priority.ALWAYS);
        VBox.setVgrow(footer, Priority.NEVER);
    }

    private void playerViewsFromPlayers(List<Player> players) {
        players = List.copyOf(players);
        user = new PlayerView(players.get(0), PlayerPosition.BOTTOM);
        left = new PlayerView(players.size() > 1 ? players.get(1) : null, PlayerPosition.LEFT);
        top = new PlayerView(players.size() > 2 ? players.get(2) : null, PlayerPosition.TOP);
        right = new PlayerView(players.size() > 3 ? players.get(3) : null, PlayerPosition.RIGHT);

        playerViews = Arrays.asList(user, left, top, right);
    }

    /**
     * Moves the "My Turn!" marker to the given player.
     *
     * @param current the player whose turn it is
     */
    public void setCurrentPlayer(Player current) {
        currentPlayerView.setCurrent(false);
        currentPlayerView = getPlayerView(current);
        currentPlayerView.setCurrent(true);
    }

    /**
     * Clears every hand, ready for the next deal.
     */
    public void newRound() {
        for (PlayerView playerView : playerViews) {
            playerView.getHandView().removeAllCards();
        }
    }

    /**
     * Returns the seat of the given player.
     *
     * @param player a player in this game
     * @return that player's seat
     * @throws IllegalArgumentException if the player is not at this table
     */
    public PlayerView getPlayerView(Player player) {
        for (PlayerView playerView : playerViews) {
            if (playerView.getPlayer() == null) continue;
            if (playerView.getPlayer() == player) return playerView;
        }
        throw new IllegalArgumentException("getPlayerView(Player) must be passed player in playerViews");
    }

    /**
     * Returns the discard pile.
     *
     * @return the discard pile view
     */
    public DiscardView getDiscardView() {
        return discardView;
    }

    /**
     * Debug description of the whole table: every seat with its hand, whose turn it is,
     * and the discard pile, one item per line. Print it with {@code System.out.println(cardTable)}.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("CardTable[\n");
        for (PlayerView playerView : playerViews) {
            sb.append("  ").append(playerView).append('\n');
        }
        String current = currentPlayerView == null || currentPlayerView.getPlayer() == null
                ? "none"
                : currentPlayerView.getPlayer().getName();
        sb.append("  current turn: ").append(current).append('\n');
        sb.append("  ").append(discardView).append('\n');
        return sb.append(']').toString();
    }

    private Button buildQuitButton() {
        Button quitButton = new Button("Quit");
        quitButton.getStyleClass().add("simple-button");
        quitButton.setOnAction(e -> {
            view.getController().onQuitFromGame();
        });
        return quitButton;
    }

    private Alert buildRulesAlert() {
        Alert rulesInfo = new Alert(Alert.AlertType.INFORMATION);
        rulesInfo.setTitle("Rules");
        rulesInfo.setHeaderText("The Rules to UNO");

        rulesInfo.setContentText(GAME_RULES);

        rulesInfo.showAndWait();
        return rulesInfo;
    }

    // Requirement 7.2.0: a Rules button displays the rules.
    private Button buildRulesButton() {
        //hardcode the button to only have the rules functionable when its currently the users turn.
        //Need to create event handler for controller to pause the game when rules button is clicked??
        Button rulesButton = new Button("Rules");
        rulesButton.getStyleClass().add("simple-button");
        rulesButton.setOnAction(e -> {
            Alert rulesInfo = buildRulesAlert();
        });
        return rulesButton;
    }

    private BorderPane buildGameHeader() {
        BorderPane headerPane = new BorderPane();
        headerPane.setPadding(new Insets(10));
        headerPane.setLeft(buildQuitButton());
        Label header = view.buildUnoLabel();
        headerPane.setCenter(header);
        headerPane.setRight(buildGameHeaderRight());
        // headerPane.maxHeight(20);
        return headerPane;
    }

    private VBox buildGameHeaderRight() {
        VBox rightSide = new VBox(10, buildRulesButton());
        rightSide.setAlignment(Pos.TOP_RIGHT);
        BorderPane.setAlignment(rightSide, Pos.TOP_RIGHT);
        return rightSide;
    }
}
