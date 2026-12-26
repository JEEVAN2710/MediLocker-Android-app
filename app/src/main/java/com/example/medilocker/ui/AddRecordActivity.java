package com.example.medilocker.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;

import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.AppDatabase;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.local.entity.MedicalRecord;
import com.example.medilocker.data.local.entity.Patient;
import com.example.medilocker.data.local.entity.PatientInfo;
import com.example.medilocker.data.remote.ProgressRequestBody;
import com.example.medilocker.data.remote.api.BaseApiResponse;
import com.example.medilocker.databinding.ActivityAddRecordBinding;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddRecordActivity extends BaseActivity {

    private ActivityAddRecordBinding binding;
    private Uri selectedFileUri;
    private Repository repository;
    private boolean isSearchByEmail = true;
    private Patient verifiedPatient = null;

    private final ActivityResultLauncher<String> filePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedFileUri = uri;
                    try {
                        // Take persistable URI permission if possible for long-term access
                        if (uri.toString().contains("content://")) {
                            final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                            try {
                                getContentResolver().takePersistableUriPermission(uri, takeFlags);
                            } catch (SecurityException e) {
                                // Some providers don't support persistable permissions
                            }
                        }
                    } catch (Exception ignored) {}

                    binding.imageFilePreview.setVisibility(View.VISIBLE);
                    binding.imageFilePreview.setImageURI(selectedFileUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddRecordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        repository = new Repository(this);

        setupSearchMode();
        setupTypeSpinner();
        setupListeners();
    }

    private void setupSearchMode() {
        binding.btnSearchEmail.setOnClickListener(v -> {
            isSearchByEmail = true;
            updateSearchUI();
        });

        binding.btnSearchPhone.setOnClickListener(v -> {
            isSearchByEmail = false;
            updateSearchUI();
        });
    }

    private void updateSearchUI() {
        if (isSearchByEmail) {
            binding.btnSearchEmail.setBackgroundResource(R.drawable.bg_auth_button);
            binding.btnSearchEmail.setTextColor(getColor(R.color.white));
            binding.btnSearchPhone.setBackground(null);
            binding.btnSearchPhone.setTextColor(getColor(R.color.auth_text_secondary));
            binding.textSearchLabel.setText("Patient Email Address *");
            binding.editSearchQuery.setHint("patient@example.com");
            binding.editSearchQuery.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            binding.imageSearchIcon.setImageResource(R.drawable.ic_nav_reports);
        } else {
            binding.btnSearchPhone.setBackgroundResource(R.drawable.bg_auth_button);
            binding.btnSearchPhone.setTextColor(getColor(R.color.white));
            binding.btnSearchEmail.setBackground(null);
            binding.btnSearchEmail.setTextColor(getColor(R.color.auth_text_secondary));
            binding.textSearchLabel.setText("Patient Phone Number *");
            binding.editSearchQuery.setHint("e.g., 9359334430");
            binding.editSearchQuery.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
            binding.imageSearchIcon.setImageResource(R.drawable.ic_nav_profile);
        }
    }

    private void setupTypeSpinner() {
        String[] types = {"X-Ray", "MRI Scan", "CT Scan", "Lab Report", "Prescription", "Consultation Notes", "Discharge Summary", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, types);
        binding.spinnerType.setAdapter(adapter);

        // Pre-select for Lab Assistant
        String role = SharedPrefManager.getInstance(this).getUserRole();
        if ("labassistant".equals(role)) {
            binding.spinnerType.setText(types[3], false);
        }
    }

    private void setupListeners() {
        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnCancel.setOnClickListener(v -> finish());

        binding.btnVerifyPatient.setOnClickListener(v -> verifyPatient());

        binding.btnAttachFile.setOnClickListener(v -> {
            if (verifiedPatient == null) return;
            filePickerLauncher.launch("image/*");
        });

        binding.btnCreateRecord.setOnClickListener(v -> createRecord());
    }

    private void verifyPatient() {
        String query = binding.editSearchQuery.getText().toString().trim();
        if (query.isEmpty()) {
            binding.editSearchQuery.setError("Required");
            return;
        }

        binding.btnVerifyPatient.setEnabled(false);
        binding.btnVerifyPatient.setText("Verifying...");

        repository.patientsApi().searchPatients(query).enqueue(new Callback<BaseApiResponse<List<Patient>>>() {
            @Override
            public void onResponse(Call<BaseApiResponse<List<Patient>>> call, Response<BaseApiResponse<List<Patient>>> response) {
                binding.btnVerifyPatient.setEnabled(true);
                binding.btnVerifyPatient.setText("Verify Patient");

                if (response.isSuccessful() && response.body() != null && response.body().success && !response.body().data.isEmpty()) {
                    verifiedPatient = response.body().data.get(0);
                    showVerifiedUI();
                } else {
                    verifiedPatient = null;
                    hideVerifiedUI();
                    Toast.makeText(AddRecordActivity.this, "Patient not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BaseApiResponse<List<Patient>>> call, Throwable t) {
                binding.btnVerifyPatient.setEnabled(true);
                binding.btnVerifyPatient.setText("Verify Patient");
                Toast.makeText(AddRecordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showVerifiedUI() {
        binding.btnVerifyPatient.setVisibility(View.GONE);
        binding.layoutVerifiedBadge.setVisibility(View.VISIBLE);
        binding.layoutPatientFound.setVisibility(View.VISIBLE);
        
        binding.textPatientName.setText(verifiedPatient.name);
        String details = (verifiedPatient.email != null ? verifiedPatient.email : "") + 
                         (verifiedPatient.phone != null ? " • " + verifiedPatient.phone : "");
        binding.textPatientDetails.setText(details);

        // Enable steps
        binding.cardStep2.setAlpha(1.0f);
        binding.cardStep3.setAlpha(1.0f);
        binding.btnCreateRecord.setAlpha(1.0f);
        binding.btnCreateRecord.setEnabled(true);
    }

    private void hideVerifiedUI() {
        binding.btnVerifyPatient.setVisibility(View.VISIBLE);
        binding.layoutVerifiedBadge.setVisibility(View.GONE);
        binding.layoutPatientFound.setVisibility(View.GONE);

        // Disable steps
        binding.cardStep2.setAlpha(0.5f);
        binding.cardStep3.setAlpha(0.5f);
        binding.btnCreateRecord.setAlpha(0.5f);
        binding.btnCreateRecord.setEnabled(false);
    }

    private void createRecord() {
        String title = binding.editTitle.getText().toString().trim();
        String type = binding.spinnerType.getText().toString();
        String description = binding.editDescription.getText().toString().trim();

        if (title.isEmpty()) {
            binding.editTitle.setError("Required");
            return;
        }

        if (verifiedPatient == null) {
            Toast.makeText(this, "Please verify patient first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedFileUri != null) {
            if (isNetworkAvailable()) {
                uploadWithProgress(title, type, description, verifiedPatient.email);
            } else {
                handleNoNetwork();
            }
        } else {
            String userId = SharedPrefManager.getInstance(this).getUserId();
            saveLocally(title, type, description, String.valueOf(verifiedPatient.id), verifiedPatient.email, null);
        }
    }

    private void uploadWithProgress(String title, String type, String description, String patientEmail) {
        binding.layoutProgress.setVisibility(View.VISIBLE);
        binding.btnCreateRecord.setEnabled(false);
        binding.textStatus.setText("Preparing file...");

        new Thread(() -> {
            try {
                String mimeType = getContentResolver().getType(selectedFileUri);
                if (mimeType == null) mimeType = "image/jpeg";
                MediaType mediaType = MediaType.parse(mimeType);

                // Get actual content length using AssetFileDescriptor
                long length = -1;
                try (android.content.res.AssetFileDescriptor fd = getContentResolver().openAssetFileDescriptor(selectedFileUri, "r")) {
                    if (fd != null) {
                        length = fd.getLength();
                    }
                } catch (Exception ignored) {}

                final long finalLength = length;

                // Create RequestBody that reads from InputStream directly
                RequestBody requestFile = new RequestBody() {
                    @Override
                    public MediaType contentType() {
                        return mediaType;
                    }

                    @Override
                    public long contentLength() {
                        return finalLength;
                    }

                    @Override
                    public void writeTo(@NonNull okio.BufferedSink sink) throws java.io.IOException {
                        try (InputStream is = getContentResolver().openInputStream(selectedFileUri)) {
                            if (is == null) return;
                            byte[] buffer = new byte[8192]; // Larger buffer for efficiency
                            int read;
                            long total = 0;
                            while ((read = is.read(buffer)) != -1) {
                                sink.write(buffer, 0, read);
                                total += read;
                                if (finalLength > 0) {
                                    int progress = (int) (total * 100 / finalLength);
                                    runOnUiThread(() -> {
                                        binding.progressBar.setProgress(progress);
                                        binding.textStatus.setText("Uploading... " + progress + "%");
                                    });
                                }
                            }
                        }
                    }
                };
                
                MultipartBody.Part filePart = MultipartBody.Part.createFormData("file", "upload.jpg", requestFile);
                
                RequestBody titleBody = RequestBody.create(MultipartBody.FORM, title);
                RequestBody typeBody = RequestBody.create(MultipartBody.FORM, type);
                RequestBody descriptionBody = RequestBody.create(MultipartBody.FORM, description);
                RequestBody patientEmailBody = RequestBody.create(MultipartBody.FORM, patientEmail != null ? patientEmail : "");

                // Enqueue Retrofit request directly in background thread (Retrofit handles threading internally)
                repository.records().createRecord(patientEmailBody, titleBody, descriptionBody, typeBody, filePart)
                        .enqueue(new Callback<BaseApiResponse<MedicalRecord>>() {
                            @Override
                            public void onResponse(Call<BaseApiResponse<MedicalRecord>> call, Response<BaseApiResponse<MedicalRecord>> response) {
                                binding.layoutProgress.setVisibility(View.GONE);
                                binding.btnCreateRecord.setEnabled(true);
                                if (response.isSuccessful() && response.body() != null && response.body().success) {
                                    Toast.makeText(AddRecordActivity.this, "Record uploaded successfully", Toast.LENGTH_SHORT).show();
                                    finish();
                                } else {
                                    Toast.makeText(AddRecordActivity.this, "Upload failed: " + (response.body() != null ? response.body().message : response.code()), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<BaseApiResponse<MedicalRecord>> call, Throwable t) {
                                binding.layoutProgress.setVisibility(View.GONE);
                                binding.btnCreateRecord.setEnabled(true);
                                Toast.makeText(AddRecordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    binding.layoutProgress.setVisibility(View.GONE);
                    binding.btnCreateRecord.setEnabled(true);
                    Toast.makeText(AddRecordActivity.this, "Failed to read file", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void saveLocally(String title, String type, String description, String patientId, String patientEmail, String fileUrl) {
        MedicalRecord record = new MedicalRecord();
        record.setId(UUID.randomUUID().toString());
        
        PatientInfo patientInfo = new PatientInfo();
        patientInfo.setId(patientId);
        record.setPatient(patientInfo);

        record.patientEmail = patientEmail;
        record.setRecordType(type);
        record.setTitle(title);
        record.setDescription(description);
        record.diagnosis = title; 
        record.treatment = description; 
        record.setCreatedAt(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(new Date()));
        record.isSynced = false;
        record.fileUrl = fileUrl;

        new Thread(() -> {
            AppDatabase.getInstance(this).medicalRecordDao().insert(record);
            runOnUiThread(() -> {
                Toast.makeText(this, "Record saved locally", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
