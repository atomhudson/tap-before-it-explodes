package com.atomhudson.tapbeforeexplode.managers;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

/**
 * Manages haptic/vibration feedback for game events.
 * Gracefully handles devices without vibrator and older APIs.
 */
public class HapticManager {

    private static final String PREFS_NAME = "tap_before_explode_prefs";
    private static final String HAPTIC_ENABLED_KEY = "haptic_enabled";

    private static HapticManager instance;
    private final Context context;
    private Vibrator vibrator;
    private boolean hapticEnabled;

    private HapticManager(Context context) {
        this.context = context.getApplicationContext();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            if (vm != null) {
                vibrator = vm.getDefaultVibrator();
            }
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        hapticEnabled = prefs.getBoolean(HAPTIC_ENABLED_KEY, true);
    }

    public static synchronized HapticManager getInstance(Context context) {
        if (instance == null) {
            instance = new HapticManager(context);
        }
        return instance;
    }

    /** Light tap — wire button press */
    public void tapFeedback() {
        vibrate(30, 80);
    }

    /** Medium — correct answer */
    public void correctFeedback() {
        vibrate(50, 120);
    }

    /** Heavy — wrong answer */
    public void wrongFeedback() {
        if (!hapticEnabled || vibrator == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            long[] pattern = {0, 80, 50, 80, 50, 100};
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } else {
            long[] pattern = {0, 80, 50, 80, 50, 100};
            vibrator.vibrate(pattern, -1);
        }
    }

    /** Long rumble — explosion */
    public void explosionFeedback() {
        vibrate(250, 255);
    }

    /** Quick double tap — combo milestone */
    public void comboFeedback() {
        if (!hapticEnabled || vibrator == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            long[] pattern = {0, 40, 60, 40};
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } else {
            long[] pattern = {0, 40, 60, 40};
            vibrator.vibrate(pattern, -1);
        }
    }

    /** Power-up activation */
    public void powerUpFeedback() {
        vibrate(100, 150);
    }

    private void vibrate(long durationMs, int amplitude) {
        if (!hapticEnabled || vibrator == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude));
            } else {
                vibrator.vibrate(durationMs);
            }
        } catch (Exception ignored) {}
    }

    // ---- Settings ----

    public boolean isHapticEnabled() {
        return hapticEnabled;
    }

    public void setHapticEnabled(boolean enabled) {
        this.hapticEnabled = enabled;
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(HAPTIC_ENABLED_KEY, enabled).apply();
    }
}
