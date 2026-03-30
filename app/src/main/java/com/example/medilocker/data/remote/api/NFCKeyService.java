package com.example.medilocker.data.remote.api;

import com.google.gson.annotations.SerializedName;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface NFCKeyService {

    @POST("nfc/get-write-key")
    Call<NFCKeyResponse> getWriteKey(@Body NFCKeyRequest request);

    class NFCKeyRequest {
        @SerializedName("userId")
        private String userId;
        @SerializedName("role")
        private String role;

        public NFCKeyRequest(String userId, String role) {
            this.userId = userId;
            this.role = role;
        }
    }

    class NFCKeyResponse {
        @SerializedName("masterKey")
        private String masterKey;
        @SerializedName("writeKey")
        private String writeKey;
        @SerializedName("message")
        private String message;

        public String getMasterKey() {
            return masterKey;
        }

        public String getWriteKey() {
            return writeKey;
        }

        public String getMessage() {
            return message;
        }
    }
}