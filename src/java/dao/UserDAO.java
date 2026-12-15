package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.User;
import util.DBContext;

/**
 * Truy vấn bảng [USER].
 */
public class UserDAO {

    private static final String SELECT_BASE
            = "SELECT user_id, full_name, email, phone, password_hash, status, role, created_at "
            + "FROM [USER] WHERE ";

    public List<User> findByAccount(String account) {
        boolean byEmail = account.contains("@");
        String sql = SELECT_BASE + (byEmail ? "email = ?" : "phone IN (?, ?)");
        return DBContext.tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                if (byEmail) {
                    ps.setString(1, account);
                } else {
                    String local = account.startsWith("+84") ? "0" + account.substring(3) : account;
                    ps.setString(1, local);
                    ps.setString(2, "+84" + local.substring(1));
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

    public User findById(int userId) {
        return DBContext.tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(SELECT_BASE + "user_id = ?")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs) : null;
                }
            }
        });
    }

    public int insert(User u) {
        String sql = "INSERT INTO [USER] (full_name, email, password_hash, phone, status, role) "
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

    public boolean existsByEmail(String email) {
        return exists("SELECT 1 FROM [USER] WHERE email = ?", email, null);
    }

    /**
     * Bỏ qua chính user đang cập nhật.
     */
    public boolean existsByEmail(String email, int excludeUserId) {
        return DBContext.<Boolean>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM [USER] WHERE email = ? AND user_id <> ?")) {
                ps.setString(1, email);
                ps.setInt(2, excludeUserId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }

    /**
     * Chỉ cập nhật dữ liệu hồ sơ; không nhận role, status hoặc password từ
     * client.
     */
    public boolean updateProfile(int userId, String fullName, String email, String phone) {
        String sql = "UPDATE [USER] SET full_name = ?, email = ?, phone = ? WHERE user_id = ?";
        return DBContext.<Boolean>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, fullName);
                ps.setString(2, email);
                if (phone == null || phone.isEmpty()) {
                    ps.setNull(3, Types.VARCHAR);
                } else {
                    ps.setString(3, phone);
                }
                ps.setInt(4, userId);
                return ps.executeUpdate() == 1;
            }
        });
    }

    /**
     * phone dạng 0xxxxxxxxx; kiểm tra cả dạng +84xxxxxxxxx.
     */
    public boolean existsByPhone(String phone) {
        if (phone == null || phone.length() < 2) {
            return false;
        }
        return exists("SELECT 1 FROM [USER] WHERE phone IN (?, ?)",
                phone, "+84" + phone.substring(1));
    }

    private boolean exists(String sql, String p1, String p2) {
        return DBContext.<Boolean>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, p1);
                if (p2 != null) {
                    ps.setString(2, p2);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }

    public String findPasswordHashById(long userId) {
        final String sql = "SELECT password_hash FROM [USER] WHERE user_id = ?";
        return DBContext.<String>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getString("password_hash") : null;
                }
            }
        });
    }

    public int updatePasswordHash(long userId, String passwordHash) {
        final String sql = "UPDATE [USER] SET password_hash = ? WHERE user_id = ?";
        return DBContext.<Integer>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, passwordHash);
                ps.setLong(2, userId);
                return ps.executeUpdate();
            }
        });
    }

    public List<User> adminSearch(String keyword) {
        final String sql = SELECT_BASE
                + "(? = '' OR full_name LIKE ? OR email LIKE ? OR phone LIKE ?) "
                + "ORDER BY created_at DESC, user_id DESC";
        return DBContext.tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                String q = keyword == null ? "" : keyword.trim();
                ps.setString(1, q);
                ps.setString(2, "%" + q + "%");
                ps.setString(3, "%" + q + "%");
                ps.setString(4, "%" + q + "%");
                try (ResultSet rs = ps.executeQuery()) {
                    List<User> result = new ArrayList<>();
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                    return result;
                }
            }
        });
    }

    public User adminFindById(int id) {
        final String sql = SELECT_BASE + "user_id = ?";
        return DBContext.tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? map(rs) : null;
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

    public int adminInsert(User u) {
        final String sql = "INSERT INTO [USER] "
                + "(full_name, email, password_hash, phone, status, role) "
                + "VALUES (?, ?, ?, ?, 1, ?)";

        return DBContext.<Integer>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u.getFullName());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getPassword());

                if (u.getPhone() == null || u.getPhone().isEmpty()) {
                    ps.setNull(4, Types.VARCHAR);
                } else {
                    ps.setString(4, u.getPhone());
                }

                ps.setString(5, u.getRole());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        });
    }

    public boolean adminUpdate(User u) {
        final String sql = "UPDATE [USER] "
                + "SET full_name = ?, email = ?, phone = ?, role = ? "
                + "WHERE user_id = ?";

        return DBContext.<Boolean>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, u.getFullName());
                ps.setString(2, u.getEmail());

                if (u.getPhone() == null || u.getPhone().isEmpty()) {
                    ps.setNull(3, Types.VARCHAR);
                } else {
                    ps.setString(3, u.getPhone());
                }

                ps.setString(4, u.getRole());
                ps.setInt(5, u.getUserId());

                return ps.executeUpdate() == 1;
            }
        });
    }

    /**
     * Xóa mềm / khôi phục tài khoản. false = khóa tài khoản, true = kích hoạt
     * lại.
     */
    public boolean adminSetStatus(int userId, boolean active) {
        final String sql = "UPDATE [USER] SET status = ? WHERE user_id = ?";

        return DBContext.<Boolean>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setBoolean(1, active);
                ps.setInt(2, userId);
                return ps.executeUpdate() == 1;
            }
        });
    }

    public boolean adminEmailUsedByOther(int excludeUserId, String email) {
        final String sql = "SELECT 1 FROM [USER] "
                + "WHERE email = ? AND user_id <> ?";

        return DBContext.<Boolean>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, email);
                ps.setInt(2, excludeUserId);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }

    public boolean adminPhoneUsedByOther(int excludeUserId, String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }

        String local = phone.startsWith("+84")
                ? "0" + phone.substring(3)
                : phone;

        String international = local.startsWith("0")
                ? "+84" + local.substring(1)
                : local;

        final String sql = "SELECT 1 FROM [USER] "
                + "WHERE phone IN (?, ?) AND user_id <> ?";

        return DBContext.<Boolean>tx(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, local);
                ps.setString(2, international);
                ps.setInt(3, excludeUserId);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        });
    }

}
