/**
 * Date:2026/12/13
 * Description: Data access for Admin Dashboard revenue and sales analytics based on completed_at
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.DashboardSummary;
import model.MonthlyRevenue;
import model.Order;
import model.TopProductStat;
import utils.DBContext;

public class DashboardDAO {

    public List<Integer> getAvailableYears() throws SQLException {
        List<Integer> years = new ArrayList<>();
        int currentYear = Year.now().getValue();
        String sql = """
            SELECT DISTINCT YEAR(completed_at) AS yr
            FROM ORDERS
            WHERE order_status = 'COMPLETED' AND completed_at IS NOT NULL
            ORDER BY yr DESC
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                years.add(rs.getInt("yr"));
            }
        }
        if (!years.contains(currentYear)) {
            years.add(0, currentYear);
        }
        return years;
    }

    public DashboardSummary getSummary(int year, int month) throws SQLException {
        DashboardSummary summary = new DashboardSummary();
        try (Connection conn = DBContext.getConnection()) {
            String orderKpiSql = """
                SELECT
                    COUNT(CASE WHEN order_status = 'COMPLETED' THEN 1 END) AS completed_all,
                    COALESCE(SUM(CASE WHEN order_status = 'COMPLETED' THEN final_amount ELSE 0 END), 0) AS rev_all,
                    COUNT(CASE WHEN order_status = 'COMPLETED' AND completed_at IS NOT NULL AND YEAR(completed_at) = ? THEN 1 END) AS completed_year,
                    COALESCE(SUM(CASE WHEN order_status = 'COMPLETED' AND completed_at IS NOT NULL AND YEAR(completed_at) = ? THEN final_amount ELSE 0 END), 0) AS rev_year,
                    COUNT(CASE WHEN order_status = 'COMPLETED' AND completed_at IS NOT NULL AND YEAR(completed_at) = ? AND MONTH(completed_at) = ? THEN 1 END) AS completed_month,
                    COALESCE(SUM(CASE WHEN order_status = 'COMPLETED' AND completed_at IS NOT NULL AND YEAR(completed_at) = ? AND MONTH(completed_at) = ? THEN final_amount ELSE 0 END), 0) AS rev_month
                FROM ORDERS
            """;
            try (PreparedStatement ps = conn.prepareStatement(orderKpiSql)) {
                ps.setInt(1, year);
                ps.setInt(2, year);
                ps.setInt(3, year);
                ps.setInt(4, month);
                ps.setInt(5, year);
                ps.setInt(6, month);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        summary.setCompletedOrdersAllTime(rs.getInt("completed_all"));
                        summary.setTotalRevenueAllTime(rs.getBigDecimal("rev_all"));
                        summary.setCompletedOrdersYear(rs.getInt("completed_year"));
                        summary.setTotalRevenueYear(rs.getBigDecimal("rev_year"));
                        summary.setCompletedOrdersMonth(rs.getInt("completed_month"));
                        summary.setTotalRevenueMonth(rs.getBigDecimal("rev_month"));
                    }
                }
            }

            String unitsSql = """
                SELECT
                    COALESCE(SUM(CASE WHEN YEAR(o.completed_at) = ? THEN oi.quantity ELSE 0 END), 0) AS units_year,
                    COALESCE(SUM(CASE WHEN YEAR(o.completed_at) = ? AND MONTH(o.completed_at) = ? THEN oi.quantity ELSE 0 END), 0) AS units_month
                FROM ORDER_ITEM oi
                INNER JOIN ORDERS o ON oi.order_id = o.order_id
                WHERE o.order_status = 'COMPLETED' AND o.completed_at IS NOT NULL
            """;
            try (PreparedStatement ps = conn.prepareStatement(unitsSql)) {
                ps.setInt(1, year);
                ps.setInt(2, year);
                ps.setInt(3, month);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        summary.setTotalUnitsSoldYear(rs.getInt("units_year"));
                        summary.setTotalUnitsSoldMonth(rs.getInt("units_month"));
                    }
                }
            }

            Map<String, Integer> statusCounts = new LinkedHashMap<>();
            statusCounts.put("PENDING", 0);
            statusCounts.put("CONFIRMED", 0);
            statusCounts.put("SHIPPING", 0);
            statusCounts.put("COMPLETED", 0);
            statusCounts.put("CANCELLED", 0);
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT order_status, COUNT(*) AS cnt FROM ORDERS GROUP BY order_status");
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    statusCounts.put(rs.getString("order_status"), rs.getInt("cnt"));
                }
            }
            summary.setOrderStatusCounts(statusCounts);

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM VOUCHER WHERE status = 1 AND quantity > 0 AND SYSDATETIME() BETWEEN start_date AND end_date");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary.setActiveVoucherCount(rs.getInt(1));
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) AS cnt, COALESCE(AVG(CAST(rating AS FLOAT)), 0) AS avg_rating FROM REVIEW WHERE status = 1");
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary.setTotalReviewCount(rs.getInt("cnt"));
                    summary.setAverageRating(rs.getDouble("avg_rating"));
                }
            } catch (SQLException ignored) {
                // REVIEW table may not exist yet before part4_schema.sql is applied
            }
        }
        return summary;
    }

    public List<MonthlyRevenue> getMonthlyRevenue(int year) throws SQLException {
        Map<Integer, MonthlyRevenue> byMonth = new LinkedHashMap<>();
        for (int m = 1; m <= 12; m++) {
            byMonth.put(m, new MonthlyRevenue(m));
        }

        try (Connection conn = DBContext.getConnection()) {
            String orderSql = """
                SELECT MONTH(completed_at) AS m,
                       COUNT(*) AS order_count,
                       COALESCE(SUM(discount_amount), 0) AS total_discount,
                       COALESCE(SUM(final_amount), 0) AS revenue
                FROM ORDERS
                WHERE order_status = 'COMPLETED'
                  AND completed_at IS NOT NULL
                  AND YEAR(completed_at) = ?
                GROUP BY MONTH(completed_at)
            """;
            try (PreparedStatement ps = conn.prepareStatement(orderSql)) {
                ps.setInt(1, year);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int m = rs.getInt("m");
                        MonthlyRevenue mr = byMonth.get(m);
                        if (mr != null) {
                            mr.setOrderCount(rs.getInt("order_count"));
                            mr.setTotalDiscount(rs.getBigDecimal("total_discount"));
                            mr.setRevenue(rs.getBigDecimal("revenue"));
                        }
                    }
                }
            }

            String unitsSql = """
                SELECT MONTH(o.completed_at) AS m,
                       COALESCE(SUM(oi.quantity), 0) AS units_sold
                FROM ORDER_ITEM oi
                INNER JOIN ORDERS o ON oi.order_id = o.order_id
                WHERE o.order_status = 'COMPLETED'
                  AND o.completed_at IS NOT NULL
                  AND YEAR(o.completed_at) = ?
                GROUP BY MONTH(o.completed_at)
            """;
            try (PreparedStatement ps = conn.prepareStatement(unitsSql)) {
                ps.setInt(1, year);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int m = rs.getInt("m");
                        MonthlyRevenue mr = byMonth.get(m);
                        if (mr != null) {
                            mr.setUnitsSold(rs.getInt("units_sold"));
                        }
                    }
                }
            }
        }
        return new ArrayList<>(byMonth.values());
    }

    public List<TopProductStat> getTopSellingProducts(int year, Integer month, int limit) throws SQLException {
        List<TopProductStat> list = new ArrayList<>();
        boolean filterMonth = month != null && month >= 1 && month <= 12;
        String sql = "SELECT TOP (?) oi.product_id, oi.product_name, oi.color, oi.storage, "
                + "p.image_url, COALESCE(p.stock_quantity, 0) AS stock_quantity, "
                + "SUM(oi.quantity) AS total_sold, "
                + "COUNT(DISTINCT o.order_id) AS order_count, "
                + "COALESCE(SUM(oi.subtotal), 0) AS total_revenue "
                + "FROM ORDER_ITEM oi "
                + "INNER JOIN ORDERS o ON oi.order_id = o.order_id "
                + "LEFT JOIN PRODUCT p ON oi.product_id = p.product_id "
                + "WHERE o.order_status = 'COMPLETED' "
                + "  AND o.completed_at IS NOT NULL "
                + "  AND YEAR(o.completed_at) = ? "
                + (filterMonth ? "  AND MONTH(o.completed_at) = ? " : "")
                + "GROUP BY oi.product_id, oi.product_name, oi.color, oi.storage, p.image_url, p.stock_quantity "
                + "ORDER BY total_sold DESC, total_revenue DESC";

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, year);
            if (filterMonth) {
                ps.setInt(3, month);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TopProductStat stat = new TopProductStat();
                    stat.setProductId(rs.getInt("product_id"));
                    stat.setProductName(rs.getNString("product_name"));
                    stat.setColor(rs.getNString("color"));
                    stat.setStorage(rs.getString("storage"));
                    stat.setImageUrl(rs.getNString("image_url"));
                    stat.setStockQuantity(rs.getInt("stock_quantity"));
                    stat.setTotalSold(rs.getInt("total_sold"));
                    stat.setOrderCount(rs.getInt("order_count"));
                    stat.setTotalRevenue(rs.getBigDecimal("total_revenue"));
                    list.add(stat);
                }
            }
        }
        return list;
    }

    public List<Order> getRecentCompletedOrders(int year, Integer month, int limit) throws SQLException {
        List<Order> list = new ArrayList<>();
        boolean filterMonth = month != null && month >= 1 && month <= 12;
        String sql = "SELECT TOP (?) order_id, user_id, receiver_name, receiver_phone, "
                + "payment_status, discount_amount, total_amount, final_amount, order_date, order_status, completed_at "
                + "FROM ORDERS "
                + "WHERE order_status = 'COMPLETED' "
                + "  AND completed_at IS NOT NULL "
                + "  AND YEAR(completed_at) = ? "
                + (filterMonth ? "  AND MONTH(completed_at) = ? " : "")
                + "ORDER BY completed_at DESC, order_id DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, year);
            if (filterMonth) {
                ps.setInt(3, month);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setOrderId(rs.getInt("order_id"));
                    o.setUserId(rs.getInt("user_id"));
                    o.setReceiverName(rs.getNString("receiver_name"));
                    o.setReceiverPhone(rs.getString("receiver_phone"));
                    o.setPaymentStatus(rs.getString("payment_status"));
                    o.setDiscountAmount(rs.getDouble("discount_amount"));
                    o.setTotalAmount(rs.getDouble("total_amount"));
                    o.setFinalAmount(rs.getDouble("final_amount"));
                    o.setOrderDate(rs.getTimestamp("order_date"));
                    o.setOrderStatus(rs.getString("order_status"));
                    o.setCompletedAt(rs.getTimestamp("completed_at"));
                    list.add(o);
                }
            }
        }
        return list;
    }
}
