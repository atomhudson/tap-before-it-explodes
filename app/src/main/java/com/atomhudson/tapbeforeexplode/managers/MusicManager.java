package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;

/**
 * Manages background music using programmatically generated tones.
 * Creates a tense rhythmic beat that speeds up as the game progresses.
 *
 * For production: replace with MediaPlayer + actual .ogg music file.
 */
public class MusicManager {

    private static final String PREFS_NAME = "tap_before_explode_prefs";
    private static final String MUSIC_ENABLED_KEY = "music_enabled";

    private static MusicManager instance;
    private final Context context;
    private boolean musicEnabled;
    private boolean isPlaying = false;
    private Thread musicThread;
    private volatile boolean stopRequested = false;
    private volatile float speedMultiplier = 1.0f;

    private MusicManager(Context context) {
        this.context = context.getApplicationContext();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        musicEnabled = prefs.getBoolean(MUSIC_ENABLED_KEY, true);
    }

    public static synchronized MusicManager getInstance(Context context) {
        if (instance == null) {
            instance = new MusicManager(context);
        }
        return instance;
    }

    /**
     * Start background music loop.
     */
    public void startMusic() {
        if (!musicEnabled || isPlaying) return;

        stopRequested = false;
        isPlaying = true;

        musicThread = new Thread(() -> {
            int sampleRate = 22050;
            int bufferSize = AudioTrack.getMinBufferSize(sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);

            AudioTrack audioTrack = null;
            try {
                audioTrack = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build())
                    .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build())
                    .setBufferSizeInBytes(bufferSize * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build();

                audioTrack.play();

                // Generate a simple rhythmic beat pattern
                while (!stopRequested) {
                    float speed = speedMultiplier;
                    int beatDurationMs = (int)(300 / speed);

                    // Beat: low tone
                    writeBeep(audioTrack, sampleRate, 80, beatDurationMs, 0.3f);
                    if (stopRequested) break;

                    // Pause
                    writeSilence(audioTrack, sampleRate, beatDurationMs);
                    if (stopRequested) break;

                    // Beat: higher tone
                    writeBeep(audioTrack, sampleRate, 120, beatDurationMs / 2, 0.2f);
                    if (stopRequested) break;

                    // Pause
                    writeSilence(audioTrack, sampleRate, beatDurationMs);
                    if (stopRequested) break;
                }
            } catch (Exception e) {
                // Audio generation failed — silently continue without music
            } finally {
                if (audioTrack != null) {
                    try {
                        audioTrack.stop();
                        audioTrack.release();
                    } catch (Exception ignored) {}
                }
                isPlaying = false;
            }
        });

        musicThread.setDaemon(true);
        musicThread.start();
    }

    /**
     * Stop background music.
     */
    public void stopMusic() {
        stopRequested = true;
        isPlaying = false;
    }

    /**
     * Set speed multiplier (1.0 = normal, 2.0 = double speed).
     * Call this as timer runs low to increase tension.
     */
    public void setSpeedMultiplier(float multiplier) {
        this.speedMultiplier = Math.max(0.5f, Math.min(3.0f, multiplier));
    }

    private void writeBeep(AudioTrack track, int sampleRate, double freqHz, int durationMs, float volume) {
        int numSamples = (sampleRate * durationMs) / 1000;
        short[] buffer = new short[numSamples];
        for (int i = 0; i < numSamples; i++) {
            double angle = 2.0 * Math.PI * i / (sampleRate / freqHz);
            buffer[i] = (short)(Math.sin(angle) * Short.MAX_VALUE * volume);
        }
        track.write(buffer, 0, buffer.length);
    }

    private void writeSilence(AudioTrack track, int sampleRate, int durationMs) {
        int numSamples = (sampleRate * durationMs) / 1000;
        short[] buffer = new short[numSamples];
        track.write(buffer, 0, buffer.length);
    }

    // ---- Settings ----

    public boolean isMusicEnabled() { return musicEnabled; }

    public void setMusicEnabled(boolean enabled) {
        this.musicEnabled = enabled;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(MUSIC_ENABLED_KEY, enabled).apply();

        if (!enabled) stopMusic();
    }
}
