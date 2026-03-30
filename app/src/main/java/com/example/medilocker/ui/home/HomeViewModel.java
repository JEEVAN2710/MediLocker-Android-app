package com.example.medilocker.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.entity.MedicalRecord;
import com.example.medilocker.data.local.entity.Patient;

import java.util.List;

public class HomeViewModel extends ViewModel {

    private final Repository repository;
    private final MutableLiveData<String> mText;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public HomeViewModel(Repository repository) {
        this.repository = repository;
        mText = new MutableLiveData<>();
        mText.setValue("Dashboard");
    }

    public LiveData<String> getText() {
        return mText;
    }

    public LiveData<List<Patient>> getPatients() {
        return repository.observePatients();
    }

    public LiveData<List<MedicalRecord>> getMedicalRecords() {
        return repository.observeMedicalRecords();
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void syncData() {
        isLoading.setValue(true);
        new Thread(() -> {
            try {
                repository.syncAllFromRemote();
            } catch (Exception e) {
                error.postValue("Sync failed: " + e.getMessage());
            } finally {
                isLoading.postValue(false);
            }
        }).start();
    }
}
