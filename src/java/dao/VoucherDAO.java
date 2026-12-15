/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Data access for voucher validation 
 * and discount calculation
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
}
