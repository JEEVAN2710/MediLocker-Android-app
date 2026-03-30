package com.example.medilocker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.FragmentSharedRecordsBinding;

public class SharedRecordsFragment extends BaseFragment {

    private FragmentSharedRecordsBinding binding;
    private RecordsViewModel viewModel;
    private RecordAdapter adapter;

    public SharedRecordsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSharedRecordsBinding.inflate(inflater, container, false);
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

        refreshData();
    }

    private void refreshData() {
        viewModel.syncRecords();
    }

    private void setupRecyclerView() {
        adapter = new RecordAdapter(record -> {
            Intent intent = new Intent(getActivity(), RecordDetailActivity.class);
            intent.putExtra("record_id", record.getId());
            startActivity(intent);
        });
        binding.recyclerSharedRecords.setAdapter(adapter);
    }

    private void setupObservers() {
        viewModel.getSharedRecords().observe(getViewLifecycleOwner(), records -> {
            if (records == null || records.isEmpty()) {
                binding.layoutEmptyState.setVisibility(View.VISIBLE);
                binding.recyclerSharedRecords.setVisibility(View.GONE);
            } else {
                binding.layoutEmptyState.setVisibility(View.GONE);
                binding.recyclerSharedRecords.setVisibility(View.VISIBLE);
                adapter.submitList(records);
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            // Can add a progress bar if needed, but keeping it simple for now
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                if (error.contains("token") || error.contains("expired")) {
                    binding.cardTokenError.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                }
            } else {
                binding.cardTokenError.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}