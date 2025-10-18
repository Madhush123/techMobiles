package com.javainstitute.techmobiles.model;

import java.util.Date;
public class Order {

    private int orderId;
    private String userId;
    private String name;
    private String mobile;
    private  String AddressLine1;
    private  String AddressLine2;
    private String city;
    private String postalCode;
    private  double total;
    private  String status;
    private Date date;
    private String tracking_code;

    public Order() {
    }

    public Order(int orderId, String userId, String name, String mobile, String addressLine1, String addressLine2, String city, String postalCode, double total, String status, Date date,String tracking_code) {
        this.orderId = orderId;
        this.userId = userId;
        this.name = name;
        this.mobile = mobile;
        AddressLine1 = addressLine1;
        AddressLine2 = addressLine2;
        this.city = city;
        this.postalCode = postalCode;
        this.total = total;
        this.status = status;
        this.date = date;
        this.tracking_code=tracking_code;
    }

    public String getTracking_code() {
        return tracking_code;
    }

    public void setTracking_code(String tracking_code) {
        this.tracking_code = tracking_code;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getAddressLine1() {
        return AddressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        AddressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return AddressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        AddressLine2 = addressLine2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
