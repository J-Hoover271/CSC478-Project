package uno.view;

import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import uno.cards.Card;
import uno.cards.CardColor;
import uno.cards.CardEffectContext;
import uno.controller.Controller;
import uno.controller.ControllerListener;
import uno.player.Player;

import java.util.List;
import java.util.Map;

/**
 * The JavaFX user interface. It switches between the start screen ({@link MainMenu}) and the
 * game screen ({@link CardTable}), and shows the pop-up dialogs. The Controller drives it through
 * {@link ControllerListener}; it reports the user's clicks to its {@link ViewListener}.
 * <p>
 * When {@code DEBUG} is on, it prints the table to the console on every turn.
 */
public class View implements ControllerListener {
    /** Set to false to stop printing the table to the console while the game runs. */
    private static final boolean DEBUG = true;

    private Stage primaryStage;
    private MainMenu mainMenu = new MainMenu(this);
    private CardTable cardTable;
    private ViewListener controller;

    private Alert colorPrompt;
    private Alert gameOverAlert;
    private Alert roundOverAlert;
    private Alert passPromptAlert;

    /**
     * Creates the View with its start screen. Call {@link #start} to show it.
     */
    public View() {
    }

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

    /**
     * Shows the start screen in the given window.
     *
     * @param primaryStage the main window
     */
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        showScene(mainMenu);
    }


    /**
     * Returns the listener told about the user's clicks.
     *
     * @return the controller, or {@code null} if none is registered
     */
    public ViewListener getController() {
        return controller;
    }

    /**
     * Debug description: which screen is showing and, during a game, the whole table.
     */
    @Override
    public String toString() {
        Scene showing = primaryStage == null ? null : primaryStage.getScene();
        if (showing == null) {
            return "View[not started]";
        }
        if (showing == mainMenu) {
            return "View[main menu]";
        }
        return "View[game]\n" + cardTable;
    }

    private void loadStylesheet(Scene scene) {
        String css = getClass().getResource("styles.css").toExternalForm();
        scene.getStylesheets().add(css);
    }

    /**
     * Builds the large "UNO" title used on both screens.
     *
     * @return a new title label
     */
    public Label buildUnoLabel() {
        Label unoLabel = new Label("UNO");
        unoLabel.getStyleClass().add("uno-label");
        return unoLabel;
    }

    // Prints a one-line debug message when DEBUG is on.
    private void debugLog(String message) {
        if (DEBUG) {
            System.out.println("[debug] " + message);
        }
    }

    // Prints a heading followed by the whole table when DEBUG is on.
    private void debugTable(String heading) {
        if (DEBUG && cardTable != null) {
            System.out.println("===== " + heading + " =====");
            System.out.println(cardTable);
        }
    }

    private void showScene(Scene scene) {
        loadStylesheet(scene);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ---------------------------------------
    // ControllerListener methods
    // ---------------------------------------
    /**
     * {@inheritDoc}
     */
    @Override
    public void showMainMenu() {
        showScene(mainMenu);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showNewRoundState() {
        cardTable.newRound();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void hideRoundOver() {
        roundOverAlert.close();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Builds a new {@link CardTable} and passes its card and draw-pile clicks to the controller.
     */
    @Override
    public void showNewGameState(List<Player> players) {
        cardTable = new CardTable(this, players);
        cardTable.addEventHandler(
                ViewEvent.CARD_CLICKED,
                event -> {
                    Card clickedCard = event.getCard();
                    controller.onClickCard(clickedCard);
                    System.out.println("card clicked!");
                }
        );
        cardTable.addEventHandler(
                ViewEvent.DECK_CLICKED,
                event -> {
                    controller.onClickDrawPile();
                }
        );
        showScene(cardTable);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showGameOver(Player winner) {
        gameOverAlert = new Alert(Alert.AlertType.INFORMATION);
        gameOverAlert.setTitle("Game Over");
        gameOverAlert.setContentText(winner.getName() + " won the game!");

        ButtonType quit = new ButtonType("Quit");
        ButtonType newGame = new ButtonType("New Game");

        gameOverAlert.getButtonTypes().setAll(quit, newGame);

        Button quitButton = (Button) gameOverAlert.getDialogPane().lookupButton(quit);
        Button gameButton = (Button) gameOverAlert.getDialogPane().lookupButton(newGame);

        quitButton.addEventFilter(ActionEvent.ACTION, e -> {
            e.consume();
            controller.onQuitFromGameOverMenu();
        });

        gameButton.addEventFilter(ActionEvent.ACTION, e -> {
            e.consume();
            controller.onResetGameClick();
        });

        gameOverAlert.show();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void hideGameOver() {
        gameOverAlert.close();

    }

    /**
     * {@inheritDoc}
     * <p>
     * Waits until the dialog is closed.
     */
    @Override
    public void showRoundOver(Player winner, int pointsWon) {
        roundOverAlert = new Alert(Alert.AlertType.INFORMATION);
        roundOverAlert.setTitle("Round Over");
        roundOverAlert.setContentText(winner.getName() + " won the round! " + "Points Won: " + pointsWon);

        debugLog(winner.getName() + " won the round (+" + pointsWon + " points)");
        debugTable("End of round");

        ButtonType quit = new ButtonType("Quit");
        ButtonType nextRound = new ButtonType("Next Round");

        roundOverAlert.getButtonTypes().setAll(quit, nextRound);

        Button quitButton = (Button) roundOverAlert.getDialogPane().lookupButton(quit);
        Button nextRoundButton = (Button) roundOverAlert.getDialogPane().lookupButton(nextRound);

        quitButton.addEventHandler(ActionEvent.ACTION, e -> {
            controller.onQuitFromNextRoundMenu();
        });

        nextRoundButton.addEventHandler(ActionEvent.ACTION, e -> {
            controller.onNextRoundClick();
        });

        roundOverAlert.showAndWait();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void handToDiscard(Player player, Card card) {
        CardView cardView;
        if (player != null) {
            cardView = cardTable.getPlayerView(player).getHandView().removeCardFromHand(card);
        } else {
            cardView = new CardView(card);
        }
        cardTable.getDiscardView().setTopCard(cardView);
        debugLog((player == null ? "Starting card flipped" : player.getName() + " played") + ": " + card);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showColorPrompt() {
        Map<ButtonType, CardColor> colors = Map.of(
                new ButtonType("Red"), CardColor.RED,
                new ButtonType("Blue"), CardColor.BLUE,
                new ButtonType("Yellow"), CardColor.YELLOW,
                new ButtonType("Green"), CardColor.GREEN
        );

        colorPrompt = new Alert(Alert.AlertType.CONFIRMATION, "Choose a color");
        colorPrompt.setHeaderText("You played a wild card!");
        colorPrompt.getButtonTypes().setAll(colors.keySet());

        colors.forEach((buttonType, color) -> {
            Button button = (Button) colorPrompt.getDialogPane()
                    .lookupButton(buttonType);

            button.setOnAction(e -> controller.onClickChooseColor(color));
        });

        colorPrompt.show();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showPassPrompt(Card drawn) {
        passPromptAlert = new Alert(Alert.AlertType.INFORMATION);
        passPromptAlert.setTitle("Pass or Play");
        passPromptAlert.setContentText("Choose to play card or pass.");

        ButtonType pass = new ButtonType("Pass");

        ButtonType play = new ButtonType("Play");

        passPromptAlert.getButtonTypes().setAll(pass, play);

        Button passButton = (Button) passPromptAlert.getDialogPane().lookupButton(pass);
        Button playButton = (Button) passPromptAlert.getDialogPane().lookupButton(play);

        passButton.addEventFilter(ActionEvent.ACTION, e -> {
            controller.onClickPass();
        });

        playButton.addEventFilter(ActionEvent.ACTION, e -> {
            if (passPromptAlert != null && passPromptAlert.isShowing()) {

                passPromptAlert.close();
            }
            controller.onClickCard(drawn);
        });
        passPromptAlert.show();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void addCardToHand(Player player, Card card) {
        cardTable.getPlayerView(player).getHandView().addCardToHand(card, player.isHuman());
    }

    /**
     * {@inheritDoc}
     * <p>
     * Waits until the dialog is closed.
     */
    @Override
    public void showCardPlayed(Player player, Card card) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, player.getName() + " played a " + card.toString());
        alert.showAndWait();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateTurn(Player current) {
        cardTable.setCurrentPlayer(current);
        debugTable(current.getName() + "'s turn");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void hidePassPrompt() {
        passPromptAlert.close();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void hideColorPrompt() {
        colorPrompt.close();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Also colors the top card of the discard pile.
     */
    @Override
    public void showChosenColor(CardColor color) {
        Alert newColorAlert = new Alert(Alert.AlertType.INFORMATION);
        newColorAlert.setTitle("ColorChosen");
        newColorAlert.setContentText("The new color is: " + color.getLabel() + "!");
        cardTable.getDiscardView().getTopCardView().setColor(color);
        newColorAlert.showAndWait();
    }

    /**
     * {@inheritDoc}
     */
    //Displays updated player's score depending on who won the round.
    @Override
    public void updateScore(Player player, int newScore) {
        cardTable.getPlayerView(player).updateScore(newScore);
    }


    /**
     * {@inheritDoc}
     */
    @Override
    public void showUnoCalled(Player player) {
        Alert unoCalled = new Alert(Alert.AlertType.INFORMATION);
        unoCalled.setTitle("UNO");
        unoCalled.setContentText(player.getName() + " called UNO");
        unoCalled.showAndWait();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showUnoCaught(Player caught, Player catcher) {
        Alert unoCaught = new Alert(Alert.AlertType.INFORMATION);
        unoCaught.setTitle("Forgot to call UNO!");
        unoCaught.setContentText(caught.getName() + " forgot to call UNO!" +
                caught.getName() + " draw two cards."
                + catcher.getName() + " caught " + caught.getName());
        unoCaught.showAndWait();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void showError(String message) {
        Alert error = new Alert(Alert.AlertType.ERROR);
        error.setTitle("Error");
        error.setContentText(message);
        error.showAndWait();
    }

}
