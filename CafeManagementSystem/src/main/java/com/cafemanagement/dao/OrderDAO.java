package com.cafemanagement.dao;

import com.cafemanagement.model.Order;
import com.cafemanagement.model.OrderDetail;
import com.cafemanagement.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {

    /**
     * Tạo đơn hàng kèm chi tiết và cập nhật số đơn khách hàng trong 1 giao dịch (transaction) duy nhất.
     * Nếu lưu chi tiết thất bại sẽ rollback toàn bộ để tránh sinh đơn hàng rỗng.
     */
    public int createOrderWithDetails(Order order, List<OrderDetail> items) {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        String sqlOrder = "INSERT INTO orders (customer_id, user_id, total, status, order_date) VALUES (?, ?, ?, ?, NOW())";
        String sqlDetail = "INSERT INTO order_details (order_id, product_id, quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?)";
        String sqlIncCust = "UPDATE customers SET orders_count = orders_count + 1 WHERE id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int createdId = 0;
                try (PreparedStatement stmt = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
                    if (order.getCustomerId() > 0) stmt.setInt(1, order.getCustomerId());
                    else stmt.setNull(1, Types.INTEGER);

                    if (order.getUserId() > 0) stmt.setInt(2, order.getUserId());
                    else stmt.setNull(2, Types.INTEGER);

                    stmt.setDouble(3, order.getTotal());
                    stmt.setString(4, order.getStatus() != null ? order.getStatus() : "Pending");

                    int affected = stmt.executeUpdate();
                    if (affected > 0) {
                        try (ResultSet gk = stmt.getGeneratedKeys()) {
                            if (gk.next()) {
                                createdId = gk.getInt(1);
                            }
                        }
                    }
                }

                if (createdId <= 0) {
                    conn.rollback();
                    return 0;
                }

                try (PreparedStatement stmtDetail = conn.prepareStatement(sqlDetail)) {
                    for (OrderDetail item : items) {
                        stmtDetail.setInt(1, createdId);
                        stmtDetail.setInt(2, item.getProductId());
                        stmtDetail.setInt(3, item.getQuantity());
                        stmtDetail.setDouble(4, item.getUnitPrice());
                        stmtDetail.setDouble(5, item.getLineTotal());
                        stmtDetail.addBatch();
                    }
                    stmtDetail.executeBatch();
                }

                if (order.getCustomerId() > 0) {
                    try (PreparedStatement stmtCust = conn.prepareStatement(sqlIncCust)) {
                        stmtCust.setInt(1, order.getCustomerId());
                        stmtCust.executeUpdate();
                    }
                }

                conn.commit();
                order.setId(createdId);
                if (order.getOrderDate() == null) {
                    order.setOrderDate(new java.util.Date());
                }
                return createdId;
            } catch (SQLException ex) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                throw ex;
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * Tạo đơn hàng mới và trả về mã ID tự sinh (int > 0 nếu thành công, 0 nếu thất bại)
     */
    public int createOrder(Order order) {
        String sqlOrder = "INSERT INTO orders (customer_id, user_id, total, status, order_date) VALUES (?, ?, ?, ?, NOW())";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {

            if (order.getCustomerId() > 0) stmt.setInt(1, order.getCustomerId());
            else stmt.setNull(1, Types.INTEGER);

            if (order.getUserId() > 0) stmt.setInt(2, order.getUserId());
            else stmt.setNull(2, Types.INTEGER);

            stmt.setDouble(3, order.getTotal());
            stmt.setString(4, order.getStatus() != null ? order.getStatus() : "Pending");

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = stmt.getGeneratedKeys()) {
                    if (gk.next()) {
                        int id = gk.getInt(1);
                        order.setId(id);
                        return id;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lưu danh sách các món chi tiết của đơn hàng vào bảng order_details
     */
    public boolean saveOrderDetails(int orderId, List<OrderDetail> items) {
        if (items == null || items.isEmpty()) return true;
        String sqlDetail = "INSERT INTO order_details (order_id, product_id, quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlDetail)) {
            for (OrderDetail item : items) {
                stmt.setInt(1, orderId);
                stmt.setInt(2, item.getProductId());
                stmt.setInt(3, item.getQuantity());
                stmt.setDouble(4, item.getUnitPrice());
                stmt.setDouble(5, item.getLineTotal());
                stmt.addBatch();
            }
            stmt.executeBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, c.name AS customer_name, u.fullname AS user_name " +
                     "FROM orders o " +
                     "LEFT JOIN customers c ON o.customer_id = c.id " +
                     "LEFT JOIN users u ON o.user_id = u.id " +
                     "ORDER BY o.id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Order> getOrdersByStatus(String status) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, c.name AS customer_name, u.fullname AS user_name " +
                     "FROM orders o " +
                     "LEFT JOIN customers c ON o.customer_id = c.id " +
                     "LEFT JOIN users u ON o.user_id = u.id " +
                     "WHERE o.status = ? ORDER BY o.id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<OrderDetail> getOrderDetails(int orderId) {
        List<OrderDetail> list = new ArrayList<>();
        String sql = "SELECT od.*, p.name AS product_name FROM order_details od " +
                     "JOIN products p ON od.product_id = p.id WHERE od.order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    OrderDetail od = new OrderDetail(
                        rs.getInt("id"),
                        rs.getInt("order_id"),
                        rs.getInt("product_id"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("line_total")
                    );
                    od.setProductName(rs.getString("product_name"));
                    list.add(od);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(int orderId, String newStatus) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateOrderStatus(int orderId, String newStatus) {
        return updateStatus(orderId, newStatus);
    }

    public double calculateTotalRevenue() {
        return getTotalRevenue();
    }

    public double getTotalRevenue() {
        String sql = "SELECT SUM(total) FROM orders WHERE status = 'Completed'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int getTotalOrderCount() {
        return countOrders();
    }

    public int countOrders() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Lọc & tìm kiếm đơn hàng theo trạng thái, từ khóa (mã đơn / tên khách hàng / thu ngân) và khoảng ngày
     */
    public List<Order> searchOrders(String status, String keyword, java.sql.Date fromDate, java.sql.Date toDate) {
        List<Order> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT o.*, c.name AS customer_name, u.fullname AS user_name " +
                "FROM orders o " +
                "LEFT JOIN customers c ON o.customer_id = c.id " +
                "LEFT JOIN users u ON o.user_id = u.id WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (status != null && !status.trim().isEmpty() && !status.startsWith("--")) {
            sql.append("AND o.status = ? ");
            params.add(status.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().replace("#", "");
            sql.append("AND (CAST(o.id AS CHAR) LIKE ? OR COALESCE(c.name, 'Khách vãng lai') LIKE ? OR COALESCE(u.fullname, '') LIKE ?) ");
            String pattern = "%" + kw + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (fromDate != null) {
            sql.append("AND DATE(o.order_date) >= ? ");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append("AND DATE(o.order_date) <= ? ");
            params.add(toDate);
        }
        sql.append("ORDER BY o.id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof java.sql.Date) {
                    stmt.setDate(i + 1, (java.sql.Date) p);
                } else {
                    stmt.setString(i + 1, String.valueOf(p));
                }
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Tính tổng doanh thu các đơn Completed trong khoảng thời gian (null = không giới hạn)
     */
    public double getRevenueByDateRange(java.sql.Date fromDate, java.sql.Date toDate) {
        StringBuilder sql = new StringBuilder("SELECT COALESCE(SUM(total), 0) FROM orders WHERE status = 'Completed' ");
        List<java.sql.Date> params = new ArrayList<>();
        if (fromDate != null) {
            sql.append("AND DATE(order_date) >= ? ");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append("AND DATE(order_date) <= ? ");
            params.add(toDate);
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setDate(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Đếm tổng số đơn hàng trong khoảng thời gian (null = không giới hạn)
     */
    public int getOrderCountByDateRange(java.sql.Date fromDate, java.sql.Date toDate) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM orders WHERE 1=1 ");
        List<java.sql.Date> params = new ArrayList<>();
        if (fromDate != null) {
            sql.append("AND DATE(order_date) >= ? ");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append("AND DATE(order_date) <= ? ");
            params.add(toDate);
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setDate(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Thống kê doanh thu (Completed) gom theo từng ngày trong khoảng thời gian để vẽ biểu đồ
     */
    public Map<String, Double> getDailyRevenue(java.sql.Date fromDate, java.sql.Date toDate) {
        Map<String, Double> result = new LinkedHashMap<>();
        StringBuilder sql = new StringBuilder(
                "SELECT DATE_FORMAT(order_date, '%d/%m') AS day_label, DATE(order_date) AS raw_day, " +
                "COALESCE(SUM(total), 0) AS daily_total " +
                "FROM orders WHERE status = 'Completed' ");
        List<java.sql.Date> params = new ArrayList<>();
        if (fromDate != null) {
            sql.append("AND DATE(order_date) >= ? ");
            params.add(fromDate);
        }
        if (toDate != null) {
            sql.append("AND DATE(order_date) <= ? ");
            params.add(toDate);
        }
        sql.append("GROUP BY raw_day, day_label ORDER BY raw_day ASC LIMIT 12");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setDate(i + 1, params.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("day_label"), rs.getDouble("daily_total"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<Order> getRecentOrders(int limit) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, c.name AS customer_name, u.fullname AS user_name " +
                     "FROM orders o " +
                     "LEFT JOIN customers c ON o.customer_id = c.id " +
                     "LEFT JOIN users u ON o.user_id = u.id " +
                     "ORDER BY o.id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToOrder(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order o = new Order(
            rs.getInt("id"),
            rs.getInt("customer_id"),
            rs.getInt("user_id"),
            rs.getDouble("total"),
            rs.getString("status"),
            rs.getTimestamp("order_date")
        );
        o.setCustomerName(rs.getString("customer_name"));
        o.setUserName(rs.getString("user_name"));
        return o;
    }
}
