package Ss17Rikke.Gioi2;

import java.sql.*;

public class OrderManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/shop_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "15092004";

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private boolean isProductExists(String name) {
        String sql = "SELECT 1 FROM products WHERE name = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean isCustomerExists(int id) {
        String sql = "SELECT 1 FROM customers WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public void addProduct(Product product) {
        if (isProductExists(product.getName())) {
            System.out.println("Lỗi: Sản phẩm đã tồn tại!");
            return;
        }
        String sql = "INSERT INTO products (name, price) VALUES (?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.executeUpdate();
            System.out.println("Thêm sản phẩm thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    public void addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (name, email) VALUES (?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.executeUpdate();
            System.out.println("Thêm khách hàng thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu (có thể email đã tồn tại): " + e.getMessage());
        }
    }

    public void updateCustomer(int customerId, Customer customer) {
        if (!isCustomerExists(customerId)) {
            System.out.println("Lỗi: Khách hàng không tồn tại!");
            return;
        }
        String sql = "UPDATE customers SET name = ?, email = ? WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail());
            stmt.setInt(3, customerId);
            stmt.executeUpdate();
            System.out.println("Cập nhật thông tin khách hàng thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    public double getProductPrice(int productId) {
        String sql = "SELECT price FROM products WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("price");
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
        return -1;
    }

    public void createOrder(Order order) {
        if (!isCustomerExists(order.getCustomerId())) {
            System.out.println("Lỗi: Khách hàng không tồn tại!");
            return;
        }
        String sql = "INSERT INTO orders (customer_id, order_date, total_amount) VALUES (?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, order.getCustomerId());
            stmt.setDate(2, order.getOrderDate());
            stmt.setDouble(3, order.getTotalAmount());
            stmt.executeUpdate();
            System.out.println("Tạo đơn hàng thành công!");
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    public void listAllOrders() {
        String sql = "SELECT o.id, c.name, o.order_date, o.total_amount FROM orders o JOIN customers c ON o.customer_id = c.id";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (!rs.isBeforeFirst()) {
                System.out.println("Chưa có đơn hàng nào!");
                return;
            }
            System.out.printf("%-5s | %-25s | %-15s | %-10s\n", "Mã ĐH", "Tên khách hàng", "Ngày đặt", "Tổng tiền");
            System.out.println("-------------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d | %-25s | %-15s | %-10.2f\n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDate("order_date"),
                        rs.getDouble("total_amount"));
            }
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    public void getOrdersByCustomer(int customerId) {
        String sql = "SELECT o.id, c.name, o.order_date, o.total_amount FROM orders o JOIN customers c ON o.customer_id = c.id WHERE o.customer_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.isBeforeFirst()) {
                    System.out.println("Không tìm thấy đơn hàng nào cho khách hàng này!");
                    return;
                }
                System.out.printf("%-5s | %-25s | %-15s | %-10s\n", "Mã ĐH", "Tên khách hàng", "Ngày đặt", "Tổng tiền");
                System.out.println("-------------------------------------------------------------------");
                while (rs.next()) {
                    System.out.printf("%-5d | %-25s | %-15s | %-10.2f\n",
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDate("order_date"),
                            rs.getDouble("total_amount"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }
}
