package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/inventory")
public class InventoryServlet extends HttpServlet {
    private final InventoryDao inventoryDao = new InventoryDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("cats", inventoryDao.findOwnedProducts(Web.currentUser(req).getId()));
        req.getRequestDispatcher("/WEB-INF/views/inventory.jsp").forward(req, resp);
    }
}
