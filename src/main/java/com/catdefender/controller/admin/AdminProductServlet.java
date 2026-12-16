package com.catdefender.controller.admin;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.Product;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** CRUD nhan vat (meo): GET /admin/products | ?form=new | ?form=ID ; POST action=save|toggle */
@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {
    private final ProductDao productDao = new ProductDaoImpl();
    private final CategoryDao categoryDao = new CategoryDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String form = Web.str(req, "form");
        if (!form.isEmpty()) {
            Product p = "new".equals(form) ? new Product() : productDao.findById(Web.intParam(req, "form", 0));
            if (p == null) { resp.sendError(404); return; }
            if ("new".equals(form)) { p.setSpriteId(1); p.setDamage(20); p.setFireRateMs(500); p.setPrice(100); p.setActive(true); }
            req.setAttribute("p", p);
            req.setAttribute("categories", categoryDao.findAll());
            req.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(req, resp);
            return;
        }
        req.setAttribute("products", productDao.search(null, 0, false));
        req.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = Web.intParam(req, "id", 0);
        if ("toggle".equals(Web.str(req, "action"))) {
            productDao.setActive(id, "1".equals(req.getParameter("active")));
            Web.flash(req, "success", "Đã cập nhật trạng thái bán.");
            Web.redirect(req, resp, "/admin/products");
            return;
        }
        Product p = new Product();
        p.setId(id); p.setCategoryId(Web.intParam(req, "categoryId", 0)); p.setName(Web.str(req, "name"));
        p.setDescription(Web.str(req, "description")); p.setPrice(Web.intParam(req, "price", -1));
        p.setSpriteId(Web.intParam(req, "spriteId", 0)); p.setDamage(Web.intParam(req, "damage", 0));
        p.setFireRateMs(Web.intParam(req, "fireRateMs", 0)); p.setActive("1".equals(req.getParameter("active")));

        String error = null;
        if (p.getName().isEmpty() || p.getName().length() > 80) error = "Tên nhân vật không hợp lệ.";
        else if (categoryDao.findById(p.getCategoryId()) == null) error = "Vui lòng chọn danh mục.";
        else if (p.getPrice() < 0 || p.getPrice() > 1_000_000) error = "Giá phải từ 0 đến 1.000.000 (xu, hoặc kim cương nếu là mèo huyền thoại).";
        else if (categoryDao.findById(p.getCategoryId()).isDiamondOnly() && p.getPrice() < 1) error = "Mèo huyền thoại phải có giá từ 1 kim cương.";
        else if (p.getSpriteId() < 1 || p.getSpriteId() > 15) error = "Hình mèo phải từ 1 đến 15.";
        else if (p.getDamage() < 1 || p.getDamage() > 1000) error = "Sát thương phải từ 1 đến 1000.";
        else if (p.getFireRateMs() < 100 || p.getFireRateMs() > 5000) error = "Tốc độ bắn phải từ 100 đến 5000 ms.";
        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("p", p);
            req.setAttribute("categories", categoryDao.findAll());
            req.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(req, resp);
            return;
        }
        if (id > 0) productDao.update(p); else productDao.insert(p);
        Web.flash(req, "success", "Đã lưu nhân vật.");
        Web.redirect(req, resp, "/admin/products");
    }
}
