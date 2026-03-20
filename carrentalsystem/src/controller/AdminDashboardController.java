package controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import application.SceneManager;
import dao.AdminDAO;
import dao.CustomerDAO;
import dao.PaymentDAO;
import dao.PricingPlanDAO;
import dao.ReportDAO;
import dao.ReservationDAO;
import dao.SettingsDAO;
import dao.StaffDAO;
import dao.UserDAO;
import dao.VehicleDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import model.Admin;
import model.Customer;
import model.Payment;
import model.PricingPlan;
import model.ReportSummary;
import model.Reservation;
import model.Staff;
import model.SystemSetting;
import model.User;
import model.Vehicle;
import util.AlertUtil;
import util.InputValidator;
import util.SessionManager;

public class AdminDashboardController {

    private static final String SETTING_COMPANY_NAME = "company_name";
    private static final String SETTING_BANK_NAME = "bank_name";
    private static final String SETTING_BANK_ACCOUNT_NAME = "bank_account_name";
    private static final String SETTING_BANK_ACCOUNT_NUMBER = "bank_account_number";
    private static final String SETTING_BANK_BRANCH = "bank_branch";
    private static final String SETTING_BANK_SWIFT_CODE = "bank_swift_code";
    private static final String SETTING_BANK_PAYMENT_INSTRUCTIONS = "bank_payment_instructions";

    @FXML private Label adminNameLabel;
    @FXML private Label companyNameLabel;

    @FXML private VBox usersSection;
    @FXML private VBox staffSection;
    @FXML private VBox vehiclesSection;
    @FXML private VBox pricingSection;
    @FXML private VBox reservationsSection;
    @FXML private VBox bankingSection;
    @FXML private VBox paymentsSection;
    @FXML private VBox reportsSection;
    @FXML private VBox settingsSection;

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> userIdColumn;
    @FXML private TableColumn<User, String> userFullNameColumn;
    @FXML private TableColumn<User, String> userUsernameColumn;
    @FXML private TableColumn<User, String> userRoleColumn;
    @FXML private TableColumn<User, String> userEmailColumn;
    @FXML private TableColumn<User, Boolean> userActiveColumn;
    @FXML private TextField userFullNameField;
    @FXML private TextField userUsernameField;
    @FXML private TextField userEmailField;
    @FXML private TextField userPhoneField;
    @FXML private PasswordField userPasswordField;
    @FXML private ComboBox<String> userRoleComboBox;
    @FXML private TextField userAccessLevelField;
    @FXML private TextField userLicenseField;
    @FXML private DatePicker userDateOfBirthPicker;
    @FXML private TextArea userAddressArea;
    @FXML private CheckBox userActiveCheckBox;

    @FXML private TableView<Staff> staffTable;
    @FXML private TableColumn<Staff, Integer> staffIdColumn;
    @FXML private TableColumn<Staff, String> staffNameColumn;
    @FXML private TableColumn<Staff, String> staffUsernameColumn;
    @FXML private TableColumn<Staff, String> staffPositionColumn;
    @FXML private TableColumn<Staff, String> staffPhoneColumn;
    @FXML private TableColumn<Staff, Boolean> staffActiveColumn;
    @FXML private TextField staffFullNameField;
    @FXML private TextField staffUsernameField;
    @FXML private TextField staffEmailField;
    @FXML private TextField staffPhoneField;
    @FXML private PasswordField staffPasswordField;
    @FXML private TextField staffPositionField;
    @FXML private DatePicker staffHireDatePicker;
    @FXML private TextArea staffNotesArea;
    @FXML private CheckBox staffActiveCheckBox;

    @FXML private TableView<Vehicle> vehiclesTable;
    @FXML private TableColumn<Vehicle, Integer> vehicleIdColumn;
    @FXML private TableColumn<Vehicle, String> vehicleRegistrationColumn;
    @FXML private TableColumn<Vehicle, String> vehicleNameColumn;
    @FXML private TableColumn<Vehicle, String> vehicleCategoryColumn;
    @FXML private TableColumn<Vehicle, String> vehiclePricingColumn;
    @FXML private TableColumn<Vehicle, String> vehicleAvailabilityColumn;
    @FXML private TableColumn<Vehicle, BigDecimal> vehicleRateColumn;
    @FXML private TextField vehicleRegistrationField;
    @FXML private TextField vehicleBrandField;
    @FXML private TextField vehicleModelField;
    @FXML private TextField vehicleCategoryField;
    @FXML private TextField vehicleYearField;
    @FXML private ComboBox<String> vehicleTransmissionComboBox;
    @FXML private TextField vehicleFuelField;
    @FXML private TextField vehicleCapacityField;
    @FXML private TextField vehicleMileageField;
    @FXML private TextField vehicleColorField;
    @FXML private ComboBox<String> vehicleAvailabilityComboBox;
    @FXML private TextField vehicleConditionField;
    @FXML private ComboBox<PricingPlan> vehiclePricingPlanComboBox;
    @FXML private CheckBox vehicleActiveCheckBox;

    @FXML private TableView<PricingPlan> pricingTable;
    @FXML private TableColumn<PricingPlan, Integer> pricingIdColumn;
    @FXML private TableColumn<PricingPlan, String> pricingNameColumn;
    @FXML private TableColumn<PricingPlan, BigDecimal> pricingDailyRateColumn;
    @FXML private TableColumn<PricingPlan, BigDecimal> pricingDepositColumn;
    @FXML private TableColumn<PricingPlan, Boolean> pricingActiveColumn;
    @FXML private TextField pricingNameField;
    @FXML private TextField pricingDailyRateField;
    @FXML private TextField pricingWeeklyDiscountField;
    @FXML private TextField pricingMonthlyDiscountField;
    @FXML private TextField pricingDepositField;
    @FXML private TextField pricingLateFeeField;
    @FXML private TextArea pricingDescriptionArea;
    @FXML private CheckBox pricingActiveCheckBox;

    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, String> reservationCodeColumn;
    @FXML private TableColumn<Reservation, String> reservationCustomerColumn;
    @FXML private TableColumn<Reservation, String> reservationVehicleColumn;
    @FXML private TableColumn<Reservation, LocalDate> reservationPickupColumn;
    @FXML private TableColumn<Reservation, LocalDate> reservationReturnColumn;
    @FXML private TableColumn<Reservation, String> reservationStatusColumn;
    @FXML private TableColumn<Reservation, String> reservationPaymentStatusColumn;
    @FXML private TableColumn<Reservation, BigDecimal> reservationAmountColumn;
    @FXML private Label reservationSummaryLabel;
    @FXML private TextArea reservationNotesArea;

    @FXML private TableView<Payment> paymentsTable;
    @FXML private TableColumn<Payment, Integer> paymentIdColumn;
    @FXML private TableColumn<Payment, String> paymentReservationColumn;
    @FXML private TableColumn<Payment, String> paymentCustomerColumn;
    @FXML private TableColumn<Payment, BigDecimal> paymentAmountColumn;
    @FXML private TableColumn<Payment, String> paymentMethodColumn;
    @FXML private TableColumn<Payment, String> paymentStatusColumn;
    @FXML private TableColumn<Payment, String> paymentReferenceColumn;
    @FXML private TextArea paymentRemarksArea;
    @FXML private Label paymentSummaryLabel;

    @FXML private TextField bankNameField;
    @FXML private TextField bankAccountNameField;
    @FXML private TextField bankAccountNumberField;
    @FXML private TextField bankBranchField;
    @FXML private TextField bankSwiftCodeField;
    @FXML private TextArea bankPaymentInstructionsArea;

    @FXML private DatePicker reportDatePicker;
    @FXML private Label dailyReportSummaryLabel;
    @FXML private Label monthlyReportSummaryLabel;

    @FXML private TableView<SystemSetting> settingsTable;
    @FXML private TableColumn<SystemSetting, String> settingKeyColumn;
    @FXML private TableColumn<SystemSetting, String> settingValueColumn;
    @FXML private TableColumn<SystemSetting, String> settingDescriptionColumn;
    @FXML private TextField settingKeyField;
    @FXML private TextField settingValueField;
    @FXML private TextArea settingDescriptionArea;

    private final UserDAO userDAO = new UserDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AdminDAO adminDAO = new AdminDAO();
    private final StaffDAO staffDAO = new StaffDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final PricingPlanDAO pricingPlanDAO = new PricingPlanDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final ReportDAO reportDAO = new ReportDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();

    @FXML
    private void initialize() {
        configureLookups();
        configureTables();
        configureSelectionHandlers();
        reportDatePicker.setValue(LocalDate.now());
        showUsersSection();
        loadDashboardContext();
        loadAllData();
    }

    @FXML
    private void showUsersSection() {
        showSection(usersSection);
    }

    @FXML
    private void showStaffSection() {
        showSection(staffSection);
    }

    @FXML
    private void showVehiclesSection() {
        showSection(vehiclesSection);
    }

    @FXML
    private void showPricingSection() {
        showSection(pricingSection);
    }

    @FXML
    private void showReservationsSection() {
        showSection(reservationsSection);
    }

    @FXML
    private void showBankingSection() {
        showSection(bankingSection);
    }

    @FXML
    private void showPaymentsSection() {
        showSection(paymentsSection);
    }

    @FXML
    private void showReportsSection() {
        showSection(reportsSection);
    }

    @FXML
    private void showSettingsSection() {
        showSection(settingsSection);
    }

    @FXML
    private void handleRefreshReservations() {
        loadReservations();
    }

    @FXML
    private void handleRefreshPayments() {
        loadPayments();
    }

    @FXML
    private void handleGenerateDailyReport() {
        if (reportDatePicker.getValue() == null) {
            AlertUtil.showWarning("Reports", "Select a date first.", "Choose the report date.");
            return;
        }
        try {
            dailyReportSummaryLabel.setText(formatReportSummary(reportDAO.generateDailyReport(reportDatePicker.getValue())));
        } catch (SQLException exception) {
            AlertUtil.showError("Reports", "Daily report could not be generated.", exception.getMessage());
        }
    }

    @FXML
    private void handleGenerateMonthlyReport() {
        if (reportDatePicker.getValue() == null) {
            AlertUtil.showWarning("Reports", "Select a date first.", "Choose any date in the target month.");
            return;
        }
        try {
            monthlyReportSummaryLabel.setText(formatReportSummary(reportDAO.generateMonthlyReport(reportDatePicker.getValue())));
        } catch (SQLException exception) {
            AlertUtil.showError("Reports", "Monthly report could not be generated.", exception.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        if (!AlertUtil.confirm("Logout", "Sign out of the admin dashboard?", "You will be returned to the login screen.")) {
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

    private void configureLookups() {
        userRoleComboBox.setItems(FXCollections.observableArrayList("ADMIN", "CUSTOMER", "STAFF"));
        userRoleComboBox.setValue("CUSTOMER");
        userActiveCheckBox.setSelected(true);

        staffActiveCheckBox.setSelected(true);
        staffHireDatePicker.setValue(LocalDate.now());

        vehicleTransmissionComboBox.setItems(FXCollections.observableArrayList("Automatic", "Manual"));
        vehicleTransmissionComboBox.setValue("Automatic");
        vehicleAvailabilityComboBox.setItems(FXCollections.observableArrayList("AVAILABLE", "RESERVED", "RENTED", "MAINTENANCE"));
        vehicleAvailabilityComboBox.setValue("AVAILABLE");
        vehicleActiveCheckBox.setSelected(true);

        pricingActiveCheckBox.setSelected(true);

        vehiclePricingPlanComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(PricingPlan pricingPlan) {
                return pricingPlan == null ? "" : pricingPlan.getDisplayName();
            }

            @Override
            public PricingPlan fromString(String string) {
                return null;
            }
        });
    }

    private void configureTables() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        userFullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        userUsernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        userRoleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        userEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        userActiveColumn.setCellValueFactory(new PropertyValueFactory<>("active"));

        staffIdColumn.setCellValueFactory(new PropertyValueFactory<>("staffId"));
        staffNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        staffUsernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        staffPositionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        staffPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        staffActiveColumn.setCellValueFactory(new PropertyValueFactory<>("active"));

        vehicleIdColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleId"));
        vehicleRegistrationColumn.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        vehicleNameColumn.setCellValueFactory(new PropertyValueFactory<>("displayName"));
        vehicleCategoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        vehiclePricingColumn.setCellValueFactory(new PropertyValueFactory<>("pricingPlanName"));
        vehicleAvailabilityColumn.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        vehicleRateColumn.setCellValueFactory(new PropertyValueFactory<>("dailyRate"));

        pricingIdColumn.setCellValueFactory(new PropertyValueFactory<>("pricingPlanId"));
        pricingNameColumn.setCellValueFactory(new PropertyValueFactory<>("planName"));
        pricingDailyRateColumn.setCellValueFactory(new PropertyValueFactory<>("dailyRate"));
        pricingDepositColumn.setCellValueFactory(new PropertyValueFactory<>("securityDeposit"));
        pricingActiveColumn.setCellValueFactory(new PropertyValueFactory<>("active"));

        reservationCodeColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        reservationCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        reservationVehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleDisplayName"));
        reservationPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupDate"));
        reservationReturnColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        reservationStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        reservationPaymentStatusColumn.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        reservationAmountColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));

        paymentIdColumn.setCellValueFactory(new PropertyValueFactory<>("paymentId"));
        paymentReservationColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        paymentCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        paymentAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        paymentMethodColumn.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        paymentStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        paymentReferenceColumn.setCellValueFactory(new PropertyValueFactory<>("transactionReference"));

        settingKeyColumn.setCellValueFactory(new PropertyValueFactory<>("settingKey"));
        settingValueColumn.setCellValueFactory(new PropertyValueFactory<>("settingValue"));
        settingDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
    }

    private void configureSelectionHandlers() {
        usersTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populateUserForm(newValue));
        staffTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populateStaffForm(newValue));
        vehiclesTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populateVehicleForm(newValue));
        pricingTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populatePricingForm(newValue));
        reservationsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> showReservationDetails(newValue));
        paymentsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> showPaymentDetails(newValue));
        settingsTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populateSettingForm(newValue));
    }

    private void loadDashboardContext() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null) {
            adminNameLabel.setText(currentUser.getFullName() + " (" + currentUser.getUsername() + ")");
        }
    }

    private void loadAllData() {
        loadUsers();
        loadStaff();
        loadPricingPlans();
        loadVehicles();
        loadReservations();
        loadPayments();
        loadSettings();
        handleGenerateDailyReport();
        handleGenerateMonthlyReport();
    }

    private void loadUsers() {
        try {
            usersTable.setItems(FXCollections.observableArrayList(userDAO.getAllUsers()));
        } catch (SQLException exception) {
            AlertUtil.showError("Users", "Users could not be loaded.", exception.getMessage());
        }
    }

    private void loadStaff() {
        try {
            staffTable.setItems(FXCollections.observableArrayList(staffDAO.getAllStaff()));
        } catch (SQLException exception) {
            AlertUtil.showError("Staff", "Staff records could not be loaded.", exception.getMessage());
        }
    }

    private void loadPricingPlans() {
        try {
            List<PricingPlan> pricingPlans = pricingPlanDAO.getAllPricingPlans();
            pricingTable.setItems(FXCollections.observableArrayList(pricingPlans));
            vehiclePricingPlanComboBox.setItems(FXCollections.observableArrayList(pricingPlans));
        } catch (SQLException exception) {
            AlertUtil.showError("Pricing", "Pricing plans could not be loaded.", exception.getMessage());
        }
    }

    private void loadVehicles() {
        try {
            vehiclesTable.setItems(FXCollections.observableArrayList(vehicleDAO.getAllVehicles()));
        } catch (SQLException exception) {
            AlertUtil.showError("Vehicles", "Vehicles could not be loaded.", exception.getMessage());
        }
    }

    private void loadReservations() {
        try {
            reservationsTable.setItems(FXCollections.observableArrayList(reservationDAO.getAllReservations()));
        } catch (SQLException exception) {
            AlertUtil.showError("Reservations", "Reservations could not be loaded.", exception.getMessage());
        }
    }

    private void loadPayments() {
        try {
            paymentsTable.setItems(FXCollections.observableArrayList(paymentDAO.getAllPayments()));
        } catch (SQLException exception) {
            AlertUtil.showError("Payments", "Payments could not be loaded.", exception.getMessage());
        }
    }

    private void loadSettings() {
        try {
            List<SystemSetting> settings = settingsDAO.getAllSettings();
            Map<String, String> settingsByKey = toSettingMap(settings);
            settingsTable.setItems(FXCollections.observableArrayList(settings));
            companyNameLabel.setText(settingsByKey.getOrDefault(SETTING_COMPANY_NAME, "Prime Drive Rentals"));
            populateBankingForm(settingsByKey);
        } catch (SQLException exception) {
            AlertUtil.showError("Settings", "Settings could not be loaded.", exception.getMessage());
        }
    }

    @FXML
    private void handleSaveUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        String role = userRoleComboBox.getValue();

        if (!validateCommonUserForm()) {
            AlertUtil.showWarning("Users", "Please complete the user form.", "Name, username, email, phone, and role are required.");
            return;
        }
        if (selectedUser == null && "STAFF".equals(role)) {
            AlertUtil.showWarning("Users", "Use staff management.", "New staff accounts should be created from the staff section.");
            return;
        }
        if (selectedUser != null && !selectedUser.getRole().equalsIgnoreCase(role)) {
            AlertUtil.showWarning("Users", "Role change blocked.", "Create a new account if you need a different role.");
            return;
        }

        try {
            if (userDAO.usernameExists(userUsernameField.getText().trim(), selectedUser == null ? null : selectedUser.getUserId())) {
                AlertUtil.showWarning("Users", "Username already exists.", "Use a different username.");
                return;
            }
            if (userDAO.emailExists(userEmailField.getText().trim(), selectedUser == null ? null : selectedUser.getUserId())) {
                AlertUtil.showWarning("Users", "Email already exists.", "Use a different email address.");
                return;
            }

            User user = buildUserFromForm(selectedUser == null ? 0 : selectedUser.getUserId(), role);
            String password = userPasswordField.getText().trim();
            if (selectedUser == null && !InputValidator.isStrongPassword(password)) {
                AlertUtil.showWarning("Users", "Password is required.", "Provide at least 6 characters for new user accounts.");
                return;
            }
            if (selectedUser != null && !password.isBlank()) {
                user.setPasswordHash(password);
            }

            if ("ADMIN".equals(role)) {
                Admin admin = new Admin();
                admin.setAccessLevel(userAccessLevelField.getText().isBlank() ? "STANDARD_ADMIN" : userAccessLevelField.getText().trim());
                adminDAO.saveAdminAccount(user, admin, password);
            } else if ("CUSTOMER".equals(role)) {
                if (!InputValidator.isNotBlank(userAddressArea.getText()) || !InputValidator.isNotBlank(userLicenseField.getText())) {
                    AlertUtil.showWarning("Users", "Customer profile is incomplete.", "Address and license number are required.");
                    return;
                }
                Customer customer = new Customer();
                customer.setAddress(userAddressArea.getText().trim());
                customer.setLicenseNumber(userLicenseField.getText().trim());
                customer.setDateOfBirth(userDateOfBirthPicker.getValue());
                customer.setLoyaltyPoints(0);
                customerDAO.saveCustomerAccount(user, customer, password);
            } else {
                userDAO.updateUser(user);
            }

            loadUsers();
            loadStaff();
            clearUserForm();
            AlertUtil.showInfo("Users", "User saved.", "The account details were stored successfully.");
        } catch (SQLException exception) {
            AlertUtil.showError("Users", "User could not be saved.", exception.getMessage());
        }
    }

    @FXML
    private void handleDeleteUser() {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            AlertUtil.showWarning("Users", "No user selected.", "Select a user record first.");
            return;
        }
        if ("admin".equalsIgnoreCase(selectedUser.getUsername())) {
            AlertUtil.showWarning("Users", "Default admin cannot be deleted.", "Keep the seed administrator account available.");
            return;
        }
        if (!AlertUtil.confirm("Users", "Delete selected user?", "This also removes any linked role profile.")) {
            return;
        }

        try {
            userDAO.deleteUser(selectedUser.getUserId());
            loadUsers();
            loadStaff();
            clearUserForm();
        } catch (SQLException exception) {
            AlertUtil.showError("Users", "User could not be deleted.", exception.getMessage());
        }
    }

    @FXML
    private void handleResetUserForm() {
        clearUserForm();
    }

    @FXML
    private void handleSaveStaff() {
        Staff selectedStaff = staffTable.getSelectionModel().getSelectedItem();
        if (!validateStaffForm()) {
            AlertUtil.showWarning("Staff", "Please complete the staff form.", "All main staff fields are required.");
            return;
        }

        try {
            Integer excludeUserId = selectedStaff == null ? null : selectedStaff.getUserId();
            if (userDAO.usernameExists(staffUsernameField.getText().trim(), excludeUserId)) {
                AlertUtil.showWarning("Staff", "Username already exists.", "Use a different username.");
                return;
            }
            if (userDAO.emailExists(staffEmailField.getText().trim(), excludeUserId)) {
                AlertUtil.showWarning("Staff", "Email already exists.", "Use a different email address.");
                return;
            }

            User user = new User();
            user.setUserId(selectedStaff == null ? 0 : selectedStaff.getUserId());
            user.setUsername(staffUsernameField.getText().trim());
            user.setRole("STAFF");
            user.setFullName(staffFullNameField.getText().trim());
            user.setEmail(staffEmailField.getText().trim());
            user.setPhone(staffPhoneField.getText().trim());
            user.setActive(staffActiveCheckBox.isSelected());

            String password = staffPasswordField.getText().trim();
            if (selectedStaff == null && !InputValidator.isStrongPassword(password)) {
                AlertUtil.showWarning("Staff", "Password is required.", "Provide at least 6 characters for new staff accounts.");
                return;
            }
            if (selectedStaff != null && !password.isBlank()) {
                user.setPasswordHash(password);
            }

            Staff staff = new Staff();
            if (selectedStaff != null) {
                staff.setStaffId(selectedStaff.getStaffId());
            }
            staff.setPosition(staffPositionField.getText().trim());
            staff.setHireDate(staffHireDatePicker.getValue());
            staff.setNotes(staffNotesArea.getText().trim());

            staffDAO.saveStaffAccount(user, staff, password);
            loadUsers();
            loadStaff();
            clearStaffForm();
            AlertUtil.showInfo("Staff", "Staff saved.", "The staff profile was stored successfully.");
        } catch (SQLException exception) {
            AlertUtil.showError("Staff", "Staff could not be saved.", exception.getMessage());
        }
    }

    @FXML
    private void handleDeleteStaff() {
        Staff selectedStaff = staffTable.getSelectionModel().getSelectedItem();
        if (selectedStaff == null) {
            AlertUtil.showWarning("Staff", "No staff selected.", "Select a staff record first.");
            return;
        }
        if (SessionManager.getCurrentUser() != null && SessionManager.getCurrentUser().getUserId() == selectedStaff.getUserId()) {
            AlertUtil.showWarning("Staff", "You are signed in with this account.", "You cannot delete your own active account.");
            return;
        }
        if (!AlertUtil.confirm("Staff", "Delete selected staff?", "This will also remove the login account.")) {
            return;
        }

        try {
            userDAO.deleteUser(selectedStaff.getUserId());
            loadUsers();
            loadStaff();
            clearStaffForm();
        } catch (SQLException exception) {
            AlertUtil.showError("Staff", "Staff account could not be deleted.", exception.getMessage());
        }
    }

    @FXML
    private void handleResetStaffForm() {
        clearStaffForm();
    }

    @FXML
    private void handleSaveVehicle() {
        Vehicle selectedVehicle = vehiclesTable.getSelectionModel().getSelectedItem();
        if (!validateVehicleForm()) {
            AlertUtil.showWarning("Vehicles", "Please complete the vehicle form.", "All core vehicle details are required.");
            return;
        }

        try {
            Vehicle vehicle = new Vehicle();
            vehicle.setVehicleId(selectedVehicle == null ? 0 : selectedVehicle.getVehicleId());
            vehicle.setRegistrationNumber(vehicleRegistrationField.getText().trim());
            vehicle.setBrand(vehicleBrandField.getText().trim());
            vehicle.setModel(vehicleModelField.getText().trim());
            vehicle.setCategory(vehicleCategoryField.getText().trim());
            vehicle.setModelYear(parseInt(vehicleYearField.getText(), "Vehicle year"));
            vehicle.setTransmission(vehicleTransmissionComboBox.getValue());
            vehicle.setFuelType(vehicleFuelField.getText().trim());
            vehicle.setSeatingCapacity(parseInt(vehicleCapacityField.getText(), "Seating capacity"));
            vehicle.setMileage(parseInt(vehicleMileageField.getText(), "Mileage"));
            vehicle.setColor(vehicleColorField.getText().trim());
            vehicle.setAvailabilityStatus(vehicleAvailabilityComboBox.getValue());
            vehicle.setConditionStatus(vehicleConditionField.getText().trim());
            vehicle.setPricingPlanId(vehiclePricingPlanComboBox.getValue().getPricingPlanId());
            vehicle.setActive(vehicleActiveCheckBox.isSelected());

            vehicleDAO.saveVehicle(vehicle);
            loadVehicles();
            clearVehicleForm();
            AlertUtil.showInfo("Vehicles", "Vehicle saved.", "Vehicle information was stored successfully.");
        } catch (SQLException | IllegalArgumentException exception) {
            AlertUtil.showError("Vehicles", "Vehicle could not be saved.", exception.getMessage());
        }
    }

    @FXML
    private void handleDeleteVehicle() {
        Vehicle selectedVehicle = vehiclesTable.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null) {
            AlertUtil.showWarning("Vehicles", "No vehicle selected.", "Select a vehicle record first.");
            return;
        }
        if (!AlertUtil.confirm("Vehicles", "Delete selected vehicle?", "This removes the vehicle from the fleet.")) {
            return;
        }

        try {
            vehicleDAO.deleteVehicle(selectedVehicle.getVehicleId());
            loadVehicles();
            clearVehicleForm();
        } catch (SQLException exception) {
            AlertUtil.showError("Vehicles", "Vehicle could not be deleted.", exception.getMessage());
        }
    }

    @FXML
    private void handleResetVehicleForm() {
        clearVehicleForm();
    }

    @FXML
    private void handleSavePricingPlan() {
        PricingPlan selectedPlan = pricingTable.getSelectionModel().getSelectedItem();
        if (!validatePricingForm()) {
            AlertUtil.showWarning("Pricing", "Please complete the pricing form.", "All pricing values are required.");
            return;
        }

        try {
            PricingPlan pricingPlan = new PricingPlan();
            pricingPlan.setPricingPlanId(selectedPlan == null ? 0 : selectedPlan.getPricingPlanId());
            pricingPlan.setPlanName(pricingNameField.getText().trim());
            pricingPlan.setDailyRate(parseDecimal(pricingDailyRateField.getText(), "Daily rate"));
            pricingPlan.setWeeklyDiscount(parseDecimal(pricingWeeklyDiscountField.getText(), "Weekly discount"));
            pricingPlan.setMonthlyDiscount(parseDecimal(pricingMonthlyDiscountField.getText(), "Monthly discount"));
            pricingPlan.setSecurityDeposit(parseDecimal(pricingDepositField.getText(), "Security deposit"));
            pricingPlan.setLateFeePerDay(parseDecimal(pricingLateFeeField.getText(), "Late fee"));
            pricingPlan.setDescription(pricingDescriptionArea.getText().trim());
            pricingPlan.setActive(pricingActiveCheckBox.isSelected());

            pricingPlanDAO.savePricingPlan(pricingPlan);
            loadPricingPlans();
            loadVehicles();
            clearPricingForm();
            AlertUtil.showInfo("Pricing", "Pricing plan saved.", "Pricing details were stored successfully.");
        } catch (SQLException | IllegalArgumentException exception) {
            AlertUtil.showError("Pricing", "Pricing plan could not be saved.", exception.getMessage());
        }
    }

    @FXML
    private void handleDeletePricingPlan() {
        PricingPlan selectedPlan = pricingTable.getSelectionModel().getSelectedItem();
        if (selectedPlan == null) {
            AlertUtil.showWarning("Pricing", "No pricing plan selected.", "Select a pricing plan first.");
            return;
        }
        if (!AlertUtil.confirm("Pricing", "Delete selected pricing plan?", "Make sure no active vehicles depend on it.")) {
            return;
        }

        try {
            pricingPlanDAO.deletePricingPlan(selectedPlan.getPricingPlanId());
            loadPricingPlans();
            loadVehicles();
            clearPricingForm();
        } catch (SQLException exception) {
            AlertUtil.showError("Pricing", "Pricing plan could not be deleted.", exception.getMessage());
        }
    }

    @FXML
    private void handleResetPricingForm() {
        clearPricingForm();
    }

    @FXML
    private void handleConfirmReservation() {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            AlertUtil.showWarning("Reservations", "No reservation selected.", "Select a reservation first.");
            return;
        }
        if (!"COMPLETED".equalsIgnoreCase(reservation.getPaymentStatus())) {
            AlertUtil.showWarning("Reservations", "Payment is not completed.", "Verify the payment before confirming this reservation.");
            return;
        }

        try {
            reservationDAO.updateReservationStatus(reservation.getReservationId(), "CONFIRMED");
            loadReservations();
            loadVehicles();
        } catch (SQLException exception) {
            AlertUtil.showError("Reservations", "Reservation could not be confirmed.", exception.getMessage());
        }
    }

    @FXML
    private void handleCancelReservation() {
        Reservation reservation = reservationsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            AlertUtil.showWarning("Reservations", "No reservation selected.", "Select a reservation first.");
            return;
        }
        if (!AlertUtil.confirm("Reservations", "Cancel reservation?", "This will release the linked vehicle.")) {
            return;
        }

        try {
            reservationDAO.updateReservationStatus(reservation.getReservationId(), "CANCELLED");
            loadReservations();
            loadVehicles();
        } catch (SQLException exception) {
            AlertUtil.showError("Reservations", "Reservation could not be cancelled.", exception.getMessage());
        }
    }

    @FXML
    private void handleMarkPaymentCompleted() {
        handleVerifyPayment("COMPLETED");
    }

    @FXML
    private void handleMarkPaymentFailed() {
        handleVerifyPayment("FAILED");
    }

    @FXML
    private void handleSaveBanking() {
        if (!InputValidator.isNotBlank(bankNameField.getText())
                || !InputValidator.isNotBlank(bankAccountNameField.getText())
                || !InputValidator.isNotBlank(bankAccountNumberField.getText())) {
            AlertUtil.showWarning(
                    "Banking",
                    "Core banking details are required.",
                    "Provide the bank name, account holder, and account number before saving.");
            return;
        }

        try {
            saveSettingValue(SETTING_BANK_NAME, bankNameField.getText(), "Primary bank name shown to customers for payments.");
            saveSettingValue(SETTING_BANK_ACCOUNT_NAME, bankAccountNameField.getText(), "Account holder name for customer payments.");
            saveSettingValue(SETTING_BANK_ACCOUNT_NUMBER, bankAccountNumberField.getText(), "Account number customers should pay into.");
            saveSettingValue(SETTING_BANK_BRANCH, bankBranchField.getText(), "Preferred bank branch for deposits and transfers.");
            saveSettingValue(SETTING_BANK_SWIFT_CODE, bankSwiftCodeField.getText(), "SWIFT code used for bank transfers when needed.");
            saveSettingValue(
                    SETTING_BANK_PAYMENT_INSTRUCTIONS,
                    bankPaymentInstructionsArea.getText(),
                    "Extra payment instructions shown to customers during payment submission.");
            loadSettings();
            AlertUtil.showInfo("Banking", "Banking details saved.", "Customers will now see the updated payment instructions.");
        } catch (SQLException exception) {
            AlertUtil.showError("Banking", "Banking details could not be saved.", exception.getMessage());
        }
    }

    @FXML
    private void handleResetBanking() {
        loadSettings();
    }

    @FXML
    private void handleSaveSetting() {
        if (!InputValidator.isNotBlank(settingKeyField.getText()) || !InputValidator.isNotBlank(settingValueField.getText())) {
            AlertUtil.showWarning("Settings", "Setting key and value are required.", "Provide both fields before saving.");
            return;
        }

        try {
            settingsDAO.saveSetting(new SystemSetting(
                    settingKeyField.getText().trim(),
                    settingValueField.getText().trim(),
                    settingDescriptionArea.getText().trim()));
            loadSettings();
            clearSettingForm();
        } catch (SQLException exception) {
            AlertUtil.showError("Settings", "Setting could not be saved.", exception.getMessage());
        }
    }

    @FXML
    private void handleResetSettingForm() {
        clearSettingForm();
    }

    private void handleVerifyPayment(String status) {
        Payment payment = paymentsTable.getSelectionModel().getSelectedItem();
        if (payment == null) {
            AlertUtil.showWarning("Payments", "No payment selected.", "Select a payment record first.");
            return;
        }

        try {
            Integer adminId = adminDAO.getAdminIdByUserId(SessionManager.getCurrentUser().getUserId());
            if (adminId == null) {
                AlertUtil.showError("Payments", "Admin profile missing.", "The current admin account is not linked correctly.");
                return;
            }

            paymentDAO.verifyPayment(payment.getPaymentId(), adminId, status, paymentRemarksArea.getText().trim());
            loadPayments();
            loadReservations();
        } catch (SQLException exception) {
            AlertUtil.showError("Payments", "Payment could not be updated.", exception.getMessage());
        }
    }

    private void showSection(VBox activeSection) {
        java.util.List<VBox> sections = java.util.List.of(
                usersSection,
                staffSection,
                vehiclesSection,
                pricingSection,
                reservationsSection,
                bankingSection,
                paymentsSection,
                reportsSection,
                settingsSection);

        for (VBox section : sections) {
            boolean visible = section == activeSection;
            section.setVisible(visible);
            section.setManaged(visible);
        }
    }

    private boolean validateCommonUserForm() {
        return InputValidator.isNotBlank(userFullNameField.getText())
                && InputValidator.isUsername(userUsernameField.getText())
                && InputValidator.isEmail(userEmailField.getText())
                && InputValidator.isPhone(userPhoneField.getText())
                && userRoleComboBox.getValue() != null;
    }

    private boolean validateStaffForm() {
        return InputValidator.isNotBlank(staffFullNameField.getText())
                && InputValidator.isUsername(staffUsernameField.getText())
                && InputValidator.isEmail(staffEmailField.getText())
                && InputValidator.isPhone(staffPhoneField.getText())
                && InputValidator.isNotBlank(staffPositionField.getText())
                && staffHireDatePicker.getValue() != null;
    }

    private boolean validateVehicleForm() {
        return InputValidator.isNotBlank(vehicleRegistrationField.getText())
                && InputValidator.isNotBlank(vehicleBrandField.getText())
                && InputValidator.isNotBlank(vehicleModelField.getText())
                && InputValidator.isNotBlank(vehicleCategoryField.getText())
                && InputValidator.isPositiveNumber(vehicleYearField.getText())
                && vehicleTransmissionComboBox.getValue() != null
                && InputValidator.isPositiveNumber(vehicleCapacityField.getText())
                && InputValidator.isPositiveNumber(vehicleMileageField.getText())
                && vehicleAvailabilityComboBox.getValue() != null
                && vehiclePricingPlanComboBox.getValue() != null;
    }

    private boolean validatePricingForm() {
        return InputValidator.isNotBlank(pricingNameField.getText())
                && InputValidator.isPositiveNumber(pricingDailyRateField.getText())
                && InputValidator.isPositiveNumber(pricingWeeklyDiscountField.getText())
                && InputValidator.isPositiveNumber(pricingMonthlyDiscountField.getText())
                && InputValidator.isPositiveNumber(pricingDepositField.getText())
                && InputValidator.isPositiveNumber(pricingLateFeeField.getText());
    }

    private User buildUserFromForm(int userId, String role) {
        User user = new User();
        user.setUserId(userId);
        user.setFullName(userFullNameField.getText().trim());
        user.setUsername(userUsernameField.getText().trim());
        user.setEmail(userEmailField.getText().trim());
        user.setPhone(userPhoneField.getText().trim());
        user.setRole(role);
        user.setActive(userActiveCheckBox.isSelected());
        return user;
    }

    private void populateUserForm(User user) {
        clearUserForm(false);
        if (user == null) {
            return;
        }

        userFullNameField.setText(user.getFullName());
        userUsernameField.setText(user.getUsername());
        userEmailField.setText(user.getEmail());
        userPhoneField.setText(user.getPhone());
        userRoleComboBox.setValue(user.getRole());
        userActiveCheckBox.setSelected(user.isActive());

        try {
            if ("CUSTOMER".equalsIgnoreCase(user.getRole())) {
                Customer customer = customerDAO.getCustomerByUserId(user.getUserId());
                if (customer != null) {
                    userAddressArea.setText(customer.getAddress());
                    userLicenseField.setText(customer.getLicenseNumber());
                    userDateOfBirthPicker.setValue(customer.getDateOfBirth());
                }
            } else if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                Admin admin = adminDAO.getAdminByUserId(user.getUserId());
                if (admin != null) {
                    userAccessLevelField.setText(admin.getAccessLevel());
                }
            }
        } catch (SQLException exception) {
            AlertUtil.showError("Users", "Selected profile could not be loaded.", exception.getMessage());
        }
    }

    private void populateStaffForm(Staff staff) {
        clearStaffForm(false);
        if (staff == null) {
            return;
        }
        staffFullNameField.setText(staff.getFullName());
        staffUsernameField.setText(staff.getUsername());
        staffEmailField.setText(staff.getEmail());
        staffPhoneField.setText(staff.getPhone());
        staffPositionField.setText(staff.getPosition());
        staffHireDatePicker.setValue(staff.getHireDate());
        staffNotesArea.setText(staff.getNotes());
        staffActiveCheckBox.setSelected(staff.isActive());
    }

    private void populateVehicleForm(Vehicle vehicle) {
        clearVehicleForm(false);
        if (vehicle == null) {
            return;
        }
        vehicleRegistrationField.setText(vehicle.getRegistrationNumber());
        vehicleBrandField.setText(vehicle.getBrand());
        vehicleModelField.setText(vehicle.getModel());
        vehicleCategoryField.setText(vehicle.getCategory());
        vehicleYearField.setText(String.valueOf(vehicle.getModelYear()));
        vehicleTransmissionComboBox.setValue(vehicle.getTransmission());
        vehicleFuelField.setText(vehicle.getFuelType());
        vehicleCapacityField.setText(String.valueOf(vehicle.getSeatingCapacity()));
        vehicleMileageField.setText(String.valueOf(vehicle.getMileage()));
        vehicleColorField.setText(vehicle.getColor());
        vehicleAvailabilityComboBox.setValue(vehicle.getAvailabilityStatus());
        vehicleConditionField.setText(vehicle.getConditionStatus());
        vehicleActiveCheckBox.setSelected(vehicle.isActive());
        selectPricingPlan(vehicle.getPricingPlanId());
    }

    private void populatePricingForm(PricingPlan pricingPlan) {
        clearPricingForm(false);
        if (pricingPlan == null) {
            return;
        }
        pricingNameField.setText(pricingPlan.getPlanName());
        pricingDailyRateField.setText(pricingPlan.getDailyRate().toPlainString());
        pricingWeeklyDiscountField.setText(pricingPlan.getWeeklyDiscount().toPlainString());
        pricingMonthlyDiscountField.setText(pricingPlan.getMonthlyDiscount().toPlainString());
        pricingDepositField.setText(pricingPlan.getSecurityDeposit().toPlainString());
        pricingLateFeeField.setText(pricingPlan.getLateFeePerDay().toPlainString());
        pricingDescriptionArea.setText(pricingPlan.getDescription());
        pricingActiveCheckBox.setSelected(pricingPlan.isActive());
    }

    private void showReservationDetails(Reservation reservation) {
        if (reservation == null) {
            reservationSummaryLabel.setText("Select a reservation to review.");
            reservationNotesArea.clear();
            return;
        }
        reservationSummaryLabel.setText(
                "Reservation " + reservation.getReservationCode()
                        + " | Customer: " + reservation.getCustomerName()
                        + " | Vehicle: " + reservation.getVehicleDisplayName()
                        + " | Status: " + reservation.getStatus()
                        + " | Payment: " + reservation.getPaymentStatus());
        reservationNotesArea.setText(reservation.getReservationNotes() == null ? "" : reservation.getReservationNotes());
    }

    private void showPaymentDetails(Payment payment) {
        if (payment == null) {
            paymentSummaryLabel.setText("Select a payment to review.");
            paymentRemarksArea.clear();
            return;
        }
        paymentSummaryLabel.setText(
                "Payment #" + payment.getPaymentId()
                        + " | Reservation: " + payment.getReservationCode()
                        + " | Customer: " + payment.getCustomerName()
                        + " | Status: " + payment.getStatus());
        paymentRemarksArea.setText(payment.getRemarks() == null ? "" : payment.getRemarks());
    }

    private void populateSettingForm(SystemSetting setting) {
        clearSettingForm(false);
        if (setting == null) {
            return;
        }
        settingKeyField.setText(setting.getSettingKey());
        settingValueField.setText(setting.getSettingValue());
        settingDescriptionArea.setText(setting.getDescription());
    }

    private void populateBankingForm(Map<String, String> settingsByKey) {
        bankNameField.setText(settingsByKey.getOrDefault(SETTING_BANK_NAME, ""));
        bankAccountNameField.setText(settingsByKey.getOrDefault(SETTING_BANK_ACCOUNT_NAME, ""));
        bankAccountNumberField.setText(settingsByKey.getOrDefault(SETTING_BANK_ACCOUNT_NUMBER, ""));
        bankBranchField.setText(settingsByKey.getOrDefault(SETTING_BANK_BRANCH, ""));
        bankSwiftCodeField.setText(settingsByKey.getOrDefault(SETTING_BANK_SWIFT_CODE, ""));
        bankPaymentInstructionsArea.setText(settingsByKey.getOrDefault(SETTING_BANK_PAYMENT_INSTRUCTIONS, ""));
    }

    private void selectPricingPlan(int pricingPlanId) {
        for (PricingPlan pricingPlan : vehiclePricingPlanComboBox.getItems()) {
            if (pricingPlan.getPricingPlanId() == pricingPlanId) {
                vehiclePricingPlanComboBox.setValue(pricingPlan);
                break;
            }
        }
    }

    private void clearUserForm() {
        clearUserForm(true);
    }

    private void clearUserForm(boolean clearSelection) {
        if (clearSelection) {
            usersTable.getSelectionModel().clearSelection();
        }
        userFullNameField.clear();
        userUsernameField.clear();
        userEmailField.clear();
        userPhoneField.clear();
        userPasswordField.clear();
        userRoleComboBox.setValue("CUSTOMER");
        userAccessLevelField.clear();
        userLicenseField.clear();
        userDateOfBirthPicker.setValue(null);
        userAddressArea.clear();
        userActiveCheckBox.setSelected(true);
    }

    private void clearStaffForm() {
        clearStaffForm(true);
    }

    private void clearStaffForm(boolean clearSelection) {
        if (clearSelection) {
            staffTable.getSelectionModel().clearSelection();
        }
        staffFullNameField.clear();
        staffUsernameField.clear();
        staffEmailField.clear();
        staffPhoneField.clear();
        staffPasswordField.clear();
        staffPositionField.clear();
        staffHireDatePicker.setValue(LocalDate.now());
        staffNotesArea.clear();
        staffActiveCheckBox.setSelected(true);
    }

    private void clearVehicleForm() {
        clearVehicleForm(true);
    }

    private void clearVehicleForm(boolean clearSelection) {
        if (clearSelection) {
            vehiclesTable.getSelectionModel().clearSelection();
        }
        vehicleRegistrationField.clear();
        vehicleBrandField.clear();
        vehicleModelField.clear();
        vehicleCategoryField.clear();
        vehicleYearField.clear();
        vehicleTransmissionComboBox.setValue("Automatic");
        vehicleFuelField.clear();
        vehicleCapacityField.clear();
        vehicleMileageField.clear();
        vehicleColorField.clear();
        vehicleAvailabilityComboBox.setValue("AVAILABLE");
        vehicleConditionField.clear();
        vehiclePricingPlanComboBox.setValue(null);
        vehicleActiveCheckBox.setSelected(true);
    }

    private void clearPricingForm() {
        clearPricingForm(true);
    }

    private void clearPricingForm(boolean clearSelection) {
        if (clearSelection) {
            pricingTable.getSelectionModel().clearSelection();
        }
        pricingNameField.clear();
        pricingDailyRateField.clear();
        pricingWeeklyDiscountField.setText("0");
        pricingMonthlyDiscountField.setText("0");
        pricingDepositField.setText("0");
        pricingLateFeeField.setText("0");
        pricingDescriptionArea.clear();
        pricingActiveCheckBox.setSelected(true);
    }

    private void clearSettingForm() {
        clearSettingForm(true);
    }

    private void clearSettingForm(boolean clearSelection) {
        if (clearSelection) {
            settingsTable.getSelectionModel().clearSelection();
        }
        settingKeyField.clear();
        settingValueField.clear();
        settingDescriptionArea.clear();
    }

    private Map<String, String> toSettingMap(List<SystemSetting> settings) {
        Map<String, String> settingsByKey = new HashMap<>();
        for (SystemSetting setting : settings) {
            settingsByKey.put(setting.getSettingKey(), setting.getSettingValue());
        }
        return settingsByKey;
    }

    private void saveSettingValue(String key, String value, String description) throws SQLException {
        settingsDAO.saveSetting(new SystemSetting(key, value == null ? "" : value.trim(), description));
    }

    private String formatReportSummary(ReportSummary reportSummary) {
        return reportSummary.getPeriodLabel()
                + " | Reservations: " + reportSummary.getReservationCount()
                + " | Active Rentals: " + reportSummary.getActiveRentals()
                + " | Completed Payments: " + reportSummary.getCompletedPayments()
                + " | Pending Payments: " + reportSummary.getPendingPayments()
                + " | Revenue: $" + reportSummary.getRevenue();
    }

    private int parseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid whole number.");
        }
    }

    private BigDecimal parseDecimal(String value, String fieldName) {
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(fieldName + " must be a valid number.");
        }
    }
}
