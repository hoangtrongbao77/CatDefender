package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends HttpServlet {
    private final CategoryDao categoryDao = new CategoryDaoImpl();
    private final ProductDao productDao = new ProductDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("categories", categoryDao.findAll());
        var all = productDao.search(null, 0, true);
        req.setAttribute("featured", all.subList(Math.max(0, all.size() - 4), all.size()));
        var u = com.catdefender.util.Web.currentUser(req);
        req.setAttribute("owned", u == null ? java.util.Set.<Integer>of() : new InventoryDaoImpl().findOwnedProductIds(u.getId()));
        req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req, resp);
    }
}
