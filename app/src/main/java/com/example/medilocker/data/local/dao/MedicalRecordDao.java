package com.example.medilocker.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.medilocker.data.local.entity.MedicalRecord;

import java.util.List;

@Dao
public interface MedicalRecordDao {
    @Query("SELECT * FROM medical_records WHERE isSharedWithMe = 0 ORDER BY createdAt DESC")
    LiveData<List<MedicalRecord>> getAll();

    @Query("SELECT * FROM medical_records WHERE isSharedWithMe = 1 ORDER BY createdAt DESC")
    LiveData<List<MedicalRecord>> getSharedWithMe();

    @Query("SELECT * FROM medical_records WHERE patientId = :patientId ORDER BY createdAt DESC")
    LiveData<List<MedicalRecord>> getByPatient(String patientId);

    @Query("SELECT * FROM medical_records WHERE id = :recordId")
    LiveData<MedicalRecord> getById(String recordId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(MedicalRecord record);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<MedicalRecord> records);

    @Update
    int update(MedicalRecord record);

    @Query("SELECT * FROM medical_records WHERE isSharedWithMe = 0 AND (recordType LIKE '%' || :query || '%' OR diagnosis LIKE '%' || :query || '%' OR treatment LIKE '%' || :query || '%') ORDER BY createdAt DESC")
    LiveData<List<MedicalRecord>> search(String query);

    @Query("SELECT * FROM medical_records WHERE isSharedWithMe = 1 AND (recordType LIKE '%' || :query || '%' OR diagnosis LIKE '%' || :query || '%' OR treatment LIKE '%' || :query || '%') ORDER BY createdAt DESC")
    LiveData<List<MedicalRecord>> searchShared(String query);

    @Query("DELETE FROM medical_records WHERE id = :recordId")
    void deleteById(String recordId);

    @Query("SELECT * FROM medical_records WHERE isSynced = 0 AND isSharedWithMe = 0")
    List<MedicalRecord> getPendingSync();

    @Query("DELETE FROM medical_records WHERE isSharedWithMe = 0")
    void deleteAllOwnRecords();

    @Query("DELETE FROM medical_records WHERE isSharedWithMe = 1")
    void deleteAllSharedRecords();
}