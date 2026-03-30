package com.example.medilocker.data.remote.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface AdminApi {

    @GET("admin/stats")
    Call<BaseApiResponse<AdminStats>> getStats();

    @GET("admin/users")
    Call<BaseApiResponse<List<AuthApi.UserProfile>>> getAllUsers();

    @DELETE("admin/users/{id}")
    Call<BaseApiResponse<Void>> deleteUser(@Path("id") String userId);

    @GET("admin/reviews")
    Call<BaseApiResponse<List<AdminReview>>> getPendingReviews();

    @GET("admin/reviews/{id}/approve")
    Call<BaseApiResponse<Void>> approveReview(@Path("id") String reviewId);

    @GET("admin/reviews/{id}/reject")
    Call<BaseApiResponse<Void>> rejectReview(@Path("id") String reviewId);

    class AdminStats {
        public int totalUsers;
        public int totalPatients;
        public int totalDoctors;
        public int totalAdmins;
        public int totalRecords;
        public int totalAccessRequests;
    }

    class AdminReview {
        public String id;
        public String title;
        public String patientName;
        public String aiScore;
        public String uploadTime;
    }
}
