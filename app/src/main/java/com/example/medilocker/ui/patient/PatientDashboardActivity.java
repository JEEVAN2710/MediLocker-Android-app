package com.example.medilocker.ui.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.medilocker.MainActivity;
import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.ActivityPatientDashboardBinding;
import com.example.medilocker.ui.AddRecordActivity;
import com.example.medilocker.ui.BaseActivity;
import com.example.medilocker.ui.ProfileActivity;
import com.example.medilocker.ui.QRDialogFragment;
import com.example.medilocker.ui.RecordAdapter;
import com.example.medilocker.ui.RecordsViewModel;
import com.example.medilocker.ui.AccessRequestAdapter;
import com.example.medilocker.ui.AccessRequestsViewModel;
import com.example.medilocker.ui.ViewModelFactory;
import com.example.medilocker.ui.UploadRecordsDialogFragment;
import com.example.medilocker.ui.ShareDialogFragment;
import com.example.medilocker.ui.auth.LoginActivity;
import com.example.medilocker.ui.auth.AuthViewModel;

public class PatientDashboardActivity extends BaseActivity {

    private ActivityPatientDashboardBinding binding;
    private SharedPrefManager sharedPrefManager;
    private RecordsViewModel recordsViewModel;
    private AccessRequestsViewModel requestsViewModel;
    private AuthViewModel authViewModel;
    private RecordAdapter recordAdapter;
    private AccessRequestAdapter requestAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPatientDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        sharedPrefManager = SharedPrefManager.getInstance(this);
        
        // Hide default toolbar if we use custom top bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        recordsViewModel = new ViewModelProvider(this, factory).get(RecordsViewModel.class);
        requestsViewModel = new ViewModelProvider(this, factory).get(AccessRequestsViewModel.class);
        authViewModel = new ViewModelProvider(this, factory).get(AuthViewModel.class);

        String role = sharedPrefManager.getUserRole();
        if (!"patient".equals(role)) {
            navigateToLogin();
            return;
        }

        setupRecyclerViews();
        setupClickListeners();
        observeViewModel();
        loadDashboardData();
        fetchBlockchainStats();

        if (getIntent().getBooleanExtra("is_new_login", false)) {
            showUploadRecordsDialog();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void showUploadRecordsDialog() {
        UploadRecordsDialogFragment dialog = UploadRecordsDialogFragment.newInstance();
        dialog.setOnUploadClickListener(() -> {
            startActivity(new Intent(this, AddRecordActivity.class));
        });
        dialog.show(getSupportFragmentManager(), "UploadRecordsDialog");
    }

    private void setupRecyclerViews() {
        // Records RecyclerView
        recordAdapter = new RecordAdapter(record -> {
            Intent intent = new Intent(this, com.example.medilocker.ui.RecordDetailActivity.class);
            intent.putExtra("record_id", record.getId());
            startActivity(intent);
        });
        
        recordAdapter.setOnShareClickListener(record -> {
            QRDialogFragment dialog = QRDialogFragment.newInstance(record.getId());
            dialog.show(getSupportFragmentManager(), "QRDialog");
        });

        binding.recordsRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        binding.recordsRecyclerView.setAdapter(recordAdapter);

        // Initialize requestAdapter even if it's not used in a recycler view yet
        requestAdapter = new AccessRequestAdapter(new AccessRequestAdapter.OnActionListener() {
            @Override
            public void onApprove(String requestId) {
                // requestsViewModel.approveRequest(requestId);
            }

            @Override
            public void onDeny(String requestId) {
                // requestsViewModel.denyRequest(requestId);
            }
        });
    }

    private void setupClickListeners() {
        String userName = sharedPrefManager.getUserName();
        binding.welcomeText.setText("Welcome back, " + (userName != null ? userName : "User") + "!");
        binding.txtHeaderUserName.setText(userName != null ? userName : "User");

        binding.swipeRefresh.setOnRefreshListener(this::loadDashboardData);

        binding.btnShareAll.setOnClickListener(v -> {
            ShareDialogFragment dialog = ShareDialogFragment.newInstance(null);
            dialog.show(getSupportFragmentManager(), "ShareAllDialog");
        });

        binding.btnViewAll.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(MainActivity.EXTRA_USER_ROLE, "patient");
            intent.putExtra(MainActivity.EXTRA_START_DESTINATION, R.id.nav_prescriptions);
            startActivity(intent);
        });

        binding.btnNotifications.setOnClickListener(v -> {
             Toast.makeText(this, "Notifications coming soon", Toast.LENGTH_SHORT).show();
        });

        binding.btnMenu.setOnClickListener(v -> binding.drawerLayout.open());

        binding.fab.setOnClickListener(v -> startActivity(new Intent(this, AddRecordActivity.class)));
        
        android.view.View.OnClickListener nfcClickListener = v -> {
            Intent intent = new Intent(this, com.example.medilocker.ui.NFCActivity.class);
            intent.putExtra("user_role", "patient");
            startActivity(intent);
        };
        binding.fabNfc.setOnClickListener(nfcClickListener);
        binding.fabNfcContainer.setOnClickListener(nfcClickListener);

        binding.cardWriteNfc.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.example.medilocker.ui.UpdateCardActivity.class);
            startActivity(intent);
        });

        // Sidebar Navigation
        binding.navDashboard.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawers();
        });

        binding.navRecords.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(MainActivity.EXTRA_USER_ROLE, "patient");
            intent.putExtra(MainActivity.EXTRA_START_DESTINATION, R.id.nav_prescriptions);
            startActivity(intent);
            binding.drawerLayout.closeDrawers();
        });

        binding.navShared.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(MainActivity.EXTRA_USER_ROLE, "patient");
            intent.putExtra(MainActivity.EXTRA_START_DESTINATION, R.id.nav_shared_records);
            startActivity(intent);
            binding.drawerLayout.closeDrawers();
        });

        binding.navProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            binding.drawerLayout.closeDrawers();
        });

        binding.navProfileDetails.setOnClickListener(v -> {
            Intent intent = new Intent(this, MyProfileDetailsActivity.class);
            intent.putExtra("patient_id", sharedPrefManager.getUserId());
            startActivity(intent);
            binding.drawerLayout.closeDrawers();
        });

        binding.btnLogout.setOnClickListener(v -> logout());
    }

    private void observeViewModel() {
        // Observe Records
        recordsViewModel.getRecords().observe(this, records -> {
            binding.swipeRefresh.setRefreshing(false);
            if (records != null) {
                binding.totalRecordsCount.setText(String.valueOf(records.size()));
                recordAdapter.submitList(records);
            }
        });

        recordsViewModel.getSharedRecords().observe(this, sharedRecords -> {
            if (sharedRecords != null) {
                // binding.sharedRecordsCount.setText(String.valueOf(sharedRecords.size()));
            }
        });

        recordsViewModel.getError().observe(this, error -> {
            binding.swipeRefresh.setRefreshing(false);
            if (error != null) {
                showError(error, v -> loadDashboardData());
            }
        });

        recordsViewModel.getShareSuccess().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, "Records shared successfully", Toast.LENGTH_SHORT).show();
                // Reset success state if needed or just show toast
            }
        });

        // Observe Requests
        requestsViewModel.getRequests().observe(this, requests -> {
            binding.swipeRefresh.setRefreshing(false);
            if (requests != null) {
                // binding.pendingRequestsCount.setText(String.valueOf(requests.size()));
                // binding.notificationSummary.setText("You have " + requests.size() + " new notifications");
                if (requestAdapter != null) {
                    requestAdapter.submitList(requests);
                }
            }
        });

        requestsViewModel.getIsLoading().observe(this, isLoading -> {
            if (!isLoading) {
                binding.swipeRefresh.setRefreshing(false);
            }
        });
    }

    private void loadDashboardData() {
        binding.swipeRefresh.setRefreshing(true);
        recordsViewModel.syncRecords();
        requestsViewModel.fetchPendingRequests();
        fetchBlockchainStats();
    }

    private void fetchBlockchainStats() {
        com.example.medilocker.data.remote.api.BlockchainApi blockchainApi = com.example.medilocker.data.remote.ApiClient.get(this).create(com.example.medilocker.data.remote.api.BlockchainApi.class);
        blockchainApi.getBlockchainStats().enqueue(new retrofit2.Callback<com.example.medilocker.data.remote.api.BlockchainApi.BlockchainStatsResponse>() {
            @Override
            public void onResponse(retrofit2.Call<com.example.medilocker.data.remote.api.BlockchainApi.BlockchainStatsResponse> call, retrofit2.Response<com.example.medilocker.data.remote.api.BlockchainApi.BlockchainStatsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    com.example.medilocker.data.remote.api.BlockchainApi.BlockchainStatsData data = response.body().data;
                    binding.tvBlockchainAuditCount.setText(data.totalAudits + " global audit entries recorded");
                    binding.blockchainStatusDot.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        data.blockchainEnabled ? android.graphics.Color.parseColor("#4CAF50") : android.graphics.Color.parseColor("#F44336")
                    ));
                }
            }

            @Override
            public void onFailure(retrofit2.Call<com.example.medilocker.data.remote.api.BlockchainApi.BlockchainStatsResponse> call, Throwable t) {
                // Ignore stats failure on dashboard
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.patient_dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_logout) {
            logout();
            return true;
        } else if (itemId == R.id.action_settings) {
            Toast.makeText(this, "Settings coming soon", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void navigateToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}