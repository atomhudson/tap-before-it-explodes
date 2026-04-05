package com.atomhudson.tapbeforeexplode.game;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Core game logic manager — fully featured.
 *
 * Supports:
 * - 4 game modes (Classic, Speed, Sudden Death, Daily Challenge)
 * - CUT / CUT NOT / CUT ONLY instruction types
 * - 4th wire (YELLOW) after round 15
 * - Decoy wires (PURPLE/ORANGE) after round 18
 * - Double-tap rounds after round 15
 * - Frozen wire after round 10
 * - Wire shuffle, blind mode, mirror mode after various rounds
 * - Reverse timer after round 20
 * - Flickering lights after round 20
 * - Combo system with multiplier
 * - Power-up integration
 */
public class GameManager {

    public static final String[] BASE_COLORS = {"RED", "BLUE", "GREEN"};
    public static final String[] EXTENDED_COLORS = {"RED", "BLUE", "GREEN", "YELLOW"};
    public static final String[] DECOY_COLORS = {"PURPLE", "ORANGE"};

    private static final String PREFS_NAME = "tap_before_explode_prefs";
    private static final String HIGH_SCORE_KEY = "high_score";

    // Classic mode timer settings
    private static final long BASE_TIMER_MS = 5000;
    private static final long TIMER_DECREASE_MS = 250;
    private static final int ROUNDS_PER_DECREASE = 3;
    private static final long MIN_TIMER_MS = 1500;

    private final Random random;
    private final Context context;
    private final GameMode gameMode;

    private int score = 0;
    private int round = 0;
    private int combo = 0;
    private int maxCombo = 0;
    private int wiresCut = 0;

    // Current round state
    private RoundConfig currentRound;

    public GameManager(Context context, GameMode mode) {
        this.context = context;
        this.gameMode = mode;

        if (mode == GameMode.DAILY_CHALLENGE) {
            // Use today's date as seed for deterministic sequence
            com.atomhudson.tapbeforeexplode.managers.DailyChallengeManager dcm =
                com.atomhudson.tapbeforeexplode.managers.DailyChallengeManager.getInstance(context);
            this.random = new Random(dcm.getTodaySeed());
        } else {
            this.random = new Random();
        }
    }

    /**
     * Generate a new round with all mechanics applied.
     * Returns a RoundConfig telling GameActivity exactly what to display.
     */
    public RoundConfig generateRound() {
        round++;
        currentRound = new RoundConfig();

        // Determine available colors
        String[] availableColors = (round >= 15) ? EXTENDED_COLORS : BASE_COLORS;
        currentRound.showYellowWire = (round >= 15);

        // Determine instruction type
        generateInstruction(availableColors);

        // Set timer duration
        currentRound.timerDurationMs = getTimerDuration();

        // Apply special mechanics based on round
        applySpecialMechanics();

        return currentRound;
    }

    private void generateInstruction(String[] colors) {
        String targetColor = colors[random.nextInt(colors.length)];
        currentRound.targetColor = targetColor;
        currentRound.correctAnswers = new ArrayList<>();

        // Determine instruction type
        // After round 3: introduce CUT NOT (40% chance)
        // After round 10: introduce CUT ONLY (20% chance)
        float roll = random.nextFloat();

        if (round > 10 && roll < 0.2f) {
            // CUT ONLY — only one correct answer
            currentRound.instructionType = "CUT_ONLY";
            currentRound.instruction = "✂️  CUT ONLY " + targetColor;
            currentRound.correctAnswers.add(targetColor);
        } else if (round > 3 && roll < 0.5f) {
            // CUT NOT — any color except target
            currentRound.instructionType = "CUT_NOT";
            currentRound.instruction = "✂️  CUT NOT " + targetColor;
            for (String color : colors) {
                if (!color.equals(targetColor)) {
                    currentRound.correctAnswers.add(color);
                }
            }
        } else {
            // CUT — simple, cut the target
            currentRound.instructionType = "CUT";
            currentRound.instruction = "✂️  CUT " + targetColor;
            currentRound.correctAnswers.add(targetColor);
        }
    }

    private void applySpecialMechanics() {
        // Only apply specials in non-trivial rounds
        if (round <= 5) return;

        // Wire Shuffle — after round 8, 30% chance
        if (round >= 8 && random.nextFloat() < 0.3f) {
            currentRound.wireShuffle = true;
        }

        // Frozen Wire — after round 10, 20% chance
        if (round >= 10 && random.nextFloat() < 0.2f) {
            String[] colors = currentRound.showYellowWire ? EXTENDED_COLORS : BASE_COLORS;
            String frozenCandidate = colors[random.nextInt(colors.length)];

            // Don't freeze the ONLY correct answer
            if (currentRound.correctAnswers.size() > 1 ||
                !currentRound.correctAnswers.contains(frozenCandidate)) {
                currentRound.frozenWire = frozenCandidate;
                // Remove frozen wire from correct answers if present
                currentRound.correctAnswers.remove(frozenCandidate);
            }
        }

        // Mirror Mode — after round 10, 20% chance
        if (round >= 10 && random.nextFloat() < 0.2f) {
            currentRound.mirrorMode = true;
        }

        // Blind Mode — after round 12, 25% chance
        if (round >= 12 && random.nextFloat() < 0.25f) {
            currentRound.blindMode = true;
        }

        // Double Tap — after round 15, 15% chance (not with other complex mechanics)
        if (round >= 15 && !currentRound.mirrorMode && !currentRound.blindMode
                && random.nextFloat() < 0.15f) {
            String[] colors = currentRound.showYellowWire ? EXTENDED_COLORS : BASE_COLORS;
            String first = colors[random.nextInt(colors.length)];
            String second;
            do {
                second = colors[random.nextInt(colors.length)];
            } while (second.equals(first));

            currentRound.isDoubleTap = true;
            currentRound.doubleTapSequence = new String[]{first, second};
            currentRound.instruction = "✂️  CUT " + first + " ➜ " + second;
            currentRound.instructionType = "DOUBLE";
            currentRound.correctAnswers.clear();
            currentRound.correctAnswers.add(first); // First step
        }

        // Decoy Wire — after round 18, 25% chance
        if (round >= 18 && random.nextFloat() < 0.25f) {
            currentRound.decoyWire = DECOY_COLORS[random.nextInt(DECOY_COLORS.length)];
        }

        // Reverse Timer — after round 20, 15% chance
        if (round >= 20 && random.nextFloat() < 0.15f) {
            currentRound.reverseTimer = true;
        }

        // Flickering Lights — after round 20, 20% chance
        if (round >= 20 && random.nextFloat() < 0.2f) {
            currentRound.flickeringLights = true;
        }
    }

    /**
     * Check the player's answer for the current round.
     */
    public boolean checkAnswer(String chosenColor) {
        if (currentRound == null) return false;

        boolean correct;
        if (currentRound.isDoubleTap) {
            correct = checkDoubleTapAnswer(chosenColor);
        } else {
            // Decoy wire is always wrong
            if (chosenColor.equals(currentRound.decoyWire)) {
                correct = false;
            } else if (currentRound.frozenWire != null && chosenColor.equals(currentRound.frozenWire)) {
                correct = false; // Shouldn't happen — frozen wire is disabled
            } else {
                correct = currentRound.correctAnswers.contains(chosenColor);
            }
        }

        if (correct) {
            combo++;
            wiresCut++;
            if (combo > maxCombo) maxCombo = combo;
            int points = 1 + (combo / 3);
            score += points;
            return true;
        } else {
            combo = 0;
            return false;
        }
    }

    // Double-tap tracking
    private int doubleTapStep = 0;

    /**
     * Handle double-tap round logic.
     * Returns true only when both taps are correct and complete.
     * Returns false on wrong tap.
     * Note: Caller should handle intermediate "partial" state via isDoubleTapPartial().
     */
    private boolean checkDoubleTapAnswer(String chosenColor) {
        if (currentRound.doubleTapSequence == null) return false;

        if (doubleTapStep == 0) {
            // First tap
            if (chosenColor.equals(currentRound.doubleTapSequence[0])) {
                doubleTapStep = 1;
                // Update correct answers to second target
                currentRound.correctAnswers.clear();
                currentRound.correctAnswers.add(currentRound.doubleTapSequence[1]);
                return true; // Partial success — keep going
            } else {
                return false; // Wrong first wire
            }
        } else {
            // Second tap
            doubleTapStep = 0; // Reset for next round
            return chosenColor.equals(currentRound.doubleTapSequence[1]);
        }
    }

    /**
     * Check if we're in the middle of a double-tap (first tap done, awaiting second).
     */
    public boolean isDoubleTapPartial() {
        return currentRound != null && currentRound.isDoubleTap && doubleTapStep == 1;
    }

    /**
     * Reset double tap state for new round.
     */
    public void resetDoubleTapState() {
        doubleTapStep = 0;
    }

    /**
     * Get timer duration based on game mode and current round.
     */
    public long getTimerDuration() {
        switch (gameMode) {
            case SPEED_ROUND:
                return 2000;
            case SUDDEN_DEATH:
                return 1500;
            case DAILY_CHALLENGE:
            case CLASSIC:
            default:
                int decreases = (round - 1) / ROUNDS_PER_DECREASE;
                long timer = BASE_TIMER_MS - (decreases * TIMER_DECREASE_MS);
                return Math.max(timer, MIN_TIMER_MS);
        }
    }

    public int getLastPoints() {
        return 1 + (combo / 3);
    }

    public String getComboText() {
        if (combo >= 10) return "🔥 COMBO x" + combo + " 🔥";
        if (combo >= 5) return "🔥 COMBO x" + combo;
        if (combo >= 3) return "COMBO x" + combo;
        return "";
    }

    // ---- Getters ----

    public int getScore() { return score; }
    public int getRound() { return round; }
    public int getCombo() { return combo; }
    public int getMaxCombo() { return maxCombo; }
    public int getWiresCut() { return wiresCut; }
    public GameMode getGameMode() { return gameMode; }
    public RoundConfig getCurrentRound() { return currentRound; }

    public void resetGame() {
        score = 0;
        round = 0;
        combo = 0;
        maxCombo = 0;
        wiresCut = 0;
        doubleTapStep = 0;
    }

    // ---- High Score ----

    public int getHighScore() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(HIGH_SCORE_KEY, 0);
    }

    public boolean saveHighScoreIfNeeded() {
        int currentHigh = getHighScore();
        if (score > currentHigh) {
            SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putInt(HIGH_SCORE_KEY, score).apply();
            return true;
        }
        return false;
    }
}
