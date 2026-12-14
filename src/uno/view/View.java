package uno.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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
import java.util.List;

public class View implements ControllerListener {

    private Stage primaryStage;
    private Scene scene1;
    private Scene scene2;
    private HBox playerHand;
    private HBox op1Hand;
    private VBox op2Hand;
    private VBox op3Hand;
    private ArrayList<Player> players;
    private Label Score;
    private Label op1Score;
    private Label op2Score;
    private Label op3Score;
    private Rectangle drawPile;


    private final List<uno.view.ViewListener> viewListeners = new ArrayList<>();

    /**
     * Registers a listener to be told about changes.
     *
     * @param viewListener the listener to add
     */
    public void addListener(uno.view.ViewListener viewListener) {
        viewListeners.add(viewListener);
    }

    /**
     * Stops notifying a listener.
     *
     * @param viewListener the listener to remove
     */
    public void removeListener(uno.view.ViewListener viewListener) {
        viewListeners.remove(viewListener);
    }

    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        scene1 = createScene1();
        scene2 = createScene2();

        //temp set to scene 2 for testing;
        primaryStage.setScene(scene2);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    //scene 1
    public Scene createScene1() {
        Label scene1Label = new Label("UNO");
        scene1Label.setStyle("-fx-text-fill: #B89B5E; -fx-font-size: 30px; -fx-font-weight: bold;");
        StackPane myStackPane = new StackPane();
        myStackPane.getChildren().add(scene1Label);
        myStackPane.setAlignment(Pos.CENTER);

        Label chooseOps = new Label("Select Number of Opponents");
        chooseOps.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;");

        ComboBox<Integer> numOfOpponents = new ComboBox<>();
        numOfOpponents.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        numOfOpponents.getItems().addAll(1, 2, 3);
        numOfOpponents.setValue(1);

        //Start Button
        Button myStartButton = new Button("Start");
        myStartButton.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        myStartButton.setOnAction(e -> {
            players = new ArrayList<>();
            Player human = new Player("User");
            players.add(human);
            int opponentSelection = numOfOpponents.getValue();
            for (int i = 0; i < opponentSelection; i++) {
                Player AI = new AIPlayer("Opponent" + (i + 1));
                players.add(AI);
            }
            for (uno.view.ViewListener start : viewListeners) {
                start.onNewGameClick(players);
            }
            System.out.println(players.size());
            System.out.println("button clicked");
        });

        VBox myCenterVBox = new VBox();
        myCenterVBox.setAlignment(Pos.CENTER);
        myCenterVBox.getChildren().addAll(scene1Label, chooseOps, numOfOpponents, myStartButton);
        myCenterVBox.setSpacing(30);
        myCenterVBox.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #963A3A;");
        root.setCenter(myCenterVBox);

        scene1 = new Scene(root, 500, 500);
        primaryStage.setScene(scene1);
        return scene1;
    }

    //Shows scene 1 if called.
    public void showScene1() {

        primaryStage.setScene(scene1);
    }

    //scene2
    public Scene createScene2() {

        BorderPane game = new BorderPane();
        game.setStyle("-fx-background-color: #963A3A;");

        BorderPane headerPane = new BorderPane();
        game.setTop(headerPane);
        headerPane.setPadding(new Insets(10));

        Button quit = new Button("Quit");
        quit.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        quit.setOnAction(e -> {
            for (uno.view.ViewListener quitButton : viewListeners) {
                quitButton.onQuitFromGame();

            }
        });

        Label header = new Label("UNO");
        header.setStyle("-fx-font-size: 40; -fx-font-weight: bold; -fx-text-fill: #B89B5E; ");

        //Player (user) score
        Score = new Label("Score: = 0");
        Score.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");


        //hardcode the button to only have the rules functionable when its currently the users turn.
        //Need to create event handler for controller to pause the game when rules button is clicked??
        Button rules = new Button("Rules");
        rules.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        rules.setOnAction(e -> {
            Alert rulesInfo = new Alert(Alert.AlertType.INFORMATION);
            rulesInfo.setTitle("Rules");
            rulesInfo.setHeaderText("The Rules to UNO");

            rulesInfo.setContentText(
                    "1. 108-card deck, 2 - 4 players, 10 cards dealt per hand.\n\n" +
                            "2. Playing a turn. On your turn, play a card that matches the top card of the discard pile " +
                            "by color or by number/symbol, or play a Wild card. If you can't (or don't want to) play, " +
                            "draw one card: if it can be played you may play it or keep it, " +
                            "otherwise your turn ends.\n\n" +
                            "3. Rounds. A round ends as soon as a player discards their last card. Every other player's remaining " +
                            "cards are given to the winner and counted as points. " +
                            "Rounds continue until a player reaches 500 points.\n\n" +
                            "4. The card values is as follows: Numbered card (0-9): Face value, Draw Two/Skip/Reverse: 20 points each, Wild/Wild Draw Four: 50 points each"
            );

            rulesInfo.showAndWait();

        });

        VBox rightSide = new VBox(10);
        rightSide.setAlignment(Pos.TOP_RIGHT);
        rightSide.getChildren().addAll(Score, rules);
        headerPane.setLeft(quit);
        headerPane.setCenter(header);
        headerPane.setRight(rightSide);
        BorderPane.setAlignment(rightSide, Pos.TOP_RIGHT);

        //Player Hand (user)
        playerHand = new HBox(1);
        playerHand.setAlignment(Pos.CENTER);
        playerHand.setSpacing(-20);

        Label myHand = new Label("Your Hand");
        myHand.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");

        Button uno = new Button("UNO");
        uno.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        uno.setOnAction(e -> {
            for (uno.view.ViewListener playerUNO : viewListeners) {
                playerUNO.onUnoClick();
            }
        });

        VBox playerSection = new VBox(10);
        playerSection.setAlignment(Pos.CENTER);
        playerSection.getChildren().addAll(playerHand, myHand, uno);

        //Opponent 1 Hand
        op1Hand = new HBox(1);
        op1Hand.setAlignment(Pos.CENTER);
        op1Hand.setSpacing(-20);

        //op1 labels
        VBox op1Labels = new VBox(5);
        op1Labels.setAlignment(Pos.CENTER);
        Label opponent1 = new Label("Opponent 1");
        opponent1.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        op1Score = new Label("SCORE: 0");
        op1Score.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: Black;");
        op1Labels.getChildren().addAll(opponent1, op1Score);

        //Opponent 1 section.
        VBox op1Section = new VBox(10);
        op1Section.setAlignment(Pos.CENTER);
        op1Section.getChildren().addAll(op1Labels, op1Hand);

        //Draw Card Deck
        drawPile = new Rectangle(50, 80);
        Label draw = new Label("Draw Pile");
        draw.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        drawPile.setStroke(Color.BLACK);
        drawPile.setStrokeWidth(4);
        drawPile.setFill(Color.WHITE);
        drawPile.setOnMouseClicked(e -> {
            for (uno.view.ViewListener drawCard : viewListeners) {
                drawCard.onClickDrawPile();
            }
        });

        VBox drawCards = new VBox(10);
        drawCards.setAlignment(Pos.CENTER);
        drawCards.getChildren().addAll(drawPile, draw);

        //Discard Pile Deck
        Rectangle discardPile = new Rectangle(50, 80);
        Label discard = new Label("Discard Pile");
        discard.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        discardPile.setStroke(Color.BLACK);
        discardPile.setStrokeWidth(4);
        discardPile.setFill(Color.WHITE);

        VBox discardCard = new VBox(10);
        discardCard.setAlignment(Pos.CENTER);
        discardCard.getChildren().addAll(discardPile, discard);

        //Places both decks next to each other in the center.
        HBox cardPiles = new HBox(70);
        cardPiles.setAlignment(Pos.CENTER);
        cardPiles.getChildren().addAll(drawCards, discardCard);

        //Opponent 2 Hand
        op2Hand = new VBox(1);
        op2Hand.setAlignment(Pos.CENTER);
        op2Hand.setSpacing(-40);

        //op2 Labels
        VBox op2Labels = new VBox(5);
        op2Labels.setAlignment(Pos.CENTER);
        Label opponent2 = new Label("Opponent 2");
        opponent2.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        op2Score = new Label("Score: 0");
        op2Score.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: Black;");
        op2Labels.getChildren().addAll(opponent2, op2Score);

        //opponent 2 section
        VBox op2Section = new VBox(10);
        op2Section.setSpacing(10);
        op2Section.setAlignment(Pos.CENTER_LEFT);
        op2Section.getChildren().addAll(op2Hand, op2Labels);

        //Opponent 3 Hand
        op3Hand = new VBox(1);
        op3Hand.setAlignment(Pos.CENTER);
        op3Hand.setSpacing(-40);

        //op3 Labels
        VBox op3Labels = new VBox(5);
        op3Labels.setAlignment(Pos.CENTER);
        Label opponent3 = new Label("Opponent 3");
        opponent3.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        op3Score = new Label("Score: 0");
        op3Score.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: Black;");
        op3Labels.getChildren().addAll(opponent3, op3Score);

        //opponent 3 section
        VBox op3Section = new VBox(10);
        op3Section.setSpacing(10);
        op3Section.setAlignment(Pos.CENTER_RIGHT);
        op3Section.getChildren().addAll(op3Hand, op3Labels);


        VBox main = new VBox(120);
        main.setAlignment(Pos.CENTER);
        main.setSpacing(60);
        main.getChildren().addAll(op1Section, cardPiles, playerSection);

        game.setCenter(main);
        game.setLeft(op2Section);
        game.setRight(op3Section);

        scene2 = new Scene(game, 1000, 700);
        primaryStage.setScene(scene2);
        return scene2;
    }

    //Shows scene 2 if called.
    public void showScene2() {

        primaryStage.setScene(scene2);
    }

    @Override
    public void showMainMenu() {

    }

    @Override
    public void showNewRoundState() {

    }

    @Override
    public void hideRoundOver() {

    }

    @Override
    public void showNewGameState() {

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
                for (ViewListener clickCard : viewListeners) {
                    clickCard.onClickCard(card);
                }
            });
            //displays a card in the appropriate opponents hand.
        } else if (players.size() > 1 && player == players.get(1)) {
            Rectangle addOp1Card = new Rectangle(50, 80);
            addOp1Card.setStroke(Color.BLACK);
            addOp1Card.setStrokeWidth(4);
            addOp1Card.setFill(Color.WHITE);
            op1Hand.getChildren().add(addOp1Card);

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

    //Enables and disables the players hand depending on if it's their turn or not.
    //This means the player loses the card and draw click function until it's their turn.
    @Override
    public void updateTurn(Player current) {

        if (current == players.get(0)) {
            playerHand.setDisable(false);
            drawPile.setDisable(false);

        } else {

            playerHand.setDisable(true);
            drawPile.setDisable(true);
        }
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
            Score.setText("Score = " + newScore);

        } else if (players.size() > 1 && player == players.get(1)) {
            op1Score.setText("Score = " + newScore);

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
