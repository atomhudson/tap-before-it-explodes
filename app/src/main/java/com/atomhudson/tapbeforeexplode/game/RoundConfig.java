package com.atomhudson.tapbeforeexplode.game;

import java.util.List;

/**
 * Configuration for a single game round.
 * Produced by GameManager.generateRound() — tells GameActivity
 * exactly what to display and which special effects to activate.
 */
public class RoundConfig {

    // Core round data
    public String instruction;           // Display text e.g. "✂️ CUT NOT RED"
    public List<String> correctAnswers;  // Valid wire choices
    public long timerDurationMs;         // Timer for this round
    public String targetColor;           // The color mentioned in instruction
    public String instructionType;       // "CUT", "CUT_NOT", "CUT_ONLY"

    // Wire configuration
    public boolean showYellowWire = false;   // Show 4th wire (round >= 15)
    public String frozenWire = null;         // Wire color to freeze (grey out), null = none
    public String decoyWire = null;          // Decoy wire color to show, null = none

    // Special round effects
    public boolean wireShuffle = false;       // Wires swap positions mid-round
    public boolean blindMode = false;         // Labels disappear after 1 second
    public boolean mirrorMode = false;        // Instruction text is mirrored
    public boolean reverseTimer = false;      // Timer counts UP instead of down
    public boolean flickeringLights = false;  // Screen flickers intermittently
    public boolean isDoubleTap = false;       // Must tap two wires in sequence
    public String[] doubleTapSequence = null; // e.g. ["RED", "BLUE"]

    public RoundConfig() {}
}
