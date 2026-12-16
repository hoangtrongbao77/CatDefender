package com.catdefender.dao.impl;

import com.catdefender.dao.CategoryDao;
import com.catdefender.dao.DaoException;
import com.catdefender.model.Category;
import com.catdefender.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDaoImpl implements CategoryDao {

    private static Category map(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        c.setSortOrder(rs.getInt("sort_order"));
        c.setDiamondOnly(rs.getBoolean("diamond_only"));
        return c;
    }

    @Override
    public List<Category> findAll() {
        List<Category> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM categories ORDER BY sort_order, id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { throw new DaoException("Category.findAll", e); }
        return list;
    }

    @Override
    public Category findById(int id) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM categories WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("Category.findById", e); }
    }

    @Override
    public void insert(Category cat) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO categories (name, description, sort_order, diamond_only) VALUES (?,?,?,?)")) {
            ps.setString(1, cat.getName()); ps.setString(2, cat.getDescription()); ps.setInt(3, cat.getSortOrder());
            ps.setBoolean(4, cat.isDiamondOnly());
            ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Category.insert", e); }
    }

    @Override
    public void update(Category cat) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE categories SET name=?, description=?, sort_order=?, diamond_only=? WHERE id=?")) {
            ps.setString(1, cat.getName()); ps.setString(2, cat.getDescription());
            ps.setInt(3, cat.getSortOrder()); ps.setBoolean(4, cat.isDiamondOnly()); ps.setInt(5, cat.getId());
            ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Category.update", e); }
    }

    @Override
    public boolean delete(int id) {
        try (Connection c = DBUtil.getConnection()) {
            try (PreparedStatement chk = c.prepareStatement("SELECT COUNT(*) FROM products WHERE category_id = ?")) {
                chk.setInt(1, id);
                try (ResultSet rs = chk.executeQuery()) { rs.next(); if (rs.getInt(1) > 0) return false; }
            }
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM categories WHERE id = ?")) {
                ps.setInt(1, id); ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) { throw new DaoException("Category.delete", e); }
    }
}
