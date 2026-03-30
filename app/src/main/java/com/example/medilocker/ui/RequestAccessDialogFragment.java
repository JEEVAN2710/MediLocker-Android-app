package com.example.medilocker.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.medilocker.data.Repository;
import com.example.medilocker.databinding.DialogRequestAccessBinding;

public class RequestAccessDialogFragment extends DialogFragment {

    private DialogRequestAccessBinding binding;
    private AccessRequestsViewModel viewModel;
    private String patientId;

    public static RequestAccessDialogFragment newInstance(String patientId) {
        RequestAccessDialogFragment fragment = new RequestAccessDialogFragment();
        Bundle args = new Bundle();
        args.putString("patient_id", patientId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            patientId = getArguments().getString("patient_id");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogRequestAccessBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Repository repository = new Repository(requireContext());
        ViewModelFactory factory = new ViewModelFactory(repository);
        viewModel = new ViewModelProvider(requireActivity(), factory).get(AccessRequestsViewModel.class);

        if (patientId != null) {
            binding.inputLayoutPatientEmail.setVisibility(View.GONE);
        }

        binding.btnCancel.setOnClickListener(v -> dismiss());

        binding.btnRequest.setOnClickListener(v -> {
            String emailOrId = patientId != null ? patientId : binding.editPatientEmail.getText().toString().trim();
            String reason = binding.editReason.getText().toString().trim();
            String duration = binding.editDuration.getText().toString().trim();

            if (emailOrId.isEmpty()) {
                binding.inputLayoutPatientEmail.setError("Patient ID/Email required");
                return;
            }

            if (reason.isEmpty()) {
                binding.inputLayoutReason.setError("Reason required");
                return;
            }

            viewModel.createRequest(emailOrId, reason, duration.isEmpty() ? "24h" : duration);
            dismiss();
        });
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setLayout(width, height);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}