package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.PricingPlan;

public class PricingPlanDAO extends BaseDAO {

    public List<PricingPlan> getAllPricingPlans() throws SQLException {
        return getPricingPlans(false);
    }

    public List<PricingPlan> getActivePricingPlans() throws SQLException {
        return getPricingPlans(true);
    }

    public PricingPlan findById(int pricingPlanId) throws SQLException {
        String sql = """
                SELECT pricing_plan_id, plan_name, daily_rate, weekly_discount, monthly_discount,
                       security_deposit, late_fee_per_day, description, active
                FROM pricing_plans
                WHERE pricing_plan_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pricingPlanId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPricingPlan(resultSet);
                }
            }
        }
        return null;
    }

    public void savePricingPlan(PricingPlan pricingPlan) throws SQLException {
        if (pricingPlan.getPricingPlanId() == 0) {
            insertPricingPlan(pricingPlan);
        } else {
            updatePricingPlan(pricingPlan);
        }
    }

    public void deletePricingPlan(int pricingPlanId) throws SQLException {
        String sql = "DELETE FROM pricing_plans WHERE pricing_plan_id = ?";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pricingPlanId);
            statement.executeUpdate();
        }
    }

    private List<PricingPlan> getPricingPlans(boolean onlyActive) throws SQLException {
        List<PricingPlan> plans = new ArrayList<>();
        String sql = """
                SELECT pricing_plan_id, plan_name, daily_rate, weekly_discount, monthly_discount,
                       security_deposit, late_fee_per_day, description, active
                FROM pricing_plans
                %s
                ORDER BY plan_name
                """.formatted(onlyActive ? "WHERE active = TRUE" : "");

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                plans.add(mapPricingPlan(resultSet));
            }
        }

        return plans;
    }

    private void insertPricingPlan(PricingPlan pricingPlan) throws SQLException {
        String sql = """
                INSERT INTO pricing_plans (
                    plan_name, daily_rate, weekly_discount, monthly_discount,
                    security_deposit, late_fee_per_day, description, active
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindPricingPlan(statement, pricingPlan);
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    pricingPlan.setPricingPlanId(generatedKeys.getInt(1));
                }
            }
        }
    }

    private void updatePricingPlan(PricingPlan pricingPlan) throws SQLException {
        String sql = """
                UPDATE pricing_plans
                SET plan_name = ?, daily_rate = ?, weekly_discount = ?, monthly_discount = ?,
                    security_deposit = ?, late_fee_per_day = ?, description = ?, active = ?
                WHERE pricing_plan_id = ?
                """;

        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindPricingPlan(statement, pricingPlan);
            statement.setInt(9, pricingPlan.getPricingPlanId());
            statement.executeUpdate();
        }
    }

    private void bindPricingPlan(PreparedStatement statement, PricingPlan pricingPlan) throws SQLException {
        statement.setString(1, pricingPlan.getPlanName());
        statement.setBigDecimal(2, defaultNumber(pricingPlan.getDailyRate()));
        statement.setBigDecimal(3, defaultNumber(pricingPlan.getWeeklyDiscount()));
        statement.setBigDecimal(4, defaultNumber(pricingPlan.getMonthlyDiscount()));
        statement.setBigDecimal(5, defaultNumber(pricingPlan.getSecurityDeposit()));
        statement.setBigDecimal(6, defaultNumber(pricingPlan.getLateFeePerDay()));
        statement.setString(7, pricingPlan.getDescription());
        statement.setBoolean(8, pricingPlan.isActive());
    }

    private BigDecimal defaultNumber(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private PricingPlan mapPricingPlan(ResultSet resultSet) throws SQLException {
        PricingPlan pricingPlan = new PricingPlan();
        pricingPlan.setPricingPlanId(resultSet.getInt("pricing_plan_id"));
        pricingPlan.setPlanName(resultSet.getString("plan_name"));
        pricingPlan.setDailyRate(resultSet.getBigDecimal("daily_rate"));
        pricingPlan.setWeeklyDiscount(resultSet.getBigDecimal("weekly_discount"));
        pricingPlan.setMonthlyDiscount(resultSet.getBigDecimal("monthly_discount"));
        pricingPlan.setSecurityDeposit(resultSet.getBigDecimal("security_deposit"));
        pricingPlan.setLateFeePerDay(resultSet.getBigDecimal("late_fee_per_day"));
        pricingPlan.setDescription(resultSet.getString("description"));
        pricingPlan.setActive(resultSet.getBoolean("active"));
        return pricingPlan;
    }
}
