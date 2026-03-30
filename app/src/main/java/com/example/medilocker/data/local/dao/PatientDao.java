package com.example.medilocker.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.medilocker.data.local.entity.Patient;

import java.util.List;

@Dao
public interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY name ASC")
    LiveData<List<Patient>> getAll();

    @Query("SELECT * FROM patients WHERE id = :id")
    LiveData<Patient> getById(String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Patient patient);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertAll(List<Patient> patients);

    @Update
    int update(Patient patient);

    @Query("DELETE FROM patients")
    void clear();

    @Query("SELECT * FROM patients WHERE isSynced = 0")
    List<Patient> getPendingSync();
}