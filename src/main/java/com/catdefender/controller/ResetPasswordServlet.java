package com.catdefender.controller;

import com.catdefender.dao.UserDao;
import com.catdefender.dao.impl.UserDaoImpl;
import com.catdefender.util.PasswordUtil;
import com.catdefender.util.TokenUtil;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** /reset?token=... : dat mat khau moi tu link. */
@WebServlet("/reset")
public class ResetPasswordServlet extends HttpServlet {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String token = Web.str(req, "token");
        if (token.isEmpty() || !userDao.isResetTokenValid(TokenUtil.sha256(token))) {
            Web.flash(req, "error", "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu lại.");
            Web.redirect(req, resp, "/forgot");
            return;
        }
        req.setAttribute("token", token);
        req.getRequestDispatcher("/WEB-INF/views/reset.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String token = Web.str(req, "token");
        String pw = req.getParameter("password") == null ? "" : req.getParameter("password");
        String error = null;
        if (pw.length() < 6) error = "Mật khẩu tối thiểu 6 ký tự.";
        else if (!pw.equals(req.getParameter("confirm"))) error = "Mật khẩu nhập lại không khớp.";
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("token", token);
            req.getRequestDispatcher("/WEB-INF/views/reset.jsp").forward(req, resp);
            return;
        }
        if (userDao.resetPassword(TokenUtil.sha256(token), PasswordUtil.hash(pw))) {
            Web.flash(req, "success", "Đã đặt lại mật khẩu. Hãy đăng nhập bằng mật khẩu mới.");
            Web.redirect(req, resp, "/login");
        } else {
            Web.flash(req, "error", "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn. Vui lòng yêu cầu lại.");
            Web.redirect(req, resp, "/forgot");
        }
    }
}