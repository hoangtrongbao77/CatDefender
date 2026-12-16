package com.catdefender.controller.admin;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.Category;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** CRUD Category: GET /admin/categories[?edit=id] ; POST action=save|delete */
@WebServlet("/admin/categories")
public class AdminCategoryServlet extends HttpServlet {
    private final CategoryDao dao = new CategoryDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", dao.findAll());
        int edit = Web.intParam(req, "edit", 0);
        req.setAttribute("editing", edit > 0 ? dao.findById(edit) : null);
        req.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = Web.intParam(req, "id", 0);
        if ("delete".equals(Web.str(req, "action"))) {
            if (dao.delete(id)) Web.flash(req, "success", "Đã xóa danh mục.");
            else Web.flash(req, "error", "Không thể xóa: danh mục vẫn còn nhân vật.");
        } else {
            Category c = new Category();
            c.setId(id); c.setName(Web.str(req, "name"));
            c.setDescription(Web.str(req, "description")); c.setSortOrder(Web.intParam(req, "sortOrder", 0));
            c.setDiamondOnly("1".equals(req.getParameter("diamondOnly")));
            if (c.getName().isEmpty() || c.getName().length() > 80) {
                Web.flash(req, "error", "Tên danh mục không hợp lệ.");
            } else {
                try {
                    if (id > 0) dao.update(c); else dao.insert(c);
                    Web.flash(req, "success", "Đã lưu danh mục.");
                } catch (DaoException e) {
                    Web.flash(req, "error", "Không lưu được (tên có thể bị trùng).");
                }
            }
        }
        Web.redirect(req, resp, "/admin/categories");
    }
}
