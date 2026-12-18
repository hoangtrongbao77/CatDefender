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
        User admin = userDao.findById(Web.currentUser(req).getId());
        User target = userDao.findById(id);

        if (target == null) {
            Web.flash(req, "error", "Không tìm thấy người dùng.");
        } else if ("gift".equals(action)) {
            int diamonds = Web.intParam(req, "diamonds", 0);
            String note = Web.str(req, "note");
            if (diamonds < 1 || diamonds > 1_000_000) {
                Web.flash(req, "error", "Số kim cương phải từ 1 đến 1.000.000.");
            } else if (target.getId() == admin.getId()) {
                // Admin tự cộng kim cương cho chính mình
                String msg = note.isEmpty() ? "Admin tự cộng +" + diamonds + " kim cương" : "Admin tự cộng: " + note;
                userDao.addDiamonds(admin.getId(), diamonds, "ADMIN_SELF", msg);
                req.getSession().setAttribute("user", userDao.findById(admin.getId()));
                Web.flash(req, "success", "Đã tự cộng +" + diamonds + " kim cương cho tài khoản Admin.");
            } else {
                // Admin tặng cho người chơi -> kiểm tra số dư & trừ của Admin
                if (admin.getDiamonds() < diamonds) {
                    Web.flash(req, "error", "Số dư kim cương của Admin không đủ (hiện có " + admin.getDiamonds() + " KC).");
                } else {
                    String toUserMsg = note.isEmpty() ? "Admin tặng +" + diamonds + " kim cương" : "Admin tặng: " + note;
                    String fromAdminMsg = "Tặng " + diamonds + " kim cương cho \"" + target.getUsername() + "\""
                            + (note.isEmpty() ? "" : " (" + note + ")");
                    userDao.addDiamonds(admin.getId(), -diamonds, "ADMIN_GIFT_OUT", fromAdminMsg);
                    userDao.addDiamonds(target.getId(), diamonds, "ADMIN_GIFT", toUserMsg);
                    req.getSession().setAttribute("user", userDao.findById(admin.getId()));
                    Web.flash(req, "success", "Đã tặng +" + diamonds + " kim cương cho \"" + target.getUsername()
                            + "\" (đã trừ từ tài khoản Admin).");
                }
            }
        } else if ("lock".equals(action) || "unlock".equals(action)) {
            if (target.getId() == admin.getId() || target.isAdmin()) {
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