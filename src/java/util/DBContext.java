/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: SQL Server database connection
 */
package util;

import exception.DataAccessException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBContext {

    private static final String URL
            = "jdbc:sqlserver://localhost:1433;databaseName=SigmaWolf;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "123"; // đổi mật khẩu SQL của bạn

    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Không tìm thấy driver SQL Server", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    public interface SqlWork<T> {
        T run(Connection c) throws SQLException;
    }
    
    public static <T> T tx(SqlWork<T> work) {
        try (Connection c = getConnection()) {
            c.setAutoCommit(false);
            try {
                T result = work.run(c);
                c.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException ignore) {
                   
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi truy vấn cơ sở dữ liệu", e);
        }
    }
}
