package com.catdefender.controller.admin;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.User;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Danh muc nguoi dung: xem + khoa / mo khoa tai khoan. */
@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("users", userDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Web.intParam(req, "id", 0);
        String action = Web.str(req, "action");
        User target = userDao.findById(id);
        if (target == null || !("lock".equals(action) || "unlock".equals(action))) {
            Web.flash(req, "error", "Yêu cầu không hợp lệ.");
        } else if (target.getId() == Web.currentUser(req).getId() || target.isAdmin()) {
            Web.flash(req, "error", "Không thể khóa tài khoản quản trị.");
        } else {
            boolean lock = "lock".equals(action);
            userDao.setLocked(id, lock);
            Web.flash(req, "success", (lock ? "Đã khóa" : "Đã mở khóa") + " tài khoản \"" + target.getUsername() + "\".");
        }
        Web.redirect(req, resp, "/admin/users");
    }
}