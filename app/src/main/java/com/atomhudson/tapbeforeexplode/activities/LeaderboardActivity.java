package com.atomhudson.tapbeforeexplode.activities;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.managers.LeaderboardManager;

import java.util.List;

public class LeaderboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        findViewById(R.id.backBtn).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        LeaderboardManager lm = LeaderboardManager.getInstance(this);
        LinearLayout container = findViewById(R.id.leaderboardContainer);
        List<LeaderboardManager.LeaderboardEntry> entries = lm.getEntries();

        if (entries.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No scores yet!\nPlay a game to get on the board.");
            empty.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, 100, 0, 0);
            container.addView(empty);
            return;
        }

        for (int i = 0; i < entries.size(); i++) {
            addLeaderboardRow(container, i + 1, entries.get(i));
        }
    }

    private void addLeaderboardRow(LinearLayout container, int rank, LeaderboardManager.LeaderboardEntry entry) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.bg_score_card);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 6;
        row.setLayoutParams(params);
        row.setPadding(32, 24, 32, 24);

        // Rank
        String rankEmoji;
        int rankColor;
        if (rank == 1) { rankEmoji = "🥇"; rankColor = R.color.gold_accent; }
        else if (rank == 2) { rankEmoji = "🥈"; rankColor = R.color.text_secondary; }
        else if (rank == 3) { rankEmoji = "🥉"; rankColor = R.color.combo_fire; }
        else { rankEmoji = "#" + rank; rankColor = R.color.text_muted; }

        TextView rankView = new TextView(this);
        rankView.setText(rankEmoji);
        rankView.setTextSize(rank <= 3 ? 22 : 16);
        rankView.setTextColor(ContextCompat.getColor(this, rankColor));
        rankView.setMinWidth(60);

        // Name + mode + date
        LinearLayout infoCol = new LinearLayout(this);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        infoCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        infoCol.setPadding(16, 0, 0, 0);

        TextView nameView = new TextView(this);
        nameView.setText(entry.name);
        nameView.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        nameView.setTextSize(16);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView metaView = new TextView(this);
        metaView.setText(entry.mode + " · R" + entry.round + " · " + entry.date);
        metaView.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
        metaView.setTextSize(11);

        infoCol.addView(nameView);
        infoCol.addView(metaView);

        // Score
        TextView scoreView = new TextView(this);
        scoreView.setText(String.valueOf(entry.score));
        scoreView.setTextColor(ContextCompat.getColor(this, rank <= 3 ? R.color.gold_accent : R.color.text_primary));
        scoreView.setTextSize(20);
        scoreView.setTypeface(null, android.graphics.Typeface.BOLD);

        row.addView(rankView);
        row.addView(infoCol);
        row.addView(scoreView);
        container.addView(row);
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
