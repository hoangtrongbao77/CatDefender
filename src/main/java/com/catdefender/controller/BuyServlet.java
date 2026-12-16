package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.Product;
import com.catdefender.model.User;
import com.catdefender.util.Web;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Mua truc tiep 1 con meo trong cua hang (khong con gio hang).
 * Meo thuong -> tru xu; meo huyen thoai -> tru kim cuong (do OrderDao quyet dinh theo danh muc).
 */
@WebServlet("/buy")
public class BuyServlet extends HttpServlet {
    private final OrderDao orderDao = new OrderDaoImpl();
    private final ProductDao productDao = new ProductDaoImpl();
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = Web.currentUser(req);
        int id = Web.intParam(req, "id", 0);
        String back = Web.safeNext(Web.str(req, "back"));
        if (back.equals("/home")) back = "/shop";
        Product p = productDao.findById(id);
        try {
            orderDao.buy(u.getId(), id);
            req.getSession().setAttribute("user", userDao.findById(u.getId()));
            Web.flash(req, "success", "Đã mua \"" + (p == null ? "mèo" : p.getName()) + "\"! Mèo mới đã nằm trong kho đồ của bạn.");
        } catch (PaymentException e) {
            Web.flash(req, "error", e.getMessage());
        }
        Web.redirect(req, resp, back);
    }
}
