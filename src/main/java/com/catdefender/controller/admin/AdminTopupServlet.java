package com.catdefender.controller.admin;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/admin/topups")
public class AdminTopupServlet extends HttpServlet {
    private final TopupDao topupDao = new TopupDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("requests", topupDao.findAll(100));
        req.getRequestDispatcher("/WEB-INF/views/admin/topups.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Web.intParam(req, "id", 0);
        String action = Web.str(req, "action");
        if ("approve".equals(action)) {
            if (topupDao.approve(id)) Web.flash(req, "success", "Đã duyệt đơn #" + id + " và cộng kim cương cho người chơi.");
            else Web.flash(req, "error", "Không thể duyệt đơn (có thể đã được xử lý trước đó).");
        } else if ("reject".equals(action)) {
            if (topupDao.reject(id)) Web.flash(req, "success", "Đã từ chối đơn #" + id + ".");
            else Web.flash(req, "error", "Không thể từ chối đơn.");
        }
        Web.redirect(req, resp, "/admin/topups");
    }
}