/**
 * Date:2026/12/13
 * Description: DTO for monthly revenue & sales statistics
 */
package model;

import java.math.BigDecimal;

public class MonthlyRevenue {

    private int month;
    private int orderCount;
    private int unitsSold;
    private BigDecimal totalDiscount = BigDecimal.ZERO;
    private BigDecimal revenue = BigDecimal.ZERO;

    public MonthlyRevenue() {
    }

    public MonthlyRevenue(int month) {
        this.month = month;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }

    public int getUnitsSold() {
        return unitsSold;
    }

    public void setUnitsSold(int unitsSold) {
        this.unitsSold = unitsSold;
    }

    public BigDecimal getTotalDiscount() {
        return totalDiscount;
    }

    public void setTotalDiscount(BigDecimal totalDiscount) {
        this.totalDiscount = totalDiscount != null ? totalDiscount : BigDecimal.ZERO;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue != null ? revenue : BigDecimal.ZERO;
    }
}
