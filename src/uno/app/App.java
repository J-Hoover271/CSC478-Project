package uno.app;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import uno.view.View;
import uno.controller.Controller;

/**
 * The JavaFX entry point. Creates the {@link Controller}, which creates the {@link View}, and
 * shows the start screen.
 */
public class App extends Application {
    /**
     * Creates the application. JavaFX calls this; use {@link #main} to launch.
     */
    public App() {
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments, passed on to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Sets the window icon, builds the Controller and View and shows the start screen in the
     * given window.
     *
     * @param primaryStage the main window
     * @throws Exception if the screen cannot be built
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.getIcons().add(new Image(App.class.getResource("icon.png").toExternalForm()));
        Controller controller = new Controller(); // controller calls view.start(primaryStage);
        controller.getView().start(primaryStage);
    }

}
