package com.simpleMap.hubertN.savedLogic;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SavedLocationDao {

    @Insert
    long insert(SavedLocationEntity location);

    @Delete
    void delete(List<SavedLocationEntity> locations);

    @Query("DELETE FROM saved_locations")
    void deleteAll();

    @Query("SELECT * FROM saved_locations ORDER BY title COLLATE NOCASE ASC, id DESC")
    LiveData<List<SavedLocationEntity>> observeAll();
}