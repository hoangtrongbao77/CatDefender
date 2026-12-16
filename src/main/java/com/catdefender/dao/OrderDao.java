package com.catdefender.dao;

import com.catdefender.model.Order;
import java.util.List;

public interface OrderDao {
    /**
     * Mua TRUC TIEP 1 con meo trong cua hang, trong MOT giao dich: kiem tra san pham,
     * tru xu (hoac kim cuong neu la meo huyen thoai), tao don, them vao kho do, ghi lich su vi.
     * Loi nghiep vu -> PaymentException (rollback).
     * @return id don hang
     */
    int buy(int userId, int productId) throws PaymentException;
    /** Chi dung cho trang quan tri. */
    List<Order> findAll(int limit);
}
