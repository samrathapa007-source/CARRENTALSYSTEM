package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import application.SceneManager;
import dao.ReservationDAO;
import dao.StaffDAO;
import dao.VehicleDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import model.Reservation;
import model.Staff;
import model.User;
import model.Vehicle;
import util.AlertUtil;
import util.InputValidator;
import util.SessionManager;

public class StaffDashboardController {

    @FXML private Label staffNameLabel;

    @FXML private VBox documentsSection;
    @FXML private VBox checkoutSection;
    @FXML private VBox checkinSection;
    @FXML private VBox inspectionSection;

    @FXML private TableView<Reservation> documentsTable;
    @FXML private TableColumn<Reservation, String> documentsCodeColumn;
    @FXML private TableColumn<Reservation, String> documentsCustomerColumn;
    @FXML private TableColumn<Reservation, String> documentsVehicleColumn;
    @FXML private TableColumn<Reservation, LocalDate> documentsPickupColumn;
    @FXML private TableColumn<Reservation, String> documentsStatusColumn;
    @FXML private TextArea documentsNotesArea;

    @FXML private TableView<Reservation> checkoutTable;
    @FXML private TableColumn<Reservation, String> checkoutCodeColumn;
    @FXML private TableColumn<Reservation, String> checkoutCustomerColumn;
    @FXML private TableColumn<Reservation, String> checkoutVehicleColumn;
    @FXML private TableColumn<Reservation, LocalDate> checkoutPickupColumn;
    @FXML private TableColumn<Reservation, LocalDate> checkoutReturnColumn;
    @FXML private TableColumn<Reservation, String> checkoutPaymentColumn;
    @FXML private TextField checkoutConditionField;
    @FXML private TextArea checkoutNotesArea;

    @FXML private TableView<Reservation> checkinTable;
    @FXML private TableColumn<Reservation, String> checkinCodeColumn;
    @FXML private TableColumn<Reservation, String> checkinCustomerColumn;
    @FXML private TableColumn<Reservation, String> checkinVehicleColumn;
    @FXML private TableColumn<Reservation, LocalDate> checkinPickupColumn;
    @FXML private TableColumn<Reservation, LocalDate> checkinReturnColumn;
    @FXML private TableColumn<Reservation, String> checkinStatusColumn;
    @FXML private TextField checkinConditionField;
    @FXML private TextArea checkinNotesArea;

    @FXML private TableView<Vehicle> inspectionTable;
    @FXML private TableColumn<Vehicle, String> inspectionRegistrationColumn;
    @FXML private TableColumn<Vehicle, String> inspectionNameColumn;
    @FXML private TableColumn<Vehicle, String> inspectionAvailabilityColumn;
    @FXML private TableColumn<Vehicle, String> inspectionConditionColumn;
    @FXML private ComboBox<String> inspectionStatusComboBox;
    @FXML private TextField inspectionConditionField;

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final StaffDAO staffDAO = new StaffDAO();

    private Integer currentStaffId;

    @FXML
    private void initialize() {
        configureTables();
        inspectionStatusComboBox.setItems(FXCollections.observableArrayList("AVAILABLE", "RESERVED", "RENTED", "MAINTENANCE"));
        inspectionStatusComboBox.setValue("AVAILABLE");
        showDocumentsSection();
        loadStaffContext();
        refreshAll();
        inspectionTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> populateInspectionForm(newValue));
    }

    @FXML
    private void showDocumentsSection() {
        showSection(documentsSection);
    }

    @FXML
    private void showCheckoutSection() {
        showSection(checkoutSection);
    }

    @FXML
    private void showCheckinSection() {
        showSection(checkinSection);
    }

    @FXML
    private void showInspectionSection() {
        showSection(inspectionSection);
    }

    @FXML
    private void handleVerifyDocuments() {
        Reservation reservation = documentsTable.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            AlertUtil.showWarning("Documents", "No reservation selected.", "Select a reservation first.");
            return;
        }

        try {
            reservationDAO.verifyDocuments(reservation.getReservationId(), buildStaffNote(documentsNotesArea.getText()));
            documentsNotesArea.clear();
            refreshReservations();
            AlertUtil.showInfo("Documents", "Documents verified.", "The reservation is now ready for the next step.");
        } catch (SQLException exception) {
            AlertUtil.showError("Documents", "Documents could not be verified.", exception.getMessage());
        }
    }

    @FXML
    private void handleCheckOutVehicle() {
        Reservation reservation = checkoutTable.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            AlertUtil.showWarning("Check-Out", "No reservation selected.", "Select a reservation first.");
            return;
        }
        if (!InputValidator.isNotBlank(checkoutConditionField.getText())) {
            AlertUtil.showWarning("Check-Out", "Vehicle condition is required.", "Record the vehicle condition before checkout.");
            return;
        }

        try {
            reservationDAO.checkOutVehicle(
                    reservation.getReservationId(),
                    requireStaffId(),
                    checkoutConditionField.getText().trim(),
                    buildStaffNote(checkoutNotesArea.getText()));
            checkoutConditionField.clear();
            checkoutNotesArea.clear();
            refreshAll();
            AlertUtil.showInfo("Check-Out", "Vehicle checked out.", "The reservation status and vehicle availability were updated.");
        } catch (SQLException exception) {
            AlertUtil.showError("Check-Out", "Vehicle could not be checked out.", exception.getMessage());
        }
    }

    @FXML
    private void handleCheckInVehicle() {
        Reservation reservation = checkinTable.getSelectionModel().getSelectedItem();
        if (reservation == null) {
            AlertUtil.showWarning("Check-In", "No reservation selected.", "Select a reservation first.");
            return;
        }
        if (!InputValidator.isNotBlank(checkinConditionField.getText())) {
            AlertUtil.showWarning("Check-In", "Vehicle condition is required.", "Record the returned vehicle condition.");
            return;
        }

        try {
            reservationDAO.checkInVehicle(
                    reservation.getReservationId(),
                    requireStaffId(),
                    checkinConditionField.getText().trim(),
                    buildStaffNote(checkinNotesArea.getText()));
            checkinConditionField.clear();
            checkinNotesArea.clear();
            refreshAll();
            AlertUtil.showInfo("Check-In", "Vehicle checked in.", "The rental was completed and the vehicle is available again.");
        } catch (SQLException exception) {
            AlertUtil.showError("Check-In", "Vehicle could not be checked in.", exception.getMessage());
        }
    }

    @FXML
    private void handleUpdateInspection() {
        Vehicle vehicle = inspectionTable.getSelectionModel().getSelectedItem();
        if (vehicle == null) {
            AlertUtil.showWarning("Inspection", "No vehicle selected.", "Select a vehicle first.");
            return;
        }
        if (!InputValidator.isNotBlank(inspectionConditionField.getText()) || inspectionStatusComboBox.getValue() == null) {
            AlertUtil.showWarning("Inspection", "Inspection details are incomplete.", "Provide status and condition notes.");
            return;
        }

        try {
            vehicleDAO.updateVehicleStatus(
                    vehicle.getVehicleId(),
                    inspectionStatusComboBox.getValue(),
                    inspectionConditionField.getText().trim());
            loadVehicles();
            inspectionConditionField.clear();
            AlertUtil.showInfo("Inspection", "Vehicle updated.", "Vehicle condition and availability status were updated.");
        } catch (SQLException exception) {
            AlertUtil.showError("Inspection", "Vehicle could not be updated.", exception.getMessage());
        }
    }

    @FXML
    private void handleRefreshStaffData() {
        refreshAll();
    }

    @FXML
    private void handleLogout() {
        if (!AlertUtil.confirm("Logout", "Sign out of the staff dashboard?", "You will return to the login screen.")) {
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
        documentsCodeColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        documentsCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        documentsVehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleDisplayName"));
        documentsPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupDate"));
        documentsStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        checkoutCodeColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        checkoutCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        checkoutVehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleDisplayName"));
        checkoutPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupDate"));
        checkoutReturnColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        checkoutPaymentColumn.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));

        checkinCodeColumn.setCellValueFactory(new PropertyValueFactory<>("reservationCode"));
        checkinCustomerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        checkinVehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleDisplayName"));
        checkinPickupColumn.setCellValueFactory(new PropertyValueFactory<>("pickupDate"));
        checkinReturnColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        checkinStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        inspectionRegistrationColumn.setCellValueFactory(new PropertyValueFactory<>("registrationNumber"));
        inspectionNameColumn.setCellValueFactory(new PropertyValueFactory<>("displayName"));
        inspectionAvailabilityColumn.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        inspectionConditionColumn.setCellValueFactory(new PropertyValueFactory<>("conditionStatus"));
    }

    private void loadStaffContext() {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            return;
        }

        staffNameLabel.setText(currentUser.getFullName() + " (" + currentUser.getUsername() + ")");
        try {
            Staff staff = staffDAO.getStaffByUserId(currentUser.getUserId());
            currentStaffId = staff == null ? null : staff.getStaffId();
        } catch (SQLException exception) {
            AlertUtil.showError("Staff", "Staff profile could not be loaded.", exception.getMessage());
        }
    }

    private void refreshAll() {
        refreshReservations();
        loadVehicles();
    }

    private void refreshReservations() {
        try {
            documentsTable.setItems(FXCollections.observableArrayList(reservationDAO.getPendingDocumentReservations()));
            checkoutTable.setItems(FXCollections.observableArrayList(reservationDAO.getReservationsReadyForCheckout()));
            checkinTable.setItems(FXCollections.observableArrayList(reservationDAO.getCheckedOutReservations()));
        } catch (SQLException exception) {
            AlertUtil.showError("Reservations", "Operational reservation lists could not be loaded.", exception.getMessage());
        }
    }

    private void loadVehicles() {
        try {
            List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
            inspectionTable.setItems(FXCollections.observableArrayList(vehicles));
        } catch (SQLException exception) {
            AlertUtil.showError("Vehicles", "Vehicles could not be loaded.", exception.getMessage());
        }
    }

    private void populateInspectionForm(Vehicle vehicle) {
        if (vehicle == null) {
            inspectionStatusComboBox.setValue("AVAILABLE");
            inspectionConditionField.clear();
            return;
        }
        inspectionStatusComboBox.setValue(vehicle.getAvailabilityStatus());
        inspectionConditionField.setText(vehicle.getConditionStatus());
    }

    private void showSection(VBox activeSection) {
        java.util.List<VBox> sections = java.util.List.of(documentsSection, checkoutSection, checkinSection, inspectionSection);
        for (VBox section : sections) {
            boolean visible = section == activeSection;
            section.setVisible(visible);
            section.setManaged(visible);
        }
    }

    private int requireStaffId() throws SQLException {
        if (currentStaffId == null) {
            currentStaffId = staffDAO.getStaffIdByUserId(SessionManager.getCurrentUser().getUserId());
        }
        if (currentStaffId == null) {
            throw new SQLException("Current user is not linked to a staff profile.");
        }
        return currentStaffId;
    }

    private String buildStaffNote(String note) {
        String prefix = SessionManager.getCurrentUser() == null ? "Staff" : SessionManager.getCurrentUser().getFullName();
        String trimmedNote = note == null ? "" : note.trim();
        return trimmedNote.isBlank() ? prefix : prefix + ": " + trimmedNote;
    }
}
