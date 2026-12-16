package com.catdefender.dao.impl;

import com.catdefender.dao.*;
import com.catdefender.model.TopupRequest;
import com.catdefender.util.DBUtil;
import java.sql.*;
import java.util.*;

public class TopupDaoImpl implements TopupDao {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    public void create(int userId, int diamonds, int amountVnd, String method) {
        String sql = "INSERT INTO topup_requests (user_id, diamonds, amount_vnd, method) VALUES (?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, diamonds);
            ps.setInt(3, amountVnd);
            ps.setString(4, method);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("createTopupRequest", e);
        }
    }

    @Override
    public List<TopupRequest> findByUser(int userId, int limit) {
        String sql = "SELECT r.*, u.username, u.full_name FROM topup_requests r JOIN users u ON r.user_id = u.id " +
                     "WHERE r.user_id = ? ORDER BY r.created_at DESC LIMIT ?";
        return query(sql, userId, limit);
    }

    @Override
    public List<TopupRequest> findAll(int limit) {
        String sql = "SELECT r.*, u.username, u.full_name FROM topup_requests r JOIN users u ON r.user_id = u.id " +
                     "ORDER BY (r.status = 'PENDING') DESC, r.created_at DESC LIMIT ?";
        return query(sql, null, limit);
    }

    private List<TopupRequest> query(String sql, Integer userId, int limit) {
        List<TopupRequest> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int idx = 1;
            if (userId != null) ps.setInt(idx++, userId);
            ps.setInt(idx, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TopupRequest r = new TopupRequest();
                    r.setId(rs.getInt("id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setUsername(rs.getString("username"));
                    r.setFullName(rs.getString("full_name"));
                    r.setDiamonds(rs.getInt("diamonds"));
                    r.setAmountVnd(rs.getInt("amount_vnd"));
                    r.setMethod(rs.getString("method"));
                    r.setStatus(rs.getString("status"));
                    r.setCreatedAt(rs.getTimestamp("created_at"));
                    r.setReviewedAt(rs.getTimestamp("reviewed_at"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("queryTopupRequests", e);
        }
        return list;
    }

    @Override
    public boolean approve(int requestId) {
        String selectSql = "SELECT user_id, diamonds FROM topup_requests WHERE id = ? AND status = 'PENDING'";
        String updateSql = "UPDATE topup_requests SET status = 'APPROVED', reviewed_at = NOW() WHERE id = ? AND status = 'PENDING'";
        try (Connection c = DBUtil.getConnection()) {
            int userId = 0, diamonds = 0;
            try (PreparedStatement ps = c.prepareStatement(selectSql)) {
                ps.setInt(1, requestId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return false;
                    userId = rs.getInt("user_id");
                    diamonds = rs.getInt("diamonds");
                }
            }
            try (PreparedStatement ps = c.prepareStatement(updateSql)) {
                ps.setInt(1, requestId);
                if (ps.executeUpdate() == 0) return false;
            }
            userDao.addDiamonds(userId, diamonds, "TOPUP", "Duyệt nạp +" + diamonds + " kim cương (đơn #" + requestId + ")");
            return true;
        } catch (SQLException e) {
            throw new DaoException("approveTopup", e);
        }
    }

    @Override
    public boolean reject(int requestId) {
        String sql = "UPDATE topup_requests SET status = 'REJECTED', reviewed_at = NOW() WHERE id = ? AND status = 'PENDING'";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DaoException("rejectTopup", e);
        }
    }
}