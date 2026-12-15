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

    // Lay tat ca dia chi cua 1 user
    public List<Address> getAddressesByUserId(int userId) throws SQLException {
        List<Address> list = new ArrayList<>();
        String sql = "SELECT * FROM ADDRESS WHERE user_id = ? ORDER BY is_default DESC, address_id DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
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
                list.add(a);
            }
        }
        return list;
    }

    // Lay 1 dia chi theo addressId va userId (dung khi dat hang)
    public Address getAddressById(Connection conn, int addressId, int userId) throws SQLException {
        String sql = "SELECT * FROM ADDRESS WHERE address_id = ? AND user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, addressId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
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
        return null;
    }
}
