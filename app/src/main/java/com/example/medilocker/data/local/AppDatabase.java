package com.example.medilocker.data.local;

import android.content.Context;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.example.medilocker.data.local.dao.MedicalRecordDao;
import com.example.medilocker.data.local.dao.PatientDao;
import com.example.medilocker.data.local.dao.PhotoDao;
import com.example.medilocker.data.local.entity.MedicalRecord;
import com.example.medilocker.data.local.entity.Patient;
import com.example.medilocker.data.local.entity.Photo;

@Database(
        entities = {Patient.class, MedicalRecord.class, Photo.class},
        version = 7,
        exportSchema = false
)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {

    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    private static volatile AppDatabase INSTANCE;

    public abstract PatientDao patientDao();

    public abstract MedicalRecordDao medicalRecordDao();

    public abstract PhotoDao photoDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "medilocker.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}