package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;

import com.atomhudson.tapbeforeexplode.game.GameMode;

/**
 * Tracks and persists all game statistics across sessions.
 */
public class StatsManager {

    private static final String PREFS_NAME = "tap_before_explode_stats";

    // Keys
    private static final String TOTAL_GAMES = "total_games";
    private static final String TOTAL_WIRES_CUT = "total_wires_cut";
    private static final String TOTAL_SCORE = "total_score";
    private static final String LONGEST_STREAK = "longest_streak";
    private static final String BEST_ROUND = "best_round";
    private static final String HIGH_SCORE_CLASSIC = "high_score_classic";
    private static final String HIGH_SCORE_SPEED = "high_score_speed";
    private static final String HIGH_SCORE_SUDDEN = "high_score_sudden";
    private static final String HIGH_SCORE_DAILY = "high_score_daily";
    private static final String GAMES_CLASSIC = "games_classic";
    private static final String GAMES_SPEED = "games_speed";
    private static final String GAMES_SUDDEN = "games_sudden";
    private static final String GAMES_DAILY = "games_daily";

    private static StatsManager instance;
    private final SharedPreferences prefs;

    private StatsManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized StatsManager getInstance(Context context) {
        if (instance == null) {
            instance = new StatsManager(context);
        }
        return instance;
    }

    /**
     * Record results of a completed game.
     * Call this from GameOverActivity.
     */
    public void recordGameResult(int score, int round, int maxCombo, int wiresCut, GameMode mode) {
        SharedPreferences.Editor editor = prefs.edit();

        // Totals
        editor.putInt(TOTAL_GAMES, getTotalGames() + 1);
        editor.putInt(TOTAL_WIRES_CUT, getTotalWiresCut() + wiresCut);
        editor.putLong(TOTAL_SCORE, getTotalScore() + score);

        // Records
        if (maxCombo > getLongestStreak()) {
            editor.putInt(LONGEST_STREAK, maxCombo);
        }
        if (round > getBestRound()) {
            editor.putInt(BEST_ROUND, round);
        }

        // Per-mode stats
        String highScoreKey = getHighScoreKey(mode);
        String gamesKey = getGamesKey(mode);
        if (score > prefs.getInt(highScoreKey, 0)) {
            editor.putInt(highScoreKey, score);
        }
        editor.putInt(gamesKey, prefs.getInt(gamesKey, 0) + 1);

        editor.apply();
    }

    // ---- Getters ----

    public int getTotalGames() { return prefs.getInt(TOTAL_GAMES, 0); }
    public int getTotalWiresCut() { return prefs.getInt(TOTAL_WIRES_CUT, 0); }
    public long getTotalScore() { return prefs.getLong(TOTAL_SCORE, 0); }
    public int getLongestStreak() { return prefs.getInt(LONGEST_STREAK, 0); }
    public int getBestRound() { return prefs.getInt(BEST_ROUND, 0); }

    public int getHighScore(GameMode mode) {
        return prefs.getInt(getHighScoreKey(mode), 0);
    }

    public int getGamesPlayed(GameMode mode) {
        return prefs.getInt(getGamesKey(mode), 0);
    }

    public float getAverageScore() {
        int total = getTotalGames();
        if (total == 0) return 0;
        return (float) getTotalScore() / total;
    }

    public int getOverallHighScore() {
        return Math.max(
            Math.max(getHighScore(GameMode.CLASSIC), getHighScore(GameMode.SPEED_ROUND)),
            Math.max(getHighScore(GameMode.SUDDEN_DEATH), getHighScore(GameMode.DAILY_CHALLENGE))
        );
    }

    // ---- Reset ----

    public void resetAllStats() {
        prefs.edit().clear().apply();
    }

    // ---- Helpers ----

    private String getHighScoreKey(GameMode mode) {
        switch (mode) {
            case SPEED_ROUND: return HIGH_SCORE_SPEED;
            case SUDDEN_DEATH: return HIGH_SCORE_SUDDEN;
            case DAILY_CHALLENGE: return HIGH_SCORE_DAILY;
            default: return HIGH_SCORE_CLASSIC;
        }
    }

    private String getGamesKey(GameMode mode) {
        switch (mode) {
            case SPEED_ROUND: return GAMES_SPEED;
            case SUDDEN_DEATH: return GAMES_SUDDEN;
            case DAILY_CHALLENGE: return GAMES_DAILY;
            default: return GAMES_CLASSIC;
        }
    }
}
