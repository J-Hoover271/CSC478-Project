package uno.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import uno.player.AIPlayer;
import uno.player.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The start screen: the user picks 1 to 3 computer opponents and presses Start.
 */
// Requirement 7.3.0: the start screen.
public class MainMenu extends Scene {
    View view;

    /**
     * Builds the start screen.
     *
     * @param view the view to tell when Start is pressed
     */
    MainMenu(View view) {
        this.view = view;
        VBox root = new VBox(30);
        super(root, 500, 500);
        ComboBox<Integer> numOpponentsComboBox = buildNumOpponentsComboBox();
        Button startButton = buildStartButton(numOpponentsComboBox);

        root.getChildren().addAll(view.buildUnoLabel(), buildSelectOpponentsLabel(), numOpponentsComboBox, startButton);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("red-background");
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
            ArrayList<Player> players = new ArrayList<>();
            Player human = new Player("User");
            players.add(human);
            List<String> names = Arrays.asList("User", "Sophie", "Sami", "Jacob");
            for (int i = 1; i < comboBox.getValue() + 1; i++) {
                Player AI = new AIPlayer(names.get(i));
                players.add(AI);
            }
            view.getController().onNewGameClick(players);
        });

        return button;
    }
}
