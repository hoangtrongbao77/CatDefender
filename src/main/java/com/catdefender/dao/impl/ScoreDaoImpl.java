package com.catdefender.dao.impl;

import com.catdefender.dao.DaoException;
import com.catdefender.dao.ScoreDao;
import com.catdefender.model.ScoreEntry;
import com.catdefender.util.DBUtil;
import java.sql.*;

public class ScoreDaoImpl implements ScoreDao {

    @Override
    public void save(ScoreEntry s) {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO scores (user_id, wave, kills, win, coins) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, s.getUserId()); ps.setInt(2, s.getWave()); ps.setInt(3, s.getKills());
            ps.setBoolean(4, s.isWin()); ps.setInt(5, s.getCoins());
            ps.executeUpdate();
        } catch (SQLException e) { throw new DaoException("Score.save", e); }
    }
}
