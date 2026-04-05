package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages game achievements — checks unlock conditions and persists state.
 */
public class AchievementManager {

    private static final String PREFS_NAME = "tap_before_explode_achievements";
    private static AchievementManager instance;
    private final SharedPreferences prefs;

    // Achievement definitions
    public static final Achievement[] ALL_ACHIEVEMENTS = {
        new Achievement("hot_streak",    "🔥 Hot Streak",    "Get a 10x combo in one game",      "combo",  10),
        new Achievement("survivor",      "💪 Survivor",      "Reach round 20",                    "round",  20),
        new Achievement("sharpshooter",  "🎯 Sharpshooter",  "Score 50 points in one game",       "score",  50),
        new Achievement("century",       "💯 Century",       "Score 100 points in one game",      "score",  100),
        new Achievement("speed_demon",   "⚡ Speed Demon",   "Play 10 games in Speed mode",       "speed_games", 10),
        new Achievement("death_defier",  "💀 Death Defier",  "Reach round 10 in Sudden Death",    "sudden_round", 10),
        new Achievement("daily_champ",   "🏆 Daily Champion","Complete a Daily Challenge",        "daily",  1),
        new Achievement("wire_expert",   "🔧 Wire Expert",   "Cut 500 total wires",               "wires",  500),
        new Achievement("night_owl",     "🌙 Night Owl",     "Play a game after 10 PM",           "night",  1),
        new Achievement("grand_master",  "👑 Grand Master",  "Reach round 30",                    "round",  30),
        new Achievement("unstoppable",   "🚀 Unstoppable",   "Get a 20x combo",                   "combo",  20),
        new Achievement("veteran",       "🎖️ Veteran",      "Play 50 total games",               "games",  50),
    };

    private AchievementManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized AchievementManager getInstance(Context context) {
        if (instance == null) {
            instance = new AchievementManager(context);
        }
        return instance;
    }

    /**
     * Check all achievements against current stats.
     * Returns list of NEWLY unlocked achievement IDs.
     */
    public List<String> checkAchievements(int score, int round, int maxCombo,
                                           StatsManager stats, boolean isNight,
                                           String gameMode) {
        List<String> newlyUnlocked = new ArrayList<>();

        for (Achievement a : ALL_ACHIEVEMENTS) {
            if (isUnlocked(a.id)) continue; // Already unlocked

            boolean earned = false;
            switch (a.category) {
                case "combo":
                    earned = maxCombo >= a.threshold;
                    break;
                case "round":
                    earned = round >= a.threshold;
                    break;
                case "score":
                    earned = score >= a.threshold;
                    break;
                case "speed_games":
                    earned = stats.getGamesPlayed(com.atomhudson.tapbeforeexplode.game.GameMode.SPEED_ROUND) >= a.threshold;
                    break;
                case "sudden_round":
                    earned = "SUDDEN_DEATH".equals(gameMode) && round >= a.threshold;
                    break;
                case "daily":
                    earned = "DAILY_CHALLENGE".equals(gameMode);
                    break;
                case "wires":
                    earned = stats.getTotalWiresCut() >= a.threshold;
                    break;
                case "night":
                    earned = isNight;
                    break;
                case "games":
                    earned = stats.getTotalGames() >= a.threshold;
                    break;
            }

            if (earned) {
                unlock(a.id);
                newlyUnlocked.add(a.id);
            }
        }

        return newlyUnlocked;
    }

    public boolean isUnlocked(String achievementId) {
        return prefs.getBoolean(achievementId, false);
    }

    public void unlock(String achievementId) {
        prefs.edit().putBoolean(achievementId, true).apply();
    }

    public int getUnlockedCount() {
        int count = 0;
        for (Achievement a : ALL_ACHIEVEMENTS) {
            if (isUnlocked(a.id)) count++;
        }
        return count;
    }

    public int getTotalCount() {
        return ALL_ACHIEVEMENTS.length;
    }

    public void resetAchievements() {
        prefs.edit().clear().apply();
    }

    /**
     * Achievement data class.
     */
    public static class Achievement {
        public final String id;
        public final String name;
        public final String description;
        public final String category;
        public final int threshold;

        public Achievement(String id, String name, String description, String category, int threshold) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.category = category;
            this.threshold = threshold;
        }
    }
}
