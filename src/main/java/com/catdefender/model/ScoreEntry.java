package com.catdefender.model;

public class ScoreEntry {
    private int id;
    private int userId;
    private String username;
    private int wave;
    private int kills;
    private boolean win;
    private int coins;
    private java.sql.Timestamp createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getWave() { return wave; }
    public void setWave(int wave) { this.wave = wave; }
    public int getKills() { return kills; }
    public void setKills(int kills) { this.kills = kills; }
    public boolean isWin() { return win; }
    public void setWin(boolean win) { this.win = win; }
    public int getCoins() { return coins; }
    public void setCoins(int coins) { this.coins = coins; }
    public java.sql.Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
}
