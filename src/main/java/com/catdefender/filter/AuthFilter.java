package com.catdefender.filter;

import com.catdefender.dao.UserDao;
import com.catdefender.dao.impl.UserDaoImpl;
import com.catdefender.model.User;
import com.catdefender.util.Web;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Bat buoc dang nhap cho moi trang, tru /login, /register, /forgot, /reset va /assets/*. Dang xuat ngay nguoi bi khoa. */
@WebFilter("/*")
public class AuthFilter implements Filter {
    private final UserDao userDao = new UserDaoImpl();

    private static boolean isPublic(String path) {
        return path.equals("/login") || path.equals("/register") || path.equals("/forgot") || path.equals("/reset")
                || path.startsWith("/assets/");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        if (path == null || path.isEmpty()) path = "/";

        if (isPublic(path)) {
            chain.doFilter(request, response);
            return;
        }
        User cur = Web.currentUser(req);
        if (cur != null) {
            if (userDao.isLocked(cur.getId())) {          // admin vua khoa tai khoan nay
                req.getSession().invalidate();
                if (path.startsWith("/api/")) {
                    Web.json(resp, 403, "{\"ok\":false,\"error\":\"Tai khoan da bi khoa\"}");
                    return;
                }
                Web.flash(req, "error", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            chain.doFilter(request, response);
            return;
        }
        if (path.startsWith("/api/")) {
            Web.json(resp, 401, "{\"ok\":false,\"error\":\"Chua dang nhap\"}");
            return;
        }
        String next = "/".equals(path) ? "/home" : path;
        if ("GET".equals(req.getMethod()) && req.getQueryString() != null) next += "?" + req.getQueryString();
        resp.sendRedirect(req.getContextPath() + "/login?next=" + URLEncoder.encode(next, StandardCharsets.UTF_8));
    }
}