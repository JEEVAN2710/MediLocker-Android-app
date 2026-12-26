package com.example.medilocker.ui;

import android.app.PendingIntent;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.medilocker.R;
import com.example.medilocker.databinding.ActivityCardInfoBinding;
import com.example.medilocker.nfc.EmergencyData;
import com.example.medilocker.nfc.NFCWriterHelper;

public class CardInfoActivity extends BaseActivity {

    private ActivityCardInfoBinding binding;
    private NfcAdapter nfcAdapter;
    private EmergencyData writeData;
    private boolean isWriteMode = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCardInfoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        nfcAdapter = NfcAdapter.getDefaultAdapter(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        checkIntent();
    }

    private void checkIntent() {
        // First check for a direct EmergencyData object (usually from Admin view)
        EmergencyData data = (EmergencyData) getIntent().getSerializableExtra("emergency_data");
        String cardId = getIntent().getStringExtra("card_id");

        if (data != null) {
            displayCardInfo(data, cardId);
            return;
        }

        // Check for individual extras (from MyProfileDetailsActivity)
        String name = getIntent().getStringExtra("patientName");
        if (name != null) {
            int age = getIntent().getIntExtra("age", 0);
            String gender = getIntent().getStringExtra("gender");
            String bloodGroup = getIntent().getStringExtra("bloodGroup");
            String allergies = getIntent().getStringExtra("allergies");
            String recentOperation = getIntent().getStringExtra("recentOperation");
            String emergencyContactName = getIntent().getStringExtra("emergencyContactName");
            String emergencyContactPhone = getIntent().getStringExtra("emergencyContactPhone");
            String patientId = getIntent().getStringExtra("patient_id");
            String email = getIntent().getStringExtra("email");
            String phone = getIntent().getStringExtra("phone");
            String address = getIntent().getStringExtra("address");
            String photoUrl = getIntent().getStringExtra("photoUrl");

            writeData = new EmergencyData(
                    name, age, gender, bloodGroup, allergies, recentOperation,
                    emergencyContactName, emergencyContactPhone, patientId,
                    email, phone, address, photoUrl
            );
            
            isWriteMode = true;
            setupWriteUI(writeData);
            return;
        }

        // Check if launched by system NFC intent
        if (NfcAdapter.ACTION_NDEF_DISCOVERED.equals(getIntent().getAction()) ||
            NfcAdapter.ACTION_TAG_DISCOVERED.equals(getIntent().getAction())) {
            Tag tag = getIntent().getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                EmergencyData readData = com.example.medilocker.nfc.NFCReaderHelper.readEmergencyData(tag);
                if (readData != null) {
                    displayCardInfo(readData, bytesToHex(tag.getId()));
                    return;
                }
            }
        }

        Toast.makeText(this, "No data available", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void displayCardInfo(EmergencyData data, String cardId) {
        binding.tvCardId.setText(cardId != null ? cardId : "Unknown");
        binding.tvPatientId.setText(data.patientId);
        binding.tvName.setText(data.name);
        binding.tvBloodType.setText(data.bloodGroup);
        binding.tvEmail.setText(data.email != null ? data.email : "N/A");
        binding.tvPhone.setText(data.phone != null ? data.phone : "N/A");
        binding.tvGender.setText(data.gender != null ? data.gender : "N/A");
        binding.tvAddress.setText(data.address != null ? data.address : "N/A");

        if (data.photoUrl != null && !data.photoUrl.isEmpty() && !"N/A".equals(data.photoUrl)) {
            Glide.with(this)
                    .load(data.photoUrl)
                    .placeholder(R.drawable.ic_patient_profile)
                    .error(R.drawable.ic_patient_profile)
                    .circleCrop()
                    .into(binding.ivProfile);
        }

        binding.ivProfile.setOnClickListener(v -> {
            String url = null;
            // Get the photoUrl from current displayed data
            if (writeData != null && writeData.photoUrl != null) {
                url = writeData.photoUrl;
            }
            // If we have the emergency data passed in
            EmergencyData passedData = (EmergencyData) getIntent().getSerializableExtra("emergency_data");
            if (passedData != null && passedData.photoUrl != null) {
                url = passedData.photoUrl;
            }

            // Also check current data parameter (from NFC read)
            if (url == null && data.photoUrl != null) {
                url = data.photoUrl;
            }

            if (url != null && !url.isEmpty() && !"N/A".equals(url)) {
                // Open in browser or show full-screen image dialog
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
                startActivity(browserIntent);
            } else {
                Toast.makeText(this, "No photo available", Toast.LENGTH_SHORT).show();
            }
        });

        binding.tvLastUpdated.setText("Synchronized just now");
    }

    private void setupWriteUI(EmergencyData data) {
        binding.toolbar.setTitle("Initialize Card");
        binding.tvStatusTitle.setText("Ready to Write");
        binding.tvCardId.setText("Waiting for Tap...");
        binding.tvPatientId.setText(data.patientId);
        binding.tvName.setText(data.name);
        binding.tvBloodType.setText(data.bloodGroup);
        binding.tvEmail.setText(data.email != null ? data.email : "N/A");
        binding.tvPhone.setText(data.phone != null ? data.phone : "N/A");
        binding.tvGender.setText(data.gender != null ? data.gender : "N/A");
        binding.tvAddress.setText(data.address != null ? data.address : "N/A");

        if (data.photoUrl != null && !data.photoUrl.isEmpty() && !"N/A".equals(data.photoUrl)) {
            Glide.with(this)
                    .load(data.photoUrl)
                    .placeholder(R.drawable.ic_patient_profile)
                    .error(R.drawable.ic_patient_profile)
                    .circleCrop()
                    .into(binding.ivProfile);
        }

        binding.tvLastUpdated.setText("Awaiting NFC Connection");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            Intent intent = new Intent(this, getClass()).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
            );
            nfcAdapter.enableForegroundDispatch(this, pendingIntent, null, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfcAdapter != null && nfcAdapter.isEnabled()) {
            nfcAdapter.disableForegroundDispatch(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (isWriteMode && (NfcAdapter.ACTION_TAG_DISCOVERED.equals(intent.getAction()) ||
                           NfcAdapter.ACTION_NDEF_DISCOVERED.equals(intent.getAction()) ||
                           NfcAdapter.ACTION_TECH_DISCOVERED.equals(intent.getAction()))) {
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null) {
                performWrite(tag);
            }
        }
    }

    private void performWrite(Tag tag) {
        // Use hardcoded default key for DESFire NFC cards (16 bytes of 0x00)
        // or just write NDEF if that's what NFCWriterHelper does
        boolean success = NFCWriterHelper.writeEmergencyData(tag, writeData);
        
        if (success) {
            Toast.makeText(this, "NFC Card updated successfully!", Toast.LENGTH_LONG).show();
            playFeedback(true);
            finish();
        } else {
            Toast.makeText(this, "Failed to write. Please keep card close and try again.", Toast.LENGTH_SHORT).show();
            playFeedback(false);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}