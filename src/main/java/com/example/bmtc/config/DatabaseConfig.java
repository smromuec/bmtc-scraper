package com.example.bmtc.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;
import javax.sql.DataSource;

/**
 * Configuration class for Azure SQL Server database connection using username/password authentication.
 * Configuration is loaded from application.properties.
 */
public class DatabaseConfig {

    // Logger for this class
    private static final Logger LOGGER = Logger.getLogger(DatabaseConfig.class.getName());

    // Database connection parameters (loaded from application.properties)
    private static String SERVER_NAME;
    private static String DATABASE_NAME;
    private static String USERNAME;
    private static String PASSWORD;
    private static int PORT = 1433; // default
    private static String ENCRYPT = "true";
    private static String TRUST_SERVER_CERTIFICATE = "false";
    private static String HOST_NAME_IN_CERTIFICATE = "*.database.windows.net";

    // HikariCP connection pool
    private static HikariDataSource dataSource = null;

    static {
        loadProperties();
    }

    /**
     * Loads database configuration from application.properties file.
     */
    private static void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                LOGGER.warning("application.properties not found. Using default values.");
                return;
            }
            props.load(input);

            SERVER_NAME = props.getProperty("db.server.name", SERVER_NAME);
            DATABASE_NAME = props.getProperty("db.database.name", DATABASE_NAME);
            USERNAME = props.getProperty("db.username", USERNAME);
            PASSWORD = props.getProperty("db.password", PASSWORD);
            String portProp = props.getProperty("db.port");
            if (portProp != null) {
                try {
                    PORT = Integer.parseInt(portProp);
                } catch (NumberFormatException e) {
                    LOGGER.warning("Invalid port value: " + portProp + "; using default " + PORT);
                }
            }
            ENCRYPT = props.getProperty("db.encrypt", ENCRYPT);
            TRUST_SERVER_CERTIFICATE = props.getProperty("db.trust.server.certificate", TRUST_SERVER_CERTIFICATE);
            HOST_NAME_IN_CERTIFICATE = props.getProperty("db.host.name.in.certificate", HOST_NAME_IN_CERTIFICATE);
        } catch (IOException e) {
            LOGGER.severe("Failed to load application.properties: " + e.getMessage());
        }
    }

    /**
     * Creates and returns a database connection from the HikariCP connection pool.
     *
     * @return Connection to the Azure SQL Server database
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            synchronized (DatabaseConfig.class) {
                if (dataSource == null) {
                    initializeDataSource();
                }
            }
        }
        return dataSource.getConnection();
    }

    /**
     * Initializes the HikariDataSource with the current configuration.
     * This method is thread-safe and ensures the dataSource is initialized only once.
     */
    private static synchronized void initializeDataSource() {
        if (dataSource != null) {
            return; // Already initialized
        }

        String jdbcUrl = String.format(
                "jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=%s;trustServerCertificate=%s;hostInCertificate=%s;",
                SERVER_NAME, PORT, DATABASE_NAME, ENCRYPT, TRUST_SERVER_CERTIFICATE, HOST_NAME_IN_CERTIFICATE);

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(USERNAME);
        config.setPassword(PASSWORD);

        // Additional HikariCP configuration (tune as per your requirements)
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setIdleTimeout(300000); // 5 minutes
        config.setMaxLifetime(1800000); // 30 minutes
        config.setConnectionTimeout(30000); // 30 seconds

        dataSource = new HikariDataSource(config);
    }

    /**
     * Sets the database connection parameters.
     * In a production environment, these should come from secure configuration or environment variables.
     * <p>
     * Note: This method must be called before any connection is requested.
     * Calling this method after the pool has been initialized will not change the existing pool's configuration.
     *
     * @param serverName    The Azure SQL Server name (e.g., "my-server.database.windows.net")
     * @param databaseName  The database name
     * @param username      The username for authentication
     * @param password      The password for authentication
     */
    public static void setConnectionParameters(String serverName, String databaseName,
                                               String username, String password) {
        // Note: For simplicity, we're using static fields.
        // In a real application, consider using a proper configuration mechanism.
        DatabaseConfig.SERVER_NAME = serverName;
        DatabaseConfig.DATABASE_NAME = databaseName;
        DatabaseConfig.USERNAME = username;
        DatabaseConfig.PASSWORD = password;
    }

    /**
     * Shuts down the connection pool. This should be called when the application is shutting down.
     */
    public static void shutdown() {
        if (dataSource != null) {
            dataSource.close();
        }
    }
}