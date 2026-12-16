package com.catdefender.dao;

/** Boc SQLException thanh loi runtime de Servlet khong phai try/catch moi cho. */
public class DaoException extends RuntimeException {
    public DaoException(String msg, Throwable cause) { super(msg, cause); }
}
