package com.example.medilocker.ui.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.ActivityDoctorDashboardBinding;
import com.example.medilocker.ui.AddRecordActivity;
import com.example.medilocker.ui.BaseActivity;
import com.example.medilocker.ui.PatientsFragment;
import com.example.medilocker.ui.ProfileActivity;
import com.example.medilocker.ui.QRScanActivity;
import com.example.medilocker.ui.NFCActivity;
import com.example.medilocker.ui.RecordAdapter;
import com.example.medilocker.ui.RecordsViewModel;
import com.example.medilocker.ui.ViewModelFactory;
import com.example.medilocker.ui.auth.LoginActivity;
import com.example.medilocker.nfc.NFCReaderHelper;
import com.example.medilocker.nfc.EmergencyData;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.app.PendingIntent;
import android.os.Build;

public class DoctorDashboardActivity extends BaseActivity {

    private ActivityDoctorDashboardBinding binding;
    private SharedPrefManager sharedPrefManager;
    private RecordsViewModel recordsViewModel;
    private RecordAdapter recordAdapter;
    private NfcAdapter nfcAdapter;
    private PendingIntent pendingIntent;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDoctorDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        sharedPrefManager = SharedPrefManager.getInstance(this);
        
        Repository repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        recordsViewModel = new ViewModelProvider(this, factory).get(RecordsViewModel.class);

        String role = sharedPrefManager.getUserRole();
        if (!"doctor".equals(role) && !"labassistant".equals(role)) {
            navigateToLogin();
            return;
        }

        nfcAdapter = NfcAdapter.getDefaultAdapter(this);

        setupUI();
        setupRecyclerViews();
        setupClickListeners();
        observeViewModel();
        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, null, null);
        }
        loadDashboardData();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcAdapter != null) {
            nfcAdapter.disableForegroundDispatch(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String action = intent.getAction();
        android.util.Log.d("DoctorDashboard", "onNewIntent triggered with action: " + action);
        
        if (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action) || 
            NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action) || 
            NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)) {
            
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                Toast.makeText(this, "NFC Card Detected", Toast.LENGTH_SHORT).show();
                EmergencyData data = NFCReaderHelper.readEmergencyData(tag);
                if (data != null) {
                    playFeedback(true);
                    Intent readIntent = new Intent(this, com.example.medilocker.ui.DisplayEmergencyDataActivity.class);
                    readIntent.putExtra("emergency_data", data);
                    startActivity(readIntent);
                } else {
                    playFeedback(false);
                    Toast.makeText(this, "No emergency data found on card", Toast.LENGTH_SHORT).show();
                }
            } else {
                android.util.Log.d("DoctorDashboard", "No tag found in intent");
            }
        }
    }

    private void setupUI() {
        String userName = sharedPrefManager.getUserName();
        binding.doctorWelcomeText.setText("Welcome, " + (userName != null ? userName : "Dr. Patil") + "!");
        binding.topBarUserName.setText(userName != null ? userName : "Doctor");
    }

    private void setupRecyclerViews() {
        recordAdapter = new RecordAdapter(record -> {
            Intent intent = new Intent(this, com.example.medilocker.ui.RecordDetailActivity.class);
            intent.putExtra("record_id", record.getId());
            startActivity(intent);
        });
        binding.recentRecordsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recentRecordsRecyclerView.setAdapter(recordAdapter);
    }

    private void setupClickListeners() {
        binding.swipeRefresh.setOnRefreshListener(this::loadDashboardData);

        // Drawer Toggle
        binding.btnHamburger.setOnClickListener(v -> binding.drawerLayout.openDrawer(androidx.core.view.GravityCompat.START));

        // Sidebar Nav
        binding.navDashboard.setOnClickListener(v -> binding.drawerLayout.closeDrawers());
        binding.navRecords.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawers();
            Intent intent = new Intent(this, com.example.medilocker.MainActivity.class);
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_USER_ROLE, "doctor");
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_START_DESTINATION, R.id.nav_prescriptions);
            startActivity(intent);
        });
        binding.navShared.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawers();
            Intent intent = new Intent(this, com.example.medilocker.MainActivity.class);
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_USER_ROLE, "doctor");
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_START_DESTINATION, R.id.nav_access_requests);
            startActivity(intent);
        });
        binding.navProfile.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawers();
            startActivity(new Intent(this, ProfileActivity.class));
        });
        binding.navNfc.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawers();
            Intent intent = new Intent(this, NFCActivity.class);
            intent.putExtra("user_role", "doctor");
            startActivity(intent);
        });
        binding.btnLogout.setOnClickListener(v -> {
            binding.drawerLayout.closeDrawers();
            logout();
        });

        // Header Buttons
        binding.btnHeaderScan.setOnClickListener(v -> startActivity(new Intent(this, QRScanActivity.class)));
        binding.btnHeaderCreate.setOnClickListener(v -> startActivity(new Intent(this, AddRecordActivity.class)));

        // Empty State Button
        binding.btnCreateFirstRecord.setOnClickListener(v -> startActivity(new Intent(this, AddRecordActivity.class)));

        // Quick Action Cards
        binding.actionRequestAccess.setOnClickListener(v -> {
            com.example.medilocker.ui.RequestAccessDialogFragment dialog = new com.example.medilocker.ui.RequestAccessDialogFragment();
            dialog.show(getSupportFragmentManager(), "request_access");
        });

        binding.actionMyRequests.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.example.medilocker.MainActivity.class);
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_USER_ROLE, "doctor");
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_START_DESTINATION, R.id.nav_access_requests);
            startActivity(intent);
        });

        binding.actionCreateRecord.setOnClickListener(v -> startActivity(new Intent(this, AddRecordActivity.class)));
        
        binding.actionViewRecords.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.example.medilocker.MainActivity.class);
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_USER_ROLE, "doctor");
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_START_DESTINATION, R.id.nav_prescriptions);
            startActivity(intent);
        });

        binding.actionNfcScan.setOnClickListener(v -> {
            Intent intent = new Intent(this, NFCActivity.class);
            intent.putExtra("user_role", "doctor");
            startActivity(intent);
        });

        binding.btnViewAllRecords.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.example.medilocker.MainActivity.class);
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_USER_ROLE, "doctor");
            intent.putExtra(com.example.medilocker.MainActivity.EXTRA_START_DESTINATION, R.id.nav_prescriptions);
            startActivity(intent);
        });

        // FAB Actions
        binding.fab.setOnClickListener(v -> startActivity(new Intent(this, AddRecordActivity.class)));

        android.view.View.OnClickListener nfcClickListener = v -> {
            Intent intent = new Intent(this, NFCActivity.class);
            intent.putExtra("user_role", "doctor");
            startActivity(intent);
        };
        binding.fabNfc.setOnClickListener(nfcClickListener);
        binding.fabNfcContainer.setOnClickListener(nfcClickListener);
    }

    private void observeViewModel() {
        recordsViewModel.getRecords().observe(this, records -> {
            binding.swipeRefresh.setRefreshing(false);
            if (records != null) {
                binding.statsRecordsCount.setText(String.valueOf(records.size()));
                
                if (records.isEmpty()) {
                    binding.recentRecordsRecyclerView.setVisibility(android.view.View.GONE);
                    binding.emptyStateIcon.setVisibility(android.view.View.VISIBLE);
                    binding.emptyStateText.setVisibility(android.view.View.VISIBLE);
                    binding.btnCreateFirstRecord.setVisibility(android.view.View.VISIBLE);
                } else {
                    binding.recentRecordsRecyclerView.setVisibility(android.view.View.VISIBLE);
                    binding.emptyStateIcon.setVisibility(android.view.View.GONE);
                    binding.emptyStateText.setVisibility(android.view.View.GONE);
                    binding.btnCreateFirstRecord.setVisibility(android.view.View.GONE);
                    
                    if (records.size() > 5) {
                        recordAdapter.submitList(records.subList(0, 5));
                    } else {
                        recordAdapter.submitList(records);
                    }
                }
            }
        });

        Repository repository = new Repository(this);
        repository.observePatients().observe(this, patients -> {
            if (patients != null) {
                binding.statsPatientsCount.setText(String.valueOf(patients.size()));
            }
        });

        recordsViewModel.getError().observe(this, error -> {
            binding.swipeRefresh.setRefreshing(false);
            if (error != null) {
                showError(error, v -> loadDashboardData());
            }
        });
    }

    private void loadDashboardData() {
        binding.swipeRefresh.setRefreshing(true);
        recordsViewModel.syncRecords();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.doctor_dashboard_menu, menu);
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
