package com.catdefender.model;

public class Product {
    private int id;
    private int categoryId;
    private String categoryName;
    private String name;
    private String description;
    private int price;
    private int spriteId;
    private int damage;
    private int fireRateMs;
    private boolean active;
    private boolean diamondOnly;

    public boolean isFree() { return price == 0 && !diamondOnly; }
    /** Tien te dung de mua: DIAMOND neu danh muc chi ban bang kim cuong, nguoc lai COIN. */
    public String getCurrency() { return diamondOnly ? "DIAMOND" : "COIN"; }
    public boolean isDiamondOnly() { return diamondOnly; }
    public void setDiamondOnly(boolean diamondOnly) { this.diamondOnly = diamondOnly; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public int getSpriteId() { return spriteId; }
    public void setSpriteId(int spriteId) { this.spriteId = spriteId; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public int getFireRateMs() { return fireRateMs; }
    public void setFireRateMs(int fireRateMs) { this.fireRateMs = fireRateMs; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
