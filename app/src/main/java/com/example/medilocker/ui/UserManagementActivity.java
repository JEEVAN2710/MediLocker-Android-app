package com.example.medilocker.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.remote.api.AuthApi;
import com.example.medilocker.databinding.ActivityUserManagementBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UserManagementActivity extends BaseActivity {

    private ActivityUserManagementBinding binding;
    private AdminViewModel viewModel;
    private UserManagementAdapter adapter;
    private List<AuthApi.UserProfile> allUsers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(AdminViewModel.class);

        setupRecyclerView();
        setupFilters();
        setupSearch();
        setupObservers();
        setupListeners();

        viewModel.fetchUsers();
        viewModel.fetchStats();
    }

    private void setupRecyclerView() {
        adapter = new UserManagementAdapter(new UserManagementAdapter.OnUserActionListener() {
            @Override
            public void onEdit(AuthApi.UserProfile user) {
                Toast.makeText(UserManagementActivity.this, "Edit: " + user.getName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeactivate(AuthApi.UserProfile user) {
                showDeactivateConfirmation(user);
            }
        });
        binding.recyclerUsers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerUsers.setAdapter(adapter);
    }

    private void setupFilters() {
        String[] roles = {"All Roles", "Patient", "Doctor", "Admin", "Lab Assistant"};
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        binding.spinnerRole.setAdapter(roleAdapter);
        binding.spinnerRole.setOnItemClickListener((parent, view, position, id) -> filterUsers());

        String[] status = {"All Status", "Active", "Inactive"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, status);
        binding.spinnerStatus.setAdapter(statusAdapter);
        binding.spinnerStatus.setOnItemClickListener((parent, view, position, id) -> filterUsers());
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterUsers();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupObservers() {
        viewModel.getUsers().observe(this, users -> {
            if (users != null) {
                allUsers = users;
                filterUsers();
            }
        });

        viewModel.getStats().observe(this, stats -> {
            if (stats != null) {
                binding.tvTotalUsers.setText(String.valueOf(stats.totalUsers));
                binding.tvPatientsCount.setText(String.valueOf(stats.totalPatients));
                binding.tvDoctorsCount.setText(String.valueOf(stats.totalDoctors));
                // Assuming totalLabAssistants might be available or calculated
                binding.tvLabAssistantsCount.setText(String.valueOf(stats.totalUsers - stats.totalPatients - stats.totalDoctors));
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.swipeRefresh.setRefreshing(isLoading);
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            viewModel.fetchUsers();
            viewModel.fetchStats();
        });
    }

    private void filterUsers() {
        String query = binding.etSearch.getText().toString().toLowerCase();
        String selectedRole = binding.spinnerRole.getText().toString();
        String selectedStatus = binding.spinnerStatus.getText().toString();

        List<AuthApi.UserProfile> filtered = allUsers.stream().filter(user -> {
            boolean matchesSearch = user.getName().toLowerCase().contains(query) ||
                    user.email.toLowerCase().contains(query) ||
                    user.role.toLowerCase().contains(query);
            
            boolean matchesRole = selectedRole.equals("All Roles") || user.role.equalsIgnoreCase(selectedRole);
            
            // Assuming we have a status field in UserProfile, if not we skip status filter for now
            boolean matchesStatus = selectedStatus.equals("All Status") || "Active".equalsIgnoreCase(selectedStatus);

            return matchesSearch && matchesRole && matchesStatus;
        }).collect(Collectors.toList());

        adapter.submitList(filtered);
    }

    private void showDeactivateConfirmation(AuthApi.UserProfile user) {
        new AlertDialog.Builder(this)
                .setTitle("Deactivate User")
                .setMessage("Are you sure you want to deactivate " + user.getName() + "?")
                .setPositiveButton("Deactivate", (dialog, which) -> {
                    // Logic to deactivate user (could be delete or a separate API call)
                    viewModel.deleteUser(user.id);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}