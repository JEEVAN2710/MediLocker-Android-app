package com.example.medilocker.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.medilocker.data.local.entity.Photo;

import java.util.List;

@Dao
public interface PhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Photo photo);

    @Query("SELECT * FROM photos ORDER BY id DESC")
    List<Photo> listAll();

    @Query("UPDATE photos SET isSynced = :synced WHERE id = :id")
    void setSynced(int id, boolean synced);
}