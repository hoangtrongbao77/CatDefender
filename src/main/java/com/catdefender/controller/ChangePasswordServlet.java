package com.catdefender.controller;

import com.catdefender.dao.UserDao;
import com.catdefender.dao.impl.UserDaoImpl;
import com.catdefender.model.User;
import com.catdefender.util.PasswordUtil;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** /password : nguoi dung dang nhap tu doi mat khau cua minh. */
@WebServlet("/password")
public class ChangePasswordServlet extends HttpServlet {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/password.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User me = userDao.findById(Web.currentUser(req).getId());   // lay ban moi nhat tu DB
        String oldPw = req.getParameter("oldPassword") == null ? "" : req.getParameter("oldPassword");
        String pw = req.getParameter("password") == null ? "" : req.getParameter("password");
        String error = null;
        if (me == null || !PasswordUtil.verify(oldPw, me.getPasswordHash())) error = "Mật khẩu hiện tại không đúng.";
        else if (pw.length() < 6) error = "Mật khẩu mới tối thiểu 6 ký tự.";
        else if (pw.equals(oldPw)) error = "Mật khẩu mới phải khác mật khẩu hiện tại.";
        else if (!pw.equals(req.getParameter("confirm"))) error = "Mật khẩu nhập lại không khớp.";
        if (error != null) {
            req.setAttribute("error", error);
            req.getRequestDispatcher("/WEB-INF/views/password.jsp").forward(req, resp);
            return;
        }
        userDao.updatePassword(me.getId(), PasswordUtil.hash(pw));
        req.getSession().setAttribute("user", userDao.findById(me.getId()));
        Web.flash(req, "success", "Đã đổi mật khẩu thành công.");
        Web.redirect(req, resp, "/password");
    }
}