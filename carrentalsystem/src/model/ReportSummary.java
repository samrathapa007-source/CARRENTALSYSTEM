package model;

import java.math.BigDecimal;

public class ReportSummary {

    private String periodLabel;
    private int reservationCount;
    private int activeRentals;
    private int completedPayments;
    private int pendingPayments;
    private BigDecimal revenue;

    public ReportSummary() {
    }

    public String getPeriodLabel() {
        return periodLabel;
    }

    public void setPeriodLabel(String periodLabel) {
        this.periodLabel = periodLabel;
    }

    public int getReservationCount() {
        return reservationCount;
    }

    public void setReservationCount(int reservationCount) {
        this.reservationCount = reservationCount;
    }

    public int getActiveRentals() {
        return activeRentals;
    }

    public void setActiveRentals(int activeRentals) {
        this.activeRentals = activeRentals;
    }

    public int getCompletedPayments() {
        return completedPayments;
    }

    public void setCompletedPayments(int completedPayments) {
        this.completedPayments = completedPayments;
    }

    public int getPendingPayments() {
        return pendingPayments;
    }

    public void setPendingPayments(int pendingPayments) {
        this.pendingPayments = pendingPayments;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}
