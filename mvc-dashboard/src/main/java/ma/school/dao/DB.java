package ma.school.dao;

import java.sql.*;

public final class DB {

    private DB() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J is missing from the deployed application", e);
        }
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/DB_SOC_ISI_FTA?serverTimezone=UTC", "root", "");
    }
}
