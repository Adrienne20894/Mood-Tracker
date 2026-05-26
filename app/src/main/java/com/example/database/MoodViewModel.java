package com.example.database;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MoodViewModel extends AndroidViewModel {
    private final AppDatabase database;
    private final MoodRepository repository;
    private final SharedPreferences prefs;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    // App Navigation state
    private final MutableLiveData<AppScreen> currentScreen = new MutableLiveData<>(AppScreen.WELCOME);
    private final MutableLiveData<MainTab> currentTab = new MutableLiveData<>(MainTab.HOME);

    // User Profile state
    private final MutableLiveData<String> fullName = new MutableLiveData<>("");
    private final MutableLiveData<String> lastName = new MutableLiveData<>("");
    private final MutableLiveData<String> password = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isLoggedIn = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isOnboarded = new MutableLiveData<>(false);

    // New entry input state
    private final MutableLiveData<String> selectedMood = new MutableLiveData<>("Happy");
    private final MutableLiveData<String> journalNote = new MutableLiveData<>("");

    // Notification Dialog state
    private final MutableLiveData<Boolean> showMotivationalDialog = new MutableLiveData<>(false);
    private final MutableLiveData<String> motivationalMessage = new MutableLiveData<>("");
    private final MutableLiveData<String> dialogMoodType = new MutableLiveData<>("Happy");

    // Simple walkthrough tour state
    private final MutableLiveData<Boolean> showTourDialog = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> tourStep = new MutableLiveData<>(1);

    // LiveData for entries
    private final LiveData<List<MoodEntry>> allEntriesLiveData;

    public MoodViewModel(Application application) {
        super(application);
        database = AppDatabase.getDatabase(application);
        repository = new MoodRepository(database.moodDao(), database.userDao());
        prefs = application.getSharedPreferences("mood_tracker_prefs", Context.MODE_PRIVATE);
        allEntriesLiveData = repository.getAllMoodEntriesLiveData();

        // Load initial profile & onboarding status
        isOnboarded.setValue(prefs.getBoolean("onboarded", false));
        
        executorService.execute(() -> {
            User user = repository.getUser();
            if (user != null) {
                fullName.postValue(user.getFirstName());
                lastName.postValue(user.getLastName());
                password.postValue(user.getPassword());
                
                boolean loggedIn = prefs.getBoolean("logged_in", false);
                isLoggedIn.postValue(loggedIn);

                if (loggedIn) {
                    currentScreen.postValue(AppScreen.MAIN_APP);
                } else {
                    currentScreen.postValue(AppScreen.LOGIN);
                }
            } else {
                currentScreen.postValue(AppScreen.WELCOME);
            }
        });
    }

    public LiveData<List<MoodEntry>> getAllEntriesLiveData() {
        return allEntriesLiveData;
    }

    // Getters for LiveData
    public LiveData<AppScreen> getCurrentScreen() { return currentScreen; }
    public LiveData<MainTab> getCurrentTab() { return currentTab; }
    public LiveData<String> getFullName() { return fullName; }
    public LiveData<String> getLastName() { return lastName; }
    public LiveData<String> getPassword() { return password; }
    public LiveData<Boolean> getIsLoggedIn() { return isLoggedIn; }
    public LiveData<Boolean> getIsOnboarded() { return isOnboarded; }
    public LiveData<String> getSelectedMood() { return selectedMood; }
    public LiveData<String> getJournalNote() { return journalNote; }
    public LiveData<Boolean> getShowMotivationalDialog() { return showMotivationalDialog; }
    public LiveData<String> getMotivationalMessage() { return motivationalMessage; }
    public LiveData<String> getDialogMoodType() { return dialogMoodType; }
    public LiveData<Boolean> getShowTourDialog() { return showTourDialog; }
    public LiveData<Integer> getTourStep() { return tourStep; }

    // Setters / Updates
    public void setJournalNote(String note) {
        journalNote.setValue(note);
    }

    public void navigateToScreen(AppScreen screen) {
        currentScreen.setValue(screen);
    }

    public void selectTab(MainTab tab) {
        currentTab.setValue(tab);
    }

    public void updateSelectedMood(String mood) {
        selectedMood.setValue(mood);
    }

    public void registerProfile(String first, String last, String pass) {
        executorService.execute(() -> {
            User newUser = new User(first, last, pass);
            repository.registerUser(newUser);
            
            fullName.postValue(first);
            lastName.postValue(last);
            password.postValue(pass);
            isLoggedIn.postValue(true);

            prefs.edit()
                    .putBoolean("logged_in", true)
                    .apply();

            currentScreen.postValue(AppScreen.MAIN_APP);
        });
    }

    public void login(String first, String pass) {
        executorService.execute(() -> {
            User user = repository.login(first, pass);
            if (user != null) {
                fullName.postValue(user.getFirstName());
                lastName.postValue(user.getLastName());
                password.postValue(user.getPassword());
                isLoggedIn.postValue(true);

                prefs.edit()
                        .putBoolean("logged_in", true)
                        .apply();

                currentScreen.postValue(AppScreen.MAIN_APP);
            } else {
                // Login failed - the activity should probably show a toast
            }
        });
    }

    public void completeOnboarding() {
        isOnboarded.setValue(true);
        prefs.edit().putBoolean("onboarded", true).apply();

        executorService.execute(() -> {
            User user = repository.getUser();
            if (user != null) {
                currentScreen.postValue(AppScreen.LOGIN);
            } else {
                currentScreen.postValue(AppScreen.SIGNUP);
            }
        });
    }

    public void logout() {
        isLoggedIn.setValue(false);
        prefs.edit().putBoolean("logged_in", false).apply();
        currentScreen.setValue(AppScreen.LOGIN);
    }

    public void resetApp() {
        executorService.execute(() -> {
            repository.clearAll();
            prefs.edit().clear().apply();

            fullName.postValue("");
            lastName.postValue("");
            password.postValue("");
            isLoggedIn.postValue(false);
            isOnboarded.postValue(false);
            selectedMood.postValue("Happy");
            journalNote.postValue("");
            currentTab.postValue(MainTab.HOME);
            currentScreen.postValue(AppScreen.WELCOME);
        });
    }

    public void logMood() {
        final String currentMood = selectedMood.getValue();
        final String currentNote = (journalNote.getValue() == null || journalNote.getValue().trim().isEmpty()) 
                ? "Feeling hopeful." : journalNote.getValue();

        executorService.execute(() -> {
            MoodEntry entry = new MoodEntry(0, currentMood, currentNote, System.currentTimeMillis());
            repository.insert(entry);

            dialogMoodType.postValue(currentMood);
            motivationalMessage.postValue(getMotivationalMessageForMood(currentMood));
            showMotivationalDialog.postValue(true);

            selectedMood.postValue("Happy");
            journalNote.postValue("");
        });
    }

    public void deleteEntry(int id) {
        executorService.execute(() -> repository.deleteById(id));
    }

    public void dismissMotivationalDialog() {
        showMotivationalDialog.setValue(false);
    }

    private String getMotivationalMessageForMood(String mood) {
        if (mood == null) return "You are doing great. Keep tracking your emotions to know yourself better.";
        switch (mood) {
            case "Happy":
                return "Keep spreading positivity! Your smile is contagious.";
            case "Stressed":
                return "Take a deep breath. Slow down. You are stronger than you think.";
            case "Tired":
                return "Rest is productive too. Don't forget to recharge your batteries today.";
            case "Sad":
                return "It's completely okay not to be okay. Take it one gentle step at a time.";
            case "Excited":
                return "Fantastic! Direct this amazing creative energy into something you love today.";
            case "Calm":
                return "Embrace this peace and clarity. Let it steady your mind for the path ahead.";
            default:
                return "You are doing great. Keep tracking your emotions to know yourself better.";
        }
    }

    public void startTour() {
        showTourDialog.setValue(true);
        tourStep.setValue(1);
    }

    public void nextTourStep() {
        Integer step = tourStep.getValue();
        if (step != null && step < 3) {
            tourStep.setValue(step + 1);
        } else {
            showTourDialog.setValue(false);
            completeOnboarding();
        }
    }

    public void skipTour() {
        showTourDialog.setValue(false);
        completeOnboarding();
    }
}
