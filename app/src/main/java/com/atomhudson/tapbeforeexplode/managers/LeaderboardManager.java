package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Local top-10 leaderboard, stored as JSON in SharedPreferences.
 */
public class LeaderboardManager {

    private static final String PREFS_NAME = "tap_before_explode_leaderboard";
    private static final String LEADERBOARD_KEY = "leaderboard_data";
    private static final int MAX_ENTRIES = 10;

    private static LeaderboardManager instance;
    private final SharedPreferences prefs;

    private LeaderboardManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized LeaderboardManager getInstance(Context context) {
        if (instance == null) {
            instance = new LeaderboardManager(context);
        }
        return instance;
    }

    /**
     * Check if a score qualifies for the leaderboard.
     */
    public boolean qualifiesForLeaderboard(int score) {
        List<LeaderboardEntry> entries = getEntries();
        if (entries.size() < MAX_ENTRIES) return true;
        return score > entries.get(entries.size() - 1).score;
    }

    /**
     * Add a new entry to the leaderboard.
     */
    public void addEntry(String name, int score, int round, String mode) {
        List<LeaderboardEntry> entries = getEntries();

        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        entries.add(new LeaderboardEntry(name, score, round, mode, date));

        // Sort descending by score
        entries.sort((a, b) -> Integer.compare(b.score, a.score));

        // Trim to max
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }

        saveEntries(entries);
    }

    /**
     * Get all leaderboard entries (sorted by score descending).
     */
    public List<LeaderboardEntry> getEntries() {
        List<LeaderboardEntry> entries = new ArrayList<>();
        String json = prefs.getString(LEADERBOARD_KEY, "[]");

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                entries.add(new LeaderboardEntry(
                    obj.getString("name"),
                    obj.getInt("score"),
                    obj.getInt("round"),
                    obj.getString("mode"),
                    obj.getString("date")
                ));
            }
        } catch (JSONException e) {
            // Return empty list on parse error
        }

        return entries;
    }

    /**
     * Get entries filtered by game mode.
     */
    public List<LeaderboardEntry> getEntries(String mode) {
        List<LeaderboardEntry> all = getEntries();
        List<LeaderboardEntry> filtered = new ArrayList<>();
        for (LeaderboardEntry entry : all) {
            if (entry.mode.equals(mode)) {
                filtered.add(entry);
            }
        }
        return filtered;
    }

    public void clearLeaderboard() {
        prefs.edit().remove(LEADERBOARD_KEY).apply();
    }

    private void saveEntries(List<LeaderboardEntry> entries) {
        JSONArray array = new JSONArray();
        for (LeaderboardEntry entry : entries) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("name", entry.name);
                obj.put("score", entry.score);
                obj.put("round", entry.round);
                obj.put("mode", entry.mode);
                obj.put("date", entry.date);
                array.put(obj);
            } catch (JSONException ignored) {}
        }
        prefs.edit().putString(LEADERBOARD_KEY, array.toString()).apply();
    }

    /**
     * Leaderboard entry data.
     */
    public static class LeaderboardEntry {
        public final String name;
        public final int score;
        public final int round;
        public final String mode;
        public final String date;

        public LeaderboardEntry(String name, int score, int round, String mode, String date) {
            this.name = name;
            this.score = score;
            this.round = round;
            this.mode = mode;
            this.date = date;
        }
    }
}
