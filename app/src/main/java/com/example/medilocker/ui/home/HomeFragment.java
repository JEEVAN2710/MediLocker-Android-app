package com.example.medilocker.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.FragmentHomeBinding;
import com.example.medilocker.ui.ViewModelFactory;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel homeViewModel;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        homeViewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupUI();
        observeViewModel();
        
        // Trigger initial sync
        homeViewModel.syncData();
    }

    private void setupUI() {
        // Get role from Activity
        String userRole = "";
        if (getActivity() != null && getActivity().getIntent() != null) {
            userRole = getActivity().getIntent().getStringExtra("extra_user_role");
        }

        if ("doctor".equals(userRole)) {
            binding.textDashboardTitle.setText("Doctor Dashboard");
        } else if ("labassistant".equals(userRole)) {
            binding.textDashboardTitle.setText("Lab Assistant Dashboard");
        } else if ("patient".equals(userRole)) {
            binding.textDashboardTitle.setText("Patient Dashboard");
        } else {
            binding.textDashboardTitle.setText("Welcome back!");
        }
    }

    private void observeViewModel() {
        homeViewModel.getText().observe(getViewLifecycleOwner(), text -> {
            // Title is already handled by role but can be updated here if needed
        });

        homeViewModel.getPatients().observe(getViewLifecycleOwner(), patients -> {
            if (patients != null) {
                binding.textPatientsCount.setText(String.valueOf(patients.size()));
            }
        });

        homeViewModel.getMedicalRecords().observe(getViewLifecycleOwner(), records -> {
            if (records != null) {
                binding.textReportsCount.setText(String.valueOf(records.size()));
            }
        });

        homeViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressDashboard.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        homeViewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
