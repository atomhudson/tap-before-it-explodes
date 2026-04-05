package com.atomhudson.tapbeforeexplode.activities;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.game.GameMode;
import com.atomhudson.tapbeforeexplode.managers.DailyChallengeManager;
import com.atomhudson.tapbeforeexplode.managers.StatsManager;

/**
 * Displays all game statistics in a card-based layout.
 */
public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        findViewById(R.id.backBtn).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        StatsManager stats = StatsManager.getInstance(this);
        DailyChallengeManager dcm = DailyChallengeManager.getInstance(this);
        LinearLayout container = findViewById(R.id.statsContainer);

        // Overall stats
        addSectionHeader(container, "OVERALL");
        addStatRow(container, "Total Games", String.valueOf(stats.getTotalGames()));
        addStatRow(container, "Total Wires Cut", String.valueOf(stats.getTotalWiresCut()));
        addStatRow(container, "Total Score", String.valueOf(stats.getTotalScore()));
        addStatRow(container, "Average Score", String.format("%.1f", stats.getAverageScore()));
        addStatRow(container, "Longest Streak", String.valueOf(stats.getLongestStreak()));
        addStatRow(container, "Best Round", String.valueOf(stats.getBestRound()));

        // Per-mode high scores
        addSectionHeader(container, "HIGH SCORES");
        addStatRow(container, "💣 Classic", String.valueOf(stats.getHighScore(GameMode.CLASSIC)));
        addStatRow(container, "⚡ Speed", String.valueOf(stats.getHighScore(GameMode.SPEED_ROUND)));
        addStatRow(container, "💀 Sudden Death", String.valueOf(stats.getHighScore(GameMode.SUDDEN_DEATH)));
        addStatRow(container, "🎯 Daily", String.valueOf(stats.getHighScore(GameMode.DAILY_CHALLENGE)));

        // Games per mode
        addSectionHeader(container, "GAMES PLAYED");
        addStatRow(container, "💣 Classic", String.valueOf(stats.getGamesPlayed(GameMode.CLASSIC)));
        addStatRow(container, "⚡ Speed", String.valueOf(stats.getGamesPlayed(GameMode.SPEED_ROUND)));
        addStatRow(container, "💀 Sudden Death", String.valueOf(stats.getGamesPlayed(GameMode.SUDDEN_DEATH)));
        addStatRow(container, "🎯 Daily", String.valueOf(stats.getGamesPlayed(GameMode.DAILY_CHALLENGE)));

        // Daily challenge
        addSectionHeader(container, "DAILY CHALLENGE");
        addStatRow(container, "🔥 Daily Streak", String.valueOf(dcm.getDailyStreak()));
        addStatRow(container, "Today's Best", String.valueOf(dcm.getTodayBestScore()));
    }

    private void addSectionHeader(LinearLayout container, String title) {
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
        header.setTextSize(11);
        header.setLetterSpacing(0.15f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = 32;
        params.bottomMargin = 8;
        header.setLayoutParams(params);
        container.addView(header);
    }

    private void addStatRow(LinearLayout container, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.bg_score_card);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.bottomMargin = 6;
        row.setLayoutParams(rowParams);
        row.setPadding(40, 28, 40, 28);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        labelView.setTextSize(14);
        labelView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        valueView.setTextSize(18);
        valueView.setTypeface(null, android.graphics.Typeface.BOLD);

        row.addView(labelView);
        row.addView(valueView);
        container.addView(row);
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
