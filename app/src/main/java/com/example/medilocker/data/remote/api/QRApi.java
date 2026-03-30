package com.example.medilocker.data.remote.api;

import com.example.medilocker.data.local.entity.MedicalRecord;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface QRApi {
    class QRResponse {
        public String token;
        public String expiresAt;
    }

    class QRVerifyResponse {
        public MedicalRecord record;
    }

    @POST("qr/generate/{recordId}")
    Call<BaseApiResponse<QRResponse>> generateQR(@Path("recordId") String recordId);

    @GET("qr/verify/{token}")
    Call<BaseApiResponse<QRVerifyResponse>> verifyQR(@Path("token") String token);
}
