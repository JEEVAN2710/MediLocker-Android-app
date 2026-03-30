package com.example.medilocker.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.remote.api.AccessRequestsApi;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AccessRequestsViewModel extends ViewModel {
    private final Repository repository;
    private final MutableLiveData<List<AccessRequestsApi.AccessRequest>> requests = new MutableLiveData<>();
    private final MutableLiveData<List<AccessRequestsApi.AccessRequest>> sentRequests = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public AccessRequestsViewModel(Repository repository) {
        this.repository = repository;
    }

    public LiveData<List<AccessRequestsApi.AccessRequest>> getRequests() { return requests; }
    public LiveData<List<AccessRequestsApi.AccessRequest>> getSentRequests() { return sentRequests; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    private final MutableLiveData<Boolean> requestSuccess = new MutableLiveData<>();
    public LiveData<Boolean> getRequestSuccess() { return requestSuccess; }

    public void createRequest(String patientId, String reason, String duration) {
        isLoading.setValue(true);
        AccessRequestsApi.CreateRequest request = new AccessRequestsApi.CreateRequest();
        request.patientId = patientId;
        request.reason = reason;
        request.duration = duration;

        repository.accessRequests().createAccessRequest(request).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequest>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequest>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequest>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    requestSuccess.setValue(true);
                    fetchSentRequests(); // Refresh sent requests
                } else {
                    error.setValue("Failed to create request: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequest>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void fetchPendingRequests() {
        isLoading.setValue(true);
        repository.accessRequests().getPendingRequests().enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    requests.setValue(response.body().data.requests);
                } else {
                    error.setValue("Failed to fetch requests: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void fetchSentRequests() {
        isLoading.setValue(true);
        repository.accessRequests().getMyRequests().enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    sentRequests.setValue(response.body().data.requests);
                } else {
                    error.setValue("Failed to fetch sent requests: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<AccessRequestsApi.AccessRequestsResponse>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void approveRequest(String requestId) {
        isLoading.setValue(true);
        repository.accessRequests().approveRequest(requestId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    fetchPendingRequests();
                } else {
                    isLoading.setValue(false);
                    error.setValue("Failed to approve: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void denyRequest(String requestId) {
        isLoading.setValue(true);
        repository.accessRequests().denyRequest(requestId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    fetchPendingRequests();
                } else {
                    isLoading.setValue(false);
                    error.setValue("Failed to deny: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }

    public void cancelRequest(String requestId) {
        isLoading.setValue(true);
        repository.accessRequests().cancelRequest(requestId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    fetchSentRequests();
                } else {
                    isLoading.setValue(false);
                    error.setValue("Failed to cancel: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }
}
