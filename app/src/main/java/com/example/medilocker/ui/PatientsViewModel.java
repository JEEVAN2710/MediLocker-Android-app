package com.example.medilocker.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.entity.Patient;
import com.example.medilocker.data.remote.api.BaseApiResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientsViewModel extends ViewModel {

    private final Repository repository;
    private final MutableLiveData<List<Patient>> patients = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public PatientsViewModel(Repository repository) {
        this.repository = repository;
    }

    public LiveData<List<Patient>> getPatients() {
        return repository.observePatients();
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void fetchPatients() {
        // Global listing is no longer supported by the backend.
        // Patients should be searched individually.
        isLoading.setValue(false);
    }

    public void searchPatients(String query) {
        if (query == null || query.trim().isEmpty()) return;
        
        isLoading.setValue(true);
        repository.patientsApi().searchPatients(query).enqueue(new Callback<BaseApiResponse<List<Patient>>>() {
            @Override
            public void onResponse(Call<BaseApiResponse<List<Patient>>> call, Response<BaseApiResponse<List<Patient>>> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    List<Patient> patientList = response.body().data;
                    if (patientList != null) {
                        repository.insertPatients(patientList);
                    }
                } else {
                    error.setValue("Search failed: " + (response.body() != null ? response.body().message : response.code()));
                }
            }

            @Override
            public void onFailure(Call<BaseApiResponse<List<Patient>>> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue(t.getMessage());
            }
        });
    }
}
