/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Data access for voucher validation 
 * and discount calculation
 */
package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Voucher;
import utils.DBContext;

public class VoucherDAO {

    public static class VoucherCheckResult {

        private final Voucher voucher;
        private final BigDecimal discountAmount;
        private final String error;

        public VoucherCheckResult(Voucher voucher, BigDecimal discountAmount, String error) {
            this.voucher = voucher;
            this.discountAmount = discountAmount;
            this.error = error;
        }

        public Voucher getVoucher() {
            return voucher;
        }

        public BigDecimal getDiscountAmount() {
            return discountAmount;
        }

        public String getError() {
            return error;
        }

        public boolean isValid() {
            return error == null;
        }
    }

    public VoucherCheckResult validateVoucher(String code, int userId, BigDecimal orderTotal) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            return validateVoucher(conn, code, userId, orderTotal, false);
        }
    }

    public VoucherCheckResult validateVoucher(Connection conn, String code, int userId,
            BigDecimal orderTotal, boolean forUpdate) throws SQLException {
        if (code == null || code.isBlank()) {
            return new VoucherCheckResult(null, BigDecimal.ZERO, "Vui lòng nhập mã giảm giá.");
        }
        String lockHint = forUpdate ? " WITH (UPDLOCK, ROWLOCK) " : " ";
        String sql = """
            SELECT voucher_id, code, description, discount_type, discount_value,
                   min_order_value, max_discount, quantity, start_date, end_date, status
            FROM VOUCHER""" + lockHint + " WHERE code = ?";

        Voucher v = null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    v = mapRow(rs);
                }
            }
        }

        if (v == null) {
            return new VoucherCheckResult(null, BigDecimal.ZERO, "Mã giảm giá không tồn tại.");
        }
        if (!v.isStatus()) {
            return new VoucherCheckResult(null, BigDecimal.ZERO, "Mã giảm giá đang bị khóa.");
        }
        if (v.getQuantity() <= 0) {
            return new VoucherCheckResult(null, BigDecimal.ZERO, "Mã giảm giá đã hết lượt sử dụng.");
        }

        long now = System.currentTimeMillis();
        if (now < v.getStartDate().getTime()) {
            return new VoucherCheckResult(null, BigDecimal.ZERO, "Mã giảm giá chưa đến thời gian sử dụng.");
        }
        if (now > v.getEndDate().getTime()) {
            return new VoucherCheckResult(null, BigDecimal.ZERO, "Mã giảm giá đã hết hạn.");
        }
        if (orderTotal.compareTo(v.getMinOrderValue()) < 0) {
            return new VoucherCheckResult(null, BigDecimal.ZERO,
                    "Đơn hàng chưa đạt giá trị tối thiểu " + v.getMinOrderValue().toPlainString() + "đ.");
        }

        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM ORDERS WHERE user_id = ? AND voucher_id = ?")) {
            ps.setInt(1, userId);
            ps.setInt(2, v.getVoucherId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new VoucherCheckResult(null, BigDecimal.ZERO, "Bạn đã sử dụng mã giảm giá này rồi.");
                }
            }
        }

        return new VoucherCheckResult(v, calculateDiscount(v, orderTotal), null);
    }

    public BigDecimal calculateDiscount(Voucher v, BigDecimal orderTotal) {
        BigDecimal discount;
        if ("PERCENT".equalsIgnoreCase(v.getDiscountType())) {
            discount = orderTotal.multiply(v.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (v.getMaxDiscount() != null && discount.compareTo(v.getMaxDiscount()) > 0) {
                discount = v.getMaxDiscount();
            }
        } else {
            discount = v.getDiscountValue();
        }
        return discount.compareTo(orderTotal) > 0 ? orderTotal : discount;
    }

    private Voucher mapRow(ResultSet rs) throws SQLException {
        Voucher v = new Voucher();
        v.setVoucherId(rs.getInt("voucher_id"));
        v.setCode(rs.getString("code"));
        v.setDescription(rs.getNString("description"));
        v.setDiscountType(rs.getString("discount_type"));
        v.setDiscountValue(rs.getBigDecimal("discount_value"));
        v.setMinOrderValue(rs.getBigDecimal("min_order_value"));
        v.setMaxDiscount(rs.getBigDecimal("max_discount"));
        v.setQuantity(rs.getInt("quantity"));
        v.setStartDate(rs.getTimestamp("start_date"));
        v.setEndDate(rs.getTimestamp("end_date"));
        v.setStatus(rs.getBoolean("status"));
        return v;
    }
}
