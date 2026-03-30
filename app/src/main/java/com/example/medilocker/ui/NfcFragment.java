package com.example.medilocker.ui;

import android.nfc.NfcAdapter;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.medilocker.R;

public class NfcFragment extends Fragment {

    public NfcFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nfc, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView statusText = view.findViewById(R.id.text_nfc_status);
        if (statusText == null) return;

        // Check if device supports NFC
        NfcAdapter adapter = NfcAdapter.getDefaultAdapter(requireContext());
        if (adapter == null) {
            statusText.setText("This device does not support NFC.");
        } else if (!adapter.isEnabled()) {
            statusText.setText("NFC is supported but currently turned off.");
        } else {
            statusText.setText("NFC is supported and enabled.");
        }
    }
}