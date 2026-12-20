package ma.school.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DB {

    private DB() {
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/DB_SOC_ISI_FTA?serverTimezone=UTC";
        String username = "root";
        String password = "";
        return DriverManager.getConnection(url, username, password);
    }
}
