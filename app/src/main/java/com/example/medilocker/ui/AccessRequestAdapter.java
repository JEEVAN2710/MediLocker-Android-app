package com.example.medilocker.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medilocker.data.remote.api.AccessRequestsApi;
import com.example.medilocker.databinding.ItemAccessRequestBinding;

import android.view.View;

import java.util.Objects;

public class AccessRequestAdapter extends ListAdapter<AccessRequestsApi.AccessRequest, AccessRequestAdapter.ViewHolder> {

    public interface OnActionListener {
        void onApprove(String requestId);
        void onDeny(String requestId);
        default void onCancel(String requestId) {}
    }

    private final OnActionListener listener;
    private boolean isSentMode = false;

    public void setSentMode(boolean sentMode) {
        this.isSentMode = sentMode;
    }

    public AccessRequestAdapter(OnActionListener listener) {
        super(new DiffUtil.ItemCallback<AccessRequestsApi.AccessRequest>() {
            @Override
            public boolean areItemsTheSame(@NonNull AccessRequestsApi.AccessRequest oldItem, @NonNull AccessRequestsApi.AccessRequest newItem) {
                return Objects.equals(oldItem.id, newItem.id);
            }

            @Override
            public boolean areContentsTheSame(@NonNull AccessRequestsApi.AccessRequest oldItem, @NonNull AccessRequestsApi.AccessRequest newItem) {
                return Objects.equals(oldItem.status, newItem.status) && Objects.equals(oldItem.reason, newItem.reason);
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAccessRequestBinding binding = ItemAccessRequestBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAccessRequestBinding binding;

        ViewHolder(ItemAccessRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(AccessRequestsApi.AccessRequest request) {
            if (isSentMode) {
                binding.textDoctorId.setText("Patient ID: " + request.patientId);
                binding.textStatus.setVisibility(View.VISIBLE);
                binding.textStatus.setText("Status: " + request.status);
                
                binding.btnApprove.setVisibility(View.GONE);
                binding.btnDeny.setVisibility(View.GONE);
                
                if ("pending".equals(request.status)) {
                    binding.btnCancel.setVisibility(View.VISIBLE);
                    binding.btnCancel.setOnClickListener(v -> listener.onCancel(request.id));
                } else {
                    binding.btnCancel.setVisibility(View.GONE);
                }
            } else {
                binding.textDoctorId.setText("Doctor ID: " + request.doctorId);
                binding.textStatus.setVisibility(View.GONE);
                
                binding.btnApprove.setVisibility(View.VISIBLE);
                binding.btnDeny.setVisibility(View.VISIBLE);
                binding.btnCancel.setVisibility(View.GONE);
                
                binding.btnApprove.setOnClickListener(v -> listener.onApprove(request.id));
                binding.btnDeny.setOnClickListener(v -> listener.onDeny(request.id));
            }
            
            binding.textReason.setText("Reason: " + request.reason);
            binding.textDate.setText("Requested: " + request.createdAt);
        }
    }
}
