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

import java.util.ArrayList;

public class CardTable extends Scene {
    private HBox playerHand = new HBox(1);
    private HBox topPlayerHand = new HBox(1);
    private VBox leftPlayerHand = new VBox(1);
    private VBox rightPlayerHand = new VBox(1);
    private Label humanScore = new Label("Score: 0");
    private Label topPlayerScore = new Label("Score: 0");
    private Label leftPlayerScore = new Label("Score: 0");
    private Label rightPlayerScore = new Label("Score: 0");
    private View view;

    private ArrayList<Player> players;
    private Player currentPlayer;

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

    public CardTable(View view, ArrayList<Player> players) {
        this.players = players;
        currentPlayer = players.getFirst(); // not sure about this
        VBox vbox = new VBox(20);
        super(vbox, 1000, 700);

        //Draw Card Deck
        VBox drawPileVBox = buildPileVBox("Draw Pile"); // adds the event automatically
        VBox discardPileVBox = buildPileVBox("Discard Pile");

        //Places both decks next to each other in the center.
        HBox cardPiles = new HBox(70, drawPileVBox, discardPileVBox);
        cardPiles.setAlignment(Pos.CENTER);

        VBox playerArea = buildCenterPlayerArea(playerHand, humanScore, Pos.TOP_CENTER, "You");
        VBox leftOpponentArea = buildSideOpponentArea(leftPlayerHand, leftPlayerScore, Pos.CENTER_LEFT, "Left Opponent");;
        VBox topOpponentArea = buildCenterPlayerArea(topPlayerHand, topPlayerScore, Pos.BOTTOM_CENTER, "Top Opponent");
        VBox rightOpponentArea = buildSideOpponentArea(rightPlayerHand, rightPlayerScore, Pos.CENTER_RIGHT, "Right Opponent");

        BorderPane gameArea = new BorderPane(cardPiles, topOpponentArea, rightOpponentArea, playerArea, leftOpponentArea);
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

    public void setCurrentPlayer(Player current) {
        currentPlayer = current;
    }

    public void newPlayers(int numOpponents) {
        players = new ArrayList<>();
        Player human = new Player("User");
        players.add(human);
        for (int i = 1; i < numOpponents + 1; i++) {
            Player AI = new AIPlayer("Opponent" + i);
            players.add(AI);
        }
        view.getController().onNewGameClick(players);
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

    private VBox buildPileVBox(String name) {
        Rectangle pile = new Rectangle(50, 80);
        pile.setStroke(Color.BLACK);
        pile.setStrokeWidth(4);
        pile.setFill(Color.WHITE);

        if (name == "Draw Pile") {
            pile.setOnMouseClicked(e -> {
                // we don't want to send this event if it isn't
                // the player's turn
                if (currentPlayer.isHuman()) {
                    view.getController().onClickDrawPile();
                }
            });
        }

        Label label = new Label(name);
        label.getStyleClass().add("regular-label");

        VBox vbox = new VBox(10, pile, label);
        vbox.setAlignment(Pos.CENTER);
        return vbox;
    }

    private VBox buildCenterPlayerArea(HBox hand, Label score, Pos position, String playerName) {
        //Opponent 1 Hand
        hand.setAlignment(Pos.CENTER);
        hand.setSpacing(-20);

        //op1 labels
        Label nameLabel = new Label(playerName);
        nameLabel.getStyleClass().add("regular-label");
        score.getStyleClass().add("regular-label");

        VBox labelsVBox = new VBox(5, nameLabel, score);
        labelsVBox.setAlignment(Pos.CENTER);

        //Opponent 1 section.
        VBox playerArea = new VBox(10);
        playerArea.setAlignment(Pos.CENTER);

        if (position == Pos.TOP_CENTER) {
            playerArea.getChildren().addAll(labelsVBox, hand);
        } else {
            playerArea.getChildren().addAll(hand, labelsVBox);
        }

        return playerArea;
    }

    private VBox buildSideOpponentArea(VBox hand, Label score, Pos position, String playerName) {
        // Hand
        hand.setAlignment(Pos.CENTER);
        hand.setSpacing(-40);

        // Labels
        Label nameLabel = new Label(playerName);
        nameLabel.getStyleClass().add("regular-label");
        score.getStyleClass().add("regular-label");

        VBox labelsVBox = new VBox(5, nameLabel, score);
        labelsVBox.setAlignment(Pos.CENTER);

        // section
        VBox playerArea = new VBox(10, hand, labelsVBox);
        playerArea.setSpacing(10);
        playerArea.setAlignment(position);
        return playerArea;
    }
}
