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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.FragmentPatientsBinding;

public class PatientsFragment extends BaseFragment {

    private FragmentPatientsBinding binding;
    private PatientAdapter adapter;
    private AccessRequestsViewModel viewModel;

    public PatientsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPatientsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(requireActivity(), factory).get(AccessRequestsViewModel.class);

        setupRecyclerView();
        setupObservers();
    }

    private void setupRecyclerView() {
        adapter = new PatientAdapter(patientId -> {
            RequestAccessDialogFragment.newInstance(patientId).show(getChildFragmentManager(), "request_access_dialog");
        });
        binding.recyclerPatients.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPatients.setAdapter(adapter);
    }

    private void setupObservers() {
        Repository repository = new Repository(requireContext());
        repository.observePatients().observe(getViewLifecycleOwner(), patients -> {
            adapter.submitList(patients);
        });

        viewModel.getRequestSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                Toast.makeText(requireContext(), "Access request sent", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                showError(binding.getRoot(), error, v -> viewModel.fetchSentRequests());
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}