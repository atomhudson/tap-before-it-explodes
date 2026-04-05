package com.atomhudson.tapbeforeexplode.managers;

/**
 * Manages in-game power-ups earned during gameplay.
 *
 * Power-ups:
 *   ❄️ Freeze — adds 2 seconds to current timer (earned every 10 rounds)
 *   2️⃣ Double — next 3 rounds give 2x points (earned every 20 correct)
 *   🛡️ Shield — survive one mistake (earned every 15 rounds)
 */
public class PowerUpManager {

    // Power-up availability
    private boolean freezeAvailable = false;
    private boolean doubleAvailable = false;
    private boolean shieldAvailable = false;

    // Active power-up state
    private boolean shieldActive = false;
    private int doubleRoundsRemaining = 0;

    // Tracking for earning power-ups
    private int totalCorrectAnswers = 0;

    public PowerUpManager() {}

    /**
     * Call after each correct answer to check if any power-ups are earned.
     */
    public void onCorrectAnswer(int currentRound) {
        totalCorrectAnswers++;

        // Earn Freeze every 10 rounds (if not already holding one)
        if (currentRound > 0 && currentRound % 10 == 0 && !freezeAvailable) {
            freezeAvailable = true;
        }

        // Earn Double every 20 correct answers
        if (totalCorrectAnswers > 0 && totalCorrectAnswers % 20 == 0 && !doubleAvailable) {
            doubleAvailable = true;
        }

        // Earn Shield every 15 rounds
        if (currentRound > 0 && currentRound % 15 == 0 && !shieldAvailable && !shieldActive) {
            shieldAvailable = true;
        }
    }

    // ---- Freeze ----

    public boolean isFreezeAvailable() { return freezeAvailable; }

    /**
     * Activate freeze — returns extra time in ms to add.
     */
    public long activateFreeze() {
        if (!freezeAvailable) return 0;
        freezeAvailable = false;
        return 2000; // 2 extra seconds
    }

    // ---- Double Points ----

    public boolean isDoubleAvailable() { return doubleAvailable; }

    /**
     * Activate double points.
     */
    public void activateDouble() {
        if (!doubleAvailable) return;
        doubleAvailable = false;
        doubleRoundsRemaining = 3;
    }

    /**
     * Check if double points is currently active.
     */
    public boolean isDoubleActive() {
        return doubleRoundsRemaining > 0;
    }

    /**
     * Consume one round of double points. Call at start of each round.
     */
    public void consumeDoubleRound() {
        if (doubleRoundsRemaining > 0) {
            doubleRoundsRemaining--;
        }
    }

    public int getDoubleRoundsRemaining() { return doubleRoundsRemaining; }

    /**
     * Get the score multiplier for the current round.
     */
    public int getScoreMultiplier() {
        return doubleRoundsRemaining > 0 ? 2 : 1;
    }

    // ---- Shield ----

    public boolean isShieldAvailable() { return shieldAvailable; }

    /**
     * Activate shield.
     */
    public void activateShield() {
        if (!shieldAvailable) return;
        shieldAvailable = false;
        shieldActive = true;
    }

    /**
     * Check if shield is currently protecting the player.
     */
    public boolean isShieldActive() { return shieldActive; }

    /**
     * Consume shield on wrong answer. Returns true if shield was used.
     */
    public boolean useShield() {
        if (shieldActive) {
            shieldActive = false;
            return true; // Survived!
        }
        return false;
    }

    // ---- Reset ----

    public void reset() {
        freezeAvailable = false;
        doubleAvailable = false;
        shieldAvailable = false;
        shieldActive = false;
        doubleRoundsRemaining = 0;
        totalCorrectAnswers = 0;
    }

    /**
     * Check if any power-up is available for activation.
     */
    public boolean hasAnyPowerUp() {
        return freezeAvailable || doubleAvailable || shieldAvailable;
    }
}
