package com.atomhudson.tapbeforeexplode.game;

/**
 * Available game modes.
 */
public enum GameMode {
    CLASSIC,          // Normal mode — timer decreases every 3 rounds
    SPEED_ROUND,      // Every round starts at 2 seconds
    SUDDEN_DEATH,     // Timer locked at 1.5 seconds forever
    DAILY_CHALLENGE   // Seeded random — same sequence for everyone today, one attempt per day
}
