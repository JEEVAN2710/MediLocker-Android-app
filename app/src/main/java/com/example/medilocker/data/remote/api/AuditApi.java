package com.example.medilocker.data.remote.api;

import com.google.gson.annotations.SerializedName;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuditApi {

    @POST("api/audit/nfc-operation")
    Call<Void> logNFCOperation(@Body AuditLogRequest request);

    class AuditLogRequest {
        @SerializedName("userId")
        private String userId;
        @SerializedName("patientId")
        private String patientId;
        @SerializedName("cardId")
        private String cardId;
        @SerializedName("operation")
        private String operation;
        @SerializedName("timestamp")
        private long timestamp;

        public AuditLogRequest(String userId, String patientId, String cardId, String operation, long timestamp) {
            this.userId = userId;
            this.patientId = patientId;
            this.cardId = cardId;
            this.operation = operation;
            this.timestamp = timestamp;
        }
    }
}