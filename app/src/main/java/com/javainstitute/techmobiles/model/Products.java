package com.javainstitute.techmobiles.model;

import java.util.Date;

public class Products {

    private String productId;
    private String userId;
    private String brand;
    private String title;
    private String description;
    private String memory;
    private String storage;
    private String condition;
    private int quantity;
    private double price;
    private String status;
    private Date date;
    private String imageUrl;

    public Products(String productId,String userId,String brand,String title,String description,String memory,String storage,String condition,int quantity, double price,String status,Date date,String imageUrl) {

        this.productId = productId;
        this.userId = userId;
        this.brand = brand;
        this.title = title;
        this.description = description;
        this.memory = memory;
        this.storage = storage;
        this.condition = condition;
        this.quantity = quantity;
        this.price = price;
        this.status = status;
        this.date = date;
        this.imageUrl = imageUrl;
    }

    public Products() {
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUri) {
        this.imageUrl = imageUri;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }


    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMemory() {
        return memory;
    }

    public void setMemory(String memory) {
        this.memory = memory;
    }

    public String getStorage() {
        return storage;
    }

    public void setStorage(String storage) {
        this.storage = storage;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
