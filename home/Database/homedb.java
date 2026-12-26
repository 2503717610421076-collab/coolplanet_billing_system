package home.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class homedb {

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:oracle:thin:@//localhost:1521/xepdb1";
        String username = "BILLING";
        String password = "billing123";
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC driver not found", e);
        }

        return DriverManager.getConnection(url, username, password);
    }
}
