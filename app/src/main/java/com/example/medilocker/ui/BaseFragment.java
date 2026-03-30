package com.example.medilocker.ui;

import android.view.View;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.medilocker.data.remote.NetworkUtils;
import com.google.android.material.snackbar.Snackbar;

public abstract class BaseFragment extends Fragment {

    protected boolean isNetworkAvailable() {
        if (getContext() != null) {
            return NetworkUtils.isNetworkAvailable(getContext());
        }
        return false;
    }

    protected void handleNoNetwork(@NonNull View view) {
        showError(view, "No internet connection. Please check your network settings.", null);
    }

    protected void showError(@NonNull View view, String message, View.OnClickListener retryListener) {
        if (message == null || message.isEmpty()) return;
        
        Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG);
        if (retryListener != null) {
            snackbar.setAction("Retry", retryListener);
        }
        snackbar.show();
    }
}
