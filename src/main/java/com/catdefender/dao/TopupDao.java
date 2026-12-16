package com.catdefender.dao;

import com.catdefender.model.TopupRequest;
import java.util.List;

public interface TopupDao {
    void create(int userId, int diamonds, int amountVnd, String method);
    List<TopupRequest> findByUser(int userId, int limit);
    List<TopupRequest> findAll(int limit);
    boolean approve(int requestId);
    boolean reject(int requestId);
}