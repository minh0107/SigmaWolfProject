/**
 * Date:2026/12/13
 *
 * @author: nh.duyanh Description: Data access for voucher validation and
 * discount calculation
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Voucher;
import utils.DBContext;

public class VoucherDAO {

    // Tim voucher theo ma code
    public Voucher getVoucherByCode(Connection conn, String code) throws SQLException {
        String sql = "SELECT * FROM VOUCHER WHERE code = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim().toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Voucher v = new Voucher();
                v.setVoucherId(rs.getInt("voucher_id"));
                v.setCode(rs.getString("code"));
                v.setDescription(rs.getNString("description"));
                v.setDiscountType(rs.getString("discount_type"));
                v.setDiscountValue(rs.getDouble("discount_value"));
                v.setMinOrderValue(rs.getDouble("min_order_value"));
                v.setMaxDiscount(rs.getDouble("max_discount"));
                v.setQuantity(rs.getInt("quantity"));
                v.setStartDate(rs.getTimestamp("start_date"));
                v.setEndDate(rs.getTimestamp("end_date"));
                v.setStatus(rs.getBoolean("status"));
                return v;
            }
        }
        return null;
    }

    // Kiem tra dieu kien voucher. Hop le thi tra ve null, loi thi tra ve cau thong bao.
    public String checkVoucher(Connection conn, Voucher v, int userId, double orderTotal) throws SQLException {
        if (v == null) {
            return "Mã giảm giá không tồn tại.";
        }
        if (!v.isStatus()) {
            return "Mã giảm giá đang bị khóa.";
        }
        if (v.getQuantity() <= 0) {
            return "Mã giảm giá đã hết lượt sử dụng.";
        }
        long now = System.currentTimeMillis();
        if (now < v.getStartDate().getTime()) {
            return "Mã giảm giá chưa tới ngày sử dụng.";
        }
        if (now > v.getEndDate().getTime()) {
            return "Mã giảm giá đã hết hạn.";
        }
        if (orderTotal < v.getMinOrderValue()) {
            return "Đơn hàng phải từ " + (long) v.getMinOrderValue() + "đ mới dùng được mã này.";
        }

        // Kiem tra user da dung ma nay bao gio chua (theo index UX_USER_VOUCHER)
        String sqlUsed = "SELECT 1 FROM ORDERS WHERE user_id = ? AND voucher_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlUsed)) {
            ps.setInt(1, userId);
            ps.setInt(2, v.getVoucherId());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return "Bạn đã sử dụng mã giảm giá này rồi.";
            }
        }
        return null;
    }

    // Ham tien loi cho CheckoutController goi nhanh
    public Voucher getAndCheckVoucher(String code, int userId, double orderTotal, StringBuilder errOut) throws SQLException {
        if (code == null || code.trim().isEmpty()) {
            errOut.append("Vui lòng nhập mã giảm giá.");
            return null;
        }
        try (Connection conn = DBContext.getConnection()) {
            Voucher v = getVoucherByCode(conn, code);
            String err = checkVoucher(conn, v, userId, orderTotal);
            if (err != null) {
                errOut.append(err);
                return null;
            }
            return v;
        }
    }

    // Tinh so tien duoc giam
    public double calculateDiscount(Voucher v, double orderTotal) {
        if (v == null) {
            return 0;
        }
        double discount = 0;
        if ("PERCENT".equalsIgnoreCase(v.getDiscountType())) {
            discount = orderTotal * v.getDiscountValue() / 100.0;
            if (v.getMaxDiscount() > 0 && discount > v.getMaxDiscount()) {
                discount = v.getMaxDiscount();
            }
        } else {
            discount = v.getDiscountValue();
        }
        if (discount > orderTotal) {
            discount = orderTotal;
        }
        return discount;
    }

    private Voucher mapRow(ResultSet rs) throws SQLException {
        Voucher v = new Voucher();
        v.setVoucherId(rs.getInt("voucher_id"));
        v.setCode(rs.getString("code"));
        v.setDescription(rs.getNString("description"));
        v.setDiscountType(rs.getString("discount_type"));
        v.setDiscountValue(rs.getDouble("discount_value"));
        v.setMinOrderValue(rs.getDouble("min_order_value"));
        v.setMaxDiscount(rs.getDouble("max_discount"));
        v.setQuantity(rs.getInt("quantity"));
        v.setStartDate(rs.getTimestamp("start_date"));
        v.setEndDate(rs.getTimestamp("end_date"));
        v.setStatus(rs.getBoolean("status"));
        return v;
    }

    public List<Voucher> getAllVouchers(String keyword, String statusFilter) throws SQLException {
        List<Voucher> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT v.voucher_id, v.code, v.description, v.discount_type, v.discount_value,
                   v.min_order_value, v.max_discount, v.quantity, v.start_date, v.end_date, v.status,
                   (SELECT COUNT(*) FROM ORDERS o WHERE o.voucher_id = v.voucher_id) AS used_count
            FROM VOUCHER v
            WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (UPPER(v.code) LIKE ? OR v.description LIKE ?)");
            params.add("%" + keyword.trim().toUpperCase() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if ("ACTIVE".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND v.status = 1 AND v.quantity > 0 AND SYSDATETIME() BETWEEN v.start_date AND v.end_date");
        } else if ("INACTIVE".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND v.status = 0");
        } else if ("EXPIRED".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND v.end_date < SYSDATETIME()");
        }
        sql.append(" ORDER BY v.voucher_id DESC");

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (i == 1) {
                    ps.setNString(i + 1, p.toString());
                } else {
                    ps.setString(i + 1, p.toString());
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Voucher v = mapRow(rs);
                    v.setUsedCount(rs.getInt("used_count"));
                    list.add(v);
                }
            }
        }
        return list;
    }

    public List<Voucher> getActivePublicVouchers() throws SQLException {
        List<Voucher> list = new ArrayList<>();
        String sql = """
            SELECT voucher_id, code, description, discount_type, discount_value,
                   min_order_value, max_discount, quantity, start_date, end_date, status
            FROM VOUCHER
            WHERE status = 1 AND quantity > 0
              AND SYSDATETIME() BETWEEN start_date AND end_date
            ORDER BY end_date ASC, voucher_id DESC
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Voucher> getAvailableVouchersForUser(int userId) throws SQLException {
        List<Voucher> list = new ArrayList<>();
        String sql = """
            SELECT v.voucher_id, v.code, v.description, v.discount_type, v.discount_value,
                   v.min_order_value, v.max_discount, v.quantity, v.start_date, v.end_date, v.status
            FROM VOUCHER v
            WHERE v.status = 1 AND v.quantity > 0
              AND SYSDATETIME() BETWEEN v.start_date AND v.end_date
              AND NOT EXISTS (
                  SELECT 1 FROM ORDERS o WHERE o.user_id = ? AND o.voucher_id = v.voucher_id
              )
            ORDER BY v.min_order_value ASC, v.end_date ASC
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Voucher getVoucherById(int voucherId) throws SQLException {
        String sql = """
            SELECT voucher_id, code, description, discount_type, discount_value,
                   min_order_value, max_discount, quantity, start_date, end_date, status
            FROM VOUCHER
            WHERE voucher_id = ?
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, voucherId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByCode(String code, Integer excludeVoucherId) throws SQLException {
        String sql = excludeVoucherId == null
                ? "SELECT 1 FROM VOUCHER WHERE UPPER(code) = ?"
                : "SELECT 1 FROM VOUCHER WHERE UPPER(code) = ? AND voucher_id <> ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim().toUpperCase());
            if (excludeVoucherId != null) {
                ps.setInt(2, excludeVoucherId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void createVoucher(Voucher v) throws SQLException {
        String sql = """
            INSERT INTO VOUCHER (
                code, description, discount_type, discount_value,
                min_order_value, max_discount, quantity, start_date, end_date, status
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindVoucherParams(ps, v);
            ps.executeUpdate();
        }
    }

    public boolean updateVoucher(Voucher v) throws SQLException {
        String sql = """
            UPDATE VOUCHER
            SET code = ?, description = ?, discount_type = ?, discount_value = ?,
                min_order_value = ?, max_discount = ?, quantity = ?,
                start_date = ?, end_date = ?, status = ?
            WHERE voucher_id = ?
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            bindVoucherParams(ps, v);
            ps.setInt(11, v.getVoucherId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean toggleStatus(int voucherId) throws SQLException {
        String sql = "UPDATE VOUCHER SET status = CASE WHEN status = 1 THEN 0 ELSE 1 END WHERE voucher_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, voucherId);
            return ps.executeUpdate() > 0;
        }
    }

    public String deleteVoucher(int voucherId) throws SQLException {

        try (Connection conn = DBContext.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Kiem tra voucher ton tai va khoa ban ghi
                String sqlCheck = "SELECT voucher_id FROM VOUCHER "
                        + "WITH (XLOCK, HOLDLOCK) WHERE voucher_id = ?";

                try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                    ps.setInt(1, voucherId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Không tìm thấy voucher để xóa.";
                        }
                    }
                }

                // Kiem tra voucher da duoc su dung chua
                boolean used = false;

                String sqlUsed = "SELECT 1 FROM ORDERS WHERE voucher_id = ?";

                try (PreparedStatement ps = conn.prepareStatement(sqlUsed)) {
                    ps.setInt(1, voucherId);

                    try (ResultSet rs = ps.executeQuery()) {
                        used = rs.next();
                    }
                }

                String sql;

                if (used) {
                    // Da su dung thi vo hieu hoa
                    sql = "UPDATE VOUCHER SET status = 0 "
                            + "WHERE voucher_id = ?";
                } else {
                    // Chua su dung thi xoa
                    sql = "DELETE FROM VOUCHER WHERE voucher_id = ?";
                }

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, voucherId);
                    ps.executeUpdate();
                }

                conn.commit();
                return null;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void bindVoucherParams(PreparedStatement ps, Voucher v) throws SQLException {
        ps.setString(1, v.getCode().trim().toUpperCase());
        ps.setNString(2, v.getDescription());
        ps.setString(3, v.getDiscountType().trim().toUpperCase());
        ps.setDouble(4, v.getDiscountValue());
        ps.setDouble(5, v.getMinOrderValue());
        if (v.getMaxDiscount() <= 0) {
            ps.setNull(6, Types.DECIMAL);
        } else {
            ps.setDouble(6, v.getMaxDiscount());
        }
        ps.setInt(7, v.getQuantity());
        ps.setTimestamp(8, v.getStartDate());
        ps.setTimestamp(9, v.getEndDate());
        ps.setBoolean(10, v.isStatus());
    }
}
