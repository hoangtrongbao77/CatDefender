package com.catdefender.dao;

import com.catdefender.model.Product;
import java.util.List;
import java.util.Set;

public interface InventoryDao {
    List<Product> findOwnedProducts(int userId);
    Set<Integer> findOwnedProductIds(int userId);
}
