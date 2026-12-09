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
import java.util.Optional;


public class main extends Application {

    public static void main1(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

        //scene 1 start-up screen
        Label scene1Label = new Label("UNO");
        scene1Label.setStyle("-fx-text-fill: #B89B5E; -fx-font-size: 30px; -fx-font-weight: bold;");
        StackPane myStackPane = new StackPane();
        myStackPane.getChildren().add(scene1Label);
        StackPane.setAlignment(scene1Label, Pos.CENTER);

        Button myStartButton = new Button("Start");
        myStartButton.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");

        ComboBox<Integer> numOfOpponents = new ComboBox<>();
        numOfOpponents.getItems().addAll(1, 2, 3);
        numOfOpponents.setValue(1);
        numOfOpponents.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");


        Label chooseOps = new Label("Select Number of Opponents");
        chooseOps.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;");


        VBox myCenterVBox = new VBox();
        myCenterVBox.setAlignment(Pos.CENTER);
        myCenterVBox.getChildren().addAll(scene1Label, chooseOps, numOfOpponents, myStartButton);
        myCenterVBox.setSpacing(30);
        myCenterVBox.setPadding(new Insets(20));

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #963A3A;");
        root.setCenter(myCenterVBox);

        Scene scene1 = new Scene(root, 500, 500);

        //Scene 2: Game
        BorderPane game = new BorderPane();
        //The type of red used in the actual Uno packaging.
        game.setStyle("-fx-background-color: #963A3A;");

        BorderPane headerPane = new BorderPane();
        game.setTop(headerPane);
        headerPane.setPadding(new Insets(20));

        Button quit = new Button("Quit");
        quit.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        quit.setOnAction(e -> {
            primaryStage.setScene(scene1);

        });

        Label header = new Label("UNO");
        //The type of yellow used in the Uno font.
        header.setStyle("-fx-font-size: 40; -fx-font-weight: bold; -fx-text-fill: #B89B5E; ");


        Label myScore = new Label("SCORE: 0");
        myScore.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");

        Button rules = new Button("Rules");
        rules.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: Black;-fx-background-color: White;");
        rules.setOnAction(e -> {
            Alert rulesInfo = new Alert(Alert.AlertType.INFORMATION);
            rulesInfo.setTitle("Rules");
            rulesInfo.setHeaderText("The Rules to UNO");

            rulesInfo.setContentText(
                    "1. 108-card deck, 2 - 4 players, 10 cards dealt per hand.\n\n" +
                            "2. If a player can’t play a card, they must draw until they pick up a card that they can play.\n\n" +
                            "3. Once a player discards their last card, the round ends, all other players give their remaining cards to the winner, which are then counted.\n\n" +
                            "4. Game ends once a player reaches 500 points. \n\n" +
                            "5. The values of cards is as follows: Numbered card (0-9): Face value, Draw Two/Skip/Revers: 20 points each, Wild/Wild Draw Four: 50 points each"
            );

            rulesInfo.showAndWait();


        });

        VBox rightSide = new VBox(15);
        rightSide.setAlignment(Pos.TOP_RIGHT);
        rightSide.getChildren().addAll(myScore, rules);
        headerPane.setLeft(quit);
        headerPane.setCenter(header);
        headerPane.setRight(rightSide);
        BorderPane.setAlignment(rightSide,Pos.TOP_RIGHT);

        HBox playerHand = new HBox(1);
        playerHand.setAlignment(Pos.CENTER);
        playerHand.setSpacing(-20);
        Label myHand = new Label("Your Hand");
        myHand.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        for (int i = 0; i < 10; i++) {
            Rectangle playerCard = new Rectangle(50, 80);
            playerCard.setStroke(Color.BLACK);
            playerCard.setStrokeWidth(4);
            playerCard.setFill(Color.WHITE);
            playerHand.getChildren().add(playerCard);
        }

        VBox playerSection = new VBox(20);
        playerSection.setAlignment(Pos.CENTER);
        playerSection.getChildren().addAll(playerHand, myHand);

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

        Rectangle drawPile = new Rectangle(50, 80);
        Label draw = new Label("Draw Pile");
        draw.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        drawPile.setStroke(Color.BLACK);
        drawPile.setStrokeWidth(4);
        drawPile.setFill(Color.WHITE);

        VBox drawCards = new VBox(10);
        drawCards.setAlignment(Pos.CENTER);
        drawCards.getChildren().addAll(drawPile, draw);

        Rectangle discardPile = new Rectangle(50, 80);
        Label discard = new Label("Discard Pile");
        discard.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        discardPile.setStroke(Color.BLACK);
        discardPile.setStrokeWidth(4);
        discardPile.setFill(Color.WHITE);

        VBox discardCard = new VBox(10);
        discardCard.setAlignment(Pos.CENTER);
        discardCard.getChildren().addAll(discardPile, discard);

        HBox cardPiles = new HBox(70);
        cardPiles.setAlignment(Pos.CENTER);
        cardPiles.getChildren().addAll(drawCards, discardCard);

        VBox op2Hand = new VBox(20);
        op2Hand.setAlignment(Pos.CENTER_LEFT);
        op2Hand.setSpacing(-20);
        Label opponent2 = new Label("Opponent 2");
        opponent2.setStyle("\"-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        for (int i = 0; i < 10; i++) {
            Rectangle op2Card = new Rectangle(30, 60);
            op2Card.setStroke(Color.BLACK);
            op2Card.setStrokeWidth(4);
            op2Card.setFill(Color.WHITE);
            op2Hand.getChildren().add(op2Card);
        }

        VBox op3Hand = new VBox(20);
        op3Hand.setAlignment(Pos.CENTER_LEFT);
        op3Hand.setSpacing(-20);
        Label opponent3 = new Label("Opponent 2");
        opponent3.setStyle("\"-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: Black;");
        for (int i = 0; i < 10; i++) {
            Rectangle op3Card = new Rectangle(30, 60);
            op3Card.setStroke(Color.BLACK);
            op3Card.setStrokeWidth(4);
            op3Card.setFill(Color.WHITE);
            op3Hand.getChildren().add(op3Card);
        }


        VBox main = new VBox(120);
        main.setAlignment(Pos.CENTER);
        main.setSpacing(60);
        main.getChildren().addAll(op1Section, cardPiles, playerSection);
        game.setCenter(main);

        GridPane gameGrid = new GridPane();
        gameGrid.setAlignment(Pos.CENTER);



        Scene scene2 = new Scene(game, 1000, 700);


        myStartButton.setOnAction(e -> {
            primaryStage.setScene(scene2);
        });




        primaryStage.setScene(scene1);
        primaryStage.setResizable(false);
        primaryStage.show();

    }

}