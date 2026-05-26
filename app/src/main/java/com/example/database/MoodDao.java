package com.example.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface MoodDao {
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    LiveData<List<MoodEntry>> getAllMoodEntriesLiveData();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMoodEntry(MoodEntry entry);

    @Query("DELETE FROM mood_entries WHERE id = :id")
    void deleteMoodEntryById(int id);

    @Query("DELETE FROM mood_entries")
    void clearAll();
}
