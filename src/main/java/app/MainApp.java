package app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        DataSeeder.prepare();
        primaryStage = stage;
        primaryStage.setTitle("Balto - Hospital Management System");

        showScreen("/view/login.fxml", 960, 620);

        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void showScreen(String fxmlPath, double width, double height) throws IOException {
        URL fxmlUrl = MainApp.class.getResource(fxmlPath);
        if (fxmlUrl == null) {
            throw new IllegalStateException("FXML file not found: " + fxmlPath);
        }

        Parent root = FXMLLoader.load(fxmlUrl);
        Scene scene = new Scene(root, width, height);

        URL cssUrl = MainApp.class.getResource("/Style/Style.css");
        if (cssUrl != null && !scene.getStylesheets().contains(cssUrl.toExternalForm())) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}