package com.example.medilocker.ui;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import com.example.medilocker.ui.BaseActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.example.medilocker.R;
import com.example.medilocker.data.Repository;
import com.example.medilocker.data.local.SharedPrefManager;
import com.example.medilocker.data.local.entity.MedicalRecord;
import com.example.medilocker.databinding.ActivityRecordDetailBinding;
import com.example.medilocker.util.Constants;

public class RecordDetailActivity extends BaseActivity {

    private ActivityRecordDetailBinding binding;
    private Repository repository;
    private RecordsViewModel viewModel;
    private String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRecordDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        repository = new Repository(this);
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(RecordsViewModel.class);

        recordId = getIntent().getStringExtra("record_id");
        
        binding.btnBack.setOnClickListener(v -> finish());

        setupTabs();

        if (recordId != null) {
            loadRecord();
        } else {
            Toast.makeText(this, "Error: Record ID missing", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupObservers();

        binding.btnShareRecord.setOnClickListener(v -> {
            ShareDialogFragment.newInstance(recordId).show(getSupportFragmentManager(), "share_dialog");
        });

        binding.btnGenerateQr.setOnClickListener(v -> {
            QRDialogFragment.newInstance(recordId).show(getSupportFragmentManager(), "qr_dialog");
        });

        binding.btnViewBlockchainAudit.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, BlockchainAuditActivity.class);
            intent.putExtra("recordId", recordId);
            startActivity(intent);
        });

        binding.btnDownloadFile.setOnClickListener(v -> {
            // This will be set in displayRecord
        });
    }

    private void setupTabs() {
        binding.tabDetails.setOnClickListener(v -> {
            // Already in details
        });

        binding.tabBlockchain.setOnClickListener(v -> {
            Toast.makeText(this, "Blockchain Audit feature coming soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupObservers() {
        viewModel.getShareSuccess().observe(this, success -> {
            if (success != null && success) {
                Toast.makeText(this, "Record shared successfully", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getError().observe(this, error -> {
            if (error != null) {
                showError(error, null);
            }
        });
    }

    private void loadRecord() {
        // Observe local DB for this specific record
        repository.observeRecordById(recordId).observe(this, record -> {
            if (record != null) {
                displayRecord(record);
            }
        });
    }

    private void displayRecord(MedicalRecord record) {
        binding.textRecordTitle.setText(record.getTitle() != null ? record.getTitle() : (record.diagnosis != null ? record.diagnosis : "No Title"));
        binding.textRecordType.setText(record.getRecordType() != null ? record.getRecordType() : "Other");
        binding.textRecordDate.setText(record.getCreatedAt() != null ? record.getCreatedAt() : "N/A");
        
        // Patient Information
        binding.textPatientName.setText(record.getPatient() != null ? record.getPatient().getFullName() : "Unknown");
        binding.textPatientEmail.setText(record.getPatient() != null ? record.getPatient().getEmail() : (record.patientEmail != null ? record.patientEmail : "N/A"));
        
        // Creator Information
        binding.textCreatorName.setText(record.getCreatedBy() != null ? record.getCreatedBy().getFullName() : "Jeevan Patil");
        binding.textCreatorRole.setText(record.getCreatedBy() != null ? record.getCreatedBy().getRole() : "doctor");

        binding.textRecordDescription.setText(record.getDescription() != null ? record.getDescription() : (record.treatment != null ? record.treatment : "No details available."));

        if (record.getFiles() != null && !record.getFiles().isEmpty()) {
            binding.layoutDownloadCard.setVisibility(View.VISIBLE);
            binding.textAttachedFilesCount.setText("Attached Files (" + record.getFiles().size() + ")");
            
            // For now, we show the first file in the preview if it's an image
            com.example.medilocker.data.local.entity.RecordFile firstFile = record.getFiles().get(0);
            binding.textFileName.setText(firstFile.getFilename());
            binding.textFileSize.setText(formatFileSize(firstFile.getSize()));

            binding.btnDownloadFile.setOnClickListener(v -> downloadFile(firstFile.getKey(), firstFile.getFilename()));
            
            if (isImage(firstFile.getFilename())) {
                binding.imageRecord.setVisibility(View.VISIBLE);
                
                String token = SharedPrefManager.getInstance(this).getAuthToken();
                String imageUrl = Constants.BASE_URL + "upload/download/" + firstFile.getKey();
                
                GlideUrl glideUrl = new GlideUrl(imageUrl, new LazyHeaders.Builder()
                        .addHeader("Authorization", "Bearer " + token)
                        .build());

                Glide.with(this)
                        .load(glideUrl)
                        .placeholder(R.drawable.ic_menu_gallery)
                        .error(R.drawable.ic_menu_gallery)
                        .into(binding.imageRecord);
            } else {
                binding.imageRecord.setVisibility(View.GONE);
            }
        } else {
            binding.layoutDownloadCard.setVisibility(View.GONE);
            binding.textAttachedFilesCount.setText("Attached Files (0)");
            binding.imageRecord.setVisibility(View.GONE);
        }
    }

    private String formatFileSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new java.text.DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }

    private void downloadFile(String fileKey, String fileName) {
        String token = SharedPrefManager.getInstance(this).getAuthToken();
        String url = Constants.BASE_URL + "upload/download/" + fileKey;

        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
        request.setTitle("Downloading " + fileName);
        request.setDescription("Medical Record File");
        request.addRequestHeader("Authorization", "Bearer " + token);
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "MediLocker_" + System.currentTimeMillis() + "_" + fileName);

        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        if (manager != null) {
            manager.enqueue(request);
            Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isImage(String filename) {
        if (filename == null) return false;
        String lower = filename.toLowerCase();
        return lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp");
    }

    private String getExtension(String url) {
        if (url.contains(".pdf")) return ".pdf";
        if (url.contains(".jpg")) return ".jpg";
        if (url.contains(".jpeg")) return ".jpeg";
        if (url.contains(".png")) return ".png";
        return "";
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_record_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_delete) {
            showDeleteConfirmation();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this medical record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    viewModel.deleteRecord(recordId);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
