package com.atomhudson.tapbeforeexplode.activities;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.managers.AchievementManager;

public class AchievementsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_achievements);

        findViewById(R.id.backBtn).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        AchievementManager am = AchievementManager.getInstance(this);

        TextView progressText = findViewById(R.id.progressText);
        progressText.setText(am.getUnlockedCount() + "/" + am.getTotalCount());

        LinearLayout container = findViewById(R.id.achievementsContainer);

        for (AchievementManager.Achievement achievement : AchievementManager.ALL_ACHIEVEMENTS) {
            boolean unlocked = am.isUnlocked(achievement.id);
            addAchievementCard(container, achievement, unlocked);
        }
    }

    private void addAchievementCard(LinearLayout container, AchievementManager.Achievement a, boolean unlocked) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(unlocked ? R.drawable.bg_achievement_card : R.drawable.bg_achievement_locked);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 8;
        card.setLayoutParams(params);
        card.setPadding(32, 24, 32, 24);
        card.setAlpha(unlocked ? 1f : 0.5f);

        // Name + description column
        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView name = new TextView(this);
        name.setText(a.name);
        name.setTextColor(ContextCompat.getColor(this, unlocked ? R.color.text_primary : R.color.text_muted));
        name.setTextSize(16);
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView desc = new TextView(this);
        desc.setText(a.description);
        desc.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        desc.setTextSize(12);

        textCol.addView(name);
        textCol.addView(desc);

        // Status icon
        TextView status = new TextView(this);
        status.setText(unlocked ? "✅" : "🔒");
        status.setTextSize(20);

        card.addView(textCol);
        card.addView(status);
        container.addView(card);
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
