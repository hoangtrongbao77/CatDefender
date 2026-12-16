package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.User;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/** Vi: xem so du xu / kim cuong + lich su giao dich. Nap kim cuong o /topup. */
@WebServlet("/wallet")
public class WalletServlet extends HttpServlet {
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = userDao.findById(Web.currentUser(req).getId());
        req.getSession().setAttribute("user", u);
        req.setAttribute("txs", userDao.findTransactions(u.getId(), 30));
        req.getRequestDispatcher("/WEB-INF/views/wallet.jsp").forward(req, resp);
    }
}
