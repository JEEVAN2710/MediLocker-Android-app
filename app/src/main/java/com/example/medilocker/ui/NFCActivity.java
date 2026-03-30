package com.example.medilocker.ui;

import android.app.PendingIntent;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.medilocker.R;
import com.example.medilocker.databinding.ActivityNfcBinding;
import com.example.medilocker.nfc.EmergencyData;
import com.example.medilocker.nfc.NFCManager;
import com.example.medilocker.nfc.NFCReaderHelper;
import com.example.medilocker.nfc.NFCKeyManager;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.entity.Patient;
import java.util.ArrayList;
import java.util.List;

public class NFCActivity extends BaseActivity {

    private ActivityNfcBinding binding;
    private NFCManager nfcManager;
    private String userRole;
    private PendingIntent pendingIntent;
    private boolean isOperationInProgress = false;
    private Repository repository;
    private List<Patient> patientList = new ArrayList<>();
    private Patient selectedPatient;
    private boolean isReadingBasicNFC = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNfcBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        nfcManager = new NFCManager(this);
        repository = new Repository(this);
        userRole = getIntent().getStringExtra("user_role");

        if (userRole == null) {
            userRole = com.example.medilocker.data.local.SharedPrefManager.getInstance(this).getUserRole();
        }
        
        if (userRole == null) {
            userRole = "patient"; // Default fallback
        }

        if (!com.example.medilocker.data.local.SharedPrefManager.getInstance(this).isNfcGuidanceShown()) {
            startActivity(new Intent(this, NFCGuidanceActivity.class));
        }

        setupUIBasedOnRole();
        setupClickListeners();

        // Removed network call to fetchKeys for offline support
    }

    private void fetchNFCKeys() {
        NFCKeyManager.getInstance(this).fetchKeys(new NFCKeyManager.KeyCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(NFCActivity.this, "Keys fetched successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(NFCActivity.this, "Security Error: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_nfc_status, menu);
        updateNfcStatus(menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_nfc_status) {
            showNfcStatusDetails();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcManager.isNfcEnabled()) {
            Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );
            nfcManager.getNfcAdapter().enableForegroundDispatch(this, pendingIntent, null, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcManager.isNfcEnabled()) {
            nfcManager.getNfcAdapter().disableForegroundDispatch(this);
        }
    }

    private boolean isViewInfoMode = false;

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String action = intent.getAction();
        if (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action) || 
            NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action) || 
            NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)) {
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                handleNFCTag(tag);
            }
        }
    }

    private void handleNFCTag(Tag tag) {
        // Only ignore if we are actually processing a read already (after tag discovery)
        // isOperationInProgress is also true when we are "Waiting for card"
        // so we should allow it to continue but maybe set a "isReading" flag if needed.
        // For now, let's just proceed and hide progress once done.
        
        showProgress("Reading card data...");
        
        EmergencyData data = NFCReaderHelper.readEmergencyData(tag);
        
        hideProgress();
        
        if (data != null) {
            playFeedback(true);
            if (isViewInfoMode && "admin".equals(userRole)) {
                Intent intent = new Intent(this, CardInfoActivity.class);
                intent.putExtra("emergency_data", data);
                intent.putExtra("card_id", bytesToHex(tag.getId()));
                startActivity(intent);
                isViewInfoMode = false;
            } else {
                Intent intent = new Intent(this, DisplayEmergencyDataActivity.class);
                intent.putExtra("emergency_data", data);
                startActivity(intent);
            }
        } else {
            playFeedback(false);
            Toast.makeText(this, "No emergency data found on card", Toast.LENGTH_SHORT).show();
        }
    }

    private void showProgress(String message) {
        isOperationInProgress = true;
        binding.layoutNfcProgress.setVisibility(View.VISIBLE);
        binding.textNfcProgressStatus.setText(message);
        
        // Start pulse animation
        android.view.animation.Animation pulse = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.anim_pulse);
        binding.imgNfcPulse.startAnimation(pulse);
    }

    private void hideProgress() {
        isOperationInProgress = false;
        binding.layoutNfcProgress.setVisibility(View.GONE);
        binding.imgNfcPulse.clearAnimation();
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    private void setupClickListeners() {
        binding.btnReadEmergency.setOnClickListener(v -> startNFCReading(false));
        binding.btnReadPatientCard.setOnClickListener(v -> startNFCReading(false));
        binding.btnUpdatePatientCard.setOnClickListener(v -> {
            if (selectedPatient == null) {
                Toast.makeText(this, "Please select a patient first", Toast.LENGTH_SHORT).show();
                return;
            }
            if (checkWritePermission()) {
                Intent intent = new Intent(this, UpdateCardActivity.class);
                intent.putExtra("user_role", userRole);
                intent.putExtra("patient_id", selectedPatient.id);
                intent.putExtra("patient_name", selectedPatient.name);
                startActivity(intent);
            }
        });
        
        binding.spinnerPatient.setOnItemClickListener((parent, view, position, id) -> {
            if (position < patientList.size()) {
                selectedPatient = patientList.get(position);
            }
        });
        
        binding.btnTestMode.setOnClickListener(v -> {
            startActivity(new Intent(this, NFCTestActivity.class));
        });
        
        binding.btnInitializeCard.setOnClickListener(v -> {
            if ("admin".equals(userRole)) {
                Intent intent = new Intent(this, InitializeCardActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Admin access required", Toast.LENGTH_SHORT).show();
            }
        });
        
        binding.btnResetCard.setOnClickListener(v -> {
            if ("admin".equals(userRole)) {
                Toast.makeText(this, "Reset Card functionality coming soon (requires master key)", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Admin access required", Toast.LENGTH_SHORT).show();
            }
        });

        // Add "View Card Info" for Admin (Phase 3 requirement)
        // I'll repurpose btnReadPatientCard for Admin if they want technical info
        binding.btnReadPatientCard.setOnLongClickListener(v -> {
            if ("admin".equals(userRole)) {
                startNFCReading(true);
                return true;
            }
            return false;
        });
    }

    private void startNFCReading(boolean viewInfo) {
        if (!nfcManager.isNfcSupported()) {
            Toast.makeText(this, "NFC not supported on this device", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!nfcManager.isNfcEnabled()) {
            nfcManager.showEnableNfcDialog(this);
            return;
        }
        
        this.isViewInfoMode = viewInfo;
        showProgress(viewInfo ? "Waiting for card... (Technical Info)" : "Please hold your card against the back of your phone");
    }

    private void setupUIBasedOnRole() {
        if ("patient".equals(userRole)) {
            binding.viewSwitcherRoleActions.setDisplayedChild(0);
            binding.textRoleBadge.setText("READ ONLY");
            binding.textRoleBadge.setBackgroundResource(android.R.color.darker_gray);
        } else if ("doctor".equals(userRole) || "labassistant".equals(userRole)) {
            // Doctors/lab assistants get the simple reader view (child 0)
            // They only need to read patient NFC cards, not manage them
            binding.viewSwitcherRoleActions.setDisplayedChild(0);
            binding.textRoleBadge.setText("NFC READER");
            binding.textRoleBadge.setBackgroundResource(android.R.color.holo_blue_dark);
            binding.btnReadEmergency.setText("Read Patient NFC Card");
        } else if ("admin".equals(userRole)) {
            // Only admins see the full management panel
            binding.viewSwitcherRoleActions.setDisplayedChild(1);
            binding.textRoleBadge.setText("ADMIN");
            binding.textRoleBadge.setBackgroundResource(android.R.color.holo_blue_dark);
            binding.layoutAdminActions.setVisibility(View.VISIBLE);
            
            repository.observePatients().observe(this, patients -> {
                if (patients != null && !patients.isEmpty()) {
                    this.patientList = patients;
                    List<String> names = new ArrayList<>();
                    for (Patient p : patients) {
                        names.add(p.name);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
                    binding.spinnerPatient.setAdapter(adapter);
                }
            });
        } else {
            // Default fallback: read-only
            binding.viewSwitcherRoleActions.setDisplayedChild(0);
            binding.textRoleBadge.setText("READ ONLY");
            binding.textRoleBadge.setBackgroundResource(android.R.color.darker_gray);
        }
    }

    private boolean checkWritePermission() {
        if ("patient".equals(userRole)) {
            Toast.makeText(this, "You have read-only access. Contact your doctor to update card information.", Toast.LENGTH_LONG).show();
            return false;
        }
        return NFCKeyManager.getInstance(this).hasWritePermission();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}