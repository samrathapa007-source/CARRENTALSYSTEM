package model;

import java.math.BigDecimal;

public class PricingPlan {

    private int pricingPlanId;
    private String planName;
    private BigDecimal dailyRate;
    private BigDecimal weeklyDiscount;
    private BigDecimal monthlyDiscount;
    private BigDecimal securityDeposit;
    private BigDecimal lateFeePerDay;
    private String description;
    private boolean active;

    public PricingPlan() {
    }

    public int getPricingPlanId() {
        return pricingPlanId;
    }

    public void setPricingPlanId(int pricingPlanId) {
        this.pricingPlanId = pricingPlanId;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(BigDecimal dailyRate) {
        this.dailyRate = dailyRate;
    }

    public BigDecimal getWeeklyDiscount() {
        return weeklyDiscount;
    }

    public void setWeeklyDiscount(BigDecimal weeklyDiscount) {
        this.weeklyDiscount = weeklyDiscount;
    }

    public BigDecimal getMonthlyDiscount() {
        return monthlyDiscount;
    }

    public void setMonthlyDiscount(BigDecimal monthlyDiscount) {
        this.monthlyDiscount = monthlyDiscount;
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(BigDecimal securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public BigDecimal getLateFeePerDay() {
        return lateFeePerDay;
    }

    public void setLateFeePerDay(BigDecimal lateFeePerDay) {
        this.lateFeePerDay = lateFeePerDay;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getDisplayName() {
        return planName + " ($" + dailyRate + "/day)";
    }
}
