package com.javainstitute.techmobiles.model;

public class EmailRequest {
    private String to;
    private String subject;
    private String text;

    public EmailRequest(String to, String subject, String text) {
        this.to = to;
        this.subject = subject;
        this.text = text;
    }
}
