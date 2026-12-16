package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.User;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Set;

/** /shop?cat=1&q=abc : danh sach san pham theo Category + tim kiem. */
@WebServlet("/shop")
public class ShopServlet extends HttpServlet {
    private final CategoryDao categoryDao = new CategoryDaoImpl();
    private final ProductDao productDao = new ProductDaoImpl();
    private final InventoryDao inventoryDao = new InventoryDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int cat = Web.intParam(req, "cat", 0);
        String q = Web.str(req, "q");
        req.setAttribute("categories", categoryDao.findAll());
        req.setAttribute("products", productDao.search(q, cat, true));
        req.setAttribute("cat", cat);
        req.setAttribute("q", q);
        User u = Web.currentUser(req);
        Set<Integer> owned = u == null ? Set.of() : inventoryDao.findOwnedProductIds(u.getId());
        req.setAttribute("owned", owned);
        req.getRequestDispatcher("/WEB-INF/views/shop.jsp").forward(req, resp);
    }
}
