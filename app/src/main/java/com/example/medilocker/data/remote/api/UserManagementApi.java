package com.example.medilocker.data.remote.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;

public interface UserManagementApi {
    class ChangePasswordRequest {
        public String currentPassword;
        public String newPassword;
    }

    @GET("users/profile")
    Call<AuthApi.UserProfile> getProfile();

    @PUT("users/profile")
    Call<BaseApiResponse<AuthApi.UserProfile>> updateProfile(@Body AuthApi.UserProfile profile);

    @PUT("users/change-password")
    Call<BaseApiResponse<Void>> changePassword(@Body ChangePasswordRequest request);
}
