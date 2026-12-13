/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Data access for user 
 * shipping addresses
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Address;
import utils.DBContext;

public class AddressDAO {

    public List<Address> getAddressesByUserId(int userId) throws SQLException {
        List<Address> list = new ArrayList<>();
        String sql = """
            SELECT address_id, user_id, receiver_name, phone,
                   province, district, ward, detail_address, is_default
            FROM ADDRESS
            WHERE user_id = ?
            ORDER BY is_default DESC, address_id DESC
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

    public Address getAddressByIdAndUser(Connection conn, int addressId, int userId) throws SQLException {
        String sql = """
            SELECT address_id, user_id, receiver_name, phone,
                   province, district, ward, detail_address, is_default
            FROM ADDRESS
            WHERE address_id = ? AND user_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, addressId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Address mapRow(ResultSet rs) throws SQLException {
        Address a = new Address();
        a.setAddressId(rs.getInt("address_id"));
        a.setUserId(rs.getInt("user_id"));
        a.setReceiverName(rs.getNString("receiver_name"));
        a.setPhone(rs.getString("phone"));
        a.setProvince(rs.getNString("province"));
        a.setDistrict(rs.getNString("district"));
        a.setWard(rs.getNString("ward"));
        a.setDetailAddress(rs.getNString("detail_address"));
        a.setDefaultAddress(rs.getBoolean("is_default"));
        return a;
    }
}
