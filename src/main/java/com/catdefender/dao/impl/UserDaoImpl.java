package com.catdefender.dao.impl;

import com.catdefender.dao.DaoException;
import com.catdefender.dao.UserDao;
import com.catdefender.model.User;
import com.catdefender.model.WalletTransaction;
import com.catdefender.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {

    private static User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setLocked(rs.getBoolean("locked"));
        u.setRole(rs.getString("role"));
        u.setCoins(rs.getInt("coins"));
        u.setDiamonds(rs.getInt("diamonds"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }

    @Override
    public User findById(int id) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("findById", e); }
    }

    @Override
    public User findByUsername(String username) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("findByUsername", e); }
    }

    @Override
    public int create(User u, int starterProductId) {
        Connection c = null;
        try {
            c = DBUtil.getConnection();
            c.setAutoCommit(false);
            int id;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users (username, password_hash, full_name, email, role, coins) VALUES (?,?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u.getUsername());
                ps.setString(2, u.getPasswordHash());
                ps.setString(3, u.getFullName());
                ps.setString(4, u.getEmail());
                ps.setString(5, "USER");
                ps.setInt(6, u.getCoins());
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { k.next(); id = k.getInt(1); }
            }
            if (starterProductId > 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO user_products (user_id, product_id) VALUES (?, ?)")) {
                    ps.setInt(1, id); ps.setInt(2, starterProductId); ps.executeUpdate();
                }
            }
            if (u.getCoins() > 0) {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO wallet_transactions (user_id, amount, currency, type, note) VALUES (?,?,?,?,?)")) {
                    ps.setInt(1, id); ps.setInt(2, u.getCoins()); ps.setString(3, COIN); ps.setString(4, "TOPUP");
                    ps.setString(5, "Quà tặng khởi đầu"); ps.executeUpdate();
                }
            }
            c.commit();
            return id;
        } catch (SQLException e) {
            DBUtil.rollbackQuietly(c);
            throw new DaoException("create user", e);
        } finally { DBUtil.closeQuietly(c); }
    }

    @Override
    public void addCoins(int userId, int amount, String type, String note) {
        change(userId, COIN, amount, type, note);
    }

    @Override
    public void addDiamonds(int userId, int amount, String type, String note) {
        change(userId, DIAMOND, amount, type, note);
    }

    /** Cong/tru so du (coins hoac diamonds) + ghi lich su, trong 1 giao dich. Khong cho am. */
    private void change(int userId, String currency, int amount, String type, String note) {
        // Ten cot chi lay tu 2 hang so cua server, khong bao gio tu input nguoi dung.
        String col = DIAMOND.equals(currency) ? "diamonds" : "coins";
        Connection c = null;
        try {
            c = DBUtil.getConnection();
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE users SET " + col + " = " + col + " + ? WHERE id = ? AND " + col + " + ? >= 0")) {
                ps.setInt(1, amount); ps.setInt(2, userId); ps.setInt(3, amount);
                if (ps.executeUpdate() != 1) throw new SQLException("Khong cap nhat duoc so du");
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO wallet_transactions (user_id, amount, currency, type, note) VALUES (?,?,?,?,?)")) {
                ps.setInt(1, userId); ps.setInt(2, amount); ps.setString(3, currency);
                ps.setString(4, type); ps.setString(5, note);
                ps.executeUpdate();
            }
            c.commit();
        } catch (SQLException e) {
            DBUtil.rollbackQuietly(c);
            throw new DaoException("change balance", e);
        } finally { DBUtil.closeQuietly(c); }
    }

    @Override
    public List<WalletTransaction> findTransactions(int userId, int limit) {
        List<WalletTransaction> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM wallet_transactions WHERE user_id = ? ORDER BY id DESC LIMIT ?")) {
            ps.setInt(1, userId); ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WalletTransaction t = new WalletTransaction();
                    t.setId(rs.getInt("id")); t.setUserId(userId); t.setAmount(rs.getInt("amount"));
                    t.setCurrency(rs.getString("currency"));
                    t.setType(rs.getString("type")); t.setNote(rs.getString("note"));
                    t.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(t);
                }
            }
        } catch (SQLException e) { throw new DaoException("findTransactions", e); }
        return list;
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.*, (SELECT COUNT(*) FROM user_products up WHERE up.user_id = u.id) AS owned_count " +
                "FROM users u ORDER BY u.id";
        try (Connection c = DBUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                User u = map(rs);
                u.setOwnedCount(rs.getInt("owned_count"));
                list.add(u);
            }
        } catch (SQLException e) { throw new DaoException("User.findAll", e); }
        return list;
    }
    @Override
    public User findByEmail(String email) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("findByEmail", e); }
    }

    @Override
    public boolean createPasswordReset(int userId, String tokenHash, int minutes) {
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT COUNT(*) FROM password_resets WHERE user_id = ? AND created_at > NOW() - INTERVAL 1 HOUR")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) { rs.next(); if (rs.getInt(1) >= 3) return false; }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO password_resets (user_id, token_hash, expires_at) VALUES (?,?, NOW() + INTERVAL ? MINUTE)")) {
                ps.setInt(1, userId); ps.setString(2, tokenHash); ps.setInt(3, minutes);
                ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) { throw new DaoException("createPasswordReset", e); }
    }

    @Override
    public boolean isResetTokenValid(String tokenHash) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT 1 FROM password_resets WHERE token_hash = ? AND used = 0 AND expires_at > NOW()")) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { throw new DaoException("isResetTokenValid", e); }
    }

    @Override
    public boolean resetPassword(String tokenHash, String newPasswordHash) {
        Connection c = null;
        try {
            c = DBUtil.getConnection();
            c.setAutoCommit(false);
            int userId;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT user_id FROM password_resets WHERE token_hash = ? AND used = 0 AND expires_at > NOW() FOR UPDATE")) {
                ps.setString(1, tokenHash);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { c.rollback(); return false; }
                    userId = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
                ps.setString(1, newPasswordHash); ps.setInt(2, userId); ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("UPDATE password_resets SET used = 1 WHERE user_id = ?")) {
                ps.setInt(1, userId); ps.executeUpdate();
            }
            c.commit();
            return true;
        } catch (SQLException e) {
            DBUtil.rollbackQuietly(c);
            throw new DaoException("resetPassword", e);
        } finally { DBUtil.closeQuietly(c); }
    }
    @Override
    public void setLocked(int userId, boolean locked) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET locked = ? WHERE id = ?")) {
            ps.setBoolean(1, locked); ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("setLocked", e); }
    }

    @Override
    public boolean isLocked(int userId) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT locked FROM users WHERE id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { return !rs.next() || rs.getBoolean(1); }
        } catch (SQLException e) { throw new DaoException("isLocked", e); }
    }

    @Override
    public void updatePassword(int userId, String newPasswordHash) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
            ps.setString(1, newPasswordHash); ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("updatePassword", e); }
    }
}
