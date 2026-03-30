package com.example.medilocker.ui;

import android.content.Intent;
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
import com.example.medilocker.databinding.FragmentRecordsBinding;

public class RecordsFragment extends BaseFragment {

    private FragmentRecordsBinding binding;
    private RecordsViewModel viewModel;
    private RecordAdapter adapter;

    public RecordsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRecordsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(RecordsViewModel.class);

        setupRecyclerView();
        setupObservers();
        setupListeners();

        refreshData();
    }

    private void refreshData() {
        if (isNetworkAvailable()) {
            viewModel.syncRecords();
        } else {
            handleNoNetwork(binding.getRoot());
            binding.swipeRefresh.setRefreshing(false);
        }
    }

    private void setupRecyclerView() {
        adapter = new RecordAdapter(record -> {
            Intent intent = new Intent(getActivity(), RecordDetailActivity.class);
            intent.putExtra("record_id", record.getId());
            startActivity(intent);
        });
        binding.recyclerRecords.setAdapter(adapter);
    }

    private void setupObservers() {
        viewModel.getRecords().observe(getViewLifecycleOwner(), records -> {
            adapter.submitList(records);
            binding.textNoRecords.setVisibility(records == null || records.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (!isLoading) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                showError(binding.getRoot(), error, v -> viewModel.syncRecords());
            }
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    private void setupListeners() {
        binding.fabAddRecord.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddRecordActivity.class);
            startActivity(intent);
        });

        binding.swipeRefresh.setOnRefreshListener(this::refreshData);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}