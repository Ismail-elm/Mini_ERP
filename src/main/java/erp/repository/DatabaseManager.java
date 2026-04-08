package erp.repository;

import java.sql.*;

public class DatabaseManager {

    private static final String URL = "jdbc:h2:./data/erp_db;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASS = "";

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() throws SQLException {
        connection = DriverManager.getConnection(URL, USER, PASS);
        initSchema();
    }

    public static DatabaseManager getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS products (
                    id        INT AUTO_INCREMENT PRIMARY KEY,
                    reference VARCHAR(20) UNIQUE NOT NULL,
                    name      VARCHAR(100) NOT NULL,
                    price     DECIMAL(10,2) NOT NULL,
                    stock     INT NOT NULL DEFAULT 0
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS orders (
                    id            INT AUTO_INCREMENT PRIMARY KEY,
                    customer_name VARCHAR(100) NOT NULL,
                    status        VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
            """);
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS order_items (
                    id         INT AUTO_INCREMENT PRIMARY KEY,
                    order_id   INT NOT NULL,
                    product_id INT NOT NULL,
                    quantity   INT NOT NULL,
                    unit_price DECIMAL(10,2) NOT NULL,
                    FOREIGN KEY (order_id)   REFERENCES orders(id),
                    FOREIGN KEY (product_id) REFERENCES products(id)
                )
            """);
        }
    }

    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}
