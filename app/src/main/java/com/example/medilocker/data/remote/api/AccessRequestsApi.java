package com.example.medilocker.data.remote.api;

import java.util.List;
import java.util.Map;

import com.google.gson.annotations.SerializedName;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface AccessRequestsApi {
    class AccessRequest {
        @SerializedName("_id")
        public String id;
        public UserInfo patient;
        public UserInfo requester;
        public String patientId;
        public String doctorId;
        public String status; // pending, approved, denied
        public String reason;
        public String duration;
        public String createdAt;
    }

    class UserInfo {
        @SerializedName("_id")
        public String id;
        public String name;
        public String email;
        public String role;
    }

    class CreateRequest {
        public String patientId;
        public String reason;
        public String duration;
    }

    class UpdateStatusRequest {
        public String status;
    }

    class AccessRequestsResponse {
        public List<AccessRequest> requests;
        public Object pagination;
    }

    @POST("access-requests")
    Call<BaseApiResponse<AccessRequest>> createAccessRequest(@Body CreateRequest request);

    @POST("access-requests")
    Call<BaseApiResponse<AccessRequest>> requestAccess(@Body CreateRequest request);

    @GET("access-requests/pending")
    Call<BaseApiResponse<AccessRequestsResponse>> getPendingRequests();

    @GET("access-requests/my-requests")
    Call<BaseApiResponse<AccessRequestsResponse>> getMyRequests();

    @GET("access-requests/received")
    Call<BaseApiResponse<AccessRequestsResponse>> getReceivedRequests();

    @PUT("access-requests/{requestId}")
    Call<BaseApiResponse<AccessRequest>> updateRequestStatus(@Path("requestId") String requestId, @Body UpdateStatusRequest request);

    @PUT("access-requests/{requestId}/approve")
    Call<Void> approveRequest(@Path("requestId") String requestId);

    @PUT("access-requests/{requestId}/deny")
    Call<Void> denyRequest(@Path("requestId") String requestId);

    @PUT("access-requests/{requestId}/cancel")
    Call<Void> cancelRequest(@Path("requestId") String requestId);
}
