package com.example.medilocker.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.remote.api.AuthApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import android.util.Log;
import com.google.gson.Gson;
import com.example.medilocker.data.remote.api.BaseApiResponse;
import java.io.IOException;

public class AuthViewModel extends ViewModel {

    private static final String TAG = "AuthViewModel";

    private final Repository repository;

    private final MutableLiveData<AuthApi.LoginResponse> loginResponse = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<String> successMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> registerSuccess = new MutableLiveData<>();
    private final MutableLiveData<Boolean> verifyOtpSuccess = new MutableLiveData<>();
    private final MutableLiveData<AuthApi.UserProfile> userProfile = new MutableLiveData<>();
    private final MutableLiveData<Boolean> changePasswordSuccess = new MutableLiveData<>();
    private final MutableLiveData<String> profilePhotoUrl = new MutableLiveData<>();

    public AuthViewModel(Repository repository) {
        this.repository = repository;
    }

    public LiveData<AuthApi.LoginResponse> getLoginResponse() { return loginResponse; }
    public LiveData<String> getError() { return error; }
    public LiveData<String> getSuccessMessage() { return successMessage; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getRegisterSuccess() { return registerSuccess; }
    public LiveData<Boolean> getVerifyOtpSuccess() { return verifyOtpSuccess; }
    public LiveData<AuthApi.UserProfile> getUserProfile() { return userProfile; }
    public LiveData<Boolean> getChangePasswordSuccess() { return changePasswordSuccess; }
    public LiveData<String> getProfilePhotoUrl() { return profilePhotoUrl; }

    public void login(String email, String password) {
        isLoading.setValue(true);
        Log.d(TAG, "Login attempt for: " + email);
        repository.auth().login(new AuthApi.LoginRequest(email, password)).enqueue(new Callback<AuthApi.LoginResponse>() {
            @Override
            public void onResponse(Call<AuthApi.LoginResponse> call, Response<AuthApi.LoginResponse> response) {
                isLoading.setValue(false);
                Log.d(TAG, "Login response code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().success) {
                        Log.d(TAG, "Login successful");
                        AuthApi.LoginData data = response.body().data;
                        if (data != null && data.user != null) {
                            repository.saveAuthDetails(data.token, data.refreshToken, data.user);
                        }
                        loginResponse.setValue(response.body());
                    } else {
                        Log.w(TAG, "Login failed with success=false: " + response.body().message);
                        error.setValue("Login failed: " + response.body().message);
                    }
                } else {
                    String errorMsg = "Login failed: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            Log.e(TAG, "Login error body: " + errorBody);
                            if (errorBody.trim().startsWith("{")) {
                                AuthApi.LoginResponse errorResponse = new Gson().fromJson(errorBody, AuthApi.LoginResponse.class);
                                if (errorResponse != null && errorResponse.message != null) {
                                    errorMsg = errorResponse.message;
                                }
                            } else {
                                errorMsg = errorBody;
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing error body", e);
                    }
                    Log.e(TAG, errorMsg);
                    error.setValue(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<AuthApi.LoginResponse> call, Throwable t) {
                Log.e(TAG, "Login network failure", t);
                handleFailure(t);
            }
        });
    }

    public void loginWithNfc(String token) {
        isLoading.setValue(true);
        Log.d(TAG, "NFC Login attempt");
        repository.auth().loginWithNfc(new AuthApi.NfcLoginRequest(token)).enqueue(new Callback<AuthApi.LoginResponse>() {
            @Override
            public void onResponse(Call<AuthApi.LoginResponse> call, Response<AuthApi.LoginResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    AuthApi.LoginData data = response.body().data;
                    if (data != null && data.user != null) {
                        repository.saveAuthDetails(data.token, data.refreshToken, data.user);
                    }
                    loginResponse.setValue(response.body());
                } else {
                    error.setValue("NFC Login failed: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<AuthApi.LoginResponse> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void register(String name, String email, String password, String role, String phone, String dob) {
        isLoading.setValue(true);
        com.example.medilocker.data.remote.api.AuthApi.RegisterRequest request = new com.example.medilocker.data.remote.api.AuthApi.RegisterRequest();
        request.name = name;
        request.email = email;
        request.password = password;
        request.role = role;
        request.phone = phone;
        request.dateOfBirth = dob;

        repository.auth().register(request).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    registerSuccess.setValue(true);
                } else {
                    error.setValue("Registration failed: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void verifyOtp(String email, String otp) {
        isLoading.setValue(true);
        com.example.medilocker.data.remote.api.AuthApi.VerifyOtpRequest request = new com.example.medilocker.data.remote.api.AuthApi.VerifyOtpRequest();
        request.email = email;
        request.otp = otp;

        repository.auth().verifyOtp(request).enqueue(new Callback<com.example.medilocker.data.remote.api.AuthApi.LoginResponse>() {
            @Override
            public void onResponse(Call<AuthApi.LoginResponse> call, Response<AuthApi.LoginResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    AuthApi.LoginData data = response.body().data;
                    if (data != null && data.user != null) {
                        repository.saveAuthDetails(data.token, data.refreshToken, data.user);
                    }
                    loginResponse.setValue(response.body());
                    verifyOtpSuccess.setValue(true);
                } else {
                    error.setValue("OTP verification failed: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.AuthApi.LoginResponse> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void resendOtp(String email) {
        isLoading.setValue(true);
        AuthApi.ResendOtpRequest request = new AuthApi.ResendOtpRequest();
        request.email = email;

        repository.auth().resendOtp(request).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && (response.body() == null || response.body().success)) {
                    successMessage.setValue("OTP resent successfully");
                } else {
                    error.setValue("Resend OTP failed: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void fetchProfile() {
        isLoading.setValue(true);
        Log.d(TAG, "Fetching user profile from API");
        repository.auth().getProfile().enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    AuthApi.ProfileResponse profileResponse = response.body().data;
                    AuthApi.UserProfile profile = profileResponse != null ? profileResponse.user : null;
                    Log.d(TAG, "Profile fetched successfully for user: " + (profile != null ? profile.id : "null"));
                    if (profile != null) {
                        repository.updateLocalUserProfile(profile);
                        userProfile.setValue(profile);
                    } else {
                        error.setValue("Profile data is empty");
                    }
                } else {
                    Log.e(TAG, "Failed to fetch profile: " + response.code());
                    error.setValue("Failed to fetch profile: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>> call, Throwable t) {
                Log.e(TAG, "Profile fetch network failure", t);
                handleFailure(t);
            }
        });
    }

    public void updateProfile(AuthApi.UserProfile profile) {
        isLoading.setValue(true);
        repository.auth().updateProfile(profile).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    AuthApi.UserProfile updatedProfile = response.body().data;
                    repository.updateLocalUserProfile(updatedProfile);
                    userProfile.setValue(updatedProfile);
                    successMessage.setValue("Profile updated successfully");
                } else {
                    error.setValue("Failed to update profile: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void changePassword(String currentPassword, String newPassword) {
        isLoading.setValue(true);
        repository.auth().changePassword(new AuthApi.ChangePasswordRequest(currentPassword, newPassword)).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && (response.body() == null || response.body().success)) {
                    changePasswordSuccess.setValue(true);
                    successMessage.setValue("Password changed successfully");
                } else {
                    error.setValue("Failed to change password: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void uploadProfilePhoto(okhttp3.MultipartBody.Part photo) {
        isLoading.setValue(true);
        repository.auth().uploadProfilePhoto(photo).enqueue(new Callback<BaseApiResponse<String>>() {
            @Override
            public void onResponse(Call<BaseApiResponse<String>> call, Response<BaseApiResponse<String>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    profilePhotoUrl.setValue(response.body().data);
                } else {
                    error.setValue("Failed to upload photo: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<BaseApiResponse<String>> call, Throwable t) {
                handleFailure(t);
            }
        });
    }

    private void handleFailure(Throwable t) {
        isLoading.setValue(false);
        Log.e(TAG, "Network failure: " + t.getMessage(), t);
        if (t instanceof UnknownHostException) {
            error.setValue("Network error: Unable to resolve host. Please check your internet connection.");
        } else if (t instanceof SocketTimeoutException) {
            error.setValue("Connection timed out. Please try again.");
        } else {
            error.setValue(t.getMessage());
        }
    }

    private void ToastSuccess(String message) {
    }
}
