package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Reservation {

    private int reservationId;
    private String reservationCode;
    private int customerId;
    private String customerName;
    private int vehicleId;
    private String vehicleDisplayName;
    private int pricingPlanId;
    private String pricingPlanName;
    private LocalDate pickupDate;
    private LocalDate returnDate;
    private BigDecimal totalAmount;
    private String status;
    private String paymentStatus;
    private boolean documentsVerified;
    private String reservationNotes;
    private String vehicleConditionOut;
    private String vehicleConditionIn;
    private String checkoutNotes;
    private String checkinNotes;
    private Integer checkedOutBy;
    private Integer checkedInBy;
    private LocalDateTime createdAt;

    public Reservation() {
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public String getReservationCode() {
        return reservationCode;
    }

    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleDisplayName() {
        return vehicleDisplayName;
    }

    public void setVehicleDisplayName(String vehicleDisplayName) {
        this.vehicleDisplayName = vehicleDisplayName;
    }

    public int getPricingPlanId() {
        return pricingPlanId;
    }

    public void setPricingPlanId(int pricingPlanId) {
        this.pricingPlanId = pricingPlanId;
    }

    public String getPricingPlanName() {
        return pricingPlanName;
    }

    public void setPricingPlanName(String pricingPlanName) {
        this.pricingPlanName = pricingPlanName;
    }

    public LocalDate getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(LocalDate pickupDate) {
        this.pickupDate = pickupDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public boolean isDocumentsVerified() {
        return documentsVerified;
    }

    public void setDocumentsVerified(boolean documentsVerified) {
        this.documentsVerified = documentsVerified;
    }

    public String getReservationNotes() {
        return reservationNotes;
    }

    public void setReservationNotes(String reservationNotes) {
        this.reservationNotes = reservationNotes;
    }

    public String getVehicleConditionOut() {
        return vehicleConditionOut;
    }

    public void setVehicleConditionOut(String vehicleConditionOut) {
        this.vehicleConditionOut = vehicleConditionOut;
    }

    public String getVehicleConditionIn() {
        return vehicleConditionIn;
    }

    public void setVehicleConditionIn(String vehicleConditionIn) {
        this.vehicleConditionIn = vehicleConditionIn;
    }

    public String getCheckoutNotes() {
        return checkoutNotes;
    }

    public void setCheckoutNotes(String checkoutNotes) {
        this.checkoutNotes = checkoutNotes;
    }

    public String getCheckinNotes() {
        return checkinNotes;
    }

    public void setCheckinNotes(String checkinNotes) {
        this.checkinNotes = checkinNotes;
    }

    public Integer getCheckedOutBy() {
        return checkedOutBy;
    }

    public void setCheckedOutBy(Integer checkedOutBy) {
        this.checkedOutBy = checkedOutBy;
    }

    public Integer getCheckedInBy() {
        return checkedInBy;
    }

    public void setCheckedInBy(Integer checkedInBy) {
        this.checkedInBy = checkedInBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
