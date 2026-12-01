package bank;

import bank.controller.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class BankApp extends Application {
    @Override
    public void start(Stage stage) {
        SceneNavigator.init(stage);
        SceneNavigator.show("LoginView", "Bank - Sign in");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
