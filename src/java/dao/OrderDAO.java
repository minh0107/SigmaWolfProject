/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Data access for COD checkout, 
 * order cancellation, and status updates
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Address;
import model.CartItem;
import model.Order;
import model.OrderItem;
import model.Voucher;
import utils.DBContext;

public class OrderDAO {

    // Tinh phi ship: don tu 1.000.000d duoc freeship, nguoc lai 30.000d
    public double calcShippingFee(double totalAmount) {
        if (totalAmount >= 1000000) {
            return 0;
        }
        return 30000;
    }

    // 1. Dat hang tu GIO HANG (Ship COD) - co Transaction, tru kho & voucher, xoa CART
    public int placeOrderCOD(int userId, int addressId, String voucherCode, StringBuilder errOut) throws SQLException {
        AddressDAO addressDAO = new AddressDAO();
        VoucherDAO voucherDAO = new VoucherDAO();

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Kiem tra dia chi nhan hang
                Address addr = addressDAO.getAddressById(conn, addressId, userId);
                if (addr == null) {
                    conn.rollback();
                    errOut.append("Địa chỉ nhận hàng không hợp lệ.");
                    return -1;
                }

                // Lay gio hang cua user (khoa dong PRODUCT de tranh ban am kho)
                List<CartItem> cartItems = new ArrayList<>();
                String sqlCart = "SELECT c.product_id, c.quantity, p.product_name, p.color, p.storage, "
                        + "p.price, p.stock_quantity, p.status AS product_status "
                        + "FROM CART c JOIN PRODUCT p WITH (UPDLOCK, ROWLOCK) ON c.product_id = p.product_id "
                        + "WHERE c.user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlCart)) {
                    ps.setInt(1, userId);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        CartItem item = new CartItem();
                        item.setProductId(rs.getInt("product_id"));
                        item.setQuantity(rs.getInt("quantity"));
                        item.setProductName(rs.getNString("product_name"));
                        item.setColor(rs.getNString("color"));
                        item.setStorage(rs.getString("storage"));
                        item.setPrice(rs.getDouble("price"));
                        item.setStockQuantity(rs.getInt("stock_quantity"));
                        item.setProductStatus(rs.getBoolean("product_status"));
                        cartItems.add(item);
                    }
                }

                if (cartItems.isEmpty()) {
                    conn.rollback();
                    errOut.append("Giỏ hàng của bạn đang trống.");
                    return -1;
                }

                // Kiem tra ton kho & tinh tong tien hang
                double totalAmount = 0;
                for (CartItem item : cartItems) {
                    if (!item.isProductStatus()) {
                        conn.rollback();
                        errOut.append("Sản phẩm " + item.getProductName() + " đã ngừng kinh doanh.");
                        return -1;
                    }
                    if (item.getQuantity() > item.getStockQuantity()) {
                        conn.rollback();
                        errOut.append("Sản phẩm " + item.getProductName() + " không đủ tồn kho (còn " + item.getStockQuantity() + ").");
                        return -1;
                    }
                    totalAmount += item.getSubtotal();
                }

                // Tinh phi ship & kiem tra voucher (neu co)
                double shippingFee = calcShippingFee(totalAmount);
                int voucherId = 0;
                double discountAmount = 0;

                if (voucherCode != null && !voucherCode.trim().isEmpty()) {
                    Voucher v = voucherDAO.getVoucherByCode(conn, voucherCode);
                    String errVoucher = voucherDAO.checkVoucher(conn, v, userId, totalAmount);
                    if (errVoucher != null) {
                        conn.rollback();
                        errOut.append(errVoucher);
                        return -1;
                    }
                    voucherId = v.getVoucherId();
                    discountAmount = voucherDAO.calculateDiscount(v, totalAmount);

                    String sqlDecVoucher = "UPDATE VOUCHER SET quantity = quantity - 1 WHERE voucher_id = ? AND quantity > 0";
                    try (PreparedStatement ps = conn.prepareStatement(sqlDecVoucher)) {
                        ps.setInt(1, voucherId);
                        if (ps.executeUpdate() == 0) {
                            conn.rollback();
                            errOut.append("Mã giảm giá đã hết lượt sử dụng.");
                            return -1;
                        }
                    }
                }

                // Tao don hang trong bang ORDERS (khong insert cot final_amount)
                String sqlInsertOrder = "INSERT INTO ORDERS (user_id, address_id, voucher_id, "
                        + "receiver_name, receiver_phone, shipping_address, "
                        + "payment_status, shipping_fee, discount_amount, total_amount, order_status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 'UNPAID', ?, ?, ?, 'PENDING')";
                int orderId = -1;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsertOrder, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, addr.getAddressId());
                    if (voucherId == 0) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, voucherId);
                    }
                    ps.setNString(4, addr.getReceiverName());
                    ps.setString(5, addr.getPhone());
                    ps.setNString(6, addr.getFullAddress());
                    ps.setDouble(7, shippingFee);
                    ps.setDouble(8, discountAmount);
                    ps.setDouble(9, totalAmount);
                    ps.executeUpdate();

                    ResultSet rsKey = ps.getGeneratedKeys();
                    if (rsKey.next()) {
                        orderId = rsKey.getInt(1);
                    }
                }

                if (orderId <= 0) {
                    conn.rollback();
                    errOut.append("Không thể tạo đơn hàng.");
                    return -1;
                }

                // Them tung san pham vao ORDER_ITEM va tru ton kho PRODUCT
                String sqlInsertItem = "INSERT INTO ORDER_ITEM (order_id, product_id, product_name, color, storage, quantity, unit_price) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                String sqlDecStock = "UPDATE PRODUCT SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND status = 1 AND stock_quantity >= ?";

                for (CartItem item : cartItems) {
                    try (PreparedStatement psItem = conn.prepareStatement(sqlInsertItem)) {
                        psItem.setInt(1, orderId);
                        psItem.setInt(2, item.getProductId());
                        psItem.setNString(3, item.getProductName());
                        psItem.setNString(4, item.getColor());
                        psItem.setString(5, item.getStorage());
                        psItem.setInt(6, item.getQuantity());
                        psItem.setDouble(7, item.getPrice());
                        psItem.executeUpdate();
                    }

                    try (PreparedStatement psStock = conn.prepareStatement(sqlDecStock)) {
                        psStock.setInt(1, item.getQuantity());
                        psStock.setInt(2, item.getProductId());
                        psStock.setInt(3, item.getQuantity());
                        if (psStock.executeUpdate() == 0) {
                            conn.rollback();
                            errOut.append("Không đủ tồn kho cho sản phẩm " + item.getProductName());
                            return -1;
                        }
                    }
                }

                // Xoa gio hang cua user
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM CART WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                conn.commit();
                return orderId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 2. Dat hang MUA NGAY - chi gom mot san pham (khong doc CART va khong xoa CART)
    public int placeSingleProductOrderCOD(
            int userId,
            int addressId,
            int productId,
            int quantity,
            String voucherCode,
            StringBuilder errOut) throws SQLException {

        AddressDAO addressDAO = new AddressDAO();
        VoucherDAO voucherDAO = new VoucherDAO();

        if (productId <= 0 || quantity <= 0) {
            errOut.append("Sản phẩm hoặc số lượng không hợp lệ.");
            return -1;
        }

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Kiem tra dia chi nhan hang
                Address addr = addressDAO.getAddressById(conn, addressId, userId);
                if (addr == null) {
                    conn.rollback();
                    errOut.append("Địa chỉ nhận hàng không hợp lệ.");
                    return -1;
                }

                // 2. Lay san pham va khoa dong de tranh ban vuot ton kho
                String sqlProduct = "SELECT product_id, product_name, color, storage, "
                        + "price, stock_quantity, status "
                        + "FROM PRODUCT WITH (UPDLOCK, ROWLOCK) "
                        + "WHERE product_id = ?";

                String productName;
                String color;
                String storage;
                double price;
                int stock;
                boolean active;

                try (PreparedStatement ps = conn.prepareStatement(sqlProduct)) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            errOut.append("Sản phẩm không tồn tại.");
                            return -1;
                        }
                        productName = rs.getNString("product_name");
                        color = rs.getNString("color");
                        storage = rs.getString("storage");
                        price = rs.getDouble("price");
                        stock = rs.getInt("stock_quantity");
                        active = rs.getBoolean("status");
                    }
                }

                // 3. Kiem tra trang thai va ton kho
                if (!active) {
                    conn.rollback();
                    errOut.append("Sản phẩm đã ngừng kinh doanh.");
                    return -1;
                }
                if (stock < quantity) {
                    conn.rollback();
                    errOut.append("Sản phẩm không đủ tồn kho. Hiện chỉ còn " + stock + " sản phẩm.");
                    return -1;
                }

                // 4. Tinh tong tien hang
                double totalAmount = price * quantity;

                // 5. Tinh phi ship va voucher
                double shippingFee = calcShippingFee(totalAmount);
                int voucherId = 0;
                double discountAmount = 0;

                if (voucherCode != null && !voucherCode.trim().isEmpty()) {
                    Voucher v = voucherDAO.getVoucherByCode(conn, voucherCode.trim());
                    String errVoucher = voucherDAO.checkVoucher(conn, v, userId, totalAmount);
                    if (errVoucher != null) {
                        conn.rollback();
                        errOut.append(errVoucher);
                        return -1;
                    }
                    voucherId = v.getVoucherId();
                    discountAmount = voucherDAO.calculateDiscount(v, totalAmount);

                    String sqlVoucher = "UPDATE VOUCHER SET quantity = quantity - 1 WHERE voucher_id = ? AND quantity > 0";
                    try (PreparedStatement ps = conn.prepareStatement(sqlVoucher)) {
                        ps.setInt(1, voucherId);
                        if (ps.executeUpdate() == 0) {
                            conn.rollback();
                            errOut.append("Mã giảm giá đã hết lượt sử dụng.");
                            return -1;
                        }
                    }
                }

                // 6. Tao don hang
                String sqlOrder = "INSERT INTO ORDERS (user_id, address_id, voucher_id, "
                        + "receiver_name, receiver_phone, shipping_address, "
                        + "payment_status, shipping_fee, discount_amount, total_amount, order_status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 'UNPAID', ?, ?, ?, 'PENDING')";
                int orderId = -1;
                try (PreparedStatement ps = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, addr.getAddressId());
                    if (voucherId == 0) {
                        ps.setNull(3, Types.INTEGER);
                    } else {
                        ps.setInt(3, voucherId);
                    }
                    ps.setNString(4, addr.getReceiverName());
                    ps.setString(5, addr.getPhone());
                    ps.setNString(6, addr.getFullAddress());
                    ps.setDouble(7, shippingFee);
                    ps.setDouble(8, discountAmount);
                    ps.setDouble(9, totalAmount);
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            orderId = rs.getInt(1);
                        }
                    }
                }

                if (orderId <= 0) {
                    conn.rollback();
                    errOut.append("Không thể tạo đơn hàng.");
                    return -1;
                }

                // 7. Them duy nhat mot san pham vao ORDER_ITEM
                String sqlItem = "INSERT INTO ORDER_ITEM (order_id, product_id, product_name, color, storage, quantity, unit_price) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, productId);
                    ps.setNString(3, productName);
                    ps.setNString(4, color);
                    ps.setString(5, storage);
                    ps.setInt(6, quantity);
                    ps.setDouble(7, price);
                    ps.executeUpdate();
                }

                // 8. Tru ton kho
                String sqlStock = "UPDATE PRODUCT SET stock_quantity = stock_quantity - ? "
                        + "WHERE product_id = ? AND status = 1 AND stock_quantity >= ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, productId);
                    ps.setInt(3, quantity);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        errOut.append("Không đủ tồn kho hoặc sản phẩm đã ngừng kinh doanh.");
                        return -1;
                    }
                }

                // 9. KHONG XOA CART
                conn.commit();
                return orderId;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 3. Lay danh sach don hang cua 1 user
    public List<Order> getOrdersByUserId(int userId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM ORDERS WHERE user_id = ? ORDER BY order_date DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapOrder(rs));
            }
        }
        return list;
    }

    // 4. Lay tat ca don hang cho Admin (co loc theo trang thai)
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
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapOrder(rs));
            }
        }
        return list;
    }

    // 5. Xem chi tiet 1 don hang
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
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    order = mapOrder(rs);
                }
            }
            if (order != null) {
                order.setItems(getOrderItems(conn, orderId));
            }
            return order;
        }
    }

    // 6. Khach hang huy don (chi huy duoc khi dang PENDING) + hoan ton kho & voucher
    public String cancelOrderByUser(int orderId, int userId) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus = null;
                int voucherId = 0;
                String sqlCheck = "SELECT order_status, voucher_id FROM ORDERS WHERE order_id = ? AND user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        conn.rollback();
                        return "Không tìm thấy đơn hàng.";
                    }
                    currentStatus = rs.getString("order_status");
                    voucherId = rs.getInt("voucher_id");
                }

                if (!"PENDING".equals(currentStatus)) {
                    conn.rollback();
                    return "Chỉ có thể hủy đơn khi đang ở trạng thái PENDING.";
                }

                String sqlCancel = "UPDATE ORDERS SET order_status = 'CANCELLED' WHERE order_id = ? AND user_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlCancel)) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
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

    // 7. Admin cap nhat trang thai don hang
    public String updateOrderStatusByAdmin(int orderId, String newStatus) throws SQLException {
        if (newStatus == null || newStatus.isBlank()) {
            return "Trạng thái không hợp lệ.";
        }
        String target = newStatus.trim().toUpperCase();

        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus = null;
                int voucherId = 0;
                String sqlCheck = "SELECT order_status, voucher_id FROM ORDERS WHERE order_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
                    ps.setInt(1, orderId);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        conn.rollback();
                        return "Không tìm thấy đơn hàng.";
                    }
                    currentStatus = rs.getString("order_status");
                    voucherId = rs.getInt("voucher_id");
                }

                boolean valid = false;
                if ("PENDING".equals(currentStatus) && ("CONFIRMED".equals(target) || "CANCELLED".equals(target))) {
                    valid = true;
                } else if ("CONFIRMED".equals(currentStatus) && ("SHIPPING".equals(target) || "CANCELLED".equals(target))) {
                    valid = true;
                } else if ("SHIPPING".equals(currentStatus) && "COMPLETED".equals(target)) {
                    valid = true;
                }

                if (!valid) {
                    conn.rollback();
                    return "Không thể chuyển từ " + currentStatus + " sang " + target + ".";
                }

                if ("COMPLETED".equals(target)) {
                    String sqlDone = "UPDATE ORDERS SET order_status = 'COMPLETED', payment_status = 'PAID', completed_at = SYSDATETIME() WHERE order_id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlDone)) {
                        ps.setInt(1, orderId);
                        ps.executeUpdate();
                    }
                } else {
                    String sqlUpd = "UPDATE ORDERS SET order_status = ? WHERE order_id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlUpd)) {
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

    // Hoan ton kho va hoan luot dung voucher khi don bi huy
    private void restoreStockAndVoucher(Connection conn, int orderId, int voucherId) throws SQLException {
        List<OrderItem> items = getOrderItems(conn, orderId);
        String sqlStock = "UPDATE PRODUCT SET stock_quantity = stock_quantity + ? WHERE product_id = ?";
        for (OrderItem item : items) {
            try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                ps.setInt(1, item.getQuantity());
                ps.setInt(2, item.getProductId());
                ps.executeUpdate();
            }
        }
        if (voucherId > 0) {
            String sqlVoucher = "UPDATE VOUCHER SET quantity = quantity + 1 WHERE voucher_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlVoucher)) {
                ps.setInt(1, voucherId);
                ps.executeUpdate();
            }
        }
    }

    private List<OrderItem> getOrderItems(Connection conn, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT * FROM ORDER_ITEM WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem oi = new OrderItem();
                oi.setOrderItemId(rs.getInt("order_item_id"));
                oi.setOrderId(rs.getInt("order_id"));
                oi.setProductId(rs.getInt("product_id"));
                oi.setProductName(rs.getNString("product_name"));
                oi.setColor(rs.getNString("color"));
                oi.setStorage(rs.getString("storage"));
                oi.setQuantity(rs.getInt("quantity"));
                oi.setUnitPrice(rs.getDouble("unit_price"));
                oi.setSubtotal(rs.getDouble("subtotal"));
                items.add(oi);
            }
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setAddressId(rs.getInt("address_id"));
        o.setVoucherId(rs.getInt("voucher_id"));
        o.setReceiverName(rs.getNString("receiver_name"));
        o.setReceiverPhone(rs.getString("receiver_phone"));
        o.setShippingAddress(rs.getNString("shipping_address"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setShippingFee(rs.getDouble("shipping_fee"));
        o.setDiscountAmount(rs.getDouble("discount_amount"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setFinalAmount(rs.getDouble("final_amount"));
        o.setOrderDate(rs.getTimestamp("order_date"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setCompletedAt(rs.getTimestamp("completed_at"));
        return o;
    }
}
