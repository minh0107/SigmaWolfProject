/**
 * Date:2026/12/13
 * Description: DTO for Admin Dashboard KPI summary
 */
package model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardSummary {

    private BigDecimal totalRevenueAllTime = BigDecimal.ZERO;
    private BigDecimal totalRevenueYear = BigDecimal.ZERO;
    private BigDecimal totalRevenueMonth = BigDecimal.ZERO;
    private int completedOrdersAllTime;
    private int completedOrdersYear;
    private int completedOrdersMonth;
    private int totalUnitsSoldYear;
    private int totalUnitsSoldMonth;
    private int activeVoucherCount;
    private int totalReviewCount;
    private double averageRating;
    private Map<String, Integer> orderStatusCounts = new LinkedHashMap<>();

    public DashboardSummary() {
    }

    public BigDecimal getTotalRevenueAllTime() {
        return totalRevenueAllTime;
    }

    public void setTotalRevenueAllTime(BigDecimal totalRevenueAllTime) {
        this.totalRevenueAllTime = totalRevenueAllTime != null ? totalRevenueAllTime : BigDecimal.ZERO;
    }

    public BigDecimal getTotalRevenueYear() {
        return totalRevenueYear;
    }

    public void setTotalRevenueYear(BigDecimal totalRevenueYear) {
        this.totalRevenueYear = totalRevenueYear != null ? totalRevenueYear : BigDecimal.ZERO;
    }

    public BigDecimal getTotalRevenueMonth() {
        return totalRevenueMonth;
    }

    public void setTotalRevenueMonth(BigDecimal totalRevenueMonth) {
        this.totalRevenueMonth = totalRevenueMonth != null ? totalRevenueMonth : BigDecimal.ZERO;
    }

    public int getCompletedOrdersAllTime() {
        return completedOrdersAllTime;
    }

    public void setCompletedOrdersAllTime(int completedOrdersAllTime) {
        this.completedOrdersAllTime = completedOrdersAllTime;
    }

    public int getCompletedOrdersYear() {
        return completedOrdersYear;
    }

    public void setCompletedOrdersYear(int completedOrdersYear) {
        this.completedOrdersYear = completedOrdersYear;
    }

    public int getCompletedOrdersMonth() {
        return completedOrdersMonth;
    }

    public void setCompletedOrdersMonth(int completedOrdersMonth) {
        this.completedOrdersMonth = completedOrdersMonth;
    }

    public int getTotalUnitsSoldYear() {
        return totalUnitsSoldYear;
    }

    public void setTotalUnitsSoldYear(int totalUnitsSoldYear) {
        this.totalUnitsSoldYear = totalUnitsSoldYear;
    }

    public int getTotalUnitsSoldMonth() {
        return totalUnitsSoldMonth;
    }

    public void setTotalUnitsSoldMonth(int totalUnitsSoldMonth) {
        this.totalUnitsSoldMonth = totalUnitsSoldMonth;
    }

    public int getActiveVoucherCount() {
        return activeVoucherCount;
    }

    public void setActiveVoucherCount(int activeVoucherCount) {
        this.activeVoucherCount = activeVoucherCount;
    }

    public int getTotalReviewCount() {
        return totalReviewCount;
    }

    public void setTotalReviewCount(int totalReviewCount) {
        this.totalReviewCount = totalReviewCount;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public Map<String, Integer> getOrderStatusCounts() {
        return orderStatusCounts;
    }

    public void setOrderStatusCounts(Map<String, Integer> orderStatusCounts) {
        this.orderStatusCounts = orderStatusCounts;
    }
}
