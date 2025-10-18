package com.javainstitute.techmobiles.model;
public class Cart {
    private int id;
    private String userId;
    private String productId;
    private String title;
    private double price;
    private int qty;
    private String imageUrl;

    public Cart(int id, String userId, String productId, String title, double price, int qty,String imageUrl) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.title = title;
        this.price = price;
        this.qty = qty;
        this.imageUrl = imageUrl;
    }
    public Cart() {
    }

    public int getId() {
        return id;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }
}
