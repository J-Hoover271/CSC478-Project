package uno.app;

import javafx.application.Application;
import javafx.stage.Stage;
import uno.view.View;
// import uno.controller.Controller;

public class App extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        View view = new View();
        view.start(primaryStage);
        // Controller controller = new Controller(); // controller calls view.start(primaryStage);
        // controller.getView().start(primaryStage);
    }

}