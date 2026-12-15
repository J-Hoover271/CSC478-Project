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

    public void fireCardClick(Card card) {
        controller.onClickCard(card);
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
            //Tells the controller when the user selects a card.
            playerHand.getChildren().add(displayCard);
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
