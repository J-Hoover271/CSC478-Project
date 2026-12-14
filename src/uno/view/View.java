package uno.view;

import javafx.scene.Scene;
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
    private MainMenu mainMenu = new MainMenu(this);
    private CardTable cardTable;
    private ViewListener controller;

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
        showScene(mainMenu);
    }


    public ViewListener getController() {
        return controller;
    }

    private void loadStylesheet(Scene scene) {
        String css = getClass().getResource("styles.css").toExternalForm();
        scene.getStylesheets().add(css);
    }

    public Label buildUnoLabel() {
        Label unoLabel = new Label("UNO");
        unoLabel.getStyleClass().add("uno-label");
        return unoLabel;
    }

    private void showScene(Scene scene) {
        loadStylesheet(scene);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ---------------------------------------
    // ControllerListener methods
    // ---------------------------------------
    @Override
    public void showMainMenu() {
        showScene(mainMenu);
    }

    @Override
    public void showNewRoundState() {

    }

    @Override
    public void hideRoundOver() {

    }

    @Override
    public void showNewGameState(ArrayList<Player> players) {
        cardTable = new CardTable(this, players);
        showScene(cardTable);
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
            topPlayerHand.getChildren().add(addOp1Card);

        } else if (players.size() > 2 && player == players.get(2)) {
            Rectangle addOp2Card = new Rectangle(50, 80);
            addOp2Card.setStroke(Color.BLACK);
            addOp2Card.setStrokeWidth(4);
            addOp2Card.setFill(Color.WHITE);
            leftPlayerHand.getChildren().add(addOp2Card);

        } else if (players.size() > 3 && player == players.get(3)) {
            Rectangle addOp3Card = new Rectangle(50, 80);
            addOp3Card.setStroke(Color.BLACK);
            addOp3Card.setStrokeWidth(4);
            addOp3Card.setFill(Color.WHITE);
            rightPlayerHand.getChildren().add(addOp3Card);
        }
    }

    @Override
    public void updateTurn(Player current) {
        cardTable.setCurrentPlayer(current);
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
            topPlayerScore.setText("Score = " + newScore);

        } else if (players.size() > 2 && player == players.get(2)) {
            leftPlayerScore.setText("Score = " + newScore);

        } else if (players.size() > 3 && player == players.get(3)) {
            rightPlayerScore.setText("Score = " + newScore);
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
