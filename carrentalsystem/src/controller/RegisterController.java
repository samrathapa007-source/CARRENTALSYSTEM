package controller;

import java.io.IOException;
import java.sql.SQLException;

import application.SceneManager;
import dao.CustomerDAO;
import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import model.Customer;
import model.User;
import util.AlertUtil;
import util.InputValidator;

public class RegisterController {

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField licenseField;

    @FXML
    private DatePicker dateOfBirthPicker;

    @FXML
    private TextArea addressArea;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final UserDAO userDAO = new UserDAO();

    @FXML
    private void handleRegister() {
        if (!validateRegistrationForm()) {
            return;
        }

        try {
            if (userDAO.usernameExists(usernameField.getText().trim(), null)) {
                AlertUtil.showWarning("Validation", "Username already exists.", "Choose a different username.");
                return;
            }
            if (userDAO.emailExists(emailField.getText().trim(), null)) {
                AlertUtil.showWarning("Validation", "Email already exists.", "Use a different email address.");
                return;
            }

            User user = new User();
            user.setFullName(fullNameField.getText().trim());
            user.setUsername(usernameField.getText().trim());
            user.setEmail(emailField.getText().trim());
            user.setPhone(phoneField.getText().trim());
            user.setRole("CUSTOMER");
            user.setActive(true);

            Customer customer = new Customer();
            customer.setAddress(addressArea.getText().trim());
            customer.setLicenseNumber(licenseField.getText().trim());
            customer.setDateOfBirth(dateOfBirthPicker.getValue());
            customer.setLoyaltyPoints(0);

            customerDAO.registerCustomer(user, customer, passwordField.getText().trim());

            AlertUtil.showInfo(
                    "Registration Complete",
                    "Customer account created.",
                    "You can now sign in using your new account.");

            SceneManager.switchTo("LoginView.fxml", "Car Rental System", 1220, 760);
        } catch (SQLException | IOException exception) {
            AlertUtil.showError(
                    "Registration Error",
                    "The account could not be created.",
                    exception.getMessage());
        }
    }

    @FXML
    private void backToLogin() {
        try {
            SceneManager.switchTo("LoginView.fxml", "Car Rental System", 1220, 760);
        } catch (IOException exception) {
            AlertUtil.showError("Navigation Error", "Login screen could not be opened.", exception.getMessage());
        }
    }

    @FXML
    private void handleCloseApplication() {
        SceneManager.closeApplication();
    }

    private boolean validateRegistrationForm() {
        if (!InputValidator.isNotBlank(fullNameField.getText())
                || !InputValidator.isUsername(usernameField.getText())
                || !InputValidator.isEmail(emailField.getText())
                || !InputValidator.isPhone(phoneField.getText())
                || !InputValidator.isNotBlank(addressArea.getText())
                || !InputValidator.isStrongPassword(passwordField.getText())) {
            AlertUtil.showWarning(
                    "Validation",
                    "Please complete the registration form.",
                    "Use a valid username, email, phone number, address, and password. License number can be added later.");
            return false;
        }

        if (!passwordField.getText().equals(confirmPasswordField.getText())) {
            AlertUtil.showWarning(
                    "Validation",
                    "Passwords do not match.",
                    "Please confirm the same password in both fields.");
            return false;
        }

        return true;
    }
}
