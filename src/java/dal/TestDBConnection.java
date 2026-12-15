
package dal;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class TestDBConnection {

    public static void main(String[] args) {

        System.out.println("===== KIEM TRA DATABASE SIGMAWOLF =====");

        DBContext db = new DBContext();

        try {
            Connection connection = db.connection;

            if (connection != null && !connection.isClosed()) {

                System.out.println("KET NOI DATABASE THANH CONG!");

                DatabaseMetaData metaData =
                        connection.getMetaData();

                System.out.println("Database: "
                        + connection.getCatalog());

                System.out.println("SQL Server: "
                        + metaData.getDatabaseProductName());

                System.out.println("Version: "
                        + metaData.getDatabaseProductVersion());

                System.out.println("JDBC Driver: "
                        + metaData.getDriverName());

                connection.close();

            } else {
                System.out.println("KET NOI DATABASE THAT BAI!");
            }

        } catch (Exception e) {
            System.out.println("LOI KIEM TRA DATABASE!");
            e.printStackTrace();
        }

        System.out.println("======================================");
    }
}
