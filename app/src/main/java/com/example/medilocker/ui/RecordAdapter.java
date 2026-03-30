package com.example.medilocker.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medilocker.data.local.entity.MedicalRecord;
import com.example.medilocker.databinding.ItemMedicalRecordBinding;

public class RecordAdapter extends ListAdapter<MedicalRecord, RecordAdapter.RecordViewHolder> {

    private final OnRecordClickListener listener;

    private OnRecordShareClickListener shareListener;

    public interface OnRecordClickListener {
        void onRecordClick(MedicalRecord record);
    }

    public interface OnRecordShareClickListener {
        void onShareClick(MedicalRecord record);
    }

    public RecordAdapter(OnRecordClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    public void setOnShareClickListener(OnRecordShareClickListener shareListener) {
        this.shareListener = shareListener;
    }

    private static final DiffUtil.ItemCallback<MedicalRecord> DIFF_CALLBACK = new DiffUtil.ItemCallback<MedicalRecord>() {
        @Override
        public boolean areItemsTheSame(@NonNull MedicalRecord oldItem, @NonNull MedicalRecord newItem) {
            return oldItem.getId().equals(newItem.getId());
        }

        @Override
        public boolean areContentsTheSame(@NonNull MedicalRecord oldItem, @NonNull MedicalRecord newItem) {
            return (oldItem.diagnosis != null ? oldItem.diagnosis.equals(newItem.diagnosis) : newItem.diagnosis == null) &&
                    (oldItem.getCreatedAt() != null ? oldItem.getCreatedAt().equals(newItem.getCreatedAt()) : newItem.getCreatedAt() == null) &&
                    (oldItem.getRecordType() != null ? oldItem.getRecordType().equals(newItem.getRecordType()) : newItem.getRecordType() == null);
        }
    };

    @NonNull
    @Override
    public RecordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMedicalRecordBinding binding = ItemMedicalRecordBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RecordViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecordViewHolder holder, int position) {
        holder.bind(getItem(position), listener, shareListener);
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        private final ItemMedicalRecordBinding binding;

        public RecordViewHolder(ItemMedicalRecordBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MedicalRecord record, OnRecordClickListener listener, OnRecordShareClickListener shareListener) {
            binding.textRecordTitle.setText(record.getTitle() != null ? record.getTitle() : (record.diagnosis != null ? record.diagnosis : "No Title"));
            binding.textRecordDate.setText(record.getCreatedAt() != null ? record.getCreatedAt() : "No Date");
            
            String type = record.getRecordType() != null ? record.getRecordType().toLowerCase() : "other";
            binding.textRecordType.setText(type);
            
            if (type.contains("prescription")) {
                binding.textRecordType.setBackgroundResource(com.example.medilocker.R.drawable.bg_tag_prescription);
                binding.textRecordType.setTextColor(itemView.getContext().getColor(com.example.medilocker.R.color.tag_prescription_text));
            } else if (type.contains("report")) {
                binding.textRecordType.setBackgroundResource(com.example.medilocker.R.drawable.bg_tag_report);
                binding.textRecordType.setTextColor(itemView.getContext().getColor(com.example.medilocker.R.color.tag_report_text));
            }

            binding.textRecordDescription.setText(record.getDescription() != null ? record.getDescription() : (record.diagnosis != null ? record.diagnosis : "No description"));

            itemView.setOnClickListener(v -> listener.onRecordClick(record));
            if (shareListener != null) {
                binding.btnShareQR.setOnClickListener(v -> shareListener.onShareClick(record));
            }
        }
    }
}