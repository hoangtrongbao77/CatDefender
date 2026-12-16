package com.catdefender.dao;

import com.catdefender.model.Product;
import java.util.Collection;
import java.util.List;

public interface ProductDao {
    /** keyword/categoryId co the rong (null / 0). activeOnly=true cho trang khach. */
    List<Product> search(String keyword, int categoryId, boolean activeOnly);
    Product findById(int id);
    List<Product> findByIds(Collection<Integer> ids);
    void insert(Product p);
    void update(Product p);
    void setActive(int id, boolean active);
}
