package com.example.medilocker.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.remote.api.AdminApi;
import com.example.medilocker.data.remote.api.AuthApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminViewModel extends ViewModel {

    private final Repository repository;
    private final MutableLiveData<AdminApi.AdminStats> stats = new MutableLiveData<>();
    private final MutableLiveData<List<AuthApi.UserProfile>> users = new MutableLiveData<>();
    private final MutableLiveData<List<AdminApi.AdminReview>> reviews = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public AdminViewModel(Repository repository) {
        this.repository = repository;
    }

    public LiveData<AdminApi.AdminStats> getStats() { return stats; }
    public LiveData<List<AuthApi.UserProfile>> getUsers() { return users; }
    public LiveData<List<AdminApi.AdminReview>> getReviews() { return reviews; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getError() { return error; }

    public void fetchStats() {
        isLoading.setValue(true);
        repository.admin().getStats().enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AdminApi.AdminStats>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AdminApi.AdminStats>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AdminApi.AdminStats>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    stats.setValue(response.body().data);
                } else {
                    error.setValue("Failed to fetch stats: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AdminApi.AdminStats>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void fetchUsers() {
        isLoading.setValue(true);
        repository.admin().getAllUsers().enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<List<AuthApi.UserProfile>>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<List<AuthApi.UserProfile>>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<List<AuthApi.UserProfile>>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    users.setValue(response.body().data);
                } else {
                    error.setValue("Failed to fetch users: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<List<AuthApi.UserProfile>>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void fetchReviews() {
        isLoading.setValue(true);
        repository.admin().getPendingReviews().enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<List<AdminApi.AdminReview>>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<List<AdminApi.AdminReview>>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<List<AdminApi.AdminReview>>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    reviews.setValue(response.body().data);
                } else {
                    error.setValue("Failed to fetch reviews: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<List<AdminApi.AdminReview>>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void deleteUser(String userId) {
        isLoading.setValue(true);
        repository.admin().deleteUser(userId).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && (response.body() == null || response.body().success)) {
                    fetchUsers();
                } else {
                    error.setValue("Failed to delete user: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void approveReview(String reviewId) {
        isLoading.setValue(true);
        repository.admin().approveReview(reviewId).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && (response.body() == null || response.body().success)) {
                    fetchReviews();
                } else {
                    error.setValue("Failed to approve review: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void rejectReview(String reviewId) {
        isLoading.setValue(true);
        repository.admin().rejectReview(reviewId).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && (response.body() == null || response.body().success)) {
                    fetchReviews();
                } else {
                    error.setValue("Failed to reject review: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }
}
