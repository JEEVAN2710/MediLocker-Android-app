package com.example.medilocker.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medilocker.data.remote.api.AuthApi;
import com.example.medilocker.databinding.ItemUserBinding;

public class UserAdapter extends ListAdapter<AuthApi.UserProfile, UserAdapter.ViewHolder> {

    private final OnUserDeleteListener deleteListener;

    public interface OnUserDeleteListener {
        void onDelete(String userId);
    }

    public UserAdapter(OnUserDeleteListener deleteListener) {
        super(DIFF_CALLBACK);
        this.deleteListener = deleteListener;
    }

    private static final DiffUtil.ItemCallback<AuthApi.UserProfile> DIFF_CALLBACK = new DiffUtil.ItemCallback<AuthApi.UserProfile>() {
        @Override
        public boolean areItemsTheSame(@NonNull AuthApi.UserProfile oldItem, @NonNull AuthApi.UserProfile newItem) {
            return oldItem.id.equals(newItem.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull AuthApi.UserProfile oldItem, @NonNull AuthApi.UserProfile newItem) {
            return oldItem.getName().equals(newItem.getName()) && oldItem.email.equals(newItem.email) && oldItem.role.equals(newItem.role);
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUserBinding binding = ItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemUserBinding binding;

        ViewHolder(ItemUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(AuthApi.UserProfile user) {
            binding.textUserName.setText(user.getName());
            binding.textUserEmail.setText(user.email);
            binding.textUserPhone.setText("Phone: " + (user.phone != null && !user.phone.isEmpty() ? user.phone : "N/A"));
            binding.textUserGender.setText("Gender: " + (user.gender != null && !user.gender.isEmpty() ? user.gender : "N/A"));
            binding.textUserRole.setText(user.role.toUpperCase());
            binding.btnDeleteUser.setOnClickListener(v -> deleteListener.onDelete(user.id));
        }
    }
}
