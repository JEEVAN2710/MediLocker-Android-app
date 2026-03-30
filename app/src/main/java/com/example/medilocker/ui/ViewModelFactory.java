package com.example.medilocker.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.data.Repository;
import com.example.medilocker.ui.auth.AuthViewModel;

public class ViewModelFactory implements ViewModelProvider.Factory {
    private final Repository repository;

    public ViewModelFactory(Repository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AuthViewModel.class)) {
            return (T) new AuthViewModel(repository);
        } else if (modelClass.isAssignableFrom(RecordsViewModel.class)) {
            return (T) new RecordsViewModel(repository);
        } else if (modelClass.isAssignableFrom(SettingsViewModel.class)) {
            return (T) new SettingsViewModel(repository);
        } else if (modelClass.isAssignableFrom(AccessRequestsViewModel.class)) {
            return (T) new AccessRequestsViewModel(repository);
        } else if (modelClass.isAssignableFrom(AdminViewModel.class)) {
            return (T) new AdminViewModel(repository);
        } else if (modelClass.isAssignableFrom(PatientsViewModel.class)) {
            return (T) new PatientsViewModel(repository);
        } else if (modelClass.isAssignableFrom(com.example.medilocker.ui.home.HomeViewModel.class)) {
            return (T) new com.example.medilocker.ui.home.HomeViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
