package com.example.database;

import java.util.List;
import androidx.lifecycle.LiveData;

public class MoodRepository {
    private final MoodDao moodDao;
    private final UserDao userDao;
    private final LiveData<List<MoodEntry>> allMoodEntriesLiveData;

    public MoodRepository(MoodDao moodDao, UserDao userDao) {
        this.moodDao = moodDao;
        this.userDao = userDao;
        this.allMoodEntriesLiveData = moodDao.getAllMoodEntriesLiveData();
    }

    public LiveData<List<MoodEntry>> getAllMoodEntriesLiveData() {
        return allMoodEntriesLiveData;
    }

    public void insert(MoodEntry entry) {
        moodDao.insertMoodEntry(entry);
    }

    public void deleteById(int id) {
        moodDao.deleteMoodEntryById(id);
    }

    public void clearAll() {
        moodDao.clearAll();
        userDao.deleteAll();
    }

    // User operations
    public void registerUser(User user) {
        userDao.insert(user);
    }

    public User login(String firstName, String password) {
        return userDao.login(firstName, password);
    }

    public User getUser() {
        return userDao.getUser();
    }
}
