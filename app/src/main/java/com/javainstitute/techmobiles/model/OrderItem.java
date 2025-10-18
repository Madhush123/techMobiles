package com.javainstitute.techmobiles.model;

public class OrderItem {

    private String orderId;
    private String product_name;
    private double price;
    private int qty;

    public OrderItem() {
    }

    public OrderItem(String orderId, String product_name, double price, int qty) {
        this.orderId = orderId;
        this.product_name = product_name;
        this.price = price;
        this.qty = qty;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getProduct_name() {
        return product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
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
