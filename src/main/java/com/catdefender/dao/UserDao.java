package com.catdefender.dao;

import com.catdefender.model.User;
import java.util.List;

public interface UserDao {
    String COIN = "COIN";
    String DIAMOND = "DIAMOND";

    User findById(int id);
    User findByUsername(String username);
    /** Tao tai khoan moi + tang meo khoi dau, tra ve id. Nem DaoException neu trung username. */
    int create(User user, int starterProductId);
    /** Cong (amount > 0) hoac tru xu va ghi lich su vi, trong 1 giao dich. */
    void addCoins(int userId, int amount, String type, String note);
    /** Cong hoac tru kim cuong va ghi lich su vi, trong 1 giao dich. */
    void addDiamonds(int userId, int amount, String type, String note);
    List<com.catdefender.model.WalletTransaction> findTransactions(int userId, int limit);
    /** Danh sach nguoi dung cho trang quan tri (kem so meo dang so huu). */
    List<User> findAll();
    User findByEmail(String email);
    /** false neu tai khoan da yeu cau qua 3 lan trong 1 gio */
    boolean createPasswordReset(int userId, String tokenHash, int minutes);
    boolean isResetTokenValid(String tokenHash);
    /** Ma chi dung 1 lan. false neu ma sai/het han/da dung */
    boolean resetPassword(String tokenHash, String newPasswordHash);
    /** Khoa / mo khoa tai khoan (tai khoan bi khoa khong dang nhap duoc). */
    void setLocked(int userId, boolean locked);
    /** true neu tai khoan bi khoa hoac khong con ton tai. */
    boolean isLocked(int userId);
    /** Doi mat khau (da bam). */
    void updatePassword(int userId, String newPasswordHash);
}
