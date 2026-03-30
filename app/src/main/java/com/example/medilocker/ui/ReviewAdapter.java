package com.example.medilocker.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medilocker.data.remote.api.AdminApi;
import com.example.medilocker.databinding.ItemAdminReviewBinding;

public class ReviewAdapter extends ListAdapter<AdminApi.AdminReview, ReviewAdapter.ViewHolder> {

    private final OnReviewActionListener actionListener;

    public interface OnReviewActionListener {
        void onApprove(String reviewId);
        void onReject(String reviewId);
        void onDetails(String reviewId);
    }

    public ReviewAdapter(OnReviewActionListener actionListener) {
        super(DIFF_CALLBACK);
        this.actionListener = actionListener;
    }

    private static final DiffUtil.ItemCallback<AdminApi.AdminReview> DIFF_CALLBACK = new DiffUtil.ItemCallback<AdminApi.AdminReview>() {
        @Override
        public boolean areItemsTheSame(@NonNull AdminApi.AdminReview oldItem, @NonNull AdminApi.AdminReview newItem) {
            return oldItem.id.equals(newItem.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull AdminApi.AdminReview oldItem, @NonNull AdminApi.AdminReview newItem) {
            return oldItem.title.equals(newItem.title) && 
                   oldItem.patientName.equals(newItem.patientName) && 
                   oldItem.aiScore.equals(newItem.aiScore);
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAdminReviewBinding binding = ItemAdminReviewBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemAdminReviewBinding binding;

        ViewHolder(ItemAdminReviewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(AdminApi.AdminReview review) {
            binding.tvDocumentTitle.setText(review.title);
            binding.tvPatientInfo.setText("Patient: " + review.patientName);
            binding.tvAiScore.setText(review.aiScore);
            binding.tvUploadTime.setText(review.uploadTime);

            binding.btnApprove.setOnClickListener(v -> actionListener.onApprove(review.id));
            binding.btnReject.setOnClickListener(v -> actionListener.onReject(review.id));
            binding.btnDetails.setOnClickListener(v -> actionListener.onDetails(review.id));
        }
    }
}
