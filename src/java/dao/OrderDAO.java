/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Data access for COD checkout, 
 * order cancellation, and status updates
 */
package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.Address;
import model.CartItem;
import model.Order;
import model.OrderItem;
import utils.DBContext;

public class OrderDAO {

    private static final BigDecimal FREE_SHIP_THRESHOLD = new BigDecimal("1000000");
    private static final BigDecimal DEFAULT_SHIPPING_FEE = new BigDecimal("30000");

    private static final Map<String, Set<String>> ALLOWED_TRANSITIONS = Map.of(
            "PENDING", Set.of("CONFIRMED", "CANCELLED"),
            "CONFIRMED", Set.of("SHIPPING", "CANCELLED"),
            "SHIPPING", Set.of("COMPLETED"),
            "COMPLETED", Set.of(),
            "CANCELLED", Set.of()
    );

    public static BigDecimal calcShippingFee(BigDecimal totalAmount) {
        return totalAmount.compareTo(FREE_SHIP_THRESHOLD) >= 0 ? BigDecimal.ZERO : DEFAULT_SHIPPING_FEE;
    }

    public static class PlaceOrderResult {

        private final Integer orderId;
        private final String error;

        public PlaceOrderResult(Integer orderId, String error) {
            this.orderId = orderId;
            this.error = error;
        }

        public Integer getOrderId() {
            return orderId;
        }

        public String getError() {
            return error;
        }

        public boolean isSuccess() {
            return error == null && orderId != null;
        }
    }

    public PlaceOrderResult placeOrderCOD(int userId, int addressId, String voucherCode) throws SQLException {
        AddressDAO addressDAO = new AddressDAO();
        VoucherDAO voucherDAO = new VoucherDAO();

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Address addr = addressDAO.getAddressByIdAndUser(conn, addressId, userId);
                if (addr == null) {
                    conn.rollback();
                    return new PlaceOrderResult(null, "Địa chỉ nhận hàng không hợp lệ.");
                }

                String cartSql = """
                    SELECT c.cart_id, c.product_id, c.quantity,
                           p.product_name, p.color, p.storage, p.price,
                           p.stock_quantity, p.status AS product_status
                    FROM CART c
                    INNER JOIN PRODUCT p WITH (UPDLOCK, ROWLOCK) ON c.product_id = p.product_id
                    WHERE c.user_id = ?
                """;
                List<CartItem> cartItems = new ArrayList<>();
                try (PreparedStatement ps = conn.prepareStatement(cartSql)) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            CartItem item = new CartItem();
                            item.setCartId(rs.getInt("cart_id"));
                            item.setProductId(rs.getInt("product_id"));
                            item.setQuantity(rs.getInt("quantity"));
                            item.setProductName(rs.getNString("product_name"));
                            item.setColor(rs.getNString("color"));
                            item.setStorage(rs.getString("storage"));
                            item.setPrice(rs.getBigDecimal("price"));
                            item.setStockQuantity(rs.getInt("stock_quantity"));
                            item.setProductStatus(rs.getBoolean("product_status"));
                            cartItems.add(item);
                        }
                    }
                }
                if (cartItems.isEmpty()) {
                    conn.rollback();
                    return new PlaceOrderResult(null, "Giỏ hàng của bạn đang trống.");
                }

                BigDecimal totalAmount = BigDecimal.ZERO;
                for (CartItem item : cartItems) {
                    if (!item.isProductStatus()) {
                        conn.rollback();
                        return new PlaceOrderResult(null, "Sản phẩm \"" + item.getProductName() + "\" đã ngừng kinh doanh.");
                    }
                    if (item.getQuantity() > item.getStockQuantity()) {
                        conn.rollback();
                        return new PlaceOrderResult(null,
                                "Sản phẩm \"" + item.getProductName() + "\" không đủ tồn kho (còn " + item.getStockQuantity() + ").");
                    }
                    totalAmount = totalAmount.add(item.getSubtotal());
                }

                BigDecimal shippingFee = calcShippingFee(totalAmount);
                Integer voucherId = null;
                BigDecimal discountAmount = BigDecimal.ZERO;

                if (voucherCode != null && !voucherCode.isBlank()) {
                    VoucherDAO.VoucherCheckResult vr = voucherDAO.validateVoucher(conn, voucherCode, userId, totalAmount, true);
                    if (!vr.isValid()) {
                        conn.rollback();
                        return new PlaceOrderResult(null, vr.getError());
                    }
                    voucherId = vr.getVoucher().getVoucherId();
                    discountAmount = vr.getDiscountAmount();

                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE VOUCHER SET quantity = quantity - 1 WHERE voucher_id = ? AND quantity > 0")) {
                        ps.setInt(1, voucherId);
                        if (ps.executeUpdate() == 0) {
                            conn.rollback();
                            return new PlaceOrderResult(null, "Mã giảm giá vừa hết lượt sử dụng.");
                        }
                    }
                }

                String insertOrderSql = """
                    INSERT INTO ORDERS (
                        user_id, address_id, voucher_id,
                        receiver_name, receiver_phone, shipping_address,
                        payment_status, shipping_fee, discount_amount, total_amount, order_status
                    ) VALUES (?, ?, ?, ?, ?, ?, 'UNPAID', ?, ?, ?, 'PENDING')
                """;
                int orderId;
                try (PreparedStatement ps = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, addr.getAddressId());
                    if (voucherId == null) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, voucherId);
                    }
                    ps.setNString(4, addr.getReceiverName());
                    ps.setString(5, addr.getPhone());
                    ps.setNString(6, addr.getFullAddress());
                    ps.setBigDecimal(7, shippingFee);
                    ps.setBigDecimal(8, discountAmount);
                    ps.setBigDecimal(9, totalAmount);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return new PlaceOrderResult(null, "Không tạo được đơn hàng.");
                        }
                        orderId = rs.getInt(1);
                    }
                }

                String insertItemSql = """
                    INSERT INTO ORDER_ITEM (order_id, product_id, product_name, color, storage, quantity, unit_price)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
                String decStockSql = "UPDATE PRODUCT SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND stock_quantity >= ?";
                try (PreparedStatement psItem = conn.prepareStatement(insertItemSql); PreparedStatement psStock = conn.prepareStatement(decStockSql)) {
                    for (CartItem item : cartItems) {
                        psItem.setInt(1, orderId);
                        psItem.setInt(2, item.getProductId());
                        psItem.setNString(3, item.getProductName());
                        psItem.setNString(4, item.getColor());
                        psItem.setString(5, item.getStorage());
                        psItem.setInt(6, item.getQuantity());
                        psItem.setBigDecimal(7, item.getPrice());
                        psItem.addBatch();

                        psStock.setInt(1, item.getQuantity());
                        psStock.setInt(2, item.getProductId());
                        psStock.setInt(3, item.getQuantity());
                        if (psStock.executeUpdate() == 0) {
                            conn.rollback();
                            return new PlaceOrderResult(null, "Không đủ tồn kho cho sản phẩm \"" + item.getProductName() + "\".");
                        }
                    }
                    psItem.executeBatch();
                }

                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM CART WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                conn.commit();
                return new PlaceOrderResult(orderId, null);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Order> getOrdersByUserId(int userId) throws SQLException {
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement("SELECT * FROM ORDERS WHERE user_id = ? ORDER BY order_date DESC")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapOrder(rs));
                }
            }
        }
        return list;
    }

    public List<Order> getAllOrders(String statusFilter) throws SQLException {
        List<Order> list = new ArrayList<>();
        boolean hasFilter = statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter);
        String sql = hasFilter
                ? "SELECT * FROM ORDERS WHERE order_status = ? ORDER BY order_date DESC"
                : "SELECT * FROM ORDERS ORDER BY order_date DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasFilter) {
                ps.setString(1, statusFilter.toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapOrder(rs));
                }
            }
        }
        return list;
    }

    public Order getOrderDetail(int orderId, Integer userId) throws SQLException {
        String sql = (userId == null)
                ? "SELECT * FROM ORDERS WHERE order_id = ?"
                : "SELECT * FROM ORDERS WHERE order_id = ? AND user_id = ?";
        try (Connection conn = DBContext.getConnection()) {
            Order order = null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderId);
                if (userId != null) {
                    ps.setInt(2, userId);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        order = mapOrder(rs);
                    }
                }
            }
            if (order != null) {
                order.setItems(getOrderItems(conn, orderId));
            }
            return order;
        }
    }

    public String cancelOrderByUser(int orderId, int userId) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus;
                Integer voucherId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT order_status, voucher_id FROM ORDERS WITH (UPDLOCK, ROWLOCK) WHERE order_id = ? AND user_id = ?")) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Không tìm thấy đơn hàng.";
                        }
                        currentStatus = rs.getString("order_status");
                        int vId = rs.getInt("voucher_id");
                        voucherId = rs.wasNull() ? null : vId;
                    }
                }
                if (!"PENDING".equals(currentStatus)) {
                    conn.rollback();
                    return "Chỉ có thể hủy đơn khi đang ở trạng thái Chờ xác nhận (PENDING).";
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ORDERS SET order_status = 'CANCELLED' WHERE order_id = ? AND user_id = ? AND order_status = 'PENDING'")) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return "Không thể hủy đơn hàng này.";
                    }
                }
                restoreStockAndVoucher(conn, orderId, voucherId);
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public String updateOrderStatusByAdmin(int orderId, String newStatus) throws SQLException {
        if (newStatus == null || newStatus.isBlank()) {
            return "Trạng thái không hợp lệ.";
        }
        String target = newStatus.trim().toUpperCase();

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus;
                Integer voucherId;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT order_status, voucher_id FROM ORDERS WITH (UPDLOCK, ROWLOCK) WHERE order_id = ?")) {
                    ps.setInt(1, orderId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Không tìm thấy đơn hàng.";
                        }
                        currentStatus = rs.getString("order_status");
                        int vId = rs.getInt("voucher_id");
                        voucherId = rs.wasNull() ? null : vId;
                    }
                }

                if (!ALLOWED_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(target)) {
                    conn.rollback();
                    return "Không thể chuyển trạng thái từ " + currentStatus + " sang " + target + ".";
                }

                if ("COMPLETED".equals(target)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE ORDERS SET order_status = 'COMPLETED', payment_status = 'PAID', completed_at = SYSDATETIME() WHERE order_id = ?")) {
                        ps.setInt(1, orderId);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE ORDERS SET order_status = ? WHERE order_id = ?")) {
                        ps.setString(1, target);
                        ps.setInt(2, orderId);
                        ps.executeUpdate();
                    }
                    if ("CANCELLED".equals(target)) {
                        restoreStockAndVoucher(conn, orderId, voucherId);
                    }
                }
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private void restoreStockAndVoucher(Connection conn, int orderId, Integer voucherId) throws SQLException {
        List<OrderItem> items = getOrderItems(conn, orderId);
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE PRODUCT SET stock_quantity = stock_quantity + ? WHERE product_id = ?")) {
            for (OrderItem item : items) {
                ps.setInt(1, item.getQuantity());
                ps.setInt(2, item.getProductId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
        if (voucherId != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE VOUCHER SET quantity = quantity + 1 WHERE voucher_id = ?")) {
                ps.setInt(1, voucherId);
                ps.executeUpdate();
            }
        }
    }

    private List<OrderItem> getOrderItems(Connection conn, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM ORDER_ITEM WHERE order_id = ?")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem oi = new OrderItem();
                    oi.setOrderItemId(rs.getInt("order_item_id"));
                    oi.setOrderId(rs.getInt("order_id"));
                    oi.setProductId(rs.getInt("product_id"));
                    oi.setProductName(rs.getNString("product_name"));
                    oi.setColor(rs.getNString("color"));
                    oi.setStorage(rs.getString("storage"));
                    oi.setQuantity(rs.getInt("quantity"));
                    oi.setUnitPrice(rs.getBigDecimal("unit_price"));
                    oi.setSubtotal(rs.getBigDecimal("subtotal"));
                    items.add(oi);
                }
            }
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setAddressId(rs.getInt("address_id"));
        int vId = rs.getInt("voucher_id");
        o.setVoucherId(rs.wasNull() ? null : vId);
        o.setReceiverName(rs.getNString("receiver_name"));
        o.setReceiverPhone(rs.getString("receiver_phone"));
        o.setShippingAddress(rs.getNString("shipping_address"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setShippingFee(rs.getBigDecimal("shipping_fee"));
        o.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setFinalAmount(rs.getBigDecimal("final_amount"));
        o.setOrderDate(rs.getTimestamp("order_date"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setCompletedAt(rs.getTimestamp("completed_at"));
        return o;
    }
}
