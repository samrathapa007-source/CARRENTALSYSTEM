package application;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import util.SessionManager;

public final class SceneManager {

    private static Stage primaryStage;

    private SceneManager() {
    }

    public static void initialize(Stage stage) {
        primaryStage = stage;
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
    }

    public static void switchTo(String fxmlFile, String title, double width, double height) throws IOException {
        switchTo(fxmlFile, title, width, height, false);
    }

    public static void switchTo(String fxmlFile, String title, double width, double height, boolean maximizeWindow)
            throws IOException {
        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/view/" + fxmlFile));
        Parent root = loader.load();

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        double sceneWidth = Math.min(width, visualBounds.getWidth());
        double sceneHeight = Math.min(height, visualBounds.getHeight());

        if (maximizeWindow) {
            sceneWidth = Math.max(primaryStage.getMinWidth(), visualBounds.getWidth() - 8);
            sceneHeight = Math.max(primaryStage.getMinHeight(), visualBounds.getHeight() - 8);
        }

        Scene scene = new Scene(root, sceneWidth, sceneHeight);
        primaryStage.setScene(scene);
        primaryStage.setTitle(title);
        primaryStage.setMaximized(false);

        if (maximizeWindow) {
            primaryStage.setX(visualBounds.getMinX());
            primaryStage.setY(visualBounds.getMinY());
            primaryStage.setWidth(sceneWidth);
            primaryStage.setHeight(sceneHeight);
        } else {
            primaryStage.centerOnScreen();
        }
        primaryStage.show();
    }

    public static void switchToRoleDashboard() throws IOException {
        if (SessionManager.getCurrentUser() == null) {
            switchTo("LoginView.fxml", "Car Rental System", 1220, 760);
            return;
        }

        String role = SessionManager.getCurrentUser().getRole();
        if ("ADMIN".equalsIgnoreCase(role)) {
            switchTo("AdminDashboard.fxml", "Car Rental System - Admin Dashboard", 1500, 860, true);
        } else if ("STAFF".equalsIgnoreCase(role)) {
            switchTo("StaffDashboard.fxml", "Car Rental System - Staff Dashboard", 1450, 840, true);
        } else {
            switchTo("CustomerDashboard.fxml", "Car Rental System - Customer Dashboard", 1450, 840, true);
        }
    }

    public static void closeApplication() {
        if (primaryStage != null) {
            primaryStage.close();
        }
        Platform.exit();
    }
}
