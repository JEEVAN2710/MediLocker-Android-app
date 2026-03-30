package com.example.medilocker.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.remote.api.AuthApi;
import com.example.medilocker.databinding.FragmentSettingsBinding;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SettingsViewModel viewModel;

    public SettingsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(SettingsViewModel.class);

        setupObservers();
        setupListeners();

        // Initial display from local storage
        SharedPrefManager spm = SharedPrefManager.getInstance(requireContext());
        binding.editProfileName.setText(spm.getUserName());
        binding.editProfileEmail.setText(spm.getUserEmail());
        binding.editProfileRole.setText(spm.getUserRole());

        viewModel.fetchProfile();
    }

    private void setupObservers() {
        viewModel.getProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                binding.editProfileName.setText(profile.getName());
                binding.editProfileEmail.setText(profile.email);
                binding.editProfileRole.setText(profile.role);
                // Also update local storage if different
                SharedPrefManager.getInstance(requireContext()).saveUser(profile.id, profile.getName(), profile.email, profile.role);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnUpdateProfile.setEnabled(!isLoading);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getIsUpdateSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success) {
                Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
                // Update local storage
                AuthApi.UserProfile updated = viewModel.getProfile().getValue();
                if (updated != null) {
                    SharedPrefManager.getInstance(requireContext()).saveUser(updated.id, updated.getName(), updated.email, updated.role);
                }
            }
        });
    }

    private void setupListeners() {
        binding.btnUpdateProfile.setOnClickListener(v -> {
            String name = binding.editProfileName.getText().toString().trim();
            String email = binding.editProfileEmail.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.updateProfile(name, email);
        });

        binding.btnLogout.setOnClickListener(v -> {
            if (getActivity() instanceof BaseActivity) {
                ((BaseActivity) getActivity()).logout();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
