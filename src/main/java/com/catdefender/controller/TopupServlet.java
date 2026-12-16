package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.User;
import com.catdefender.util.Web;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/** Nap game: mua cac goi KIM CUONG (thanh toan GIA LAP, khong ket noi cong thanh toan that). */
@WebServlet("/topup")
public class TopupServlet extends HttpServlet {
    /** id, so kim cuong, gia (VND), anh minh hoa (ShopIconN), tang them (kim cuong) */
    public static final List<int[]> PACKS = List.of(
            new int[]{1, 50,  20000,  2, 0},
            new int[]{2, 120, 45000,  3, 10},
            new int[]{3, 300, 99000,  5, 40},
            new int[]{4, 800, 249000, 6, 150});
    private static final List<String> METHODS = List.of("MOMO", "BANK", "QR");
    private final UserDao userDao = new UserDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User u = userDao.findById(Web.currentUser(req).getId());
        req.getSession().setAttribute("user", u);
        req.setAttribute("packs", PACKS);
        req.getRequestDispatcher("/WEB-INF/views/topup.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User u = Web.currentUser(req);
        int packId = Web.intParam(req, "pack", 0);
        String method = Web.str(req, "method");
        int[] pack = PACKS.stream().filter(p -> p[0] == packId).findFirst().orElse(null);
        if (pack == null || !METHODS.contains(method)) {
            Web.flash(req, "error", "Vui lòng chọn gói nạp và phương thức thanh toán.");
        } else {
            int total = pack[1] + pack[4];
            userDao.addDiamonds(u.getId(), total, "TOPUP", "Nạp " + total + " kim cương (giả lập " + method + ")");
            req.getSession().setAttribute("user", userDao.findById(u.getId()));
            Web.flash(req, "success", "Nạp thành công +" + total + " kim cương (thanh toán giả lập, không trừ tiền thật).");
        }
        Web.redirect(req, resp, "/topup");
    }
}
