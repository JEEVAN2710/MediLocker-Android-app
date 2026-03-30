package com.example.medilocker.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medilocker.data.remote.api.AuthApi;
import com.example.medilocker.databinding.ItemUserManagementBinding;

public class UserManagementAdapter extends ListAdapter<AuthApi.UserProfile, UserManagementAdapter.ViewHolder> {

    private final OnUserActionListener listener;

    public interface OnUserActionListener {
        void onEdit(AuthApi.UserProfile user);
        void onDeactivate(AuthApi.UserProfile user);
    }

    public UserManagementAdapter(OnUserActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<AuthApi.UserProfile> DIFF_CALLBACK = new DiffUtil.ItemCallback<AuthApi.UserProfile>() {
        @Override
        public boolean areItemsTheSame(@NonNull AuthApi.UserProfile oldItem, @NonNull AuthApi.UserProfile newItem) {
            return oldItem.id.equals(newItem.id);
        }

        @Override
        public boolean areContentsTheSame(@NonNull AuthApi.UserProfile oldItem, @NonNull AuthApi.UserProfile newItem) {
            return oldItem.getName().equals(newItem.getName()) && 
                   oldItem.email.equals(newItem.email) && 
                   oldItem.role.equals(newItem.role);
        }
    };

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUserManagementBinding binding = ItemUserManagementBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemUserManagementBinding binding;

        ViewHolder(ItemUserManagementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(AuthApi.UserProfile user) {
            binding.tvUserName.setText(user.getName());
            binding.tvUserEmail.setText(user.email);
            binding.tvUserPhone.setText(user.phone != null && !user.phone.isEmpty() ? user.phone : "N/A");
            binding.tvUserGender.setText(user.gender != null && !user.gender.isEmpty() ? user.gender : "N/A");
            binding.tvUserRole.setText(user.role.substring(0, 1).toUpperCase() + user.role.substring(1));
            
            // Set Avatar Initials
            String initials = "";
            if (user.getName() != null && !user.getName().isEmpty()) {
                String[] parts = user.getName().split(" ");
                if (parts.length > 0) initials += parts[0].charAt(0);
                if (parts.length > 1) initials += parts[1].charAt(0);
            }
            binding.tvAvatar.setText(initials.toUpperCase());

            // Placeholder for Joined Date
            binding.tvUserJoined.setText("Feb 02, 2026");

            binding.btnEdit.setOnClickListener(v -> listener.onEdit(user));
            binding.btnDeactivate.setOnClickListener(v -> listener.onDeactivate(user));
            
            // Apply role colors
            if ("admin".equalsIgnoreCase(user.role)) {
                binding.tvUserRole.setTextColor(0xFFF87171); // Reddish
                binding.tvUserRole.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0x1AF87171));
            } else if ("doctor".equalsIgnoreCase(user.role)) {
                binding.tvUserRole.setTextColor(0xFF818CF8); // Bluish
                binding.tvUserRole.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0x1A818CF8));
            } else if ("lab assistant".equalsIgnoreCase(user.role)) {
                binding.tvUserRole.setTextColor(0xFFFBBF24); // Yellowish
                binding.tvUserRole.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0x1AFBBF24));
            } else {
                binding.tvUserRole.setTextColor(0xFF34D399); // Greenish
                binding.tvUserRole.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0x1A34D399));
            }
        }
    }
}