package database;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

/**
 * Singleton database connection manager for MySQL JDBC access.
 */
public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Properties properties = new Properties();
    private boolean dbAvailable = false;

    private DatabaseConnection() {
        try (InputStream is = DatabaseConnection.class.getResourceAsStream("/resources/config.properties")) {
            if (is != null) {
                properties.load(is);
                System.out.println("Loaded config.properties successfully. Mode: " + properties.getProperty("app.mode"));
            } else {
                System.err.println("config.properties not found. Setting defaults.");
                properties.setProperty("app.mode", "DEMO");
                properties.setProperty("db.url", "jdbc:mysql://localhost:3306/zomato_clone");
                properties.setProperty("db.user", "root");
                properties.setProperty("db.password", "");
            }
            
            // Test driver presence
            Class.forName("com.mysql.cj.jdbc.Driver");
            dbAvailable = true;
        } catch (Exception e) {
            System.err.println("MySQL driver check failed: " + e.getMessage() + ". Running in mock mode.");
            dbAvailable = false;
        }
    }

    /**
     * Gets the Singleton instance of DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Checks if the MySQL driver was loaded successfully.
     */
    public boolean isDbAvailable() {
        return dbAvailable;
    }

    /**
     * Gets the application mode (DATABASE or DEMO).
     */
    public String getAppMode() {
        return properties.getProperty("app.mode", "DEMO");
    }

    /**
     * Establishes a new database connection.
     * @return Connection or null if fails/down.
     */
    public Connection getConnection() {
        if (getAppMode().equalsIgnoreCase("DEMO")) {
            return null; // Force null so mock modes are triggered
        }
        try {
            String url = properties.getProperty("db.url");
            String user = properties.getProperty("db.user");
            String password = properties.getProperty("db.password");
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            System.err.println("JDBC Connection attempt failed: " + e.getMessage() + ". Falling back to in-memory datasets.");
            return null;
        }
    }
}
