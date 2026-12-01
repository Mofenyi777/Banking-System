package bank.controller;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Switches between FXML views. */
public final class SceneNavigator {
    private static Stage stage;

    private SceneNavigator() { }

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void show(String viewName, String title) {
        try {
            Parent root = FXMLLoader.load(SceneNavigator.class.getResource("/bank/view/" + viewName + ".fxml"));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(SceneNavigator.class.getResource("/bank/view/styles.css").toExternalForm());
            stage.setTitle(title);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            throw new IllegalStateException("Could not load view " + viewName, e);
        }
    }
}
