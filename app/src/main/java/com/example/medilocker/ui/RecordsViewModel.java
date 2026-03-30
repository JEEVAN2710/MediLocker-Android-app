package com.example.medilocker.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.entity.MedicalRecord;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.List;

public class RecordsViewModel extends ViewModel {

    private final Repository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> sharedSearchQuery = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> shareSuccess = new MutableLiveData<>();
    private final MutableLiveData<com.example.medilocker.data.remote.api.QRApi.QRResponse> qrResponse = new MutableLiveData<>();
    private final MutableLiveData<com.example.medilocker.data.remote.api.MedicalRecordsApi.QRShareResponse> qrShareResponse = new MutableLiveData<>();

    public RecordsViewModel(Repository repository) {
        this.repository = repository;
    }

    public LiveData<List<MedicalRecord>> getRecords() {
        return Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.isEmpty()) {
                return repository.observeMedicalRecords();
            } else {
                return repository.searchRecords(query);
            }
        });
    }

    public LiveData<List<MedicalRecord>> getSharedRecords() {
        return Transformations.switchMap(sharedSearchQuery, query -> {
            if (query == null || query.isEmpty()) {
                return repository.observeSharedRecords();
            } else {
                return repository.searchSharedRecords(query);
            }
        });
    }

    public void setSharedSearchQuery(String query) {
        sharedSearchQuery.setValue(query);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getShareSuccess() {
        return shareSuccess;
    }

    public LiveData<com.example.medilocker.data.remote.api.QRApi.QRResponse> getQrResponse() {
        return qrResponse;
    }

    public LiveData<com.example.medilocker.data.remote.api.MedicalRecordsApi.QRShareResponse> getQrShareResponse() {
        return qrShareResponse;
    }

    public void generateQR(String recordId) {
        isLoading.setValue(true);
        android.util.Log.d("RecordsViewModel", "Generating QR code for record: " + recordId);
        repository.qr().generateQR(recordId).enqueue(new retrofit2.Callback<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.QRApi.QRResponse>>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.QRApi.QRResponse>> call, @NonNull retrofit2.Response<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.QRApi.QRResponse>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success && response.body().data != null) {
                    android.util.Log.d("RecordsViewModel", "QR code generated successfully");
                    qrResponse.setValue(response.body().data);
                } else {
                    String errorMsg = "Failed to generate QR: " + (response.body() != null ? response.body().message : "Response code " + response.code());
                    android.util.Log.e("RecordsViewModel", errorMsg);
                    error.setValue(errorMsg);
                }
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.QRApi.QRResponse>> call, @NonNull Throwable t) {
                android.util.Log.e("RecordsViewModel", "QR generation network failure", t);
                handleFailure(t);
            }
        });
    }

    public void generateAllRecordsQR(String duration) {
        isLoading.setValue(true);
        java.util.Map<String, String> request = new java.util.HashMap<>();
        request.put("duration", duration);

        repository.records().generateQRShareLink(request).enqueue(new retrofit2.Callback<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.QRShareResponse>>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.QRShareResponse>> call, @NonNull retrofit2.Response<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.QRShareResponse>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    qrShareResponse.setValue(response.body().data);
                } else {
                    error.setValue("Failed to generate share link: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.QRShareResponse>> call, @NonNull Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void shareRecord(String recordId, String userId, String expiryDate) {
        isLoading.setValue(true);
        com.example.medilocker.data.remote.api.MedicalRecordsApi.ShareRequest request = new com.example.medilocker.data.remote.api.MedicalRecordsApi.ShareRequest();
        request.userId = userId;
        request.expiryDate = expiryDate;

        repository.records().shareRecord(recordId, request).enqueue(new retrofit2.Callback<com.example.medilocker.data.remote.api.BaseApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull retrofit2.Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, @NonNull retrofit2.Response<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && (response.body() == null || response.body().success)) {
                    shareSuccess.setValue(true);
                } else {
                    error.setValue("Failed to share record: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull retrofit2.Call<com.example.medilocker.data.remote.api.BaseApiResponse<Void>> call, @NonNull Throwable t) {
                handleFailure(t);
            }
        });
    }

    public void syncRecords() {
        isLoading.setValue(true);
        android.util.Log.d("RecordsViewModel", "Starting manual sync...");
        new Thread(() -> {
            try {
                repository.pushPendingToRemote();
                Repository.SyncResult result = repository.syncAllFromRemoteDetailed();
                if (!result.success) {
                    android.util.Log.e("RecordsViewModel", "Sync failed");
                    error.postValue("Failed to sync records. Please check the logs or contact support.");
                } else {
                    android.util.Log.d("RecordsViewModel", "Sync completed successfully");
                    if (result.error != null) {
                        android.util.Log.w("RecordsViewModel", "Partial sync issue: " + result.error);
                        error.postValue(result.error);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("RecordsViewModel", "Sync error: " + e.getMessage(), e);
                handleFailureSync(e, "Sync error");
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    public void deleteRecord(String recordId) {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                repository.deleteRecord(recordId);
            } catch (Exception e) {
                handleFailureSync(e, "Delete error");
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }

    private void handleFailure(Throwable t) {
        isLoading.postValue(false);
        if (t instanceof UnknownHostException) {
            error.postValue("Network error: Unable to resolve host. Please check your internet connection.");
        } else if (t instanceof SocketTimeoutException) {
            error.postValue("Connection timed out. Please try again.");
        } else {
            error.postValue(t.getMessage());
        }
    }

    private void handleFailureSync(Throwable t, String prefix) {
        isLoading.postValue(false);
        if (t instanceof UnknownHostException) {
            error.postValue(prefix + ": Unable to resolve host. Check internet connection.");
        } else if (t instanceof SocketTimeoutException) {
            error.postValue(prefix + ": Connection timed out.");
        } else {
            error.postValue(prefix + ": " + t.getMessage());
        }
    }
}