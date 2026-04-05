package com.atomhudson.tapbeforeexplode.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.game.GameMode;
import com.atomhudson.tapbeforeexplode.managers.DailyChallengeManager;
import com.atomhudson.tapbeforeexplode.managers.StatsManager;

/**
 * Main menu with mode selector, navigation to Stats/Achievements/Leaderboard/Skins,
 * settings gear, and high score display.
 */
public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "tap_before_explode_prefs";
    private static final String HIGH_SCORE_KEY = "high_score";

    private TextView highScoreText, bombEmoji;
    private GameMode selectedMode = GameMode.CLASSIC;

    // Mode cards
    private LinearLayout modeClassic, modeSpeed, modeSudden, modeDaily;
    private LinearLayout[] modeCards;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupModeSelector();
        setupNavigation();
        setupButtons();

        // Animate bomb
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        bombEmoji.startAnimation(pulse);
    }

    private void initViews() {
        bombEmoji = findViewById(R.id.bombEmoji);
        highScoreText = findViewById(R.id.highScoreText);

        modeClassic = findViewById(R.id.modeClassic);
        modeSpeed = findViewById(R.id.modeSpeed);
        modeSudden = findViewById(R.id.modeSudden);
        modeDaily = findViewById(R.id.modeDaily);
        modeCards = new LinearLayout[]{modeClassic, modeSpeed, modeSudden, modeDaily};

        // Update daily label if already played
        DailyChallengeManager dcm = DailyChallengeManager.getInstance(this);
        TextView dailyLabel = findViewById(R.id.dailyLabel);
        if (dcm.hasPlayedToday()) {
            dailyLabel.setText("✅ DONE");
        }
    }

    private void setupModeSelector() {
        View.OnClickListener modeClickListener = v -> {
            int id = v.getId();
            if (id == R.id.modeClassic) selectedMode = GameMode.CLASSIC;
            else if (id == R.id.modeSpeed) selectedMode = GameMode.SPEED_ROUND;
            else if (id == R.id.modeSudden) selectedMode = GameMode.SUDDEN_DEATH;
            else if (id == R.id.modeDaily) {
                // Check if already played today
                DailyChallengeManager dcm = DailyChallengeManager.getInstance(this);
                if (dcm.hasPlayedToday()) {
                    // Still allow selection but show feedback
                }
                selectedMode = GameMode.DAILY_CHALLENGE;
            }

            updateModeSelection();
        };

        for (LinearLayout card : modeCards) {
            card.setOnClickListener(modeClickListener);
        }
    }

    private void updateModeSelection() {
        // Reset all cards
        for (LinearLayout card : modeCards) {
            card.setBackgroundResource(R.drawable.bg_mode_card);
        }

        // Highlight selected
        LinearLayout selected;
        switch (selectedMode) {
            case SPEED_ROUND: selected = modeSpeed; break;
            case SUDDEN_DEATH: selected = modeSudden; break;
            case DAILY_CHALLENGE: selected = modeDaily; break;
            default: selected = modeClassic; break;
        }
        selected.setBackgroundResource(R.drawable.bg_mode_card_selected);
    }

    private void setupNavigation() {
        findViewById(R.id.navStats).setOnClickListener(v -> {
            startActivity(new Intent(this, StatsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        findViewById(R.id.navAchievements).setOnClickListener(v -> {
            startActivity(new Intent(this, AchievementsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        findViewById(R.id.navLeaderboard).setOnClickListener(v -> {
            startActivity(new Intent(this, LeaderboardActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        findViewById(R.id.navSkins).setOnClickListener(v -> {
            startActivity(new Intent(this, SkinsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        findViewById(R.id.settingsBtn).setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }

    private void setupButtons() {
        Button startBtn = findViewById(R.id.startBtn);
        Button exitBtn = findViewById(R.id.exitBtn);

        startBtn.setOnClickListener(v -> {
            Animation press = AnimationUtils.loadAnimation(this, R.anim.button_press);
            press.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationRepeat(Animation animation) {}
                @Override
                public void onAnimationEnd(Animation animation) {
                    Intent intent = new Intent(MainActivity.this, GameActivity.class);
                    intent.putExtra("gameMode", selectedMode.name());
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }
            });
            v.startAnimation(press);
        });

        exitBtn.setOnClickListener(v -> finishAffinity());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHighScore();
        updateModeSelection();

        // Refresh daily status
        DailyChallengeManager dcm = DailyChallengeManager.getInstance(this);
        TextView dailyLabel = findViewById(R.id.dailyLabel);
        if (dcm.hasPlayedToday()) {
            dailyLabel.setText("✅ DONE");
        } else {
            dailyLabel.setText("DAILY");
        }
    }

    private void loadHighScore() {
        StatsManager stats = StatsManager.getInstance(this);
        int highScore = stats.getOverallHighScore();
        // Also check legacy key
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int legacyHigh = prefs.getInt(HIGH_SCORE_KEY, 0);
        highScoreText.setText(String.valueOf(Math.max(highScore, legacyHigh)));
    }
}