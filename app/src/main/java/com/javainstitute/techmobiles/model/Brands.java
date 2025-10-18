package com.javainstitute.techmobiles.model;

public class Brands {
    private int brandResourceId;
    private String name;

    public Brands(int brandResourceId, String name) {
        this.brandResourceId = brandResourceId;
        this.name = name;
    }

    public Brands(String name) {
        this.name = name;
    }

    public int getBrandResourceId() {
        return brandResourceId;
    }

    public void setBrandResourceId(int brandResourceId) {
        this.brandResourceId = brandResourceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
