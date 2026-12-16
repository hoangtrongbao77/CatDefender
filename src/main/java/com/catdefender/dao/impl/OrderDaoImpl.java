package com.catdefender.dao.impl;

import com.catdefender.dao.DaoException;
import com.catdefender.dao.OrderDao;
import com.catdefender.dao.PaymentException;
import com.catdefender.model.Order;
import com.catdefender.model.OrderItem;
import com.catdefender.util.DBUtil;
import java.sql.*;
import java.util.*;

public class OrderDaoImpl implements OrderDao {

    @Override
    public int buy(int userId, int productId) throws PaymentException {
        Connection c = null;
        try {
            c = DBUtil.getConnection();
            c.setAutoCommit(false);

            // 1) Doc gia + loai tien that tu DB (khong tin client). Meo huyen thoai => KIM CUONG, khong the mua bang xu.
            String name; int price; boolean diamond;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT p.name, p.price, p.active, cat.diamond_only FROM products p " +
                    "JOIN categories cat ON cat.id = p.category_id WHERE p.id = ?")) {
                ps.setInt(1, productId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("active"))
                        throw new PaymentException("Nhân vật này không còn được bán.");
                    name = rs.getString("name"); price = rs.getInt("price"); diamond = rs.getBoolean("diamond_only");
                }
            }
            if (price == 0 && !diamond) throw new PaymentException("\"" + name + "\" là mèo miễn phí, bạn đã có sẵn.");
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT 1 FROM user_products WHERE user_id = ? AND product_id = ?")) {
                ps.setInt(1, userId); ps.setInt(2, productId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) throw new PaymentException("Bạn đã sở hữu \"" + name + "\" rồi.");
                }
            }

            // 2) Tru tien (dieu kien so du >= gia chong 2 yeu cau dong thoi lam am vi)
            String currency = diamond ? "DIAMOND" : "COIN";
            String sql = diamond
                    ? "UPDATE users SET diamonds = diamonds - ? WHERE id = ? AND diamonds >= ?"
                    : "UPDATE users SET coins = coins - ? WHERE id = ? AND coins >= ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, price); ps.setInt(2, userId); ps.setInt(3, price);
                if (ps.executeUpdate() != 1)
                    throw new PaymentException(diamond
                            ? "Không đủ kim cương. Hãy nạp thêm kim cương để mua mèo huyền thoại."
                            : "Không đủ xu. Hãy chơi game để kiếm thêm xu.");
            }

            // 3) Tao don + chi tiet + kho do + lich su vi
            int orderId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO orders (user_id, total, currency, payment_method, status) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId); ps.setInt(2, price); ps.setString(3, currency);
                ps.setString(4, "WALLET"); ps.setString(5, "PAID");
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { k.next(); orderId = k.getInt(1); }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO order_items (order_id, product_id, price) VALUES (?,?,?)")) {
                ps.setInt(1, orderId); ps.setInt(2, productId); ps.setInt(3, price); ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO user_products (user_id, product_id) VALUES (?,?)")) {
                ps.setInt(1, userId); ps.setInt(2, productId); ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO wallet_transactions (user_id, amount, currency, type, note) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, userId); ps.setInt(2, -price); ps.setString(3, currency); ps.setString(4, "PURCHASE");
                ps.setString(5, "Mua mèo " + name + " (đơn #" + orderId + ")"); ps.executeUpdate();
            }
            c.commit();
            return orderId;
        } catch (PaymentException e) {
            DBUtil.rollbackQuietly(c);
            throw e;
        } catch (SQLException e) {
            DBUtil.rollbackQuietly(c);
            throw new DaoException("buy", e);
        } finally { DBUtil.closeQuietly(c); }
    }

    @Override
    public List<Order> findAll(int limit) { return query("WHERE ? = ?", 0, limit); }

    /** where co 1 tham so int; findAll dung "WHERE ? = ?" voi (0,0) de luon dung. */
    private List<Order> query(String where, int param, int limit) {
        List<Order> orders = new ArrayList<>();
        Map<Integer, Order> byId = new HashMap<>();
        try (Connection c = DBUtil.getConnection()) {
            String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON u.id = o.user_id " + where +
                    " ORDER BY o.id DESC LIMIT ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                int i = 1;
                ps.setInt(i++, param);
                if (where.contains("? = ?")) ps.setInt(i++, 0);
                ps.setInt(i, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Order o = new Order();
                        o.setId(rs.getInt("id")); o.setUserId(rs.getInt("user_id"));
                        o.setUsername(rs.getString("username")); o.setTotal(rs.getInt("total"));
                        o.setCurrency(rs.getString("currency"));
                        o.setPaymentMethod(rs.getString("payment_method")); o.setStatus(rs.getString("status"));
                        o.setCreatedAt(rs.getTimestamp("created_at")); o.setItems(new ArrayList<>());
                        orders.add(o); byId.put(o.getId(), o);
                    }
                }
            }
            if (orders.isEmpty()) return orders;
            String marks = String.join(",", Collections.nCopies(orders.size(), "?"));
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT i.*, p.name, p.sprite_id FROM order_items i JOIN products p ON p.id = i.product_id " +
                            "WHERE i.order_id IN (" + marks + ") ORDER BY i.id")) {
                int i = 1;
                for (Order o : orders) ps.setInt(i++, o.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        OrderItem it = new OrderItem();
                        it.setId(rs.getInt("id")); it.setOrderId(rs.getInt("order_id"));
                        it.setProductId(rs.getInt("product_id")); it.setProductName(rs.getString("name"));
                        it.setSpriteId(rs.getInt("sprite_id")); it.setPrice(rs.getInt("price"));
                        byId.get(it.getOrderId()).getItems().add(it);
                    }
                }
            }
        } catch (SQLException e) { throw new DaoException("Order.query", e); }
        return orders;
    }
}
