package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

import application.SceneManager;
import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.User;
import util.AlertUtil;
import util.InputValidator;
import util.SessionManager;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (!InputValidator.isUsername(username) || !InputValidator.isStrongPassword(password)) {
            AlertUtil.showWarning(
                    "Login Validation",
                    "Please provide valid credentials.",
                    "Username must be at least 4 characters and password must be at least 6 characters.");
            return;
        }

        try {
            Optional<User> authenticatedUser = userDAO.authenticate(username, password);
            if (authenticatedUser.isEmpty()) {
                AlertUtil.showError(
                        "Login Failed",
                        "Credentials were not accepted.",
                        "Check the username and password, or verify that your account is active.");
                return;
            }

            SessionManager.setCurrentUser(authenticatedUser.get());
            SceneManager.switchToRoleDashboard();
        } catch (SQLException | IOException exception) {
            AlertUtil.showError(
                    "Login Error",
                    "The login request could not be completed.",
                    exception.getMessage());
        }
    }

    @FXML
    private void openRegisterView() {
        try {
            SceneManager.switchTo("RegisterView.fxml", "Car Rental System - Customer Registration", 1220, 760);
        } catch (IOException exception) {
            AlertUtil.showError("Navigation Error", "Registration screen could not be opened.", exception.getMessage());
        }
    }

    @FXML
    private void handleCloseApplication() {
        SceneManager.closeApplication();
    }
}
