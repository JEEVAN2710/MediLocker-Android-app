package com.example.medilocker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import com.example.medilocker.ui.BaseActivity;

import com.example.medilocker.data.Repository;
import com.example.medilocker.data.remote.api.QRApi;
import com.example.medilocker.databinding.ActivityQrScanBinding;
import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.CaptureManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QRScanActivity extends BaseActivity {

    private ActivityQrScanBinding binding;
    private CaptureManager capture;
    private Repository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQrScanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Scan QR Code");
        }

        repository = new Repository(this);

        capture = new CaptureManager(this, binding.barcodeScanner);
        capture.initializeFromIntent(getIntent(), savedInstanceState);

        binding.barcodeScanner.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (result.getText() != null) {
                    binding.barcodeScanner.pause();
                    verifyQRToken(result.getText());
                }
            }

            @Override
            public void possibleResultPoints(List<ResultPoint> resultPoints) {
            }
        });
    }

    private void verifyQRToken(String scannedText) {
        // Extract token from URL - handle both share-all and single-record QR codes
        String token = scannedText;
        
        if (scannedText.contains("/shared/all/")) {
            // Share-all QR: URL like .../records/shared/all/{token}
            token = scannedText.substring(scannedText.lastIndexOf("/shared/all/") + "/shared/all/".length());
            verifyShareAllToken(token);
        } else if (scannedText.contains("/qr/verify/")) {
            // Single-record QR: URL like .../qr/verify/{token}
            token = scannedText.substring(scannedText.lastIndexOf("/qr/verify/") + "/qr/verify/".length());
            verifySingleRecordToken(token);
        } else {
            // Raw token (no URL wrapper) - try single record verify
            verifySingleRecordToken(token);
        }
    }

    private void verifyShareAllToken(String token) {
        repository.records().getRecordsByShareToken(token).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.SharedRecordsResponse>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.SharedRecordsResponse>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.SharedRecordsResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success && response.body().data != null && response.body().data.records != null && !response.body().data.records.isEmpty()) {
                    // Open the first record for now, or show a list
                    Intent intent = new Intent(QRScanActivity.this, RecordDetailActivity.class);
                    intent.putExtra("record_id", response.body().data.records.get(0).getId());
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(QRScanActivity.this, "Invalid or expired share link", Toast.LENGTH_SHORT).show();
                    binding.barcodeScanner.resume();
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<com.example.medilocker.data.remote.api.MedicalRecordsApi.SharedRecordsResponse>> call, Throwable t) {
                Toast.makeText(QRScanActivity.this, "Verification failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                binding.barcodeScanner.resume();
            }
        });
    }

    private void verifySingleRecordToken(String token) {
        repository.qr().verifyQR(token).enqueue(new Callback<com.example.medilocker.data.remote.api.BaseApiResponse<QRApi.QRVerifyResponse>>() {
            @Override
            public void onResponse(Call<com.example.medilocker.data.remote.api.BaseApiResponse<QRApi.QRVerifyResponse>> call, Response<com.example.medilocker.data.remote.api.BaseApiResponse<QRApi.QRVerifyResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success && response.body().data != null && response.body().data.record != null) {
                    Intent intent = new Intent(QRScanActivity.this, RecordDetailActivity.class);
                    intent.putExtra("record_id", response.body().data.record.getId());
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(QRScanActivity.this, "Invalid or expired QR code", Toast.LENGTH_SHORT).show();
                    binding.barcodeScanner.resume();
                }
            }

            @Override
            public void onFailure(Call<com.example.medilocker.data.remote.api.BaseApiResponse<QRApi.QRVerifyResponse>> call, Throwable t) {
                Toast.makeText(QRScanActivity.this, "Verification failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                binding.barcodeScanner.resume();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        capture.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        capture.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        capture.onDestroy();
        binding = null;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        capture.onSaveInstanceState(outState);
    }
}
