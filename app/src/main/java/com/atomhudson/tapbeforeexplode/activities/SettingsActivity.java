package com.atomhudson.tapbeforeexplode.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.managers.AchievementManager;
import com.atomhudson.tapbeforeexplode.managers.HapticManager;
import com.atomhudson.tapbeforeexplode.managers.LeaderboardManager;
import com.atomhudson.tapbeforeexplode.managers.MusicManager;
import com.atomhudson.tapbeforeexplode.managers.SoundManager;
import com.atomhudson.tapbeforeexplode.managers.StatsManager;

public class SettingsActivity extends AppCompatActivity {

    private SoundManager soundManager;
    private HapticManager hapticManager;
    private MusicManager musicManager;
    private TextView soundStatus, hapticStatus, musicStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        soundManager = SoundManager.getInstance(this);
        hapticManager = HapticManager.getInstance(this);
        musicManager = MusicManager.getInstance(this);

        soundStatus = findViewById(R.id.soundStatus);
        hapticStatus = findViewById(R.id.hapticStatus);
        musicStatus = findViewById(R.id.musicStatus);

        updateToggles();

        findViewById(R.id.backBtn).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        findViewById(R.id.soundToggle).setOnClickListener(v -> {
            soundManager.setSoundEnabled(!soundManager.isSoundEnabled());
            updateToggles();
        });

        findViewById(R.id.hapticToggle).setOnClickListener(v -> {
            hapticManager.setHapticEnabled(!hapticManager.isHapticEnabled());
            updateToggles();
        });

        findViewById(R.id.musicToggle).setOnClickListener(v -> {
            musicManager.setMusicEnabled(!musicManager.isMusicEnabled());
            updateToggles();
        });

        findViewById(R.id.resetStats).setOnClickListener(v -> {
            new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog)
                .setTitle("⚠️ Reset All Data")
                .setMessage("This will delete all stats, achievements, leaderboard scores, and skin progress. Are you sure?")
                .setPositiveButton("RESET", (dialog, which) -> {
                    StatsManager.getInstance(this).resetAllStats();
                    AchievementManager.getInstance(this).resetAchievements();
                    LeaderboardManager.getInstance(this).clearLeaderboard();
                    getSharedPreferences("tap_before_explode_prefs", MODE_PRIVATE).edit().clear().apply();
                    getSharedPreferences("tap_before_explode_daily", MODE_PRIVATE).edit().clear().apply();
                    getSharedPreferences("tap_before_explode_skins", MODE_PRIVATE).edit().clear().apply();
                    Toast.makeText(this, "All data reset!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("CANCEL", null)
                .show();
        });
    }

    private void updateToggles() {
        updateToggle(soundStatus, soundManager.isSoundEnabled());
        updateToggle(hapticStatus, hapticManager.isHapticEnabled());
        updateToggle(musicStatus, musicManager.isMusicEnabled());
    }

    private void updateToggle(TextView statusView, boolean enabled) {
        statusView.setText(enabled ? "ON" : "OFF");
        statusView.setTextColor(ContextCompat.getColor(this,
            enabled ? R.color.timer_safe : R.color.wire_red));
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
