package com.example.medilocker.ui;

import android.content.Intent;
import android.net.Uri;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.medilocker.R;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.databinding.ActivityDisplayEmergencyDataBinding;
import com.example.medilocker.nfc.AuditManager;
import com.example.medilocker.nfc.EmergencyData;

public class DisplayEmergencyDataActivity extends BaseActivity {

    private ActivityDisplayEmergencyDataBinding binding;
    private EmergencyData emergencyData;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDisplayEmergencyDataBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        SharedPrefManager sharedPrefManager = SharedPrefManager.getInstance(this);
        String currentUserId = sharedPrefManager.getUserId();
        String currentUserRole = sharedPrefManager.getUserRole();

        emergencyData = (EmergencyData) getIntent().getSerializableExtra("emergency_data");
        
        if (emergencyData == null) {
            handleNfcIntent(getIntent());
        }

        if (emergencyData != null) {
            // Check authorization only if user is logged in
            if (currentUserId != null && currentUserRole != null) {
                if ("patient".equals(currentUserRole) && currentUserId.equals(emergencyData.patientId)) {
                    // Patient is viewing their own data - allow editing
                    binding.btnEditEmergency.setVisibility(android.view.View.VISIBLE);
                }
                AuditManager.getInstance(this).logOperation("EMERGENCY_DATA_VIEW", currentUserId, emergencyData.patientId);
            } else {
                // If not logged in, it's an emergency unauthenticated view
                AuditManager.getInstance(this).logOperation("EMERGENCY_DATA_VIEW", "UNAUTHENTICATED", emergencyData.patientId != null ? emergencyData.patientId : "UNKNOWN");
            }
            displayData();
        } else {
            Toast.makeText(this, "No data to display", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupClickListeners();
    }

    private void handleNfcIntent(Intent intent) {
        String action = intent.getAction();
        if (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action)) {
            
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                emergencyData = com.example.medilocker.nfc.NFCReaderHelper.readEmergencyData(tag);
            }
        }
    }

    private void displayData() {
        binding.tvName.setText(emergencyData.name);
        binding.tvAgeBloodGroup.setText(emergencyData.age + " years | " + emergencyData.bloodGroup);
        binding.tvAllergies.setText(emergencyData.allergies != null && !emergencyData.allergies.isEmpty() ? emergencyData.allergies : "None");
        binding.tvRecentOperation.setText(emergencyData.recentOperation != null && !emergencyData.recentOperation.isEmpty() ? emergencyData.recentOperation : "None");
        binding.tvEmergencyContactName.setText(emergencyData.emergencyContactName != null ? emergencyData.emergencyContactName : "N/A");
        binding.tvEmergencyContactPhone.setText(emergencyData.emergencyContactPhone != null ? emergencyData.emergencyContactPhone : "N/A");
        binding.tvPatientId.setText("Patient ID: " + emergencyData.patientId);

        // Populate hidden fields for compatibility if needed
        binding.tvBloodType.setText(emergencyData.bloodGroup);
        binding.tvEmail.setText(emergencyData.email != null ? emergencyData.email : "N/A");
        binding.tvPhone.setText(emergencyData.phone != null ? emergencyData.phone : "N/A");
        binding.tvGender.setText(emergencyData.gender != null ? emergencyData.gender : "N/A");
        binding.tvAddress.setText(emergencyData.address != null ? emergencyData.address : "N/A");
        binding.tvCardId.setText("NFC Card Detected");
        binding.tvLastUpdated.setText("Last Updated: Just now");
        
        if (emergencyData.photoUrl != null && !emergencyData.photoUrl.isEmpty() && !"N/A".equals(emergencyData.photoUrl)) {
            Glide.with(this)
                .load(emergencyData.photoUrl)
                .placeholder(R.drawable.ic_heartbeat)
                .error(R.drawable.ic_heartbeat)
                .circleCrop()
                .into(binding.ivHeartbeat);
        }
    }

    private void setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.btnCallContact.setOnClickListener(v -> {
            if (emergencyData.emergencyContactPhone != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + emergencyData.emergencyContactPhone));
                startActivity(intent);
            }
        });

        binding.btnShareEmergency.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT, "Emergency Medical Info");
            intent.putExtra(Intent.EXTRA_TEXT, emergencyData.toString());
            startActivity(Intent.createChooser(intent, "Share via"));
        });

        binding.btnEditEmergency.setOnClickListener(v -> {
            Intent intent = new Intent(this, UpdateCardActivity.class);
            intent.putExtra("patient_id", emergencyData.patientId);
            intent.putExtra("patient_name", emergencyData.name);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        NfcAdapter nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                this, 0, new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                android.app.PendingIntent.FLAG_MUTABLE | android.app.PendingIntent.FLAG_UPDATE_CURRENT
            );
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, null, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        NfcAdapter nfcAdapter = NfcAdapter.getDefaultAdapter(this);
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            nfcAdapter.disableForegroundDispatch(this);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}