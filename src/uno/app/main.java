package uno.app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.geometry.Pos;

import javax.swing.*;
import javax.swing.text.html.Option;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.LongUnaryOperator;

public class main extends Application {
    public static void main1(String[] args) {
        launch(args);
    }

    private Stage primaryStage;
    private Scene scene1;
    private Scene scene2;

    private final List<ViewListener> viewListeners = new ArrayList<>();
    /**
     * Registers a listener to be told about changes.
     *
     * @param listener the listener to add
     */
    public void addListener(ViewListener listener) {
        viewListeners.add(listener);
    }
    /**
     * Stops notifying a listener.
     *
     * @param listener the listener to remove
     */
    public void removeListener(ViewListener listener) {
        viewListeners.remove(listener);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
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
        StackPane.setAlignment(scene1Label, Pos.CENTER);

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
            int opponentSelection = numOfOpponents.getValue();
            for (ViewListener start : viewListeners) {
                start.onGameStart(opponentSelection);
            }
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
        headerPane.setPadding(new Insets(20));

        Button quit = new Button("Quit");
        quit.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        quit.setOnAction(e -> {
            for (ViewListener quitButton : viewListeners) {
                quitButton.onGameQuit();
            }
        });

        Label header = new Label("UNO");
        header.setStyle("-fx-font-size: 40; -fx-font-weight: bold; -fx-text-fill: #B89B5E; ");

        //Need to add scores for opponents
        Label myScore = new Label("SCORE: 0");
        myScore.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");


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

        VBox rightSide = new VBox(15);
        rightSide.setAlignment(Pos.TOP_RIGHT);
        rightSide.getChildren().addAll(myScore, rules);
        headerPane.setLeft(quit);
        headerPane.setCenter(header);
        headerPane.setRight(rightSide);
        BorderPane.setAlignment(rightSide, Pos.TOP_RIGHT);

        //Player Hand (user)
        HBox playerHand = new HBox(1);
        playerHand.setAlignment(Pos.CENTER);
        playerHand.setSpacing(-20);

        Label myHand = new Label("Your Hand");
        myHand.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");

        Button uno = new Button("UNO");
        uno.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        uno.setOnAction(e -> {
            for (ViewListener playerUNO : viewListeners) {
                playerUNO.onUnoClick();
            }
        });


        for (int i = 0; i < 10; i++) {
            Rectangle playerCard = new Rectangle(50, 80);
            playerCard.setStroke(Color.BLACK);
            playerCard.setStrokeWidth(4);
            playerCard.setFill(Color.WHITE);
            playerCard.setOnMouseClicked(e -> {
                for (ViewListener playCard : viewListeners) {
                    playCard.onCardClick();
                }
            });
            playerHand.getChildren().add(playerCard);
        }

        VBox playerSection = new VBox(20);
        playerSection.setAlignment(Pos.CENTER);
        playerSection.getChildren().addAll(playerHand, myHand, uno);

        //Opponent 1 Hand
        HBox op1Hand = new HBox(1);
        op1Hand.setAlignment(Pos.CENTER);
        op1Hand.setSpacing(-20);
        Label opponent1 = new Label("Opponent 1");
        opponent1.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        for (int i = 0; i < 10; i++) {
            Rectangle op1Card = new Rectangle(50, 80);
            op1Card.setStroke(Color.BLACK);
            op1Card.setStrokeWidth(4);
            op1Card.setFill(Color.WHITE);
            op1Hand.getChildren().add(op1Card);
        }

        VBox op1Section = new VBox(20);
        op1Section.setAlignment(Pos.CENTER);
        op1Section.getChildren().addAll(opponent1, op1Hand);


        //Draw Card Deck
        Rectangle drawPile = new Rectangle(50, 80);
        Label draw = new Label("Draw Pile");
        draw.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        drawPile.setStroke(Color.BLACK);
        drawPile.setStrokeWidth(4);
        drawPile.setFill(Color.WHITE);
        drawPile.setOnMouseClicked(e -> {
            for (ViewListener drawCard : viewListeners) {
                drawCard.onDrawClick();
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
        VBox op2Hand = new VBox(1);
        op2Hand.setAlignment(Pos.CENTER);
        op2Hand.setSpacing(-40);
        Label opponent2 = new Label("Opponent 2");
        opponent2.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        for (int i = 0; i < 10; i++) {
            Rectangle op2Card = new Rectangle(50, 80);
            op2Card.setStroke(Color.BLACK);
            op2Card.setStrokeWidth(4);
            op2Card.setFill(Color.WHITE);
            op2Hand.getChildren().add(op2Card);
        }

        VBox op2Section = new VBox(120);
        op2Section.setSpacing(60);
        op2Section.setAlignment(Pos.CENTER_LEFT);
        op2Section.setPadding(new Insets(0, 30, 0, 10));
        op2Section.getChildren().addAll(op2Hand, opponent2);

        //Opponent 3 Hand
        VBox op3Hand = new VBox(1);
        op3Hand.setAlignment(Pos.CENTER);
        op3Hand.setSpacing(-40);
        Label opponent3 = new Label("Opponent 3");
        opponent3.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        opponent3.setAlignment(Pos.CENTER);
        for (int i = 0; i < 10; i++) {
            Rectangle op3Card = new Rectangle(50, 80);
            op3Card.setStroke(Color.BLACK);
            op3Card.setStrokeWidth(4);
            op3Card.setFill(Color.WHITE);
            op3Hand.getChildren().add(op3Card);
        }

        VBox op3Section = new VBox(120);
        op3Section.setSpacing(60);
        op3Section.setAlignment(Pos.CENTER_RIGHT);
        op3Section.setPadding(new Insets(0, 30, 0, 10));
        op3Section.getChildren().addAll(op3Hand, opponent3);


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
}