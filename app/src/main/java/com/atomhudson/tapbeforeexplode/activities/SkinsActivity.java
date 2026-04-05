package com.atomhudson.tapbeforeexplode.activities;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.managers.SkinManager;

public class SkinsActivity extends AppCompatActivity {

    private SkinManager skinManager;
    private LinearLayout skinsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_skins);

        skinManager = SkinManager.getInstance(this);
        skinsContainer = findViewById(R.id.skinsContainer);

        findViewById(R.id.backBtn).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        TextView skinCount = findViewById(R.id.skinCount);
        skinCount.setText(skinManager.getUnlockedCount() + "/" + SkinManager.ALL_SKINS.length);

        buildSkinCards();
    }

    private void buildSkinCards() {
        skinsContainer.removeAllViews();
        SkinManager.Skin activeSkin = skinManager.getActiveSkin();

        for (SkinManager.Skin skin : SkinManager.ALL_SKINS) {
            boolean unlocked = skinManager.isUnlocked(skin.id);
            boolean isActive = skin.id.equals(activeSkin.id);
            addSkinCard(skin, unlocked, isActive);
        }
    }

    private void addSkinCard(SkinManager.Skin skin, boolean unlocked, boolean isActive) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(isActive ? R.drawable.bg_mode_card_selected :
            (unlocked ? R.drawable.bg_achievement_card : R.drawable.bg_achievement_locked));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = 8;
        card.setLayoutParams(params);
        card.setPadding(32, 24, 32, 24);
        card.setAlpha(unlocked ? 1f : 0.5f);

        // Emoji
        TextView emoji = new TextView(this);
        emoji.setText(skin.emoji);
        emoji.setTextSize(32);
        emoji.setMinWidth(80);
        emoji.setGravity(Gravity.CENTER);

        // Info
        LinearLayout infoCol = new LinearLayout(this);
        infoCol.setOrientation(LinearLayout.VERTICAL);
        infoCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        infoCol.setPadding(16, 0, 0, 0);

        TextView name = new TextView(this);
        name.setText(skin.name);
        name.setTextColor(ContextCompat.getColor(this, unlocked ? R.color.text_primary : R.color.text_muted));
        name.setTextSize(16);
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView desc = new TextView(this);
        desc.setText(unlocked ? (isActive ? "✅ EQUIPPED" : "Tap to equip") : "🔒 " + skin.unlockDescription);
        desc.setTextColor(ContextCompat.getColor(this, isActive ? R.color.timer_safe :
            (unlocked ? R.color.text_secondary : R.color.text_muted)));
        desc.setTextSize(12);

        infoCol.addView(name);
        infoCol.addView(desc);

        card.addView(emoji);
        card.addView(infoCol);

        if (unlocked && !isActive) {
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> {
                skinManager.setActiveSkin(skin.id);
                Toast.makeText(this, skin.name + " equipped!", Toast.LENGTH_SHORT).show();
                buildSkinCards(); // Refresh
            });
        }

        skinsContainer.addView(card);
    }

    @Override
    public void onBackPressed() {
        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
