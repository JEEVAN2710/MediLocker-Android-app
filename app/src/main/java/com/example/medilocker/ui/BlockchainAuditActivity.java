package com.example.medilocker.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.medilocker.R;
import com.example.medilocker.data.remote.ApiClient;
import com.example.medilocker.data.remote.api.BlockchainApi;
import com.example.medilocker.databinding.ActivityBlockchainAuditBinding;
import com.example.medilocker.databinding.ItemBlockchainAuditBinding;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BlockchainAuditActivity extends BaseActivity {

    private ActivityBlockchainAuditBinding binding;
    private BlockchainApi blockchainApi;
    private String recordId;
    private AuditAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBlockchainAuditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        recordId = getIntent().getStringExtra("recordId");
        if (recordId == null) {
            Toast.makeText(this, "Error: Record ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        blockchainApi = ApiClient.get(this).create(BlockchainApi.class);

        setupToolbar();
        setupRecyclerView();
        fetchData();
    }

    private void setupToolbar() {
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        adapter = new AuditAdapter();
        binding.rvAudits.setLayoutManager(new LinearLayoutManager(this));
        binding.rvAudits.setAdapter(adapter);
    }

    private void fetchData() {
        binding.progressBar.setVisibility(View.VISIBLE);

        // 1. Fetch Audit Trail
        blockchainApi.getBlockchainAudit(recordId).enqueue(new Callback<BlockchainApi.BlockchainAuditResponse>() {
            @Override
            public void onResponse(Call<BlockchainApi.BlockchainAuditResponse> call, Response<BlockchainApi.BlockchainAuditResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    List<BlockchainApi.BlockchainAuditData.AuditEntry> audits = response.body().data.audits;
                    if (audits == null || audits.isEmpty()) {
                        binding.layoutEmptyState.setVisibility(View.VISIBLE);
                        binding.rvAudits.setVisibility(View.GONE);
                    } else {
                        binding.layoutEmptyState.setVisibility(View.GONE);
                        binding.rvAudits.setVisibility(View.VISIBLE);
                        adapter.setAudits(audits);
                    }
                }
                checkAllLoaded();
            }

            @Override
            public void onFailure(Call<BlockchainApi.BlockchainAuditResponse> call, Throwable t) {
                Toast.makeText(BlockchainAuditActivity.this, "Failed to fetch audits", Toast.LENGTH_SHORT).show();
                checkAllLoaded();
            }
        });

        // 2. Fetch Verification Status
        blockchainApi.verifyRecord(recordId).enqueue(new Callback<BlockchainApi.BlockchainVerifyResponse>() {
            @Override
            public void onResponse(Call<BlockchainApi.BlockchainVerifyResponse> call, Response<BlockchainApi.BlockchainVerifyResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    BlockchainApi.BlockchainVerifyData data = response.body().data;
                    updateVerificationCard(data);
                }
            }

            @Override
            public void onFailure(Call<BlockchainApi.BlockchainVerifyResponse> call, Throwable t) {
                binding.tvVerifyStatus.setText("Error");
            }
        });

        // 3. Fetch Network Stats
        blockchainApi.getBlockchainStats().enqueue(new Callback<BlockchainApi.BlockchainStatsResponse>() {
            @Override
            public void onResponse(Call<BlockchainApi.BlockchainStatsResponse> call, Response<BlockchainApi.BlockchainStatsResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().success) {
                    BlockchainApi.BlockchainStatsData data = response.body().data;
                    updateStatsCard(data);
                }
            }

            @Override
            public void onFailure(Call<BlockchainApi.BlockchainStatsResponse> call, Throwable t) {
                // Ignore stats failure
            }
        });
    }

    private int loadedCount = 0;
    private synchronized void checkAllLoaded() {
        loadedCount++;
        if (loadedCount >= 1) { // Audits is the main one
            binding.progressBar.setVisibility(View.GONE);
        }
    }

    private void updateVerificationCard(BlockchainApi.BlockchainVerifyData data) {
        if (data.isValid) {
            binding.tvVerifyStatus.setText("✅ Verified");
            binding.tvVerifyStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#064E3B")));
            binding.tvVerifyStatus.setTextColor(Color.parseColor("#34D399"));
        } else {
            binding.tvVerifyStatus.setText("⚠️ Mismatch");
            binding.tvVerifyStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#451A03")));
            binding.tvVerifyStatus.setTextColor(Color.parseColor("#FB923C"));
        }

        binding.tvCurrentHash.setText(truncateHash(data.currentHash));
        binding.tvStoredHash.setText(truncateHash(data.storedHash));
    }

    private void updateStatsCard(BlockchainApi.BlockchainStatsData data) {
        binding.tvNetworkChannel.setText(data.channel);
        binding.tvNetworkChaincode.setText(data.chaincode);
        binding.tvTotalAudits.setText(String.valueOf(data.totalAudits));
        binding.tvBlockchainStatus.setText(data.blockchainEnabled ? "Active" : "Inactive");
        binding.tvBlockchainStatus.setTextColor(data.blockchainEnabled ? Color.parseColor("#34D399") : Color.parseColor("#F87171"));
    }

    private String truncateHash(String hash) {
        if (hash == null || hash.length() <= 16) return hash;
        return hash.substring(0, 8) + "..." + hash.substring(hash.length() - 8);
    }

    private class AuditAdapter extends RecyclerView.Adapter<AuditAdapter.ViewHolder> {
        private List<BlockchainApi.BlockchainAuditData.AuditEntry> audits = new ArrayList<>();

        public void setAudits(List<BlockchainApi.BlockchainAuditData.AuditEntry> audits) {
            this.audits = audits;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ItemBlockchainAuditBinding binding = ItemBlockchainAuditBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ViewHolder(binding);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            BlockchainApi.BlockchainAuditData.AuditEntry entry = audits.get(position);
            holder.binding.tvAuditAction.setText(entry.action);
            
            // Action colors
            int bgColor, textColor;
            switch (entry.action) {
                case "CREATE":
                    bgColor = Color.parseColor("#1E1B4B");
                    textColor = Color.parseColor("#818CF8");
                    break;
                case "UPDATE":
                    bgColor = Color.parseColor("#451A03");
                    textColor = Color.parseColor("#FB923C");
                    break;
                case "DELETE":
                    bgColor = Color.parseColor("#450A0A");
                    textColor = Color.parseColor("#F87171");
                    break;
                case "ACCESS_GRANTED":
                    bgColor = Color.parseColor("#064E3B");
                    textColor = Color.parseColor("#34D399");
                    break;
                default:
                    bgColor = Color.parseColor("#2D2D44");
                    textColor = Color.parseColor("#FFFFFF");
            }
            holder.binding.tvAuditAction.setBackgroundTintList(ColorStateList.valueOf(bgColor));
            holder.binding.tvAuditAction.setTextColor(textColor);

            holder.binding.tvAuditTimestamp.setText(entry.timestamp != null ? entry.timestamp.replace("T", " ").substring(0, 19) : "-");
            
            String performer = "Unknown";
            if (entry.metadata != null) {
                performer = entry.metadata.createdBy + " (" + entry.metadata.role + ")";
            }
            holder.binding.tvAuditPerformer.setText("Performed by: " + performer);
            
            holder.binding.tvAuditHash.setText(truncateHash(entry.dataHash));
            holder.binding.tvAuditTxId.setText(truncateHash(entry.txId));
        }

        @Override
        public int getItemCount() {
            return audits.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ItemBlockchainAuditBinding binding;
            ViewHolder(ItemBlockchainAuditBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}
