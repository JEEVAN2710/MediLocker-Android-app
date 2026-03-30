package com.example.medilocker.ui;

import android.os.Bundle;
import androidx.annotation.Nullable;
import com.example.medilocker.R;
import com.example.medilocker.databinding.ActivityNfcGuidanceBinding;
import com.example.medilocker.data.local.SharedPrefManager;

public class NFCGuidanceActivity extends BaseActivity {

    private ActivityNfcGuidanceBinding binding;
    private SharedPrefManager sharedPrefManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNfcGuidanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyEdgeToEdge(binding.getRoot());

        sharedPrefManager = SharedPrefManager.getInstance(this);

        binding.btnGotIt.setOnClickListener(v -> {
            if (binding.cbDontShowAgain.isChecked()) {
                sharedPrefManager.setNfcGuidanceShown(true);
            }
            finish();
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        
        // Start pulse animation
        android.view.animation.Animation pulse = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.anim_pulse);
        binding.imgNfcGuide.startAnimation(pulse);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
