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
        if (target == null) {
            Web.flash(req, "error", "Không tìm thấy người dùng.");
        } else if ("gift".equals(action)) {
            int diamonds = Web.intParam(req, "diamonds", 0);
            String note = Web.str(req, "note");
            if (diamonds < 1 || diamonds > 1_000_000) {
                Web.flash(req, "error", "Số kim cương tặng phải từ 1 đến 1.000.000.");
            } else {
                String msg = note.isEmpty() ? "Admin tặng +" + diamonds + " kim cương" : "Admin tặng: " + note;
                userDao.addDiamonds(id, diamonds, "ADMIN_GIFT", msg);
                Web.flash(req, "success", "Đã tặng +" + diamonds + " kim cương cho \"" + target.getUsername() + "\".");
            }
        } else if ("lock".equals(action) || "unlock".equals(action)) {
            if (target.getId() == Web.currentUser(req).getId() || target.isAdmin()) {
                Web.flash(req, "error", "Không thể khóa tài khoản quản trị.");
            } else {
                boolean lock = "lock".equals(action);
                userDao.setLocked(id, lock);
                Web.flash(req, "success", (lock ? "Đã khóa" : "Đã mở khóa") + " tài khoản \"" + target.getUsername() + "\".");
            }
        } else {
            Web.flash(req, "error", "Yêu cầu không hợp lệ.");
        }
        Web.redirect(req, resp, "/admin/users");
    }
}