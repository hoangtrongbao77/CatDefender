package com.catdefender.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Ket noi MySQL (XAMPP). Cau hinh nam trong src/main/resources/db.properties */
public final class DBUtil {
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) throw new IllegalStateException("Khong tim thay db.properties");
            PROPS.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"), PROPS.getProperty("db.user"), PROPS.getProperty("db.password", ""));
    }

    public static void rollbackQuietly(Connection c) {
        if (c != null) try { c.rollback(); } catch (SQLException ignored) { }
    }

    public static void closeQuietly(Connection c) {
        if (c != null) try { c.close(); } catch (SQLException ignored) { }
    }
}
