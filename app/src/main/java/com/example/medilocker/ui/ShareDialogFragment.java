package com.example.medilocker.ui;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.DialogShareRecordBinding;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import com.example.medilocker.util.Constants;

public class ShareDialogFragment extends DialogFragment {

    private DialogShareRecordBinding binding;
    private RecordsViewModel viewModel;
    private String recordId;
    private String selectedDuration = "24h";

    public static ShareDialogFragment newInstance(@Nullable String recordId) {
        ShareDialogFragment fragment = new ShareDialogFragment();
        Bundle args = new Bundle();
        if (recordId != null) {
            args.putString("record_id", recordId);
        }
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
        binding = DialogShareRecordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(requireActivity(), factory).get(RecordsViewModel.class);

        setupDurationButtons();
        setupClickListeners();
        observeViewModel();
    }

    private void setupDurationButtons() {
        binding.btnDuration4h.setOnClickListener(v -> selectDuration("4h", binding.btnDuration4h));
        binding.btnDuration24h.setOnClickListener(v -> selectDuration("24h", binding.btnDuration24h));
        binding.btnDuration7d.setOnClickListener(v -> selectDuration("7d", binding.btnDuration7d));

        // Default selection
        selectDuration("24h", binding.btnDuration24h);
    }

    private void selectDuration(String duration, View button) {
        selectedDuration = duration;
        binding.btnDuration4h.setSelected(false);
        binding.btnDuration24h.setSelected(false);
        binding.btnDuration7d.setSelected(false);
        button.setSelected(true);
    }

    private void setupClickListeners() {
        binding.btnClose.setOnClickListener(v -> dismiss());
        
        binding.btnGenerate.setOnClickListener(v -> {
            if (recordId != null) {
                // For specific record, we use generateQR
                viewModel.generateQR(recordId);
            } else {
                viewModel.generateAllRecordsQR(selectedDuration);
            }
        });

        binding.btnCopy.setOnClickListener(v -> {
            String link = binding.textShareLink.getText().toString();
            ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Share Link", link);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(requireContext(), "Link copied to clipboard", Toast.LENGTH_SHORT).show();
        });
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressQr.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnGenerate.setEnabled(!isLoading);
        });

        viewModel.getQrShareResponse().observe(getViewLifecycleOwner(), response -> {
            if (response != null) {
                showResult(response.shareLink, response.expiresAt);
            }
        });

        viewModel.getQrResponse().observe(getViewLifecycleOwner(), response -> {
            if (response != null) {
                // For single record, we don't have a direct URL in QRResponse yet
                // The current API QRResponse only has token. 
                // We might need to construct a URL or just show the token as QR.
                String shareUrl = Constants.BASE_URL + "qr/verify/" + response.token;
                showResult(shareUrl, response.expiresAt);
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showResult(String url, String expiresAt) {
        binding.layoutInitial.setVisibility(View.GONE);
        binding.layoutResult.setVisibility(View.VISIBLE);
        binding.textShareLink.setText(url);
        
        String expiryText = "All your records will be accessible until " + (expiresAt != null ? expiresAt : "selected duration");
        binding.textExpiryInfo.setText(expiryText);

        generateQRCode(url);
    }

    private void generateQRCode(String text) {
        if (text == null || text.isEmpty()) {
            Toast.makeText(requireContext(), "Share link not available", Toast.LENGTH_SHORT).show();
            return;
        }
        MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
        try {
            BitMatrix bitMatrix = multiFormatWriter.encode(text, BarcodeFormat.QR_CODE, 500, 500);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
            binding.imgQrCode.setImageBitmap(bitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}