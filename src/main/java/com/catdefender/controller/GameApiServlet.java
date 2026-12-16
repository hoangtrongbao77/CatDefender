package com.catdefender.controller;

import com.catdefender.dao.*;
import com.catdefender.dao.impl.*;
import com.catdefender.model.*;
import com.catdefender.util.Web;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 * API cho game canvas:
 *  GET  /api/game/loadout : danh sach meo da so huu + so du
 *  POST /api/game/start   : bat dau 1 luot choi (ghi moc thoi gian vao session)
 *  POST /api/game/finish  : nop ket qua (wave, kills, win) -> server tinh thuong xu
 * Server khong tin so lieu client: thuong bi chan tren theo thoi gian choi that.
 */
@WebServlet("/api/game/*")
public class GameApiServlet extends HttpServlet {
    private static final int MAX_WAVE = 5;
    private static final int MIN_SECONDS = 10;
    private static final int MAX_REWARD = 400;
    private final InventoryDao inventoryDao = new InventoryDaoImpl();
    private final UserDao userDao = new UserDaoImpl();
    private final ScoreDao scoreDao = new ScoreDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"/loadout".equals(req.getPathInfo())) { resp.sendError(404); return; }
        User u = userDao.findById(Web.currentUser(req).getId());
        List<Product> cats = inventoryDao.findOwnedProducts(u.getId());
        StringBuilder sb = new StringBuilder("{\"ok\":true,\"coins\":").append(u.getCoins()).append(",\"cats\":[");
        for (int i = 0; i < cats.size(); i++) {
            Product p = cats.get(i);
            if (i > 0) sb.append(',');
            sb.append("{\"id\":").append(p.getId())
              .append(",\"name\":\"").append(Web.jsonEscape(p.getName()))
              .append("\",\"sprite\":").append(p.getSpriteId())
              .append(",\"damage\":").append(p.getDamage())
              .append(",\"rate\":").append(p.getFireRateMs()).append('}');
        }
        Web.json(resp, 200, sb.append("]}").toString());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        HttpSession session = req.getSession();
        if ("/start".equals(path)) {
            session.setAttribute("gameStart", System.currentTimeMillis());
            Web.json(resp, 200, "{\"ok\":true}");
        } else if ("/finish".equals(path)) {
            finish(req, resp, session);
        } else {
            resp.sendError(404);
        }
    }

    private void finish(HttpServletRequest req, HttpServletResponse resp, HttpSession session) throws IOException {
        Long start = (Long) session.getAttribute("gameStart");
        session.removeAttribute("gameStart");                 // moi luot chi nop ket qua 1 lan
        if (start == null) { Web.json(resp, 400, "{\"ok\":false,\"error\":\"Chua bat dau luot choi\"}"); return; }
        long seconds = (System.currentTimeMillis() - start) / 1000;
        int wave = Math.max(1, Math.min(MAX_WAVE, Web.intParam(req, "wave", 1)));
        int kills = Math.max(0, Web.intParam(req, "kills", 0));
        boolean win = "1".equals(req.getParameter("win")) && wave == MAX_WAVE;
        long maxKills = seconds * 3;                         // gioi han hop ly
        if (seconds < MIN_SECONDS) { kills = 0; win = false; wave = 1; }
        kills = (int) Math.min(kills, maxKills);
        int reward = Math.min(MAX_REWARD, kills * 3 + wave * 10 + (win ? 100 : 0));
        if (seconds < MIN_SECONDS) reward = 0;

        User u = Web.currentUser(req);
        ScoreEntry s = new ScoreEntry();
        s.setUserId(u.getId()); s.setWave(wave); s.setKills(kills); s.setWin(win); s.setCoins(reward);
        scoreDao.save(s);
        if (reward > 0) userDao.addCoins(u.getId(), reward, "REWARD", "Thưởng game: wave " + wave + ", " + kills + " quái" + (win ? ", chiến thắng" : ""));
        User fresh = userDao.findById(u.getId());
        session.setAttribute("user", fresh);
        Web.json(resp, 200, "{\"ok\":true,\"reward\":" + reward + ",\"kills\":" + kills + ",\"wave\":" + wave +
                ",\"win\":" + win + ",\"balance\":" + fresh.getCoins() + "}");
    }
}
