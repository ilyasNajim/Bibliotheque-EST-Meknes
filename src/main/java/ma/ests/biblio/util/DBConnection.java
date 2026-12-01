package ma.ests.biblio.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = setting(
            "BIBLIO_DB_URL", "jdbc:mysql://localhost:3306/biblio_est_meknes");
    private static final String USER = setting("BIBLIO_DB_USER", "root");
    private static final String PASS = setting("BIBLIO_DB_PASSWORD", "");

    private static String setting(String name, String fallback) {
        String value = System.getProperty(name);
        if (value == null) {
            value = System.getenv(name);
        }
        return value == null ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
