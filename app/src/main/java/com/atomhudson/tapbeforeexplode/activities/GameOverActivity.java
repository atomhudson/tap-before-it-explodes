package com.atomhudson.tapbeforeexplode.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.game.GameMode;
import com.atomhudson.tapbeforeexplode.managers.AchievementManager;
import com.atomhudson.tapbeforeexplode.managers.DailyChallengeManager;
import com.atomhudson.tapbeforeexplode.managers.LeaderboardManager;
import com.atomhudson.tapbeforeexplode.managers.SkinManager;
import com.atomhudson.tapbeforeexplode.managers.SoundManager;
import com.atomhudson.tapbeforeexplode.managers.StatsManager;

import android.os.Handler;
import android.os.Looper;

import java.util.Calendar;
import java.util.List;

/**
 * Game over screen — shows score, best, rounds, max combo.
 * Checks achievements, leaderboard qualification, skin unlocks.
 * Records stats and daily challenge results.
 */
public class GameOverActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "tap_before_explode_prefs";
    private static final String HIGH_SCORE_KEY = "high_score";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);

        int score = getIntent().getIntExtra("score", 0);
        int round = getIntent().getIntExtra("round", 0);
        int maxCombo = getIntent().getIntExtra("maxCombo", 0);
        int wiresCut = getIntent().getIntExtra("wiresCut", 0);
        String modeStr = getIntent().getStringExtra("gameMode");
        GameMode mode = GameMode.CLASSIC;
        try { mode = GameMode.valueOf(modeStr); } catch (Exception ignored) {}

        // Views
        TextView finalScoreText = findViewById(R.id.finalScoreText);
        TextView bestScoreText = findViewById(R.id.bestScoreText);
        TextView roundsText = findViewById(R.id.roundsText);
        TextView maxComboText = findViewById(R.id.maxComboText);
        TextView newRecordBadge = findViewById(R.id.newRecordBadge);
        TextView explosionEmoji = findViewById(R.id.explosionEmoji);
        TextView achievementToast = findViewById(R.id.achievementToast);
        TextView skinToast = findViewById(R.id.skinToast);
        Button playAgainBtn = findViewById(R.id.playAgainBtn);
        Button mainMenuBtn = findViewById(R.id.mainMenuBtn);

        // Set score values
        finalScoreText.setText(String.valueOf(score));
        roundsText.setText(String.valueOf(round));
        maxComboText.setText(String.valueOf(maxCombo));

        // Record stats
        StatsManager stats = StatsManager.getInstance(this);
        stats.recordGameResult(score, round, maxCombo, wiresCut, mode);

        // Check high score
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int highScore = prefs.getInt(HIGH_SCORE_KEY, 0);

        // Track how long to delay subsequent sounds
        long soundDelay = 0;
        SoundManager sm2 = SoundManager.getInstance(this);
        Handler soundHandler = new Handler(Looper.getMainLooper());

        if (score > highScore) {
            prefs.edit().putInt(HIGH_SCORE_KEY, score).apply();
            bestScoreText.setText(String.valueOf(score));
            newRecordBadge.setVisibility(View.VISIBLE);
            Animation popIn = AnimationUtils.loadAnimation(this, R.anim.pop_in);
            newRecordBadge.startAnimation(popIn);
            sm2.playNewRecord();
            soundDelay = sm2.getNewRecordDurationMs() + 200; // wait for celebration to finish
        } else {
            bestScoreText.setText(String.valueOf(highScore));
            newRecordBadge.setVisibility(View.GONE);
        }

        // Record daily challenge
        if (mode == GameMode.DAILY_CHALLENGE) {
            DailyChallengeManager.getInstance(this).recordDailyResult(score);
        }

        // Check achievements
        boolean isNight = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) >= 22
                       || Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 6;
        AchievementManager am = AchievementManager.getInstance(this);
        List<String> newAchievements = am.checkAchievements(score, round, maxCombo, stats, isNight, modeStr);

        if (!newAchievements.isEmpty()) {
            // Show first achievement toast — delay sound if new record is playing
            for (AchievementManager.Achievement a : AchievementManager.ALL_ACHIEVEMENTS) {
                if (newAchievements.contains(a.id)) {
                    achievementToast.setText("🏅 UNLOCKED: " + a.name);
                    achievementToast.setVisibility(View.VISIBLE);
                    achievementToast.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));

                    // Delay achievement sound if new record celebration is still playing
                    if (soundDelay > 0) {
                        soundHandler.postDelayed(() -> {
                            SoundManager.getInstance(GameOverActivity.this).playAchievement();
                        }, soundDelay);
                    } else {
                        sm2.playAchievement();
                    }
                    break;
                }
            }
        }

        // Check skin unlocks
        SkinManager sm = SkinManager.getInstance(this);
        List<String> newSkins = sm.checkUnlocks(stats, score, round, maxCombo);
        if (!newSkins.isEmpty()) {
            for (SkinManager.Skin skin : SkinManager.ALL_SKINS) {
                if (newSkins.contains(skin.id)) {
                    skinToast.setText("🎨 SKIN UNLOCKED: " + skin.name);
                    skinToast.setVisibility(View.VISIBLE);
                    skinToast.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));
                    break;
                }
            }
        }

        // Check leaderboard
        LeaderboardManager lm = LeaderboardManager.getInstance(this);
        if (lm.qualifiesForLeaderboard(score)) {
            promptForLeaderboardName(score, round, mode);
        }

        // Animations
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        explosionEmoji.startAnimation(pulse);
        View scoreCard = findViewById(R.id.scoreCard);
        scoreCard.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));

        // Navigation
        final GameMode finalMode = mode;
        playAgainBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, GameActivity.class);
            intent.putExtra("gameMode", finalMode.name());
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        });

        mainMenuBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            finish();
        });
    }

    private void promptForLeaderboardName(int score, int round, GameMode mode) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setHint("Your name");
        input.setTextColor(getColor(R.color.text_primary));
        input.setHintTextColor(getColor(R.color.text_muted));
        input.setPadding(40, 20, 40, 20);

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog)
            .setTitle("🏆 TOP 10!")
            .setMessage("Your score qualifies for the leaderboard!")
            .setView(input)
            .setPositiveButton("SAVE", (dialog, which) -> {
                String name = input.getText().toString().trim();
                if (name.isEmpty()) name = "Player";
                LeaderboardManager.getInstance(this).addEntry(name, score, round, mode.name());
            })
            .setNegativeButton("SKIP", null)
            .show();
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        finish();
    }
}
