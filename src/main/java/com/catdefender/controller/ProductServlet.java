package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.*;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/product")
public class ProductServlet extends HttpServlet {
    private final ProductDao productDao = new ProductDaoImpl();
    private final InventoryDao inventoryDao = new InventoryDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Product p = productDao.findById(Web.intParam(req, "id", 0));
        if (p == null || !p.isActive()) { resp.sendError(404); return; }
        User u = Web.currentUser(req);
        req.setAttribute("p", p);
        req.setAttribute("owned", u != null && inventoryDao.findOwnedProductIds(u.getId()).contains(p.getId()));
        req.getRequestDispatcher("/WEB-INF/views/product.jsp").forward(req, resp);
    }
}
