/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ds.trys;

import java.sql.*;
import java.util.ArrayList;

/**
 *
 */
public class DBConnection {
    public static final String ROLE_ADMIN = "Admin";
    public static final String ROLE_STAFF = "Staff";

    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String URL = "jdbc:mysql://localhost:3306/trys_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        loadDriver();
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found. Add mysql-connector-j to the project libraries.");
        }
    }

    public static String initializeDatabase() {
        try {
            loadDriver();
            try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
                 Statement st = conn.createStatement()) {
                st.executeUpdate("CREATE DATABASE IF NOT EXISTS trys_db");
            }
            try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
                createTables(st);
                seedAdmin(conn);
            }
            return null;
        } catch (SQLException e) {
            return "Database setup failed: " + e.getMessage();
        }
    }

    private static void createTables(Statement st) throws SQLException {
        st.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "username VARCHAR(50) NOT NULL UNIQUE, "
                + "password VARCHAR(255) NOT NULL, "
                + "role VARCHAR(20) NOT NULL) ENGINE=InnoDB");
        st.executeUpdate("CREATE TABLE IF NOT EXISTS suppliers ("
                + "supplier_id VARCHAR(50) PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "contact_info VARCHAR(100) NOT NULL) ENGINE=InnoDB");
        st.executeUpdate("CREATE TABLE IF NOT EXISTS products ("
                + "product_id INT PRIMARY KEY, "
                + "name VARCHAR(100) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "supplier_id VARCHAR(50) NOT NULL, "
                + "price DOUBLE NOT NULL, "
                + "FOREIGN KEY (supplier_id) REFERENCES suppliers(supplier_id)) ENGINE=InnoDB");
        st.executeUpdate("CREATE TABLE IF NOT EXISTS transactions ("
                + "transaction_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "product_id INT NOT NULL, "
                + "type VARCHAR(10) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "username VARCHAR(50) NOT NULL, "
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP) ENGINE=InnoDB");
    }

    private static void seedAdmin(Connection conn) throws SQLException {
        boolean adminExists;
        try (PreparedStatement check = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE role = ?")) {
            check.setString(1, ROLE_ADMIN);
            try (ResultSet rs = check.executeQuery()) {
                rs.next();
                adminExists = rs.getInt(1) > 0;
            }
        }
        if (!adminExists) {
            try (PreparedStatement ins = conn.prepareStatement("INSERT INTO users (username, password, role) VALUES (?, ?, ?)")) {
                ins.setString(1, "admin");
                ins.setString(2, "admin123");
                ins.setString(3, ROLE_ADMIN);
                ins.executeUpdate();
            }
        }
    }

    public static ArrayList<Product> loadProducts() throws SQLException {
        ArrayList<Product> list = new ArrayList<>();
        String sql = "SELECT product_id, name, quantity, supplier_id, price FROM products ORDER BY product_id";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Product(rs.getInt("product_id"), rs.getString("name"), rs.getInt("quantity"),
                        rs.getString("supplier_id"), rs.getDouble("price")));
            }
        }
        return list;
    }

    public static boolean productExists(int id) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT product_id FROM products WHERE product_id = ?")) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void insertProduct(Product p) throws SQLException {
        String sql = "INSERT INTO products (product_id, name, quantity, supplier_id, price) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, p.getId());
            pstmt.setString(2, p.getName());
            pstmt.setInt(3, p.getQuantity());
            pstmt.setString(4, p.getSupplier());
            pstmt.setDouble(5, p.getPrice());
            pstmt.executeUpdate();
        }
    }

    public static int updateProduct(Product p) throws SQLException {
        String sql = "UPDATE products SET name = ?, quantity = ?, supplier_id = ?, price = ? WHERE product_id = ?";
        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getName());
            pstmt.setInt(2, p.getQuantity());
            pstmt.setString(3, p.getSupplier());
            pstmt.setDouble(4, p.getPrice());
            pstmt.setInt(5, p.getId());
            return pstmt.executeUpdate();
        }
    }

    public static int deleteProduct(int id) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate();
        }
    }

    public static int countProductsOfSupplier(String supplierId) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM products WHERE supplier_id = ?")) {
            pstmt.setString(1, supplierId);
            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }


    public static ArrayList<Supplier> loadSuppliers() throws SQLException {
        ArrayList<Supplier> list = new ArrayList<>();
        String sql = "SELECT supplier_id, name, contact_info FROM suppliers ORDER BY supplier_id";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Supplier(rs.getString("supplier_id"), rs.getString("name"), rs.getString("contact_info")));
            }
        }
        return list;
    }

    public static boolean supplierExists(String id) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT supplier_id FROM suppliers WHERE supplier_id = ?")) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void insertSupplier(Supplier s) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO suppliers (supplier_id, name, contact_info) VALUES (?, ?, ?)")) {
            pstmt.setString(1, s.getId());
            pstmt.setString(2, s.getName());
            pstmt.setString(3, s.getContactInfo());
            pstmt.executeUpdate();
        }
    }

    public static int updateSupplier(String id, String name, String contact) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("UPDATE suppliers SET name = ?, contact_info = ? WHERE supplier_id = ?")) {
            pstmt.setString(1, name);
            pstmt.setString(2, contact);
            pstmt.setString(3, id);
            return pstmt.executeUpdate();
        }
    }

    public static int deleteSupplier(String id) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM suppliers WHERE supplier_id = ?")) {
            pstmt.setString(1, id);
            return pstmt.executeUpdate();
        }
    }

    public static String[] authenticate(String username, String password) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT username, password, role FROM users WHERE username = ?")) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getString("password").equals(password)) {
                    return new String[]{rs.getString("username"), rs.getString("role")};
                }
            }
        }
        return null;
    }

    public static ArrayList<String[]> loadUsers() throws SQLException {
        ArrayList<String[]> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT username, role FROM users ORDER BY role, username");
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("username"), rs.getString("role")});
            }
        }
        return list;
    }

    public static boolean userExists(String username) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT username FROM users WHERE username = ?")) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void insertStaff(String username, String password) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO users (username, password, role) VALUES (?, ?, ?)")) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setString(3, ROLE_STAFF);
            pstmt.executeUpdate();
        }
    }

    public static int updateStaffPassword(String username, String password) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("UPDATE users SET password = ? WHERE username = ? AND role = ?")) {
            pstmt.setString(1, password);
            pstmt.setString(2, username);
            pstmt.setString(3, ROLE_STAFF);
            return pstmt.executeUpdate();
        }
    }

    public static int deleteStaff(String username) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM users WHERE username = ? AND role = ?")) {
            pstmt.setString(1, username);
            pstmt.setString(2, ROLE_STAFF);
            return pstmt.executeUpdate();
        }
    }

    public static void recordTransaction(int productId, String type, int qty, String username) throws SQLException {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (updateQuantity(conn, productId, type, qty) == 0) {
                    throw new IllegalArgumentException(explainFailure(conn, productId));
                }
                insertHistory(conn, productId, type, qty, username);
                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    private static int updateQuantity(Connection conn, int productId, String type, int qty) throws SQLException {
        boolean stockIn = InventoryManager.TYPE_IN.equals(type);
        String sql = stockIn
                ? "UPDATE products SET quantity = quantity + ? WHERE product_id = ?"
                : "UPDATE products SET quantity = quantity - ? WHERE product_id = ? AND quantity >= ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, qty);
            pstmt.setInt(2, productId);
            if (!stockIn) pstmt.setInt(3, qty);
            return pstmt.executeUpdate();
        }
    }

    private static String explainFailure(Connection conn, int productId) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement("SELECT quantity FROM products WHERE product_id = ?")) {
            pstmt.setInt(1, productId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) return "Product ID " + productId + " was not found.";
                return "Not enough stock. Available quantity: " + rs.getInt("quantity");
            }
        }
    }

    private static void insertHistory(Connection conn, int productId, String type, int qty, String username) throws SQLException {
        String sql = "INSERT INTO transactions (product_id, type, quantity, username) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, productId);
            pstmt.setString(2, type);
            pstmt.setInt(3, qty);
            pstmt.setString(4, username);
            pstmt.executeUpdate();
        }
    }

    public static ArrayList<Object[]> loadTransactionRows() throws SQLException {
        ArrayList<Object[]> rows = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.product_id, IFNULL(p.name, '(deleted)') AS pname, "
                + "t.type, t.quantity, t.username, t.created_at "
                + "FROM transactions t LEFT JOIN products p ON t.product_id = p.product_id "
                + "ORDER BY t.transaction_id DESC";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[]{rs.getInt("transaction_id"), rs.getInt("product_id"), rs.getString("pname"),
                    rs.getString("type"), rs.getInt("quantity"), rs.getString("username"), rs.getTimestamp("created_at")});
            }
        }
        return rows;
    }
}
