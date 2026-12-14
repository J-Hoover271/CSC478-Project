package uno.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.CardValue;
import uno.controller.ControllerListener;
import uno.player.AIPlayer;
import uno.player.Player;
import java.util.ArrayList;

public class View implements ControllerListener {

    private Stage primaryStage;

    // related to mainMenuScene
    private Scene mainMenuScene;

    // related to gameScene
    private Scene gameScene;
    private HBox playerHand;
    private HBox leftOpponentHand;
    private VBox op2Hand;
    private VBox op3Hand;
    private ArrayList<Player> players;
    private Player currentPlayer;
    private Label humanScore;
    private Label leftOpponentScore;
    private Label op2Score;
    private Label op3Score;

    private ViewListener controller;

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
     * Registers a listener to be told about changes.
     *
     * @param viewListener the listener to add
     */
    public void addListener(uno.view.ViewListener viewListener) {
        controller = viewListener;
    }

    /**
     * Stops notifying a listener.
     *
     * @param viewListener the listener to remove
     */
    public void removeListener(uno.view.ViewListener viewListener) {
        controller = null;
    }

    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        mainMenuScene = buildMainMenu();
        loadStylesheet(mainMenuScene);
        gameScene = createGameScene();
        loadStylesheet(gameScene);
        setSceneMainMenu();
    }

    private void loadStylesheet(Scene scene) {
        String css = getClass().getResource("styles.css").toExternalForm();
        scene.getStylesheets().add(css);
    }

    private Label buildUnoLabel() {
        Label unoLabel = new Label("UNO");
        unoLabel.getStyleClass().add("uno-label");
        return unoLabel;
    }

    private ComboBox<Integer> buildNumOpponentsComboBox() {
        ComboBox<Integer> comboBox = new ComboBox<>();
        comboBox.getStyleClass().add("simple-button");
        comboBox.getItems().addAll(1, 2, 3);
        comboBox.setValue(1);
        return comboBox;
    }

    private Label buildSelectOpponentsLabel() {
        Label label = new Label("Select Number of Opponents");
        label.getStyleClass().add("select-opponents-label");
        return label;
    }

    private Button buildStartButton(ComboBox<Integer> comboBox) {
        Button button = new Button("Start");
        button.getStyleClass().add("simple-button");

        button.setOnAction(e -> {
            players = new ArrayList<>();
            Player human = new Player("User");
            players.add(human);
            int numOpponents = comboBox.getValue();
            for (int i = 1; i < numOpponents + 1; i++) {
                Player AI = new AIPlayer("Opponent" + i);
                players.add(AI);
            }

            controller.onNewGameClick(players);
        });

        return button;
    }

    private Scene buildMainMenu() {
        ComboBox<Integer> numOpponentsComboBox = buildNumOpponentsComboBox();
        Button startButton = buildStartButton(numOpponentsComboBox);

        VBox root = new VBox(30, buildUnoLabel(), buildSelectOpponentsLabel(), numOpponentsComboBox, startButton);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("red-background");

        return new Scene(root, 500, 500);
    }

    private void setSceneMainMenu() {
        primaryStage.setScene(mainMenuScene);
        // primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void setSceneGame() {
        primaryStage.setScene(gameScene);
        primaryStage.show();
    }

    private Button buildQuitButton() {
        Button quitButton = new Button("Quit");
        quitButton.getStyleClass().add("simple-button");
        quitButton.setOnAction(e -> {
            controller.onQuitFromGame();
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
        Label header = buildUnoLabel();
        headerPane.setCenter(header);
        headerPane.setRight(buildGameHeaderRight());
        // headerPane.maxHeight(20);
        return headerPane;
    }

    private VBox buildGameHeaderRight() {
        VBox rightSide = new VBox(10, humanScore, buildRulesButton());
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
                    controller.onClickDrawPile();
                }
            });
        }

        Label label = new Label(name);
        label.getStyleClass().add("regular-label");

        VBox vbox = new VBox(10, pile, label);
        vbox.setAlignment(Pos.CENTER);
        return vbox;
    }

    private VBox buildHumanArea() {
        humanScore = new Label("Score: = 0");
        humanScore.getStyleClass().add("regular-label");

        //Player Hand (user)
        playerHand = new HBox(1);
        playerHand.setAlignment(Pos.CENTER);
        playerHand.setSpacing(-20);

        Label myHand = new Label("Your Hand");
        myHand.getStyleClass().add("regular-label");

        Button unoButton = new Button("UNO");
        unoButton.getStyleClass().add("simple-button");
        unoButton.setOnAction(e -> {
            controller.onUnoClick();
        });

        VBox playerSection = new VBox(10);
        playerSection.setAlignment(Pos.CENTER);
        playerSection.getChildren().addAll(playerHand, myHand, unoButton);
        return playerSection;
    }

    private VBox buildLeftOpponentArea() {
        //Opponent 1 Hand
        leftOpponentHand = new HBox(1);
        leftOpponentHand.setAlignment(Pos.CENTER);
        leftOpponentHand.setSpacing(-20);

        //op1 labels
        Label opponent1 = new Label("Opponent 1");
        opponent1.getStyleClass().add("regular-label");
        leftOpponentScore = new Label("SCORE: 0");
        leftOpponentScore.getStyleClass().add("regular-label");
        VBox leftOpponentLabels = new VBox(5, opponent1,leftOpponentScore);
        leftOpponentLabels.setAlignment(Pos.CENTER);

        //Opponent 1 section.
        VBox op1Section = new VBox(10);
        op1Section.setAlignment(Pos.CENTER);
        op1Section.getChildren().addAll(leftOpponentLabels, leftOpponentHand);
        return op1Section;
    }

    private VBox buildTopOpponentArea() {
        //Opponent 2 Hand
        op2Hand = new VBox(1);
        op2Hand.setAlignment(Pos.CENTER);
        op2Hand.setSpacing(-40);

        //op2 Labels
        VBox op2Labels = new VBox(5);
        op2Labels.setAlignment(Pos.CENTER);
        Label opponent2 = new Label("Opponent 2");
        opponent2.getStyleClass().add("regular-label");
        op2Score = new Label("Score: 0");
        op2Score.getStyleClass().add("regular-label");
        op2Labels.getChildren().addAll(opponent2, op2Score);

        //opponent 2 section
        VBox op2Section = new VBox(10);
        op2Section.setSpacing(10);
        op2Section.setAlignment(Pos.CENTER_LEFT);
        op2Section.getChildren().addAll(op2Hand, op2Labels);
        return op2Section;
    }

    private VBox buildRightOpponentArea() {
        //Opponent 3 Hand
        op3Hand = new VBox(1);
        op3Hand.setAlignment(Pos.CENTER);
        op3Hand.setSpacing(-40);

        //op3 Labels
        VBox op3Labels = new VBox(5);
        op3Labels.setAlignment(Pos.CENTER);
        Label opponent3 = new Label("Opponent 3");
        opponent3.getStyleClass().add("regular-label");
        op3Score = new Label("Score: 0");
        op3Score.getStyleClass().add("regular-label");
        op3Labels.getChildren().addAll(opponent3, op3Score);

        //opponent 3 section
        VBox op3Section = new VBox(10);
        op3Section.setSpacing(10);
        op3Section.setAlignment(Pos.CENTER_RIGHT);
        op3Section.getChildren().addAll(op3Hand, op3Labels);
        return op3Section;
    }

    public Scene createGameScene() {
        //Draw Card Deck
        VBox drawPileVBox = buildPileVBox("Draw Pile"); // adds the event automatically
        VBox discardPileVBox = buildPileVBox("Discard Pile");

        //Places both decks next to each other in the center.
        HBox cardPiles = new HBox(70, drawPileVBox, discardPileVBox);
        cardPiles.setAlignment(Pos.CENTER);

        VBox playerArea = buildHumanArea();
        VBox leftOpponentArea = buildLeftOpponentArea();
        VBox topOpponentArea = buildTopOpponentArea();
        VBox rightOpponentArea = buildRightOpponentArea();

        BorderPane gameArea = new BorderPane(cardPiles, leftOpponentArea, rightOpponentArea, playerArea, topOpponentArea);

        BorderPane header = buildGameHeader();
        VBox vbox = new VBox(20, header, gameArea);
        vbox.getStyleClass().add("red-background");
        VBox.setVgrow(header, Priority.NEVER);
        VBox.setVgrow(gameArea, Priority.ALWAYS);
        // vbox.setSpacing(20);
        VBox.setVgrow(header, Priority.NEVER);

        gameScene = new Scene(vbox, 1000, 700);
        return gameScene;
    }

    @Override
    public void showMainMenu() {
        setSceneMainMenu();
    }

    @Override
    public void showNewRoundState() {

    }

    @Override
    public void hideRoundOver() {

    }

    @Override
    public void showNewGameState() {
        setSceneGame();
    }

    @Override
    public void showGameOver(Player winner) {

    }

    @Override
    public void hideGameOver() {

    }

    @Override
    public void showRoundOver(Player winner, int pointsWon) {

    }

    @Override
    public void handToDiscard(Player player, Card card) {

    }

    @Override
    public void showColorPrompt() {

    }

    @Override
    public void showPassPrompt() {

    }

    public void addCardToHand(Player player, Card card) {

        if (player == players.get(0)) {
            Rectangle addPlayerCard = new Rectangle(50, 80);
            addPlayerCard.setStroke(Color.BLACK);
            addPlayerCard.setStrokeWidth(4);

            //retrieves the card's color
            CardColor cardColor = card.getColor();

            //first determines if the players card is wild and then updates the card colors accordingly.
            if (card.isWild()) {
                addPlayerCard.setFill(Color.WHITE);
            } else {
                switch (cardColor) {
                    case RED -> addPlayerCard.setFill(Color.RED);
                    case BLUE -> addPlayerCard.setFill(Color.BLUE);
                    case GREEN -> addPlayerCard.setFill(Color.GREEN);
                    case YELLOW -> addPlayerCard.setFill(Color.YELLOW);
                }
            }

            //retrieves the cards value
            CardValue cardValue = card.getValue();
            String valueText = "";
            switch (cardValue) {
                case ZERO -> valueText = "0";
                case ONE -> valueText = "1";
                case TWO -> valueText = "2";
                case THREE -> valueText = "3";
                case FOUR -> valueText = "4";
                case FIVE -> valueText = "5";
                case SIX -> valueText = "6";
                case SEVEN -> valueText = "7";
                case EIGHT -> valueText = "8";
                case NINE -> valueText = "9";
                case WILD -> valueText = "Wild";
                case SKIP -> valueText = "Skip";
                case DRAW_TWO -> valueText = "+2";
                case WILD_DRAW_FOUR -> valueText = "+4";
                case REVERSE -> valueText = "Rev";
            }

            //allows for the string values to display on the card
            Text displayValue = new Text(valueText);

            //The card with its appropriate properties are shown in the players hand.
            StackPane displayCard = new StackPane();
            displayCard.getChildren().addAll(addPlayerCard, displayValue);


            //Tells the controller when the user selects a card.
            playerHand.getChildren().add(displayCard);
            displayCard.setOnMouseClicked(e -> {
                controller.onClickCard(card);
            });
            //displays a card in the appropriate opponents hand.
        } else if (players.size() > 1 && player == players.get(1)) {
            Rectangle addOp1Card = new Rectangle(50, 80);
            addOp1Card.setStroke(Color.BLACK);
            addOp1Card.setStrokeWidth(4);
            addOp1Card.setFill(Color.WHITE);
            leftOpponentHand.getChildren().add(addOp1Card);

        } else if (players.size() > 2 && player == players.get(2)) {
            Rectangle addOp2Card = new Rectangle(50, 80);
            addOp2Card.setStroke(Color.BLACK);
            addOp2Card.setStrokeWidth(4);
            addOp2Card.setFill(Color.WHITE);
            op2Hand.getChildren().add(addOp2Card);

        } else if (players.size() > 3 && player == players.get(3)) {
            Rectangle addOp3Card = new Rectangle(50, 80);
            addOp3Card.setStroke(Color.BLACK);
            addOp3Card.setStrokeWidth(4);
            addOp3Card.setFill(Color.WHITE);
            op3Hand.getChildren().add(addOp3Card);
        }
    }

    @Override
    public void updateTurn(Player current) {
        currentPlayer = current;
    }

    @Override
    public void hidePassPrompt() {

    }

    @Override
    public void hideColorPrompt() {

    }

    @Override
    public void showChosenColor() {

    }

    //Displays updated player's score depending on who won the round.
    @Override
    public void updateScore(Player player, int newScore) {

        if (player == players.get(0)) {
            humanScore.setText("Score = " + newScore);

        } else if (players.size() > 1 && player == players.get(1)) {
            leftOpponentScore.setText("Score = " + newScore);

        } else if (players.size() > 2 && player == players.get(2)) {
            op2Score.setText("Score = " + newScore);

        } else if (players.size() > 3 && player == players.get(3)) {
            op3Score.setText("Score = " + newScore);
        }
    }


    @Override
    public void showUnoCalled(Player player) {

    }

    @Override
    public void showUnoCaught(Player caught, Player catcher) {

    }

    @Override
    public void showError(String message) {

    }

}
