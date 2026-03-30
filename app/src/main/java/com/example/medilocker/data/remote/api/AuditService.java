package com.example.medilocker.data.remote.api;

import com.google.gson.annotations.SerializedName;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuditService {

    @POST("api/audit/nfc-operation")
    Call<AuditResponse> logNFCOperation(@Body AuditRequest request);

    class AuditRequest {
        @SerializedName("userId")
        private String userId;
        @SerializedName("operation")
        private String operation;
        @SerializedName("cardId")
        private String cardId;
        @SerializedName("patientId")
        private String patientId;
        @SerializedName("timestamp")
        private long timestamp;

        public AuditRequest(String userId, String operation, String cardId, String patientId, long timestamp) {
            this.userId = userId;
            this.operation = operation;
            this.cardId = cardId;
            this.patientId = patientId;
            this.timestamp = timestamp;
        }
    }

    class AuditResponse {
        @SerializedName("success")
        private boolean success;
        @SerializedName("message")
        private String message;

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}
