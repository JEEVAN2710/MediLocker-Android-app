package com.example.medilocker.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.remote.api.AuthApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsViewModel extends ViewModel {
    private final Repository repository;
    private final MutableLiveData<AuthApi.UserProfile> profile = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isUpdateSuccess = new MutableLiveData<>(false);

    public SettingsViewModel(Repository repository) {
        this.repository = repository;
    }

    public LiveData<AuthApi.UserProfile> getProfile() { return profile; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getIsUpdateSuccess() { return isUpdateSuccess; }

    public void fetchProfile() {
        isLoading.setValue(true);
        repository.auth().getProfile().enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    AuthApi.ProfileResponse profileResponse = response.body().data;
                    if (profileResponse != null && profileResponse.user != null) {
                        profile.setValue(profileResponse.user);
                    }
                } else {
                    error.setValue("Failed to fetch profile: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.ProfileResponse>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void updateProfile(String name, String email) {
        AuthApi.UserProfile current = profile.getValue();
        if (current == null) return;

        String[] parts = name.split(" ", 2);
        current.firstName = parts[0];
        current.lastName = parts.length > 1 ? parts[1] : "";
        current.email = email;

        isLoading.setValue(true);
        repository.auth().updateProfile(current).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    profile.setValue(response.body().data);
                    isUpdateSuccess.setValue(true);
                } else {
                    error.setValue("Update failed: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AuthApi.UserProfile>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }
}
