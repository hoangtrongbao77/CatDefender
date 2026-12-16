package com.catdefender.controller;

import com.catdefender.dao.UserDao;
import com.catdefender.dao.impl.UserDaoImpl;
import com.catdefender.model.User;
import com.catdefender.util.TokenUtil;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * /forgot : GIA LAP gui email. Khong gui thu that; link dat lai mat khau duoc hien thang tren trang
 * (nhu mot "hop thu gia lap").
 */
@WebServlet("/forgot")
public class ForgotPasswordServlet extends HttpServlet {
    private static final int TOKEN_MINUTES = 30;
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/forgot.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = Web.str(req, "email").toLowerCase();
        User u = email.isEmpty() || email.length() > 120 ? null : userDao.findByEmail(email);
        if (u == null) {
            req.setAttribute("error", "Không tìm thấy tài khoản nào dùng email này.");
        } else {
            String token = TokenUtil.newToken();
            if (userDao.createPasswordReset(u.getId(), TokenUtil.sha256(token), TOKEN_MINUTES)) {
                req.setAttribute("resetLink", req.getContextPath() + "/reset?token=" + token);
                req.setAttribute("sentTo", u.getEmail());
            } else {
                req.setAttribute("error", "Bạn đã yêu cầu quá nhiều lần. Vui lòng thử lại sau 1 giờ.");
            }
        }
        req.setAttribute("email", email);
        req.getRequestDispatcher("/WEB-INF/views/forgot.jsp").forward(req, resp);
    }
}