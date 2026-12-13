package uno.app;

import javafx.application.Application;
import javafx.stage.Stage;
import uno.view.View;

public class main extends Application {
    public static void main1(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        View view = new View();
        view.start(primaryStage);
    }


}