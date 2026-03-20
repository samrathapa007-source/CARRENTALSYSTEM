package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;

import model.ReportSummary;

public class ReportDAO extends BaseDAO {

    public ReportSummary generateDailyReport(LocalDate reportDate) throws SQLException {
        String label = "Daily Report - " + reportDate;
        return generateReport(
                label,
                reportDate,
                reportDate,
                "DATE(r.created_at) BETWEEN ? AND ?",
                "DATE(pay.created_at) BETWEEN ? AND ?");
    }

    public ReportSummary generateMonthlyReport(LocalDate anyDateInMonth) throws SQLException {
        YearMonth month = YearMonth.from(anyDateInMonth);
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();
        String label = "Monthly Report - " + month;
        return generateReport(
                label,
                startDate,
                endDate,
                "DATE(r.created_at) BETWEEN ? AND ?",
                "DATE(pay.created_at) BETWEEN ? AND ?");
    }

    private ReportSummary generateReport(String label, LocalDate startDate, LocalDate endDate, String reservationFilter,
            String paymentFilter) throws SQLException {
        ReportSummary reportSummary = new ReportSummary();
        reportSummary.setPeriodLabel(label);

        try (Connection connection = getConnection()) {
            String reservationSql = """
                    SELECT COUNT(*) AS reservation_count,
                           SUM(CASE WHEN status = 'CHECKED_OUT' THEN 1 ELSE 0 END) AS active_rentals
                    FROM reservations r
                    WHERE %s
                    """.formatted(reservationFilter);

            try (PreparedStatement statement = connection.prepareStatement(reservationSql)) {
                statement.setDate(1, Date.valueOf(startDate));
                statement.setDate(2, Date.valueOf(endDate));
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        reportSummary.setReservationCount(resultSet.getInt("reservation_count"));
                        reportSummary.setActiveRentals(resultSet.getInt("active_rentals"));
                    }
                }
            }

            String paymentSql = """
                    SELECT SUM(CASE WHEN status = 'COMPLETED' THEN amount ELSE 0 END) AS revenue,
                           SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_payments,
                           SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending_payments
                    FROM payments pay
                    WHERE %s
                    """.formatted(paymentFilter);

            try (PreparedStatement statement = connection.prepareStatement(paymentSql)) {
                statement.setDate(1, Date.valueOf(startDate));
                statement.setDate(2, Date.valueOf(endDate));
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        BigDecimal revenue = resultSet.getBigDecimal("revenue");
                        reportSummary.setRevenue(revenue == null ? BigDecimal.ZERO : revenue);
                        reportSummary.setCompletedPayments(resultSet.getInt("completed_payments"));
                        reportSummary.setPendingPayments(resultSet.getInt("pending_payments"));
                    }
                }
            }
        }

        return reportSummary;
    }
}
