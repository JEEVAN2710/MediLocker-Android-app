package com.example.medilocker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.GravityCompat;
import com.example.medilocker.R;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.ui.BaseActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.ActivityAdminDashboardBinding;

public class AdminDashboardActivity extends BaseActivity {

    private ActivityAdminDashboardBinding binding;
    private AdminViewModel viewModel;
    private UserAdapter userAdapter;
    private ReviewAdapter reviewAdapter;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        sharedPrefManager = SharedPrefManager.getInstance(this);
        if (!"admin".equals(sharedPrefManager.getUserRole())) {
            Toast.makeText(this, "Access Denied: Admin privileges required", Toast.LENGTH_LONG).show();
            logout();
            return;
        }

        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(AdminViewModel.class);

        setupRecyclerView();
        setupObservers();
        setupListeners();

        refreshData();
    }

    private void refreshData() {
        if (isNetworkAvailable()) {
            viewModel.fetchStats();
            viewModel.fetchUsers();
            viewModel.fetchReviews();
        } else {
            handleNoNetwork();
            binding.swipeRefresh.setRefreshing(false);
        }
    }

    private void setupRecyclerView() {
        userAdapter = new UserAdapter(this::showDeleteConfirmation);
        binding.recyclerUsers.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerUsers.setAdapter(userAdapter);

        reviewAdapter = new ReviewAdapter(new ReviewAdapter.OnReviewActionListener() {
            @Override
            public void onApprove(String reviewId) {
                viewModel.approveReview(reviewId);
            }

            @Override
            public void onReject(String reviewId) {
                viewModel.rejectReview(reviewId);
            }

            @Override
            public void onDetails(String reviewId) {
                Toast.makeText(AdminDashboardActivity.this, "Details: " + reviewId, Toast.LENGTH_SHORT).show();
            }
        });
        binding.reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.reviewsRecyclerView.setAdapter(reviewAdapter);
    }

    private void setupObservers() {
        viewModel.getStats().observe(this, stats -> {
            if (stats != null) {
                binding.textTotalUsers.setText(String.valueOf(stats.totalUsers));
                binding.textTotalRecords.setText(String.valueOf(stats.totalRecords));
                binding.textTotalPatients.setText(String.valueOf(stats.totalPatients));
                binding.textTotalDoctors.setText(String.valueOf(stats.totalDoctors));
            }
        });

        viewModel.getUsers().observe(this, users -> {
            userAdapter.submitList(users);
        });

        viewModel.getReviews().observe(this, reviews -> {
            reviewAdapter.submitList(reviews);
            if (reviews != null) {
                binding.reviewCountBadge.setText(String.valueOf(reviews.size()));
                binding.reviewCountBadge.setVisibility(reviews.isEmpty() ? View.GONE : View.VISIBLE);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            if (!isLoading) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                showError(error, v -> refreshData());
            }
            binding.swipeRefresh.setRefreshing(false);
        });
    }

    private void setupListeners() {
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);

        binding.btnHamburger.setOnClickListener(v -> binding.drawerLayout.openDrawer(GravityCompat.START));
        binding.btnLogout.setOnClickListener(v -> logout());

        binding.navDashboard.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            binding.nestedScrollView.smoothScrollTo(0, 0);
        });

        binding.navUsers.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, UserManagementActivity.class));
        });

        binding.navProfile.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            startActivity(new Intent(this, ProfileActivity.class));
        });

        binding.navReviews.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            binding.reviewsRecyclerView.smoothScrollToPosition(0);
        });

        binding.navNfc.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
            binding.fabNfc.performClick();
        });
        
        binding.btnManageUsers.setOnClickListener(v -> {
            startActivity(new Intent(this, UserManagementActivity.class));
        });

        binding.btnReviewUploads.setOnClickListener(v -> {
            binding.reviewsRecyclerView.smoothScrollToPosition(0);
        });

        binding.btnSettings.setOnClickListener(v -> {
            Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show();
        });

        binding.btnHeaderAddUser.setOnClickListener(v -> {
            Toast.makeText(this, "Add User coming soon", Toast.LENGTH_SHORT).show();
        });

        binding.btnQuickAddUser.setOnClickListener(v -> {
            Toast.makeText(this, "Add User coming soon", Toast.LENGTH_SHORT).show();
        });

        binding.fab.setOnClickListener(v -> {
            Toast.makeText(this, "Add User coming soon", Toast.LENGTH_SHORT).show();
        });

        binding.fabNfc.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.example.medilocker.ui.NFCActivity.class);
            intent.putExtra("user_role", "admin");
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.admin_dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_logout) {
            logout();
            return true;
        } else if (itemId == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (itemId == R.id.action_settings) {
            Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmation(String userId) {
        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Are you sure you want to delete this user? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteUser(userId))
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
