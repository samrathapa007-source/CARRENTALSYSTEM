package controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import application.SceneManager;
import dao.CustomerDAO;
import dao.PaymentDAO;
import dao.ReservationDAO;
import dao.SettingsDAO;
import dao.VehicleDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Customer;
import model.Payment;
import model.Reservation;
import model.SystemSetting;
import model.User;
import model.Vehicle;
import util.AlertUtil;
import util.InputValidator;
import util.SessionManager;

public class CustomerDashboardController {

    private static final String SETTING_BANK_NAME = "bank_name";
    private static final String SETTING_BANK_ACCOUNT_NAME = "bank_account_name";
    private static final String SETTING_BANK_ACCOUNT_NUMBER = "bank_account_number";
    private static final String SETTING_BANK_BRANCH = "bank_branch";
    private static final String SETTING_BANK_SWIFT_CODE = "bank_swift_code";
    private static final String SETTING_BANK_PAYMENT_INSTRUCTIONS = "bank_payment_instructions";
    private static final String SETTING_SUPPORT_EMAIL = "support_email";
    private static final String SETTING_SUPPORT_PHONE = "support_phone";

    @FXML private Label customerNameLabel;
    @FXML private Label customerProfileLabel;

    @FXML private VBox browseSection;
    @FXML private VBox reserveSection;
    @FXML private VBox myReservationsSection;
    @FXML private VBox paymentsSection;
    @FXML private VBox historySection;
    @FXML private VBox profileSection;

    @FXML private TextField searchVehicleField;
    @FXML private TableView<Vehicle> browseVehiclesTable;
    @FXML private TableColumn<Vehicle, String> browseRegistrationColumn;
    @FXML private TableColumn<Vehicle, String> browseNameColumn;
    @FXML private TableColumn<Vehicle, String> browseCategoryColumn;
    @FXML private TableColumn<Vehicle, String> browseTransmissionColumn;
    @FXML private TableColumn<Vehicle, String> browsePricingColumn;
    @FXML private TableColumn<Vehicle, BigDecimal> browseRateColumn;

    @FXML private Label selectedVehicleLabel;
    @FXML private Label selectedPlanLabel;
    @FXML private DatePicker pickupDatePicker;
    @FXML private DatePicker returnDatePicker;
    @FXML private TextArea reserveNotesArea;

    @FXML private TableView<Reservation> myReservationsTable;
    @FXML private TableColumn<Reservation, String> myReservationCodeColumn;
    @FXML private TableColumn<Reservation, String> myReservationVehicleColumn;
    @FXML private TableColumn<Reservation, LocalDate> myReservationPickupColumn;
    @FXML private TableColumn<Reservation, LocalDate> myReservationReturnColumn;
    @FXML private TableColumn<Reservation, String> myReservationStatusColumn;
    @FXML private TableColumn<Reservation, String> myReservationPaymentColumn;
    @FXML private TableColumn<Reservation, BigDecimal> myReservationAmountColumn;
    @FXML private TextArea myReservationDetailsArea;

    @FXML private TableView<Payment> customerPaymentsTable;
    @FXML private TableColumn<Payment, String> customerPaymentReservationColumn;
    @FXML private TableColumn<Payment, BigDecimal> customerPaymentAmountColumn;
    @FXML private TableColumn<Payment, String> customerPaymentMethodColumn;
    @FXML private TableColumn<Payment, String> customerPaymentStatusColumn;
    @FXML private TableColumn<Payment, String> customerPaymentReferenceColumn;
    @FXML private Label paymentBankingLabel;
    @FXML private TextArea paymentInstructionsArea;
    @FXML private ComboBox<String> paymentMethodComboBox;
    @FXML private TextField paymentReferenceField;
    @FXML private TextArea paymentRemarksArea;

    @FXML private TableView<Reservation> historyTable;
    @FXML private TableColumn<Reservation, String> historyCodeColumn;
    @FXML private TableColumn<Reservation, String> historyVehicleColumn;
    @FXML private TableColumn<Reservation, LocalDate> historyPickupColumn;
    @FXML private TableColumn<Reservation, LocalDate> historyReturnColumn;
    @FXML private TableColumn<Reservation, String> historyStatusColumn;
    @FXML private TableColumn<Reservation, BigDecimal> historyAmountColumn;

    @FXML private TextField profileFullNameField;
    @FXML private TextField profileEmailField;
    @FXML private TextField profilePhoneField;
    @FXML private TextField profileLicenseField;
    @FXML private DatePicker profileDobPicker;
    @FXML private TextArea profileAddressArea;

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();

    private User currentUser;
    private Customer currentCustomer;
    private Vehicle selectedVehicle;

    @FXML
    private void initialize() {
        configureTables();
        paymentMethodComboBox.setItems(FXCollections.observableArrayList("Cash", "Card", "Bank Transfer", "Wallet"));
        paymentMethodComboBox.setValue("Card");
        pickupDatePicker.setValue(LocalDate.now().plusDays(1));
        returnDatePicker.setValue(LocalDate.now().plusDays(2));
        showBrowseSection();
        loadCustomerContext();
        refreshAll();
        browseVehiclesTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> updateSelectedVehicle(newValue));
        myReservationsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> showReservationDetails(newValue));
    }

    @FXML
    private void showBrowseSection() {
        showSection(browseSection);
    }

    @FXML
    private void showReserveSection() {
        showSection(reserveSection);
    }

    @FXML
    private void showMyReservationsSection() {
        showSection(myReservationsSection);
    }

    @FXML
    private void showPaymentsSection() {
        showSection(paymentsSection);
    }

    @FXML
    private void showHistorySection() {
        showSection(historySection);
    }

    @FXML
    private void showProfileSection() {
        showSection(profileSection);
    }

    @FXML
    private void handleSearchVehicles() {
        loadAvailableVehicles(searchVehicleField.getText());
    }

    @FXML
    private void handleClearVehicleSearch() {
        searchVehicleField.clear();
        loadAvailableVehicles("");
    }

    @FXML
    private void handleUseSelectedVehicle() {
        Vehicle vehicle = browseVehiclesTable.getSelectionModel().getSelectedItem();
        if (vehicle == null) {
            AlertUtil.showWarning("Browse Cars", "No vehicle selected.", "Select a vehicle from the list first.");
            return;
        }
        updateSelectedVehicle(vehicle);
        showReserveSection();
    }

    @FXML
    private void handleReserveVehicle() {
        if (currentCustomer == null) {
            AlertUtil.showError("Reservations", "Customer profile missing.", "Your account is not linked to a customer record.");
            return;
        }
        if (selectedVehicle == null) {
            AlertUtil.showWarning("Reservations", "No vehicle selected.", "Choose a vehicle from the browse section first.");
            return;
        }
        if (!InputValidator.isDateRangeValid(pickupDatePicker.getValue(), returnDatePicker.getValue())) {
            AlertUtil.showWarning("Reservations", "Rental dates are invalid.", "Return date must be on or after pickup date.");
            return;
        }

        try {
            reservationDAO.createReservation(
                    currentCustomer.getCustomerId(),
                    selectedVehicle.getVehicleId(),
                    pickupDatePicker.getValue(),
                    returnDatePicker.getValue(),
                    reserveNotesArea.getText().trim());
            reserveNotesArea.clear();
            loadAvailableVehicles(searchVehicleField.getText());
            loadReservations();
            loadPayments();
            loadHistory();
            AlertUtil.showInfo("Reservations", "Reservation created.", "A pending payment record has been created for your booking.");
        } catch (SQLException exception) {
            AlertUtil.showError("Reservations", "Reservation could not be created.", exception.getMessage());
        }
    }

    @FXML
    private void handleCancelReservation() {
        Reservation reservation = myReservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            AlertUtil.showWarning("Reservations", "No reservation selected.", "Select one of your reservations first.");
            return;
        }
        if (!AlertUtil.confirm("Reservations", "Cancel reservation?", "This will release the reserved vehicle.")) {
            return;
        }

        try {
            reservationDAO.cancelReservationByCustomer(reservation.getReservationId(), currentCustomer.getCustomerId());
            loadAvailableVehicles(searchVehicleField.getText());
            loadReservations();
            loadPayments();
            loadHistory();
        } catch (SQLException exception) {
            AlertUtil.showError("Reservations", "Reservation could not be cancelled.", exception.getMessage());
        }
    }

    @FXML
    private void handleSubmitPayment() {
        Payment payment = customerPaymentsTable.getSelectionModel().getSelectedItem();
        if (payment == null) {
            AlertUtil.showWarning("Payments", "No payment selected.", "Select a pending payment first.");
            return;
        }
        if ("COMPLETED".equalsIgnoreCase(payment.getStatus())) {
            AlertUtil.showWarning("Payments", "Payment already completed.", "The selected payment has already been verified.");
            return;
        }
        if (!InputValidator.isNotBlank(paymentReferenceField.getText()) || paymentMethodComboBox.getValue() == null) {
            AlertUtil.showWarning("Payments", "Payment details are incomplete.", "Provide a payment method and reference.");
            return;
        }

        try {
            paymentDAO.submitCustomerPayment(
                    payment.getPaymentId(),
                    paymentMethodComboBox.getValue(),
                    paymentReferenceField.getText().trim(),
                    paymentRemarksArea.getText().trim());
            paymentReferenceField.clear();
            paymentRemarksArea.clear();
            loadPayments();
            loadReservations();
        } catch (SQLException exception) {
            AlertUtil.showError("Payments", "Payment could not be submitted.", exception.getMessage());
        }
    }

    @FXML
    private void handleUpdateProfile() {
        if (currentUser == null || currentCustomer == null) {
            AlertUtil.showError("Profile", "Customer profile missing.", "The current account is not fully configured.");
            return;
        }
        if (!InputValidator.isNotBlank(profileFullNameField.getText())
                || !InputValidator.isEmail(profileEmailField.getText())
                || !InputValidator.isPhone(profilePhoneField.getText())
                || !InputValidator.isNotBlank(profileAddressArea.getText())) {
            AlertUtil.showWarning("Profile", "Please complete the profile form.", "Full name, email, phone number, and address are required.");
            return;
        }

        try {
            User updatedUser = new User();
            updatedUser.setUserId(currentUser.getUserId());
            updatedUser.setUsername(currentUser.getUsername());
            updatedUser.setRole(currentUser.getRole());
            updatedUser.setActive(currentUser.isActive());
            updatedUser.setFullName(profileFullNameField.getText().trim());
            updatedUser.setEmail(profileEmailField.getText().trim());
            updatedUser.setPhone(profilePhoneField.getText().trim());

            currentCustomer.setAddress(profileAddressArea.getText().trim());
            currentCustomer.setLicenseNumber(profileLicenseField.getText().trim());
            currentCustomer.setDateOfBirth(profileDobPicker.getValue());

            customerDAO.saveCustomerAccount(updatedUser, currentCustomer, "");
            SessionManager.setCurrentUser(updatedUser);
            loadCustomerContext();
            AlertUtil.showInfo("Profile", "Profile updated.", "Your customer information was saved successfully.");
        } catch (SQLException exception) {
            AlertUtil.showError("Profile", "Profile could not be updated.", exception.getMessage());
        }
    }

    @FXML
    private void handleRefreshCustomerData() {
        refreshAll();
    }

    @FXML
    private void handleLogout() {
        if (!AlertUtil.confirm("Logout", "Sign out of the customer dashboard?", "You will return to the login screen.")) {
            return;
        }
        try {
            SessionManager.clear();
            SceneManager.switchTo("LoginView.fxml", "Car Rental System", 1220, 760);
        } catch (IOException exception) {
            AlertUtil.showError("Logout", "Login screen could not be opened.", exception.getMessage());
        }
    }

    @FXML
    private void handleCloseApplication() {
        SceneManager.closeApplication();
    }

    private void configureTables() {
        browseRegistrationColumn.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        browseNameColumn.setCellValueFactory(new PropertyValueFactory<>("displayName"));
        browseCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        browseTransmissionColumn.setCellValueFactory(new PropertyValueFactory<>("transmission"));
        browsePricingColumn.setCellValueFactory(new PropertyValueFactory<>("pricingPlanName"));
        browseRateColumn.setCellValueFactory(new PropertyValueFactory<>("dailyRate"));

        myReservationCodeColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        myReservationVehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleDisplayName"));
        myReservationPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupDate"));
        myReservationReturnColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        myReservationStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        myReservationPaymentColumn.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        myReservationAmountColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        customerPaymentReservationColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        customerPaymentAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        customerPaymentMethodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        customerPaymentStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        customerPaymentReferenceColumn.setCellValueFactory(new PropertyValueFactory<>("transactionReference"));

        historyCodeColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        historyVehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleDisplayName"));
        historyPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupDate"));
        historyReturnColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        historyStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        historyAmountColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
    }

    private void loadCustomerContext() {
        currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        try {
            currentCustomer = customerDAO.getCustomerByUserId(currentUser.getUserId());
            customerNameLabel.setText(currentUser.getFullName() + " (" + currentUser.getUsername() + ")");

            if (currentCustomer != null) {
                customerProfileLabel.setText("License: " + formatLicense(currentCustomer.getLicenseNumber()) + " | Loyalty Points: " + currentCustomer.getLoyaltyPoints());
                profileFullNameField.setText(currentUser.getFullName());
                profileEmailField.setText(currentUser.getEmail());
                profilePhoneField.setText(currentUser.getPhone());
                profileLicenseField.setText(currentCustomer.getLicenseNumber() == null ? "" : currentCustomer.getLicenseNumber());
                profileDobPicker.setValue(currentCustomer.getDateOfBirth());
                profileAddressArea.setText(currentCustomer.getAddress());
            }
        } catch (SQLException exception) {
            AlertUtil.showError("Customer", "Customer profile could not be loaded.", exception.getMessage());
        }
    }

    private void refreshAll() {
        loadAvailableVehicles(searchVehicleField.getText());
        loadReservations();
        loadPayments();
        loadHistory();
        loadPaymentInstructions();
    }

    private void loadAvailableVehicles(String searchTerm) {
        try {
            List<Vehicle> vehicles = vehicleDAO.getAvailableVehicles(searchTerm == null ? "" : searchTerm.trim());
            browseVehiclesTable.setItems(FXCollections.observableArrayList(vehicles));
        } catch (SQLException exception) {
            AlertUtil.showError("Browse Cars", "Available vehicles could not be loaded.", exception.getMessage());
        }
    }

    private void loadReservations() {
        if (currentCustomer == null) {
            return;
        }
        try {
            List<Reservation> reservations = reservationDAO.getReservationsForCustomer(currentCustomer.getCustomerId());
            myReservationsTable.setItems(FXCollections.observableArrayList(reservations));
        } catch (SQLException exception) {
            AlertUtil.showError("Reservations", "Reservations could not be loaded.", exception.getMessage());
        }
    }

    private void loadPayments() {
        if (currentCustomer == null) {
            return;
        }
        try {
            customerPaymentsTable.setItems(FXCollections.observableArrayList(paymentDAO.getPaymentsForCustomer(currentCustomer.getCustomerId())));
        } catch (SQLException exception) {
            AlertUtil.showError("Payments", "Payments could not be loaded.", exception.getMessage());
        }
    }

    private void loadHistory() {
        if (currentCustomer == null) {
            return;
        }
        try {
            historyTable.setItems(FXCollections.observableArrayList(reservationDAO.getReservationHistoryForCustomer(currentCustomer.getCustomerId())));
        } catch (SQLException exception) {
            AlertUtil.showError("History", "Rental history could not be loaded.", exception.getMessage());
        }
    }

    private void updateSelectedVehicle(Vehicle vehicle) {
        selectedVehicle = vehicle;
        if (vehicle == null) {
            selectedVehicleLabel.setText("No vehicle selected");
            selectedPlanLabel.setText("Select a car from the browse table");
            return;
        }
        selectedVehicleLabel.setText(vehicle.getDisplayName());
        selectedPlanLabel.setText(vehicle.getPricingPlanName() + " | $" + vehicle.getDailyRate() + " per day");
    }

    private void showReservationDetails(Reservation reservation) {
        if (reservation == null) {
            myReservationDetailsArea.clear();
            return;
        }
        myReservationDetailsArea.setText(
                "Reservation: " + reservation.getReservationCode() + System.lineSeparator()
                        + "Vehicle: " + reservation.getVehicleDisplayName() + System.lineSeparator()
                        + "Period: " + reservation.getPickupDate() + " to " + reservation.getReturnDate() + System.lineSeparator()
                        + "Status: " + reservation.getStatus() + System.lineSeparator()
                        + "Payment: " + reservation.getPaymentStatus() + System.lineSeparator()
                        + "Notes: " + (reservation.getReservationNotes() == null ? "" : reservation.getReservationNotes()));
    }

    private void loadPaymentInstructions() {
        try {
            Map<String, String> settingsByKey = toSettingMap(settingsDAO.getAllSettings());
            String instructions = buildPaymentInstructions(settingsByKey);
            paymentBankingLabel.setText(instructions.isBlank()
                    ? "Banking details are not configured yet."
                    : "Bank transfer details for customer payments");
            paymentInstructionsArea.setText(instructions.isBlank()
                    ? "Please contact the rental office before sending a bank payment."
                    : instructions);
        } catch (SQLException exception) {
            AlertUtil.showError("Payments", "Payment instructions could not be loaded.", exception.getMessage());
        }
    }

    private Map<String, String> toSettingMap(List<SystemSetting> settings) {
        Map<String, String> settingsByKey = new HashMap<>();
        for (SystemSetting setting : settings) {
            settingsByKey.put(setting.getSettingKey(), setting.getSettingValue());
        }
        return settingsByKey;
    }

    private String buildPaymentInstructions(Map<String, String> settingsByKey) {
        StringBuilder builder = new StringBuilder();
        appendInstructionLine(builder, "Bank", settingsByKey.get(SETTING_BANK_NAME));
        appendInstructionLine(builder, "Account Holder", settingsByKey.get(SETTING_BANK_ACCOUNT_NAME));
        appendInstructionLine(builder, "Account Number", settingsByKey.get(SETTING_BANK_ACCOUNT_NUMBER));
        appendInstructionLine(builder, "Branch", settingsByKey.get(SETTING_BANK_BRANCH));
        appendInstructionLine(builder, "SWIFT Code", settingsByKey.get(SETTING_BANK_SWIFT_CODE));

        String extraInstructions = settingsByKey.getOrDefault(SETTING_BANK_PAYMENT_INSTRUCTIONS, "").trim();
        if (!extraInstructions.isBlank()) {
            if (builder.length() > 0) {
                builder.append(System.lineSeparator()).append(System.lineSeparator());
            }
            builder.append("Instructions: ").append(extraInstructions);
        }

        String supportEmail = settingsByKey.getOrDefault(SETTING_SUPPORT_EMAIL, "").trim();
        String supportPhone = settingsByKey.getOrDefault(SETTING_SUPPORT_PHONE, "").trim();
        if (!supportEmail.isBlank() || !supportPhone.isBlank()) {
            if (builder.length() > 0) {
                builder.append(System.lineSeparator()).append(System.lineSeparator());
            }
            builder.append("Need help?");
            if (!supportPhone.isBlank()) {
                builder.append(" Call ").append(supportPhone).append(".");
            }
            if (!supportEmail.isBlank()) {
                builder.append(" Email ").append(supportEmail).append(".");
            }
        }

        return builder.toString().trim();
    }

    private void appendInstructionLine(StringBuilder builder, String label, String value) {
        String normalizedValue = value == null ? "" : value.trim();
        if (normalizedValue.isBlank()) {
            return;
        }
        if (builder.length() > 0) {
            builder.append(System.lineSeparator());
        }
        builder.append(label).append(": ").append(normalizedValue);
    }

    private String formatLicense(String licenseNumber) {
        return licenseNumber == null || licenseNumber.isBlank() ? "Not provided" : licenseNumber;
    }

    private void showSection(VBox activeSection) {
        java.util.List<VBox> sections = java.util.List.of(
                browseSection,
                reserveSection,
                myReservationsSection,
                paymentsSection,
                historySection,
                profileSection);

        for (VBox section : sections) {
            boolean visible = section == activeSection;
            section.setVisible(visible);
            section.setManaged(visible);
        }
    }
}
