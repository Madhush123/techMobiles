package com.javainstitute.techmobiles.model;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
public interface EmailService {
    @POST("send-email")
    Call<EmailResponse> sendEmail(@Body EmailRequest request);
}
