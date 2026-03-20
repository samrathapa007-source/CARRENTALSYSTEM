package application;

import javafx.application.Application;
import javafx.stage.Stage;
import util.AlertUtil;
import util.DatabaseConnection;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneManager.initialize(primaryStage);

        try {
            SceneManager.switchTo("LoginView.fxml", "Car Rental System", 1220, 760);
            if (!DatabaseConnection.getInstance().isConnectionAvailable()) {
                AlertUtil.showWarning(
                        "Database Warning",
                        "Database connection is not available.",
                        "Please run the MySQL script and verify your connection settings before logging in.");
            }
        } catch (Exception exception) {
            AlertUtil.showError(
                    "Application Error",
                    "The application could not be started.",
                    exception.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}