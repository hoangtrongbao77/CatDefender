package com.catdefender.model;

public class OrderItem {
    private int id;
    private int orderId;
    private int productId;
    private String productName;
    private int spriteId;
    private int price;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getSpriteId() { return spriteId; }
    public void setSpriteId(int spriteId) { this.spriteId = spriteId; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
}
