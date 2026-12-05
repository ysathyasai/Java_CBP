package yieldgrid.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import yieldgrid.database.DBConnection;
import yieldgrid.model.Order;
import yieldgrid.model.OrderItem;
import yieldgrid.model.OrderStatus;

/*
 * COURSE CONCEPT:
 * JDBC Transactions, SQL CRUD, PreparedStatement, ResultSet, Collections (ArrayList), Arithmetic Summation
 *
 * PURPOSE:
 * OrderDAO coordinates persistent storage and retrieval for customer orders and items.
 * It uses JDBC transaction management (commit/rollback) to ensure inventory deduction
 * and order creation occur atomically without stock corruption.
 */

public class OrderDAO {

    public boolean placeOrder(Order order) throws SQLException {
        return placeOrders(List.of(order));
    }

    /**
     * Persists every farmer's order and inventory adjustment in one checkout transaction.
     * Returns false if a listing no longer has enough stock or is not available for sale.
     */
    public boolean placeOrders(List<Order> orders) throws SQLException {
        if (orders.isEmpty()) {
            return false;
        }
        String insertOrderSql = "INSERT INTO orders (customer_id, farmer_id, total_amount, status) VALUES (?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO order_items (order_id, crop_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        // MySQL evaluates single-table SET assignments left to right. Compare
        // against the old quantity before assigning its decremented value.
        String updateStockSql = "UPDATE crops SET available = (quantity > ?), quantity = quantity - ? "
                + "WHERE crop_id = ? AND farmer_id = ? AND available = TRUE AND quantity >= ?";

        List<Integer> orderIds = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement header = connection.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS);
                     PreparedStatement line = connection.prepareStatement(insertItemSql);
                     PreparedStatement stock = connection.prepareStatement(updateStockSql)) {
                    for (Order order : orders) {
                        if (order.getItems().isEmpty()) {
                            throw new SQLException("An order must contain at least one item.");
                        }
                        int orderId = insertOrder(header, order);
                        for (OrderItem item : order.getItems()) {
                            int quantity = item.getQuantity();
                            if (quantity <= 0) {
                                throw new SQLException("Order quantity must be positive.");
                            }
                            stock.setInt(1, quantity);
                            stock.setInt(2, quantity);
                            stock.setInt(3, item.getCropId());
                            stock.setInt(4, order.getFarmerId());
                            stock.setInt(5, quantity);
                            if (stock.executeUpdate() != 1) {
                                connection.rollback();
                                return false;
                            }

                            // Lock the crop via the stock update before creating the FK reference.
                            line.setInt(1, orderId);
                            line.setInt(2, item.getCropId());
                            line.setInt(3, quantity);
                            line.setDouble(4, item.getUnitPrice());
                            line.setDouble(5, item.getSubtotal());
                            if (line.executeUpdate() != 1) {
                                throw new SQLException("Failed to save an order item.");
                            }
                        }
                        orderIds.add(orderId);
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }

        // Do not expose order IDs for rows that have not been committed.
        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            int orderId = orderIds.get(i);
            order.setOrderId(orderId);
            for (OrderItem item : order.getItems()) {
                item.setOrderId(orderId);
            }
        }
        return true;
    }

    private int insertOrder(PreparedStatement header, Order order) throws SQLException {
        header.setInt(1, order.getCustomerId());
        header.setInt(2, order.getFarmerId());
        header.setDouble(3, order.getTotalAmount());
        header.setString(4, order.getStatus().name());
        if (header.executeUpdate() != 1) {
            throw new SQLException("Failed to create an order.");
        }
        try (ResultSet keys = header.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("MySQL did not return the new order ID.");
            }
            return keys.getInt(1);
        }
    }

    // CRUD CONCEPT: READ (SELECT ORDERS BY CUSTOMER)
    // Retrieves order history for a specific customer
    public ArrayList<Order> getOrdersByCustomer(int customerId) throws SQLException {
        String sql = "SELECT o.order_id, o.customer_id, u_cust.name AS customer_name, "
                   + "o.farmer_id, u_farm.name AS farmer_name, o.order_date, o.total_amount, o.status "
                   + "FROM orders o "
                   + "JOIN users u_cust ON o.customer_id = u_cust.user_id "
                   + "JOIN users u_farm ON o.farmer_id = u_farm.user_id "
                   + "WHERE o.customer_id = ? "
                   + "ORDER BY o.order_id DESC;";

        ArrayList<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getInt("farmer_id"),
                        rs.getString("farmer_name"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        OrderStatus.fromString(rs.getString("status"))
                    );
                    // Populate order items
                    order.setItems(getOrderItems(order.getOrderId()));
                    list.add(order);
                }
            }
        }
        return list;
    }

    // CRUD CONCEPT: READ (SELECT ORDERS BY FARMER)
    // Retrieves incoming orders received by a specific farmer
    public ArrayList<Order> getOrdersByFarmer(int farmerId) throws SQLException {
        String sql = "SELECT o.order_id, o.customer_id, u_cust.name AS customer_name, "
                   + "o.farmer_id, u_farm.name AS farmer_name, o.order_date, o.total_amount, o.status "
                   + "FROM orders o "
                   + "JOIN users u_cust ON o.customer_id = u_cust.user_id "
                   + "JOIN users u_farm ON o.farmer_id = u_farm.user_id "
                   + "WHERE o.farmer_id = ? "
                   + "ORDER BY o.order_id DESC;";

        ArrayList<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, farmerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getInt("farmer_id"),
                        rs.getString("farmer_name"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        OrderStatus.fromString(rs.getString("status"))
                    );
                    order.setItems(getOrderItems(order.getOrderId()));
                    list.add(order);
                }
            }
        }
        return list;
    }

    // CRUD CONCEPT: READ (SELECT ITEMS FOR ORDER)
    public ArrayList<OrderItem> getOrderItems(int orderId) throws SQLException {
        String sql = "SELECT oi.order_item_id, oi.order_id, oi.crop_id, c.crop_name, "
                   + "oi.quantity, oi.unit_price, oi.subtotal "
                   + "FROM order_items oi "
                   + "LEFT JOIN crops c ON oi.crop_id = c.crop_id "
                   + "WHERE oi.order_id = ?;";

        ArrayList<OrderItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("crop_name");
                    if (name == null || name.isEmpty()) {
                        name = "Crop #" + rs.getInt("crop_id");
                    }
                    OrderItem item = new OrderItem(
                        rs.getInt("order_item_id"),
                        rs.getInt("order_id"),
                        rs.getInt("crop_id"),
                        name,
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("subtotal")
                    );
                    items.add(item);
                }
            }
        }
        return items;
    }

    // CRUD CONCEPT: UPDATE (ORDER STATUS)
    // Farmer updates status: PENDING -> CONFIRMED -> COMPLETED, or CANCELLED
    public boolean updateOrderStatus(int orderId, OrderStatus newStatus, int farmerId) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ? AND farmer_id = ?;";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newStatus.name());
            pstmt.setInt(2, orderId);
            pstmt.setInt(3, farmerId);

            return pstmt.executeUpdate() > 0;
        }
    }

    // ARITHMETIC OPERATIONS & DATABASE RETRIEVAL:
    // Calculates total revenue from COMPLETED orders for the given farmer
    public double getTotalRevenueByFarmer(int farmerId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0.0) AS total_revenue "
                   + "FROM orders WHERE farmer_id = ? AND status = 'COMPLETED';";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, farmerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_revenue");
                }
            }
        }
        return 0.0;
    }

    // ARITHMETIC OPERATIONS & DATABASE RETRIEVAL:
    // Counts completed orders for a farmer
    public int getCompletedOrdersCountByFarmer(int farmerId) throws SQLException {
        String sql = "SELECT COUNT(*) AS total_count "
                   + "FROM orders WHERE farmer_id = ? AND status = 'COMPLETED';";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, farmerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total_count");
                }
            }
        }
        return 0;
    }
}
