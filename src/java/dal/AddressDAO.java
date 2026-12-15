package dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Address;
import util.DBContext;

/**
 * DAO cho bảng ADDRESS. Mọi truy vấn thay đổi đều giới hạn theo user_id.
 */
public class AddressDAO {
    private static final String COLUMNS =
            "address_id, user_id, receiver_name, phone, province, district, ward, detail_address, is_default";

    public List<Address> findAllByUserId(int userId) {
        String sql = "SELECT " + COLUMNS
                + " FROM ADDRESS WHERE user_id = ? ORDER BY is_default DESC, address_id DESC";
        return DBContext.tx(c -> {
            List<Address> result = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) result.add(map(rs));
                }
            }
            return result;
        });
    }

    public Address findByIdAndUserId(int addressId, int userId) {
        String sql = "SELECT " + COLUMNS
                + " FROM ADDRESS WHERE address_id = ? AND user_id = ?";
        return DBContext.tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, addressId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs) : null;
                }
            }
        });
    }

    public int insert(Address a, int userId, boolean makeDefault) {
        return DBContext.tx(c -> {
            boolean defaultValue = makeDefault || !hasDefault(c, userId);
            if (defaultValue) clearDefault(c, userId);

            String sql = "INSERT INTO ADDRESS "
                    + "(user_id, receiver_name, phone, province, district, ward, detail_address, is_default) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setString(2, a.getReceiverName());
                ps.setString(3, a.getPhone());
                ps.setString(4, a.getProvince());
                if (a.getDistrict() == null || a.getDistrict().isEmpty()) ps.setNull(5, Types.NVARCHAR);
                else ps.setString(5, a.getDistrict());
                ps.setString(6, a.getWard());
                ps.setString(7, a.getDetailAddress());
                ps.setBoolean(8, defaultValue);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    return keys.next() ? keys.getInt(1) : 0;
                }
            }
        });
    }

    public boolean update(Address a, int userId, boolean makeDefault) {
        return DBContext.tx(c -> {
            if (!exists(c, a.getAddressId(), userId)) return false;
            if (makeDefault) clearDefault(c, userId);

            String sql = "UPDATE ADDRESS SET receiver_name = ?, phone = ?, province = ?, district = ?, "
                    + "ward = ?, detail_address = ?, is_default = CASE WHEN ? = 1 THEN 1 ELSE is_default END "
                    + "WHERE address_id = ? AND user_id = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, a.getReceiverName());
                ps.setString(2, a.getPhone());
                ps.setString(3, a.getProvince());
                if (a.getDistrict() == null || a.getDistrict().isEmpty()) ps.setNull(4, Types.NVARCHAR);
                else ps.setString(4, a.getDistrict());
                ps.setString(5, a.getWard());
                ps.setString(6, a.getDetailAddress());
                ps.setBoolean(7, makeDefault);
                ps.setInt(8, a.getAddressId());
                ps.setInt(9, userId);
                return ps.executeUpdate() == 1;
            }
        });
    }

    public boolean delete(int addressId, int userId) {
        return DBContext.tx(c -> {
            boolean wasDefault = false;
            try (PreparedStatement check = c.prepareStatement(
                    "SELECT is_default FROM ADDRESS WHERE address_id = ? AND user_id = ?")) {
                check.setInt(1, addressId);
                check.setInt(2, userId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) return false;
                    wasDefault = rs.getBoolean(1);
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM ADDRESS WHERE address_id = ? AND user_id = ?")) {
                ps.setInt(1, addressId);
                ps.setInt(2, userId);
                if (ps.executeUpdate() != 1) return false;
            }

            if (wasDefault) {
                try (PreparedStatement next = c.prepareStatement(
                        "SELECT TOP 1 address_id FROM ADDRESS WHERE user_id = ? ORDER BY address_id DESC")) {
                    next.setInt(1, userId);
                    try (ResultSet rs = next.executeQuery()) {
                        if (rs.next()) setDefault(c, rs.getInt(1), userId);
                    }
                }
            }
            return true;
        });
    }

    public boolean setDefault(int addressId, int userId) {
        return DBContext.tx(c -> {
            if (!exists(c, addressId, userId)) return false;
            clearDefault(c, userId);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE ADDRESS SET is_default = 1 WHERE address_id = ? AND user_id = ?")) {
                ps.setInt(1, addressId);
                ps.setInt(2, userId);
                return ps.executeUpdate() == 1;
            }
        });
    }

    private boolean exists(Connection c, int addressId, int userId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM ADDRESS WHERE address_id = ? AND user_id = ?")) {
            ps.setInt(1, addressId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private boolean hasDefault(Connection c, int userId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM ADDRESS WHERE user_id = ? AND is_default = 1")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private void clearDefault(Connection c, int userId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE ADDRESS SET is_default = 0 WHERE user_id = ? AND is_default = 1")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    private void setDefault(Connection c, int addressId, int userId) throws SQLException {
        clearDefault(c, userId);
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE ADDRESS SET is_default = 1 WHERE address_id = ? AND user_id = ?")) {
            ps.setInt(1, addressId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private Address map(ResultSet rs) throws SQLException {
        Address a = new Address();
        a.setAddressId(rs.getInt("address_id"));
        a.setUserId(rs.getInt("user_id"));
        a.setReceiverName(rs.getString("receiver_name"));
        a.setPhone(rs.getString("phone"));
        a.setProvince(rs.getString("province"));
        a.setDistrict(rs.getString("district"));
        a.setWard(rs.getString("ward"));
        a.setDetailAddress(rs.getString("detail_address"));
        a.setDefaultAddress(rs.getBoolean("is_default"));
        return a;
    }
}
