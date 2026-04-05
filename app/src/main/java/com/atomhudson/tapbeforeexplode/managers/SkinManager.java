package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Manages bomb skins — unlocking, equipping, and applying.
 */
public class SkinManager {

    private static final String PREFS_NAME = "tap_before_explode_skins";
    private static final String ACTIVE_SKIN_KEY = "active_skin";

    private static SkinManager instance;
    private final SharedPreferences prefs;

    // Skin definitions
    public static final Skin[] ALL_SKINS = {
        new Skin("classic",  "💣 Classic",   "💣", "Default bomb",                    "default",     0,  0xFFFF3B5C, 0xFF3BFF7E),
        new Skin("neon",     "🔮 Neon",      "🔮", "Score 50 points in one game",     "score",       50, 0xFFAA55FF, 0xFF55FFAA),
        new Skin("pixel",    "🎮 Pixel",     "🎮", "Reach round 25",                  "round",       25, 0xFF00FFFF, 0xFFFF00FF),
        new Skin("gold",     "👑 Gold",      "👑", "Score 100 points in one game",    "score",       100,0xFFFFD700, 0xFFFF8C00),
        new Skin("ice",      "🧊 Ice",       "🧊", "Win 5 games in Sudden Death",     "sudden_wins", 5,  0xFF88DDFF, 0xFF44AAFF),
        new Skin("fire",     "🔥 Fire",      "🔥", "Get a 15x combo",                 "combo",       15, 0xFFFF4500, 0xFFFF8C00),
        new Skin("alien",    "👽 Alien",     "👽", "Play 30 total games",             "games",       30, 0xFF39FF14, 0xFF00FF88),
        new Skin("skull",    "💀 Skull",     "💀", "Reach round 30",                  "round",       30, 0xFFBBBBBB, 0xFF666666),
    };

    private SkinManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        // Classic is always unlocked
        if (!isUnlocked("classic")) {
            prefs.edit().putBoolean("classic", true).apply();
        }
    }

    public static synchronized SkinManager getInstance(Context context) {
        if (instance == null) {
            instance = new SkinManager(context);
        }
        return instance;
    }

    public Skin getActiveSkin() {
        String activeId = prefs.getString(ACTIVE_SKIN_KEY, "classic");
        for (Skin skin : ALL_SKINS) {
            if (skin.id.equals(activeId)) return skin;
        }
        return ALL_SKINS[0]; // Default classic
    }

    public void setActiveSkin(String skinId) {
        if (isUnlocked(skinId)) {
            prefs.edit().putString(ACTIVE_SKIN_KEY, skinId).apply();
        }
    }

    public boolean isUnlocked(String skinId) {
        return prefs.getBoolean(skinId, false);
    }

    /**
     * Check if any skins should be unlocked based on current stats.
     * Returns list of newly unlocked skin IDs.
     */
    public java.util.List<String> checkUnlocks(StatsManager stats, int currentScore,
                                                 int currentRound, int currentCombo) {
        java.util.List<String> newlyUnlocked = new java.util.ArrayList<>();

        for (Skin skin : ALL_SKINS) {
            if (isUnlocked(skin.id)) continue;

            boolean earned = false;
            switch (skin.unlockCategory) {
                case "default":
                    earned = true;
                    break;
                case "score":
                    earned = currentScore >= skin.unlockThreshold ||
                             stats.getOverallHighScore() >= skin.unlockThreshold;
                    break;
                case "round":
                    earned = currentRound >= skin.unlockThreshold ||
                             stats.getBestRound() >= skin.unlockThreshold;
                    break;
                case "combo":
                    earned = currentCombo >= skin.unlockThreshold ||
                             stats.getLongestStreak() >= skin.unlockThreshold;
                    break;
                case "sudden_wins":
                    earned = stats.getGamesPlayed(com.atomhudson.tapbeforeexplode.game.GameMode.SUDDEN_DEATH) >= skin.unlockThreshold;
                    break;
                case "games":
                    earned = stats.getTotalGames() >= skin.unlockThreshold;
                    break;
            }

            if (earned) {
                prefs.edit().putBoolean(skin.id, true).apply();
                newlyUnlocked.add(skin.id);
            }
        }

        return newlyUnlocked;
    }

    public int getUnlockedCount() {
        int count = 0;
        for (Skin skin : ALL_SKINS) {
            if (isUnlocked(skin.id)) count++;
        }
        return count;
    }

    /**
     * Skin data.
     */
    public static class Skin {
        public final String id;
        public final String name;
        public final String emoji;
        public final String unlockDescription;
        public final String unlockCategory;
        public final int unlockThreshold;
        public final int primaryColor;    // Countdown circle main color
        public final int secondaryColor;  // Accent/glow color

        public Skin(String id, String name, String emoji, String unlockDescription,
                    String unlockCategory, int unlockThreshold, int primaryColor, int secondaryColor) {
            this.id = id;
            this.name = name;
            this.emoji = emoji;
            this.unlockDescription = unlockDescription;
            this.unlockCategory = unlockCategory;
            this.unlockThreshold = unlockThreshold;
            this.primaryColor = primaryColor;
            this.secondaryColor = secondaryColor;
        }
    }
}
