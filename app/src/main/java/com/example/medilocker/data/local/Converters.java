package com.example.medilocker.data.local;

import androidx.room.TypeConverter;
import com.example.medilocker.data.local.entity.MedicalRecord;
import com.example.medilocker.data.local.entity.PatientInfo;
import com.example.medilocker.data.local.entity.RecordFile;
import com.example.medilocker.data.local.entity.UserInfo;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

public class Converters {
    @TypeConverter
    public static List<RecordFile> fromString(String value) {
        Type listType = new TypeToken<List<RecordFile>>() {}.getType();
        return new Gson().fromJson(value, listType);
    }

    @TypeConverter
    public static String fromList(List<RecordFile> list) {
        Gson gson = new Gson();
        return gson.toJson(list);
    }

    @TypeConverter
    public static PatientInfo patientFromString(String value) {
        return new Gson().fromJson(value, PatientInfo.class);
    }

    @TypeConverter
    public static String fromPatient(PatientInfo patient) {
        return new Gson().toJson(patient);
    }

    @TypeConverter
    public static UserInfo userFromString(String value) {
        return new Gson().fromJson(value, UserInfo.class);
    }

    @TypeConverter
    public static String fromUser(UserInfo user) {
        return new Gson().toJson(user);
    }

    @TypeConverter
    public static List<String> stringListFromString(String value) {
        Type listType = new TypeToken<List<String>>() {}.getType();
        return new Gson().fromJson(value, listType);
    }

    @TypeConverter
    public static String fromStringList(List<String> list) {
        return new Gson().toJson(list);
    }
}
