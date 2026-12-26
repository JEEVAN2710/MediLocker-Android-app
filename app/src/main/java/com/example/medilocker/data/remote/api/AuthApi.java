package com.example.medilocker.data.remote.api;

import com.google.gson.annotations.SerializedName;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;

public interface AuthApi {
    class LoginRequest {
        public String email;
        public String password;
        public LoginRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }

    class LoginData {
        @SerializedName("accessToken")
        public String token;
        public String refreshToken;
        public UserProfile user;
    }

    class LoginResponse extends BaseApiResponse<LoginData> {
    }

    class RegisterRequest {
        public String name;
        public String email;
        public String password;
        public String role; // patient, doctor, labassistant
        public String phone;
        public String dateOfBirth;
        public String gender;
    }

    class VerifyOtpRequest {
        public String email;
        public String otp;
    }

    class ResendOtpRequest {
        public String email;
    }

    class RefreshRequest {
        public String refreshToken;
    }

    class ChangePasswordRequest {
        public String currentPassword;
        public String newPassword;

        public ChangePasswordRequest(String currentPassword, String newPassword) {
            this.currentPassword = currentPassword;
            this.newPassword = newPassword;
        }
    }

    class UserProfile {
        @SerializedName("_id")
        public String id;
        public String name;
        public String firstName;
        public String lastName;
        public String email;
        public String role;
        @SerializedName("phoneNumber")
        public String phone;
        public String dateOfBirth;
        public String gender;
        public String bloodGroup;
        public String allergies;
        public String emergencyContact;
        public String profilePhotoUrl;

        public String getName() {
            if (name != null && !name.isEmpty()) {
                return name;
            }
            return (firstName != null ? firstName : "") + (lastName != null ? " " + lastName : "");
        }
    }

    class ProfileResponse {
        public UserProfile user;
    }

    @POST("auth/register")
    Call<BaseApiResponse<Void>> register(@Body RegisterRequest request);

    @POST("auth/verify-otp")
    Call<LoginResponse> verifyOtp(@Body VerifyOtpRequest request);

    class NfcLoginRequest {
        public String token;
        public NfcLoginRequest(String token) {
            this.token = token;
        }
    }

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/nfc-login")
    Call<LoginResponse> loginWithNfc(@Body NfcLoginRequest request);

    @POST("auth/resend-otp")
    Call<BaseApiResponse<Void>> resendOtp(@Body ResendOtpRequest request);

    @GET("auth/profile")
    Call<BaseApiResponse<ProfileResponse>> getProfile();

    @PUT("auth/profile")
    Call<BaseApiResponse<UserProfile>> updateProfile(@Body UserProfile profile);

    @POST("auth/refresh-token")
    Call<LoginResponse> refreshToken(@Body RefreshRequest request);

    @POST("auth/change-password")
    Call<BaseApiResponse<Void>> changePassword(@Body ChangePasswordRequest request);

    @Multipart
    @POST("auth/upload-profile-photo")
    Call<BaseApiResponse<String>> uploadProfilePhoto(@Part MultipartBody.Part photo);
}
