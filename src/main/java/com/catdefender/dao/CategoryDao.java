package com.catdefender.dao;

import com.catdefender.model.Category;
import java.util.List;

public interface CategoryDao {
    List<Category> findAll();
    Category findById(int id);
    void insert(Category c);
    void update(Category c);
    /** @return false neu danh muc van con san pham */
    boolean delete(int id);
}
