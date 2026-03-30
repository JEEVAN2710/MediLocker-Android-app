package com.example.medilocker.ui;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.DialogQrCodeBinding;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class QRDialogFragment extends DialogFragment {

    private DialogQrCodeBinding binding;
    private RecordsViewModel viewModel;
    private String recordId;
    private Bitmap qrBitmap;
    private CountDownTimer countDownTimer;

    public static QRDialogFragment newInstance(String recordId) {
        QRDialogFragment fragment = new QRDialogFragment();
        Bundle args = new Bundle();
        args.putString("record_id", recordId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            recordId = getArguments().getString("record_id");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogQrCodeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(requireActivity(), factory).get(RecordsViewModel.class);

        setupObservers();

        binding.btnClose.setOnClickListener(v -> dismiss());
        binding.btnDownload.setOnClickListener(v -> {
            if (qrBitmap != null) {
                saveImageToGallery(qrBitmap);
            } else {
                Toast.makeText(getContext(), "QR not ready", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.generateQR(recordId);
    }

    private void setupObservers() {
        viewModel.getQrResponse().observe(getViewLifecycleOwner(), response -> {
            if (response != null && response.token != null) {
                generateQRCode(response.token);
                startCountdown(response.expiresAt);
            } else {
                Toast.makeText(getContext(), "Failed to generate QR code", Toast.LENGTH_SHORT).show();
                dismiss();
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
                dismiss();
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.btnDownload.setEnabled(!isLoading);
        });
    }

    private void startCountdown(String expiresAt) {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date expiryDate = sdf.parse(expiresAt);
            if (expiryDate == null) {
                // Try without milliseconds if it fails
                sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                expiryDate = sdf.parse(expiresAt);
            }

            if (expiryDate != null) {
                long millisUntilFinished = expiryDate.getTime() - System.currentTimeMillis();
                
                if (millisUntilFinished > 0) {
                    countDownTimer = new CountDownTimer(millisUntilFinished, 1000) {
                        @Override
                        public void onTick(long millisUntilFinished) {
                            binding.textExpiresAt.setText("Expires in: " + formatTime(millisUntilFinished));
                        }

                        @Override
                        public void onFinish() {
                            binding.textExpiresAt.setText("QR Code Expired");
                            binding.imageQrCode.setAlpha(0.3f);
                            binding.btnDownload.setEnabled(false);
                        }
                    }.start();
                } else {
                    binding.textExpiresAt.setText("QR Code Expired");
                    binding.imageQrCode.setAlpha(0.3f);
                    binding.btnDownload.setEnabled(false);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            binding.textExpiresAt.setText("Expires at: " + expiresAt);
        }
    }

    private String formatTime(long millis) {
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    private void generateQRCode(String token) {
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            qrBitmap = barcodeEncoder.encodeBitmap(token, BarcodeFormat.QR_CODE, 512, 512);
            binding.imageQrCode.setImageBitmap(qrBitmap);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveImageToGallery(Bitmap bitmap) {
        OutputStream fos;
        try {
            String fileName = "QR_" + recordId + "_" + System.currentTimeMillis() + ".png";
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "image/png");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/MediLocker");
            }
            Uri imageUri = requireContext().getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            fos = requireContext().getContentResolver().openOutputStream(imageUri);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();
            Toast.makeText(getContext(), "QR saved to gallery", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Failed to save QR", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        binding = null;
    }
}
