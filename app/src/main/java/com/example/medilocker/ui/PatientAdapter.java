package com.example.medilocker.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medilocker.data.local.entity.Patient;
import com.example.medilocker.databinding.ItemPatientBinding;

public class PatientAdapter extends ListAdapter<Patient, PatientAdapter.ViewHolder> {

    public interface OnPatientActionListener {
        void onRequestAccess(String patientId);
    }

    private final OnPatientActionListener listener;

    public PatientAdapter(OnPatientActionListener listener) {
        super(new DiffUtil.ItemCallback<Patient>() {
            @Override
            public boolean areItemsTheSame(@NonNull Patient oldItem, @NonNull Patient newItem) {
                return oldItem.id == newItem.id;
            }

            @Override
            public boolean areContentsTheSame(@NonNull Patient oldItem, @NonNull Patient newItem) {
                return oldItem.name.equals(newItem.name) && oldItem.id == newItem.id;
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPatientBinding binding = ItemPatientBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPatientBinding binding;

        ViewHolder(ItemPatientBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Patient patient) {
            binding.textPatientName.setText(patient.name);
            binding.textPatientId.setText("ID: " + patient.id);
            binding.textPatientEmail.setText("Email: " + (patient.email != null && !patient.email.isEmpty() ? patient.email : "N/A"));
            binding.textPatientPhone.setText("Phone: " + (patient.phone != null && !patient.phone.isEmpty() ? patient.phone : "N/A"));
            binding.textPatientGender.setText("Gender: " + (patient.gender != null && !patient.gender.isEmpty() ? patient.gender : "N/A"));
            binding.btnRequestAccess.setOnClickListener(v -> listener.onRequestAccess(String.valueOf(patient.id)));
        }
    }
}