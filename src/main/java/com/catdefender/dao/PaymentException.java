package com.catdefender.dao;

/** Loi nghiep vu khi thanh toan (khong du xu, da so huu, san pham khong ton tai...). */
public class PaymentException extends Exception {
    public PaymentException(String message) { super(message); }
}
