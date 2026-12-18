package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.User;
import com.catdefender.util.PasswordUtil;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** /login, /register, /logout */
@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {
    private static final int STARTER_PRODUCT_ID = 1;   // Muop - meo mien phi
    private static final int STARTER_COINS = 150;
    private final UserDao userDao = new UserDaoImpl();
    private static final java.util.regex.Pattern EMAIL =
        java.util.regex.Pattern.compile("^[A-Za-z0-9._%+-]{1,64}@[A-Za-z0-9.-]{1,200}\\.[A-Za-z]{2,}$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/logout":
                req.getSession().invalidate();
                Web.redirect(req, resp, "/home");
                break;
            case "/register":
                req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
                break;
            default:
                req.setAttribute("next", Web.str(req, "next"));
                req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/register".equals(req.getServletPath())) register(req, resp); else login(req, resp);
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = Web.str(req, "username");
        User u = userDao.findByUsername(username);
        if (u == null || !PasswordUtil.verify(req.getParameter("password") == null ? "" : req.getParameter("password"), u.getPasswordHash())) {
            req.setAttribute("error", "Sai tên đăng nhập hoặc mật khẩu.");
            req.setAttribute("username", username);
            req.setAttribute("next", Web.str(req, "next"));
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }
        req.changeSessionId();                       // chong session fixation
        req.getSession().setAttribute("user", u);
        Web.redirect(req, resp, Web.safeNext(Web.str(req, "next")));
    }

    private void register(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = Web.str(req, "username");
        String fullName = Web.str(req, "fullName");
        String email = Web.str(req, "email").toLowerCase();
        String pw = req.getParameter("password") == null ? "" : req.getParameter("password");
        String error = null;
        if (!username.matches("[A-Za-z0-9_]{3,20}")) error = "Tên đăng nhập 3-20 ký tự: chữ, số hoặc dấu gạch dưới.";
        else if (fullName.isEmpty() || fullName.length() > 60) error = "Vui lòng nhập họ tên (tối đa 60 ký tự).";
        else if (!EMAIL.matcher(email).matches() || email.length() > 120) error = "Email/Gmail không hợp lệ (ví dụ: tenban@gmail.com).";
        else if (pw.length() < 6) error = "Mật khẩu tối thiểu 6 ký tự.";
        else if (!pw.equals(req.getParameter("confirm"))) error = "Mật khẩu nhập lại không khớp.";
        else if (userDao.findByUsername(username) != null) error = "Tên đăng nhập đã tồn tại.";
        else if (userDao.findByEmail(email) != null) error = "Email này đã được dùng cho một tài khoản khác.";
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("username", username);
            req.setAttribute("fullName", fullName);
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, resp);
            return;
        }
        User u = new User();
        u.setUsername(username); u.setFullName(fullName); u.setEmail(email);
        u.setPasswordHash(PasswordUtil.hash(pw)); u.setCoins(STARTER_COINS);
        int id = userDao.create(u, STARTER_PRODUCT_ID);
        if (u.isLocked()) {
        req.setAttribute("error", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        req.setAttribute("username", username);
        req.setAttribute("next", Web.str(req, "next"));
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        return;
        }
        req.changeSessionId();
        req.getSession().setAttribute("user", userDao.findById(id));
        Web.flash(req, "success", "Chào mừng! Bạn nhận được " + STARTER_COINS + " xu và chú mèo khởi đầu.");
        Web.redirect(req, resp, "/shop");
    }
}
