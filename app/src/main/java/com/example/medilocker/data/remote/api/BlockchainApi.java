package com.example.medilocker.data.remote.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface BlockchainApi {

    @GET("api/blockchain/audit/{recordId}")
    Call<BlockchainAuditResponse> getBlockchainAudit(@Path("recordId") String recordId);

    @GET("api/blockchain/verify/{recordId}")
    Call<BlockchainVerifyResponse> verifyRecord(@Path("recordId") String recordId);

    @GET("api/blockchain/stats")
    Call<BlockchainStatsResponse> getBlockchainStats();

    class BlockchainAuditResponse extends BaseApiResponse<BlockchainAuditData> {}
    class BlockchainVerifyResponse extends BaseApiResponse<BlockchainVerifyData> {}
    class BlockchainStatsResponse extends BaseApiResponse<BlockchainStatsData> {}

    class BlockchainAuditData {
        public String recordId;
        public List<AuditEntry> audits;
        public int totalAudits;

        public static class AuditEntry {
            public String recordId;
            public String action;
            public String userId;
            public String dataHash;
            public String timestamp;
            public AuditMetadata metadata;
            public String txId;
        }

        public static class AuditMetadata {
            public String createdBy;
            public String role;
            public String recordType;
            public String title;
        }
    }

    class BlockchainVerifyData {
        public String recordId;
        @SerializedName("isValid")
        public boolean isValid;
        public String currentHash;
        public String storedHash;
        public boolean matches;
    }

    class BlockchainStatsData {
        public int totalAudits;
        public boolean blockchainEnabled;
        public String network;
        public String channel;
        public String chaincode;
    }
}
