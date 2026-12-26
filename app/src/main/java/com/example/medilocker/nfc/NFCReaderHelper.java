package com.example.medilocker.nfc;

import android.content.Intent;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.TagLostException;
import android.nfc.tech.IsoDep;
import android.nfc.tech.Ndef;
import android.nfc.tech.NfcA;
import android.util.Log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import android.nfc.FormatException;

public class NFCReaderHelper {
    private static final String TAG = "NFCReaderHelper";

    public static Tag handleNFCIntent(Intent intent) {
        if (intent == null) return null;
        String action = intent.getAction();
        if (NfcAdapter.ACTION_TAG_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_TECH_DISCOVERED.equals(action)
                || NfcAdapter.ACTION_NDEF_DISCOVERED.equals(action)) {
            return intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
        }
        return null;
    }

    public static BasicNFCData readBasicData(Tag tag) {
        Ndef ndef = Ndef.get(tag);
        if (ndef != null) {
            try {
                NdefMessage ndefMessage = ndef.getCachedNdefMessage();
                if (ndefMessage == null) {
                    ndef.connect();
                    ndefMessage = ndef.getNdefMessage();
                    ndef.close();
                }

                if (ndefMessage != null && ndefMessage.getRecords().length > 0) {
                    byte[] payload = ndefMessage.getRecords()[0].getPayload();
                    if (payload.length > 0) {
                        int status = payload[0] & 0xFF;
                        int langCodeLength = status & 0x3F;
                        
                        String text;
                        if (payload.length > langCodeLength + 1) {
                            text = new String(payload, langCodeLength + 1, payload.length - langCodeLength - 1, StandardCharsets.UTF_8);
                        } else {
                            text = new String(payload, StandardCharsets.UTF_8);
                        }
                        
                        return parseBasicData(text);
                    }
                }
            } catch (TagLostException e) {
                Log.e(TAG, "Tag lost during NDEF reading", e);
            } catch (IOException | FormatException e) {
                Log.e(TAG, "Error reading NDEF", e);
            }
        }
        return null;
    }

    public static EmergencyData readEmergencyData(Tag tag) {
        // Try NDEF first (Publicly readable as per requirement)
        Ndef ndef = Ndef.get(tag);
        if (ndef != null) {
            try {
                NdefMessage ndefMessage = ndef.getCachedNdefMessage();
                if (ndefMessage == null) {
                    ndef.connect();
                    ndefMessage = ndef.getNdefMessage();
                    ndef.close();
                }

                if (ndefMessage != null && ndefMessage.getRecords().length > 0) {
                    byte[] payload = ndefMessage.getRecords()[0].getPayload();
                    if (payload.length > 0) {
                        // Handle Text Record Status Byte correctly
                        int status = payload[0] & 0xFF;
                        int langCodeLength = status & 0x3F;
                        
                        String text;
                        if (payload.length > langCodeLength + 1) {
                            text = new String(payload, langCodeLength + 1, payload.length - langCodeLength - 1, StandardCharsets.UTF_8);
                        } else {
                            text = new String(payload, StandardCharsets.UTF_8);
                        }
                        
                        return parseEmergencyData(text);
                    }
                }
            } catch (TagLostException e) {
                Log.e(TAG, "Tag lost during NDEF reading", e);
            } catch (IOException | FormatException e) {
                Log.e(TAG, "Error reading NDEF", e);
            }
        }

        // If NDEF fails or not present, check for IsoDep (DESFire specific)
        IsoDep isoDep = IsoDep.get(tag);
        if (isoDep != null) {
            try {
                isoDep.connect();
                Log.d(TAG, "IsoDep connected. Historical bytes: " + bytesToHex(isoDep.getHistoricalBytes()));
                // Here we would perform DESFire specific read operations if data is in a private application
                // For now, we rely on NDEF as it's the requirement for offline public access
                isoDep.close();
            } catch (IOException e) {
                Log.e(TAG, "Error communicating via IsoDep", e);
            }
        }

        return null;
    }

    private static String bytesToHex(byte[] bytes) {
        if (bytes == null) return "";
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    private static BasicNFCData parseBasicData(String payload) {
        BasicNFCData data = new BasicNFCData();
        String[] lines = payload.split("\n");
        for (String line : lines) {
            try {
                if (line.startsWith("Name: ")) data.name = line.substring("Name: ".length()).trim();
                else if (line.startsWith("Age: ")) {
                    String ageStr = line.substring("Age: ".length()).replace(" years", "").trim();
                    data.age = Integer.parseInt(ageStr);
                }
                else if (line.startsWith("Blood Group: ")) data.bloodGroup = line.substring("Blood Group: ".length()).trim();
                else if (line.startsWith("Email: ")) data.email = line.substring("Email: ".length()).trim();
                else if (line.startsWith("Phone: ")) data.phone = line.substring("Phone: ".length()).trim();
                else if (line.startsWith("Photo: ")) data.photoUrl = line.substring("Photo: ".length()).trim();
                else if (line.startsWith("Patient ID: ")) data.patientId = line.substring("Patient ID: ".length()).trim();
            } catch (Exception e) {
                Log.e(TAG, "Error parsing basic line: " + line, e);
            }
        }
        return data;
    }

    private static EmergencyData parseEmergencyData(String payload) {
        // Simple parser based on the format defined in Phase 5
        EmergencyData data = new EmergencyData();
        String[] lines = payload.split("\n");
        for (String line : lines) {
            try {
                if (line.startsWith("Name: ")) data.name = line.substring("Name: ".length()).trim();
                else if (line.startsWith("Age: ")) {
                    String ageStr = line.substring("Age: ".length()).replace(" years", "").trim();
                    data.age = Integer.parseInt(ageStr);
                }
                else if (line.startsWith("Blood Group: ")) data.bloodGroup = line.substring("Blood Group: ".length()).trim();
                else if (line.startsWith("Gender: ")) data.gender = line.substring("Gender: ".length()).trim();
                else if (line.startsWith("Email: ")) data.email = line.substring("Email: ".length()).trim();
                else if (line.startsWith("Phone: ")) data.phone = line.substring("Phone: ".length()).trim();
                else if (line.startsWith("Address: ")) data.address = line.substring("Address: ".length()).trim();
                else if (line.startsWith("📷 Photo: ")) data.photoUrl = line.substring("📷 Photo: ".length()).trim();
                else if (line.startsWith("Photo: ")) data.photoUrl = line.substring("Photo: ".length()).trim();
                else if (line.startsWith("⚠️ ALLERGIES: ")) data.allergies = line.substring("⚠️ ALLERGIES: ".length()).trim();
                else if (line.startsWith("📋 Recent Operation: ")) data.recentOperation = line.substring("📋 Recent Operation: ".length()).trim();
                else if (line.startsWith("Patient ID: ")) data.patientId = line.substring("Patient ID: ".length()).trim();
            } catch (Exception e) {
                Log.e(TAG, "Error parsing emergency line: " + line, e);
            }
        }
        
        // Parsing emergency contact is a bit trickier as it spans multiple lines in the format
        try {
            int contactIndex = payload.indexOf("📞 Emergency Contact:");
            if (contactIndex != -1) {
                String contactPart = payload.substring(contactIndex);
                String[] contactLines = contactPart.split("\n");
                if (contactLines.length >= 3) {
                    data.emergencyContactName = contactLines[1].trim();
                    data.emergencyContactPhone = contactLines[2].trim();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error parsing emergency contact", e);
        }
        
        return data;
    }

    public static String readAuthToken(Tag tag) {
        Ndef ndef = Ndef.get(tag);
        if (ndef == null) return null;

        try {
            ndef.connect();
            NdefMessage ndefMessage = ndef.getCachedNdefMessage();
            if (ndefMessage == null) {
                ndefMessage = ndef.getNdefMessage();
            }
            ndef.close();

            if (ndefMessage != null && ndefMessage.getRecords().length > 1) {
                // Assuming the second record contains the auth token
                return new String(ndefMessage.getRecords()[1].getPayload(), StandardCharsets.UTF_8);
            }
        } catch (TagLostException e) {
            Log.e(TAG, "Tag lost during auth token reading", e);
        } catch (IOException | FormatException e) {
            Log.e(TAG, "Error reading auth token", e);
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error reading auth token", e);
        }
        return null;
    }
}