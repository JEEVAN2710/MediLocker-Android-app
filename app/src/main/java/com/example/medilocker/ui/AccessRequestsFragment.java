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
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.FragmentAccessRequestsBinding;

public class AccessRequestsFragment extends BaseFragment {

    private FragmentAccessRequestsBinding binding;
    private AccessRequestsViewModel viewModel;
    private AccessRequestAdapter adapter;
    private SharedPrefManager sharedPrefManager;

    public AccessRequestsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAccessRequestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedPrefManager = SharedPrefManager.getInstance(requireContext());
        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(AccessRequestsViewModel.class);

        setupRecyclerView();
        setupObservers();
        setupListeners();

        refreshData();
    }

    private void refreshData() {
        if (!isNetworkAvailable()) {
            handleNoNetwork(binding.getRoot());
            binding.swipeRefresh.setRefreshing(false);
            return;
        }
        
        if ("doctor".equals(sharedPrefManager.getUserRole())) {
            viewModel.fetchSentRequests();
        } else {
            viewModel.fetchPendingRequests();
        }
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);
    }

    private void setupRecyclerView() {
        adapter = new AccessRequestAdapter(new AccessRequestAdapter.OnActionListener() {
            @Override
            public void onApprove(String requestId) {
                viewModel.approveRequest(requestId);
            }

            @Override
            public void onDeny(String requestId) {
                viewModel.denyRequest(requestId);
            }

            @Override
            public void onCancel(String requestId) {
                viewModel.cancelRequest(requestId);
            }
        });
        
        if ("doctor".equals(sharedPrefManager.getUserRole())) {
            adapter.setSentMode(true);
        }
        
        binding.recyclerRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerRequests.setAdapter(adapter);
    }

    private void setupObservers() {
        if ("doctor".equals(sharedPrefManager.getUserRole())) {
            viewModel.getSentRequests().observe(getViewLifecycleOwner(), requests -> {
                adapter.submitList(requests);
                binding.textNoRequests.setVisibility(requests == null || requests.isEmpty() ? View.VISIBLE : View.GONE);
                if (requests == null || requests.isEmpty()) {
                    binding.textNoRequests.setText("No sent requests found");
                }
            });
        } else {
            viewModel.getRequests().observe(getViewLifecycleOwner(), requests -> {
                adapter.submitList(requests);
                binding.textNoRequests.setVisibility(requests == null || requests.isEmpty() ? View.VISIBLE : View.GONE);
                if (requests == null || requests.isEmpty()) {
                    binding.textNoRequests.setText("No pending requests found");
                }
            });
        }

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (!isLoading) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                showError(binding.getRoot(), error, v -> refreshData());
            }
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
