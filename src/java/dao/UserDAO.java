package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.User;
import util.DBContext;

/**
 * Truy vấn bảng [USER]. Nằm trong package model (tầng Model của MVC).
 */
public class UserDAO {

    private static final String SELECT_BASE
            = "SELECT user_id, full_name, email, phone, password_hash, status, role, created_at "
            + "FROM [USER] WHERE ";

    /**
     * Tìm user theo email hoặc số điện thoại.
     * Trả về List vì cột phone trong DB không UNIQUE nên có thể trùng.
     * Số điện thoại được tìm cả hai dạng 0xxxxxxxxx và +84xxxxxxxxx.
     */
    public List<User> findByAccount(String account) {
        final boolean byEmail = account.contains("@");
        final String sql = SELECT_BASE + (byEmail ? "email = ?" : "phone IN (?, ?)");

        return DBContext.tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                if (byEmail) {
                    ps.setString(1, account);
                } else {
                    String local = account.startsWith("+84") ? "0" + account.substring(3) : account;
                    String intl = "+84" + local.substring(1);
                    ps.setString(1, local);
                    ps.setString(2, intl);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    List<User> list = new ArrayList<>();
                    while (rs.next()) {
                        list.add(map(rs));
                    }
                    return list;
                }
            }
        });
    }

    /**
     * Thêm tài khoản khách hàng mới. role và status do DAO cố định (CUSTOMER, 1),
     * không lấy từ client. u.getPassword() phải là chuỗi đã hash.
     * Trùng email sẽ ném DataAccessException (isDuplicateKey() = true).
     *
     * @return user_id vừa tạo
     */
    public int insert(User u) {
        final String sql = "INSERT INTO [USER] (full_name, email, password_hash, phone, status, role) "
                + "VALUES (?, ?, ?, ?, 1, 'CUSTOMER')";
        return DBContext.<Integer>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u.getFullName());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getPassword());
                if (u.getPhone() == null) {
                    ps.setNull(4, Types.VARCHAR);
                } else {
                    ps.setString(4, u.getPhone());
                }
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        });
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPhone(rs.getString("phone"));
        u.setPassword(rs.getString("password_hash"));
        u.setStatus(rs.getBoolean("status"));
        u.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("created_at");
        u.setCreated_at(ts == null ? null : ts.toLocalDateTime());
        return u;
    }
}