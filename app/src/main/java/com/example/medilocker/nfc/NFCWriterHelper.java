package com.example.medilocker.nfc;

import android.nfc.FormatException;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.Tag;
import android.nfc.TagLostException;
import android.nfc.tech.IsoDep;
import android.nfc.tech.Ndef;
import android.nfc.tech.NdefFormatable;
import android.util.Log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class NFCWriterHelper {
    private static final String TAG = "NFCWriterHelper";

    public static boolean writeBasicData(Tag tag, BasicNFCData data) {
        String payload = data.toString();
        byte[] langBytes = "en".getBytes(StandardCharsets.US_ASCII);
        byte[] textBytes = payload.getBytes(StandardCharsets.UTF_8);
        byte[] payloadBytes = new byte[1 + langBytes.length + textBytes.length];
        payloadBytes[0] = (byte) langBytes.length;
        System.arraycopy(langBytes, 0, payloadBytes, 1, langBytes.length);
        System.arraycopy(textBytes, 0, payloadBytes, 1 + langBytes.length, textBytes.length);

        NdefRecord record = new NdefRecord(NdefRecord.TNF_WELL_KNOWN, NdefRecord.RTD_TEXT, new byte[0], payloadBytes);
        NdefMessage message = new NdefMessage(new NdefRecord[]{record});

        return writeNdefMessage(tag, message);
    }

    public static boolean writeEmergencyData(Tag tag, EmergencyData data) {
        // First format the data as NDEF
        String payload = data.toString();
        // Create NDEF record with language code as per standard
        byte[] langBytes = "en".getBytes(StandardCharsets.US_ASCII);
        byte[] textBytes = payload.getBytes(StandardCharsets.UTF_8);
        byte[] payloadBytes = new byte[1 + langBytes.length + textBytes.length];
        payloadBytes[0] = (byte) langBytes.length;
        System.arraycopy(langBytes, 0, payloadBytes, 1, langBytes.length);
        System.arraycopy(textBytes, 0, payloadBytes, 1 + langBytes.length, textBytes.length);

        NdefRecord record = new NdefRecord(NdefRecord.TNF_WELL_KNOWN, NdefRecord.RTD_TEXT, new byte[0], payloadBytes);
        NdefMessage message = new NdefMessage(new NdefRecord[]{record});

        return writeNdefMessage(tag, message);
    }

    private static boolean writeNdefMessage(Tag tag, NdefMessage message) {
        Ndef ndef = Ndef.get(tag);
        try {
            if (ndef != null) {
                ndef.connect();
                if (!ndef.isWritable()) {
                    Log.e(TAG, "Tag is not writable");
                    return false;
                }
                if (ndef.getMaxSize() < message.toByteArray().length) {
                    Log.e(TAG, "Message too large for tag");
                    return false;
                }
                ndef.writeNdefMessage(message);
                return true;
            } else {
                NdefFormatable formatable = NdefFormatable.get(tag);
                if (formatable != null) {
                    formatable.connect();
                    formatable.format(message);
                    return true;
                }
            }
        } catch (TagLostException e) {
            Log.e(TAG, "Tag lost during writing", e);
        } catch (IOException | FormatException e) {
            Log.e(TAG, "Error writing NDEF", e);
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error writing NDEF", e);
        } finally {
            try {
                if (ndef != null && ndef.isConnected()) {
                    ndef.close();
                }
            } catch (IOException ignored) {}
        }
        return false;
    }

    public static boolean authenticateCard(Tag tag, String writeKey) {
        IsoDep isoDep = IsoDep.get(tag);
        if (isoDep == null) {
            Log.e(TAG, "Tag does not support IsoDep (required for DESFire)");
            return false;
        }

        try {
            isoDep.connect();
            Log.d(TAG, "Authenticating with IsoDep and key: " + writeKey);
            
            // In a real DESFire implementation with libfreefare:
            // DESFireTag desfireTag = DESFireTag.get(tag);
            // desfireTag.authenticate(writeKey, keyNumber, keyType);
            
            // For now, we simulate authentication
            boolean success = writeKey != null && !writeKey.isEmpty();
            
            isoDep.close();
            return success;
        } catch (IOException e) {
            Log.e(TAG, "IsoDep connection failed during authentication", e);
            return false;
        }
    }
}
