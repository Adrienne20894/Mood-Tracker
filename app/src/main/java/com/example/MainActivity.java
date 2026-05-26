package com.example;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.database.AppScreen;
import com.example.database.MainTab;
import com.example.database.MoodEntry;
import com.example.database.MoodViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import androidx.appcompat.widget.SwitchCompat;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private MoodViewModel viewModel;

    // Screens / Includes
    private View layoutWelcome;
    private View layoutSignup;
    private View layoutLogin;
    private View layoutDashboard;

    // Overlays
    private View dialogBackdropShade;
    private MaterialCardView dialogTourOverlay;
    private MaterialCardView dialogMotivationalOverlay;

    // Welcome Section
    private TextView welcomeTitle;
    private MaterialButton takeTourButton;
    private Button skipTourButton;

    // Signup Section
    private EditText signupFirstName;
    private EditText signupLastName;
    private EditText signupPassword;
    private MaterialButton signupSubmitButton;
    private Button goToLoginLink;

    // Login Section
    private EditText loginFirstName;
    private EditText loginPassword;
    private MaterialButton loginSubmitButton;
    private Button goToSignupLink;

    // Dashboard Base & Bottom Bar
    private BottomNavigationView bottomNavigation;

    // Tabs inside Dashboard
    private ScrollView tabHomeScroll;
    private View tabHome; // Container pointer
    private View tabLog;
    private View tabStats;
    private View tabProfile;

    // Home Tab
    private TextView homeDateText;
    private TextView homeGreetingText;
    private TextView homeLogsCompletionText;
    private LinearProgressIndicator homeEnergyProgress;

    private MaterialCardView moodBtnHappy;
    private MaterialCardView moodBtnStressed;
    private MaterialCardView moodBtnTired;
    private MaterialCardView moodBtnSad;
    private MaterialCardView moodBtnExcited;
    private MaterialCardView moodBtnCalm;

    private EditText journalInput;
    private MaterialButton btnLogMood;

    // Log Tab
    private TextView logEmptyStateText;
    private LinearLayout logItemContainer;

    // Stats Tab
    private TextView statsLogsCountBadge;
    private TextView statHappyCount;
    private TextView statSadCount;
    private TextView statCalmCount;
    private TextView statStressedCount;
    private TextView statExcitedCount;
    private TextView statTiredCount;

    private LinearProgressIndicator progressStatHappy;
    private LinearProgressIndicator progressStatSad;
    private LinearProgressIndicator progressStatCalm;
    private LinearProgressIndicator progressStatStressed;
    private LinearProgressIndicator progressStatExcited;
    private LinearProgressIndicator progressStatTired;

    // Profile Tab
    private TextView profileAvatarLetter;
    private TextView profileFullName;
    private View btnRerunTour;
    private View btnLogout;

    // Overlay Elements
    private TextView tourStepIndicator;
    private TextView btnTourSkip;
    private TextView tourTitleText;
    private TextView tourDescriptionText;
    private MaterialButton btnTourNext;

    private TextView motivationMoodIcon;
    private TextView motivationMoodText;
    private MaterialButton btnDismissMotivation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(MoodViewModel.class);

        initViews();
        setupWelcomeListeners();
        setupSignupListeners();
        setupLoginListeners();
        setupDashboardListeners();
        setupOverlayListeners();
        observeViewModelStates();
    }

    private void initViews() {
        // Screens
        layoutWelcome = findViewById(R.id.layout_welcome_include);
        layoutSignup = findViewById(R.id.layout_signup_include);
        layoutLogin = findViewById(R.id.layout_login_include);
        layoutDashboard = findViewById(R.id.layout_dashboard_include);

        // Backdrop Shading
        dialogBackdropShade = findViewById(R.id.dialog_backdrop_shade);

        // Overlay dialogs
        dialogTourOverlay = findViewById(R.id.dialog_tour_overlay);
        dialogMotivationalOverlay = findViewById(R.id.dialog_motivational_overlay);

        // WELCOME
        welcomeTitle = layoutWelcome.findViewById(R.id.welcome_title);
        takeTourButton = layoutWelcome.findViewById(R.id.take_tour_button);
        skipTourButton = layoutWelcome.findViewById(R.id.skip_tour_button);

        // SIGNUP
        signupFirstName = layoutSignup.findViewById(R.id.signup_first_name_input);
        signupLastName = layoutSignup.findViewById(R.id.signup_last_name_input);
        signupPassword = layoutSignup.findViewById(R.id.signup_password_input);
        signupSubmitButton = layoutSignup.findViewById(R.id.signup_submit_button);
        goToLoginLink = layoutSignup.findViewById(R.id.login_biometrics_link);

        // LOGIN
        loginFirstName = layoutLogin.findViewById(R.id.login_first_name_input);
        loginPassword = layoutLogin.findViewById(R.id.login_password_input);
        loginSubmitButton = layoutLogin.findViewById(R.id.login_submit_button);
        goToSignupLink = layoutLogin.findViewById(R.id.go_to_signup_link);

        // DASHBOARD
        bottomNavigation = layoutDashboard.findViewById(R.id.bottom_navigation);
        tabHome = layoutDashboard.findViewById(R.id.tab_home);
        tabHomeScroll = layoutDashboard.findViewById(R.id.tab_home);
        tabLog = layoutDashboard.findViewById(R.id.tab_log);
        tabStats = layoutDashboard.findViewById(R.id.tab_stats);
        tabProfile = layoutDashboard.findViewById(R.id.tab_profile);

        // HOME TAB SUB-VIEWS
        homeDateText = tabHome.findViewById(R.id.home_date_text);
        homeGreetingText = tabHome.findViewById(R.id.home_greeting_text);
        homeLogsCompletionText = tabHome.findViewById(R.id.home_logs_completion_text);
        homeEnergyProgress = tabHome.findViewById(R.id.home_energy_progress);

        moodBtnHappy = tabHome.findViewById(R.id.mood_btn_happy);
        moodBtnStressed = tabHome.findViewById(R.id.mood_btn_stressed);
        moodBtnTired = tabHome.findViewById(R.id.mood_btn_tired);
        moodBtnSad = tabHome.findViewById(R.id.mood_btn_sad);
        moodBtnExcited = tabHome.findViewById(R.id.mood_btn_excited);
        moodBtnCalm = tabHome.findViewById(R.id.mood_btn_calm);

        journalInput = tabHome.findViewById(R.id.journal_input);
        btnLogMood = tabHome.findViewById(R.id.btn_log_mood);

        // LOG TAB SUB-VIEWS
        logEmptyStateText = tabLog.findViewById(R.id.log_empty_state_text);
        logItemContainer = tabLog.findViewById(R.id.log_item_container);

        // STATS TAB SUB-VIEWS
        statsLogsCountBadge = tabStats.findViewById(R.id.stats_logs_count_badge);
        statHappyCount = tabStats.findViewById(R.id.stat_happy_count);
        statSadCount = tabStats.findViewById(R.id.stat_sad_count);
        statCalmCount = tabStats.findViewById(R.id.stat_calm_count);
        statStressedCount = tabStats.findViewById(R.id.stat_stressed_count);
        statExcitedCount = tabStats.findViewById(R.id.stat_excited_count);
        statTiredCount = tabStats.findViewById(R.id.stat_tired_count);

        progressStatHappy = tabStats.findViewById(R.id.progress_stat_happy);
        progressStatSad = tabStats.findViewById(R.id.progress_stat_sad);
        progressStatCalm = tabStats.findViewById(R.id.progress_stat_calm);
        progressStatStressed = tabStats.findViewById(R.id.progress_stat_stressed);
        progressStatExcited = tabStats.findViewById(R.id.progress_stat_excited);
        progressStatTired = tabStats.findViewById(R.id.progress_stat_tired);

        // PROFILE TAB SUB-VIEWS
        profileAvatarLetter = tabProfile.findViewById(R.id.profile_avatar_letter);
        profileFullName = tabProfile.findViewById(R.id.profile_full_name);
        btnRerunTour = tabProfile.findViewById(R.id.btn_rerun_tour);
        btnLogout = tabProfile.findViewById(R.id.btn_logout);

        // TOUR DIALOG SUB-VIEWS
        tourStepIndicator = dialogTourOverlay.findViewById(R.id.tour_step_indicator);
        btnTourSkip = dialogTourOverlay.findViewById(R.id.btn_tour_skip);
        tourTitleText = dialogTourOverlay.findViewById(R.id.tour_title_text);
        tourDescriptionText = dialogTourOverlay.findViewById(R.id.tour_description_text);
        btnTourNext = dialogTourOverlay.findViewById(R.id.btn_tour_next);

        // MOTIVATIONAL OVERLAY SUB-VIEWS
        motivationMoodIcon = dialogMotivationalOverlay.findViewById(R.id.motivation_mood_icon);
        motivationMoodText = dialogMotivationalOverlay.findViewById(R.id.motivation_mood_text);
        btnDismissMotivation = dialogMotivationalOverlay.findViewById(R.id.btn_dismiss_motivation);

        // Set static Date on dashboard tab home
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMM dd", Locale.US);
        homeDateText.setText(sdf.format(new Date()).toUpperCase());
    }

    private void setupWelcomeListeners() {
        takeTourButton.setOnClickListener(v -> viewModel.startTour());
        skipTourButton.setOnClickListener(v -> viewModel.completeOnboarding());
    }

    private void setupSignupListeners() {
        goToLoginLink.setOnClickListener(v -> {
            viewModel.navigateToScreen(AppScreen.LOGIN);
        });

        signupSubmitButton.setOnClickListener(v -> {
            String first = signupFirstName.getText().toString().trim();
            String last = signupLastName.getText().toString().trim();
            String pass = signupPassword.getText().toString().trim();

            if (first.isEmpty() || last.isEmpty() || pass.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please fill all fields to sign up", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.registerProfile(first, last, pass);
                Toast.makeText(MainActivity.this, "Profile Registered Successfully!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupLoginListeners() {
        goToSignupLink.setOnClickListener(v -> {
            viewModel.navigateToScreen(AppScreen.SIGNUP);
        });

        loginSubmitButton.setOnClickListener(v -> {
            String first = loginFirstName.getText().toString().trim();
            String pass = loginPassword.getText().toString().trim();

            if (first.isEmpty() || pass.isEmpty()) {
                Toast.makeText(MainActivity.this, "Please enter first name and password to login", Toast.LENGTH_SHORT).show();
            } else {
                viewModel.login(first, pass);
            }
        });
    }

    private void setupDashboardListeners() {
        // BottomNavigationView
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                viewModel.selectTab(MainTab.HOME);
            } else if (id == R.id.nav_log) {
                viewModel.selectTab(MainTab.LOG);
            } else if (id == R.id.nav_stats) {
                viewModel.selectTab(MainTab.STATS);
            } else if (id == R.id.nav_profile) {
                viewModel.selectTab(MainTab.PROFILE);
            }
            return true;
        });

        // Click on 6 core moods
        moodBtnHappy.setOnClickListener(v -> viewModel.updateSelectedMood("Happy"));
        moodBtnStressed.setOnClickListener(v -> viewModel.updateSelectedMood("Stressed"));
        moodBtnTired.setOnClickListener(v -> viewModel.updateSelectedMood("Tired"));
        moodBtnSad.setOnClickListener(v -> viewModel.updateSelectedMood("Sad"));
        moodBtnExcited.setOnClickListener(v -> viewModel.updateSelectedMood("Excited"));
        moodBtnCalm.setOnClickListener(v -> viewModel.updateSelectedMood("Calm"));

        // Logging a mood
        btnLogMood.setOnClickListener(v -> {
            String customNote = journalInput.getText().toString().trim();
            viewModel.setJournalNote(customNote);
            viewModel.logMood();
            journalInput.setText(""); // Reset notes text
        });

        btnRerunTour.setOnClickListener(v -> viewModel.startTour());

        btnLogout.setOnClickListener(v -> viewModel.logout());
    }

    private void setupOverlayListeners() {
        btnTourNext.setOnClickListener(v -> viewModel.nextTourStep());
        btnTourSkip.setOnClickListener(v -> viewModel.skipTour());
        btnDismissMotivation.setOnClickListener(v -> viewModel.dismissMotivationalDialog());
    }

    private void observeViewModelStates() {
        // Observers for screen changes
        viewModel.getCurrentScreen().observe(this, screen -> {
            layoutWelcome.setVisibility(screen == AppScreen.WELCOME ? View.VISIBLE : View.GONE);
            layoutSignup.setVisibility(screen == AppScreen.SIGNUP ? View.VISIBLE : View.GONE);
            layoutLogin.setVisibility(screen == AppScreen.LOGIN ? View.VISIBLE : View.GONE);
            layoutDashboard.setVisibility(screen == AppScreen.MAIN_APP ? View.VISIBLE : View.GONE);
        });

        // Observers for tab changes
        viewModel.getCurrentTab().observe(this, tab -> {
            tabHome.setVisibility(tab == MainTab.HOME ? View.VISIBLE : View.GONE);
            tabLog.setVisibility(tab == MainTab.LOG ? View.VISIBLE : View.GONE);
            tabStats.setVisibility(tab == MainTab.STATS ? View.VISIBLE : View.GONE);
            tabProfile.setVisibility(tab == MainTab.PROFILE ? View.VISIBLE : View.GONE);

            // Sync BottomNavigationView selection indicator visually
            int menuId = R.id.nav_home;
            if (tab == MainTab.LOG) menuId = R.id.nav_log;
            else if (tab == MainTab.STATS) menuId = R.id.nav_stats;
            else if (tab == MainTab.PROFILE) menuId = R.id.nav_profile;

            if (bottomNavigation.getSelectedItemId() != menuId) {
                bottomNavigation.setSelectedItemId(menuId);
            }
        });

        // Selected mood highlight in grid
        viewModel.getSelectedMood().observe(this, this::updateSelectedMoodBorder);

        // Observe profile details
        viewModel.getFullName().observe(this, firstName -> {
            String displayFirst = (firstName == null || firstName.trim().isEmpty()) ? "User" : firstName;
            welcomeTitle.setText("Welcome!");
            homeGreetingText.setText("Hello, " + displayFirst + "!");
            
            String lastName = viewModel.getLastName().getValue();
            String displayLast = (lastName == null || lastName.trim().isEmpty()) ? "" : lastName;
            profileFullName.setText(displayFirst + " " + displayLast);
            profileAvatarLetter.setText(displayFirst.substring(0, 1).toUpperCase());
        });

        viewModel.getLastName().observe(this, last -> {
            String displayFirst = viewModel.getFullName().getValue();
            if (displayFirst == null || displayFirst.trim().isEmpty()) displayFirst = "User";
            String displayLast = (last == null || last.trim().isEmpty()) ? "" : last;
            profileFullName.setText(displayFirst + " " + displayLast);
        });

        // 1. TOUR OBSERVERS
        viewModel.getShowTourDialog().observe(this, show -> {
            dialogBackdropShade.setVisibility(show ? View.VISIBLE : View.GONE);
            dialogTourOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        });

        viewModel.getTourStep().observe(this, step -> {
            if (step == null) return;
            tourStepIndicator.setText("App Tour (" + step + "/3)");
            if (step == 3) {
                btnTourNext.setText("Finish Guide");
            } else {
                btnTourNext.setText("Next Tip");
            }

            switch (step) {
                case 1:
                    tourTitleText.setText("Track Your Feelings");
                    tourDescriptionText.setText("Tap on any of the 6 core daily mood states on your home dashboard to record how you're feeling.");
                    break;
                case 2:
                    tourTitleText.setText("Explore Visual Stats");
                    tourDescriptionText.setText("Visit the 'Stats' tab to monitor your mindfulness progress and mood distribution charts over time.");
                    break;
                case 3:
                    tourTitleText.setText("Review Historical Logs");
                    tourDescriptionText.setText("Browse the 'Log' tab to read your historical reflections diary and clean up past notes.");
                    break;
            }
        });

        // 3. MOTIVATIONAL DIALOG OBSERVERS
        viewModel.getShowMotivationalDialog().observe(this, show -> {
            dialogBackdropShade.setVisibility(show ? View.VISIBLE : View.GONE);
            dialogMotivationalOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        });

        viewModel.getDialogMoodType().observe(this, mood -> {
            if (mood == null) return;
            motivationMoodIcon.setText(getEmojiForMood(mood));
        });

        viewModel.getMotivationalMessage().observe(this, msg -> {
            if (msg == null) return;
            motivationMoodText.setText(msg);
        });

        // Observe mood entries table to dynamically populate Log lists & Analytics progress bars!
        viewModel.getAllEntriesLiveData().observe(this, this::renderHistoricalLogsAndAnalytics);
    }

    private void updateSelectedMoodBorder(String selectedMood) {
        if (selectedMood == null) return;

        // Reset all stroke parameters
        resetMoodButtonStroke(moodBtnHappy);
        resetMoodButtonStroke(moodBtnStressed);
        resetMoodButtonStroke(moodBtnTired);
        resetMoodButtonStroke(moodBtnSad);
        resetMoodButtonStroke(moodBtnExcited);
        resetMoodButtonStroke(moodBtnCalm);

        // Apply visual premium selection indicator bounds to active card
        switch (selectedMood) {
            case "Happy":
                selectMoodButton(moodBtnHappy);
                break;
            case "Stressed":
                selectMoodButton(moodBtnStressed);
                break;
            case "Tired":
                selectMoodButton(moodBtnTired);
                break;
            case "Sad":
                selectMoodButton(moodBtnSad);
                break;
            case "Excited":
                selectMoodButton(moodBtnExcited);
                break;
            case "Calm":
                selectMoodButton(moodBtnCalm);
                break;
        }
    }

    private void resetMoodButtonStroke(MaterialCardView card) {
        card.setStrokeColor(getResources().getColor(R.color.border_gray));
        card.setStrokeWidth(1);
    }

    private void selectMoodButton(MaterialCardView card) {
        card.setStrokeColor(getResources().getColor(R.color.primary_purple));
        card.setStrokeWidth(6);
    }

    private void renderHistoricalLogsAndAnalytics(List<MoodEntry> entries) {
        if (entries == null) return;

        // =====================================
        // HOME TAB COMPLETE UPDATES
        // =====================================
        // Logs count today
        long todayLogsCount = 0;
        long midnight = getStartOfTodayTimestamp();
        for (MoodEntry entry : entries) {
            if (entry.getTimestamp() >= midnight) {
                todayLogsCount++;
            }
        }
        homeLogsCompletionText.setText(todayLogsCount + " of 3 logs completed today");
        int progress = (int) Math.min(todayLogsCount * 33, 100);
        homeEnergyProgress.setProgress(progress);

        // =====================================
        // LOGS TAB RE-RENDERING
        // =====================================
        logItemContainer.removeAllViews();
        if (entries.isEmpty()) {
            logEmptyStateText.setVisibility(View.VISIBLE);
        } else {
            logEmptyStateText.setVisibility(View.GONE);
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd", Locale.US);

            for (MoodEntry entry : entries) {
                View itemView = getLayoutInflater().inflate(R.layout.item_log_entry, logItemContainer, false);

                TextView emojiText = itemView.findViewById(R.id.item_emoji_text);
                TextView moodNameText = itemView.findViewById(R.id.item_mood_name);
                TextView timeText = itemView.findViewById(R.id.item_time_text);
                TextView noteText = itemView.findViewById(R.id.item_note_text);
                View badgeCard = itemView.findViewById(R.id.item_mood_badge);
                ImageView deleteBtn = itemView.findViewById(R.id.item_btn_delete);

                emojiText.setText(getEmojiForMood(entry.getMood()));
                moodNameText.setText(entry.getMood());

                String formattedTime = timeFormat.format(new Date(entry.getTimestamp())) + " (" + dateFormat.format(new Date(entry.getTimestamp())) + ")";
                timeText.setText(formattedTime);
                noteText.setText(entry.getNote());

                deleteBtn.setOnClickListener(v -> {
                    viewModel.deleteEntry(entry.getId());
                    Toast.makeText(MainActivity.this, "Reflective diary log deleted", Toast.LENGTH_SHORT).show();
                });

                logItemContainer.addView(itemView);
            }
        }

        // =====================================
        // STATS TAB ANALYTICS RENDERING
        // =====================================
        int total = entries.size();
        statsLogsCountBadge.setText("Total Tracks Logs: " + total);

        int happy = 0, sad = 0, calm = 0, stressed = 0, excited = 0, tired = 0;
        for (MoodEntry entry : entries) {
            switch (entry.getMood()) {
                case "Happy": happy++; break;
                case "Sad": sad++; break;
                case "Calm": calm++; break;
                case "Stressed": stressed++; break;
                case "Excited": excited++; break;
                case "Tired": tired++; break;
            }
        }

        statHappyCount.setText(happy + " times");
        statSadCount.setText(sad + " times");
        statCalmCount.setText(calm + " times");
        statStressedCount.setText(stressed + " times");
        statExcitedCount.setText(excited + " times");
        statTiredCount.setText(tired + " times");

        progressStatHappy.setProgress(total > 0 ? (happy * 100 / total) : 0);
        progressStatSad.setProgress(total > 0 ? (sad * 100 / total) : 0);
        progressStatCalm.setProgress(total > 0 ? (calm * 100 / total) : 0);
        progressStatStressed.setProgress(total > 0 ? (stressed * 100 / total) : 0);
        progressStatExcited.setProgress(total > 0 ? (excited * 100 / total) : 0);
        progressStatTired.setProgress(total > 0 ? (tired * 100 / total) : 0);
    }

    private long getStartOfTodayTimestamp() {
        android.util.Log.d("MainActivity", "Computing today logs tracker window");
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private String getEmojiForMood(String mood) {
        if (mood == null) return "😊";
        switch (mood) {
            case "Happy": return "😊";
            case "Stressed": return "😰";
            case "Tired": return "🥱";
            case "Sad": return "😢";
            case "Excited": return "🤩";
            case "Calm": return "🧘";
            default: return "😊";
        }
    }
}
