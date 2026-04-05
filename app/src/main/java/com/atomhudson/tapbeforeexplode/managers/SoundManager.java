package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Looper;

import com.atomhudson.tapbeforeexplode.R;

/**
 * Manages all game sound effects using SoundPool with real .ogg audio files.
 *
 * Audio files in res/raw/:
 *   - ticktok.ogg        → countdown tick  (~8s file, played as short burst)
 *   - wire_cutting.ogg   → correct wire cut (~3s)
 *   - correct_answer.ogg → correct answer chime (~1s)
 *   - combo_hit.ogg      → combo milestone (~1s)
 *   - bomb_exposlion.ogg  → explosion on wrong/timeout (~2s)
 *   - game_over.ogg       → game over sound (~1s)
 *
 * Key design:
 *   - Tracks loaded count — only plays after ALL sounds loaded
 *   - Tracks active stream IDs per category to prevent overlap
 *   - Provides stopTick(), stopAll() for clean state transitions
 *   - Sequences explosion → game_over with proper delay
 */
public class SoundManager {

    private static final String PREFS_NAME = "tap_before_explode_prefs";
    private static final String SOUND_ENABLED_KEY = "sound_enabled";

    private static final int TOTAL_SOUNDS = 6;

    // Approximate durations of each sound file (ms)
    // Used for sequencing (e.g. wait for explosion to finish before playing game_over)
    public static final long DURATION_EXPLOSION_MS = 2000;
    public static final long DURATION_GAME_OVER_MS = 1000;
    public static final long DURATION_CORRECT_MS = 1000;
    public static final long DURATION_WIRE_CUT_MS = 3000;
    public static final long DURATION_COMBO_MS = 1000;

    private static SoundManager instance;
    private final Context context;
    private boolean soundEnabled;

    private SoundPool soundPool;
    private int tickId;
    private int wireCutId;
    private int correctId;
    private int comboId;
    private int explosionId;
    private int gameOverId;

    // Track how many sounds have finished loading
    private int loadedCount = 0;
    private boolean allLoaded = false;

    // Active stream IDs for each sound category (0 = no active stream)
    // Used to stop a previous instance before playing a new one
    private int tickStreamId = 0;
    private int wireCutStreamId = 0;
    private int correctStreamId = 0;
    private int comboStreamId = 0;
    private int explosionStreamId = 0;
    private int gameOverStreamId = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private SoundManager(Context context) {
        this.context = context.getApplicationContext();

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        soundEnabled = prefs.getBoolean(SOUND_ENABLED_KEY, true);

        initSoundPool();
    }

    public static synchronized SoundManager getInstance(Context context) {
        if (instance == null) {
            instance = new SoundManager(context);
        }
        return instance;
    }

    private void initSoundPool() {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4) // Reduced from 6 — we actively prevent overlap, so 4 is enough
                .setAudioAttributes(attrs)
                .build();

        soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
            if (status == 0) {
                loadedCount++;
                if (loadedCount >= TOTAL_SOUNDS) {
                    allLoaded = true;
                }
            }
        });

        // Load all sounds
        tickId = soundPool.load(context, R.raw.ticktok, 1);
        wireCutId = soundPool.load(context, R.raw.wire_cutting, 1);
        correctId = soundPool.load(context, R.raw.correct_answer, 1);
        comboId = soundPool.load(context, R.raw.combo_hit, 1);
        explosionId = soundPool.load(context, R.raw.bomb_exposlion, 1);
        gameOverId = soundPool.load(context, R.raw.game_over, 1);
    }

    // ========================================
    // PUBLIC PLAY METHODS
    // ========================================

    /**
     * Countdown tick — played during timer countdown.
     * Stops previous tick before playing to prevent overlap.
     */
    public void playTick() {
        stopStream(tickStreamId);
        tickStreamId = play(tickId, 0.4f, 1.0f);
    }

    /**
     * Faster warning tick when time is low.
     * Stops previous tick before playing.
     */
    public void playWarningTick() {
        stopStream(tickStreamId);
        tickStreamId = play(tickId, 0.6f, 1.5f);
    }

    /**
     * Wire snip + correct answer chime — played on correct wire tap.
     * Plays wire_cutting only (not both simultaneously to avoid clash).
     */
    public void playCorrect() {
        stopStream(wireCutStreamId);
        stopStream(correctStreamId);
        // Play only the correct answer chime — cleaner than two overlapping sounds
        correctStreamId = play(correctId, 0.8f, 1.0f);
    }

    /**
     * Combo milestone fire sound.
     */
    public void playCombo() {
        stopStream(comboStreamId);
        comboStreamId = play(comboId, 0.9f, 1.0f);
    }

    /**
     * Explosion on wrong answer or timeout.
     * Stops ALL other sounds first for a clean dramatic hit.
     */
    public void playExplosion() {
        stopAll();
        explosionStreamId = play(explosionId, 1.0f, 1.0f);
    }

    /**
     * Game over sound — should be called AFTER explosion finishes.
     * Use playExplosionThenGameOver() for automatic sequencing.
     */
    public void playGameOver() {
        stopStream(gameOverStreamId);
        gameOverStreamId = play(gameOverId, 0.9f, 1.0f);
    }

    /**
     * Play explosion, then automatically play game_over after the explosion finishes.
     * Returns the total duration (explosion + game_over) in ms so the caller
     * knows how long to wait before transitioning screens.
     */
    public long playExplosionThenGameOver() {
        playExplosion();
        handler.postDelayed(this::playGameOver, DURATION_EXPLOSION_MS);
        return DURATION_EXPLOSION_MS + DURATION_GAME_OVER_MS;
    }

    /**
     * Power-up activated — correct answer chime at higher pitch.
     */
    public void playPowerUp() {
        stopStream(correctStreamId);
        correctStreamId = play(correctId, 0.7f, 1.3f);
    }

    /**
     * Achievement unlocked — combo hit at higher pitch.
     */
    public void playAchievement() {
        stopStream(comboStreamId);
        comboStreamId = play(comboId, 0.8f, 1.2f);
    }

    /**
     * New high score celebration — two sounds sequenced with a delay.
     */
    public void playNewRecord() {
        stopStream(correctStreamId);
        stopStream(comboStreamId);
        correctStreamId = play(correctId, 0.9f, 1.0f);
        // Delayed second chime for celebration feel
        handler.postDelayed(() -> {
            comboStreamId = play(comboId, 0.8f, 1.3f);
        }, 300);
    }

    /**
     * Total duration of new record celebration in ms.
     */
    public long getNewRecordDurationMs() {
        return 300 + DURATION_COMBO_MS; // delay + combo sound
    }

    // ========================================
    // STOP METHODS — for clean state transitions
    // ========================================

    /**
     * Stop the currently playing tick sound.
     * Call this when a round ends to prevent tick bleed.
     */
    public void stopTick() {
        stopStream(tickStreamId);
        tickStreamId = 0;
    }

    /**
     * Stop ALL currently playing sounds.
     * Call this before screen transitions or when starting explosion.
     */
    public void stopAll() {
        stopStream(tickStreamId);
        stopStream(wireCutStreamId);
        stopStream(correctStreamId);
        stopStream(comboStreamId);
        stopStream(explosionStreamId);
        stopStream(gameOverStreamId);

        tickStreamId = 0;
        wireCutStreamId = 0;
        correctStreamId = 0;
        comboStreamId = 0;
        explosionStreamId = 0;
        gameOverStreamId = 0;

        // Also cancel any pending delayed plays (e.g. game_over after explosion)
        handler.removeCallbacksAndMessages(null);
    }

    // ========================================
    // CORE PLAY / STOP
    // ========================================

    /**
     * Play a sound and return its stream ID (for later stopping).
     * Returns 0 if sound could not be played.
     */
    private int play(int soundId, float volume, float rate) {
        if (!soundEnabled || !allLoaded || soundPool == null) return 0;
        try {
            return soundPool.play(soundId, volume, volume, 1, 0, rate);
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Stop a specific stream by its ID.
     */
    private void stopStream(int streamId) {
        if (streamId != 0 && soundPool != null) {
            try {
                soundPool.stop(streamId);
            } catch (Exception ignored) {}
        }
    }

    // ========================================
    // SETTINGS
    // ========================================

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(SOUND_ENABLED_KEY, enabled).apply();

        if (!enabled) {
            stopAll();
        }
    }

    /** Release resources — call when app is closing */
    public void release() {
        if (soundPool != null) {
            try {
                stopAll();
                soundPool.release();
                soundPool = null;
                allLoaded = false;
                loadedCount = 0;
                instance = null;
            } catch (Exception ignored) {}
        }
    }
}
