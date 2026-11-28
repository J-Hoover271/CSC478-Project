package uno.app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.scene.control.Label;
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

        VBox myCenterVBox = new VBox();
        myCenterVBox.setAlignment(Pos.CENTER);
        myCenterVBox.getChildren().addAll(scene1Label, myStartButton);
        myCenterVBox.setSpacing(60);
        myCenterVBox.setPadding(new Insets(40));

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

        VBox rightSide = new VBox(15);
        rightSide.setAlignment(Pos.TOP_RIGHT);
        rightSide.getChildren().addAll(myScore, rules);
        headerPane.setLeft(quit);
        headerPane.setCenter(header);
        headerPane.setRight(rightSide);
        BorderPane.setAlignment(rightSide,Pos.TOP_RIGHT);

        HBox playerHand = new HBox(5);
        playerHand.setAlignment(Pos.CENTER);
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

        HBox op1Hand = new HBox(5);
        op1Hand.setAlignment(Pos.CENTER);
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
        drawPile.setStroke(Color.BLACK);
        drawPile.setStrokeWidth(4);
        drawPile.setFill(Color.WHITE);

        Rectangle discardPile = new Rectangle(50, 80);
        Label discard = new Label("Discard Pile");
        discardPile.setStroke(Color.BLACK);
        discardPile.setStrokeWidth(4);
        discardPile.setFill(Color.WHITE);

        HBox cardPiles = new HBox(70);
        cardPiles.setAlignment(Pos.CENTER);
        cardPiles.getChildren().addAll(drawPile, draw, discardPile, discard);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToHeight(true);

        VBox main = new VBox(120);
        main.setAlignment(Pos.CENTER);
        main.getChildren().addAll(op1Section, cardPiles, playerSection);
        game.setCenter(main);




        Scene scene2 = new Scene(game, 1100, 800);


        myStartButton.setOnAction(e -> {
            primaryStage.setScene(scene2);
        });




        primaryStage.setScene(scene1);
        primaryStage.setResizable(false);
        primaryStage.show();

    }

}