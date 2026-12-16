package com.catdefender.dao.impl;

import com.catdefender.dao.DaoException;
import com.catdefender.dao.InventoryDao;
import com.catdefender.model.Product;
import com.catdefender.util.DBUtil;
import java.sql.*;
import java.util.*;

public class InventoryDaoImpl implements InventoryDao {

    @Override
    public List<Product> findOwnedProducts(int userId) {
        List<Product> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT p.*, cat.name AS category_name, cat.diamond_only AS diamond_only FROM user_products up " +
                             "JOIN products p ON p.id = up.product_id " +
                             "JOIN categories cat ON cat.id = p.category_id " +
                             "WHERE up.user_id = ? ORDER BY p.price, p.id")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(ProductDaoImpl.map(rs)); }
        } catch (SQLException e) { throw new DaoException("Inventory.findOwned", e); }
        return list;
    }

    @Override
    public Set<Integer> findOwnedProductIds(int userId) {
        Set<Integer> ids = new HashSet<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT product_id FROM user_products WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) ids.add(rs.getInt(1)); }
        } catch (SQLException e) { throw new DaoException("Inventory.findOwnedIds", e); }
        return ids;
    }
}
