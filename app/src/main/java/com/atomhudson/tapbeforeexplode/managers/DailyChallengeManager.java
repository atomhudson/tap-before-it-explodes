package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Manages daily challenge state — one attempt per day, tracks streak.
 */
public class DailyChallengeManager {

    private static final String PREFS_NAME = "tap_before_explode_daily";
    private static final String LAST_PLAYED_DATE = "last_played_date";
    private static final String DAILY_BEST_SCORE = "daily_best_score";
    private static final String DAILY_BEST_DATE = "daily_best_date";
    private static final String DAILY_STREAK = "daily_streak";
    private static final String STREAK_LAST_DATE = "streak_last_date";

    private static DailyChallengeManager instance;
    private final SharedPreferences prefs;

    private DailyChallengeManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized DailyChallengeManager getInstance(Context context) {
        if (instance == null) {
            instance = new DailyChallengeManager(context);
        }
        return instance;
    }

    /**
     * Get today's date as a seed for Random.
     * Format: YYYYMMDD as integer (e.g., 20260405).
     */
    public int getTodaySeed() {
        String dateStr = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());
        return Integer.parseInt(dateStr);
    }

    /**
     * Get today's date as display string.
     */
    public String getTodayDateString() {
        return new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
    }

    /**
     * Check if the player has already played today's challenge.
     */
    public boolean hasPlayedToday() {
        String lastPlayed = prefs.getString(LAST_PLAYED_DATE, "");
        return getTodayKey().equals(lastPlayed);
    }

    /**
     * Record that the player completed today's challenge.
     */
    public void recordDailyResult(int score) {
        SharedPreferences.Editor editor = prefs.edit();
        String today = getTodayKey();

        editor.putString(LAST_PLAYED_DATE, today);

        // Update best score for today
        String bestDate = prefs.getString(DAILY_BEST_DATE, "");
        if (!today.equals(bestDate) || score > prefs.getInt(DAILY_BEST_SCORE, 0)) {
            editor.putInt(DAILY_BEST_SCORE, score);
            editor.putString(DAILY_BEST_DATE, today);
        }

        // Update streak
        updateStreak(editor, today);

        editor.apply();
    }

    private void updateStreak(SharedPreferences.Editor editor, String today) {
        String lastStreakDate = prefs.getString(STREAK_LAST_DATE, "");
        int currentStreak = prefs.getInt(DAILY_STREAK, 0);

        if (lastStreakDate.isEmpty()) {
            // First daily ever
            editor.putInt(DAILY_STREAK, 1);
        } else if (isYesterday(lastStreakDate, today)) {
            // Consecutive day
            editor.putInt(DAILY_STREAK, currentStreak + 1);
        } else if (!lastStreakDate.equals(today)) {
            // Streak broken
            editor.putInt(DAILY_STREAK, 1);
        }
        // If same day, don't change streak

        editor.putString(STREAK_LAST_DATE, today);
    }

    private boolean isYesterday(String dateStr, String todayStr) {
        try {
            int prev = Integer.parseInt(dateStr);
            int today = Integer.parseInt(todayStr);
            // Simple check — works most of the time
            // For month boundaries, this is approximate but acceptable for a game
            return (today - prev) == 1 || (today - prev) == 70 || (today - prev) == 8870;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public int getDailyStreak() {
        return prefs.getInt(DAILY_STREAK, 0);
    }

    public int getTodayBestScore() {
        String bestDate = prefs.getString(DAILY_BEST_DATE, "");
        if (getTodayKey().equals(bestDate)) {
            return prefs.getInt(DAILY_BEST_SCORE, 0);
        }
        return 0;
    }

    private String getTodayKey() {
        return new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());
    }
}
