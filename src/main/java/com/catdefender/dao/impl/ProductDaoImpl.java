package com.catdefender.dao.impl;

import com.catdefender.dao.DaoException;
import com.catdefender.dao.ProductDao;
import com.catdefender.model.Product;
import com.catdefender.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ProductDaoImpl implements ProductDao {

    private static final String SELECT =
            "SELECT p.*, c.name AS category_name, c.diamond_only AS diamond_only FROM products p JOIN categories c ON c.id = p.category_id ";

    static Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getInt("price"));
        p.setSpriteId(rs.getInt("sprite_id"));
        p.setDamage(rs.getInt("damage"));
        p.setFireRateMs(rs.getInt("fire_rate_ms"));
        p.setActive(rs.getBoolean("active"));
        p.setDiamondOnly(rs.getBoolean("diamond_only"));
        return p;
    }

    @Override
    public List<Product> search(String keyword, int categoryId, boolean activeOnly) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (activeOnly) sql.append("AND p.active = 1 ");
        if (categoryId > 0) { sql.append("AND p.category_id = ? "); args.add(categoryId); }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND p.name LIKE ? ");
            args.add("%" + keyword.trim() + "%");
        }
        sql.append("ORDER BY c.sort_order, p.price, p.id");
        List<Product> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setObject(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new DaoException("Product.search", e); }
        return list;
    }

    @Override
    public Product findById(int id) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        } catch (SQLException e) { throw new DaoException("Product.findById", e); }
    }

    @Override
    public List<Product> findByIds(Collection<Integer> ids) {
        List<Product> list = new ArrayList<>();
        if (ids == null || ids.isEmpty()) return list;
        String marks = String.join(",", java.util.Collections.nCopies(ids.size(), "?"));
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.id IN (" + marks + ") ORDER BY p.id")) {
            int i = 1;
            for (Integer id : ids) ps.setInt(i++, id);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs)); }
        } catch (SQLException e) { throw new DaoException("Product.findByIds", e); }
        return list;
    }

    @Override
    public void insert(Product p) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO products (category_id, name, description, price, sprite_id, damage, fire_rate_ms, active) " +
                             "VALUES (?,?,?,?,?,?,?,?)")) {
            fill(ps, p); ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Product.insert", e); }
    }

    @Override
    public void update(Product p) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE products SET category_id=?, name=?, description=?, price=?, sprite_id=?, damage=?, " +
                             "fire_rate_ms=?, active=? WHERE id=?")) {
            fill(ps, p); ps.setInt(9, p.getId()); ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Product.update", e); }
    }

    private static void fill(PreparedStatement ps, Product p) throws SQLException {
        ps.setInt(1, p.getCategoryId()); ps.setString(2, p.getName()); ps.setString(3, p.getDescription());
        ps.setInt(4, p.getPrice()); ps.setInt(5, p.getSpriteId()); ps.setInt(6, p.getDamage());
        ps.setInt(7, p.getFireRateMs()); ps.setBoolean(8, p.isActive());
    }

    @Override
    public void setActive(int id, boolean active) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE products SET active = ? WHERE id = ?")) {
            ps.setBoolean(1, active); ps.setInt(2, id); ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Product.setActive", e); }
    }
}
