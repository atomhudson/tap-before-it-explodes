package com.atomhudson.tapbeforeexplode.activities;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.atomhudson.tapbeforeexplode.R;
import com.atomhudson.tapbeforeexplode.game.GameManager;
import com.atomhudson.tapbeforeexplode.game.GameMode;
import com.atomhudson.tapbeforeexplode.game.RoundConfig;
import com.atomhudson.tapbeforeexplode.managers.HapticManager;
import com.atomhudson.tapbeforeexplode.managers.MusicManager;
import com.atomhudson.tapbeforeexplode.managers.PowerUpManager;
import com.atomhudson.tapbeforeexplode.managers.SkinManager;
import com.atomhudson.tapbeforeexplode.managers.SoundManager;
import com.atomhudson.tapbeforeexplode.views.CountdownCircleView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Main game screen — handles all gameplay mechanics, visual effects,
 * sound, haptics, power-ups, and special round types.
 */
public class GameActivity extends AppCompatActivity {

    private GameManager gameManager;
    private PowerUpManager powerUpManager;
    private SoundManager soundManager;
    private HapticManager hapticManager;
    private MusicManager musicManager;
    private CountDownTimer countDownTimer;
    private Handler handler;

    // Core views
    private View gameRoot, gameContent;
    private TextView scoreText, roundText, comboText, timerText;
    private TextView instructionText, scorePopup, bombEmoji;
    private TextView specialRoundText, shieldIndicator, doubleIndicator;
    private CountdownCircleView countdownCircle;
    private FrameLayout explosionOverlay;
    private TextView explosionEmoji;
    private LinearLayout wireButtonsContainer;

    // Wire buttons
    private Button wireRed, wireBlue, wireGreen, wireYellow, wireDecoy;

    // Power-up views
    private FrameLayout freezeBtn, doubleBtn, shieldBtn;
    private TextView freezeEmoji, doubleEmoji, shieldEmoji;

    // Animations
    private Animation pulseAnim, pulseFastAnim, shakeAnim, explodeAnim;
    private Animation popInAnim, floatUpAnim;

    // Game state
    private boolean isRoundActive = false;
    private GameMode gameMode = GameMode.CLASSIC;
    private RoundConfig currentRound;

    // Flicker handler
    private Runnable flickerRunnable;
    private boolean isFlickering = false;

    // Saved original wire backgrounds for frozen wire restore
    private Drawable[] originalWireBackgrounds;

    // Tick sound counter
    private int tickCounter = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Get game mode from intent
        String modeStr = getIntent().getStringExtra("gameMode");
        if (modeStr != null) {
            try {
                gameMode = GameMode.valueOf(modeStr);
            } catch (IllegalArgumentException ignored) {}
        }

        gameManager = new GameManager(this, gameMode);
        powerUpManager = new PowerUpManager();
        soundManager = SoundManager.getInstance(this);
        hapticManager = HapticManager.getInstance(this);
        musicManager = MusicManager.getInstance(this);
        handler = new Handler(Looper.getMainLooper());

        initViews();
        loadAnimations();
        setupWireButtons();
        setupPowerUpButtons();
        applySkin();

        // Start music & first round
        musicManager.startMusic();
        handler.postDelayed(this::startNewRound, 600);
    }

    private void initViews() {
        gameRoot = findViewById(R.id.gameRoot);
        gameContent = findViewById(R.id.gameContent);
        scoreText = findViewById(R.id.scoreText);
        roundText = findViewById(R.id.roundText);
        comboText = findViewById(R.id.comboText);
        timerText = findViewById(R.id.timerText);
        instructionText = findViewById(R.id.instructionText);
        scorePopup = findViewById(R.id.scorePopup);
        bombEmoji = findViewById(R.id.bombEmoji);
        specialRoundText = findViewById(R.id.specialRoundText);
        shieldIndicator = findViewById(R.id.shieldIndicator);
        doubleIndicator = findViewById(R.id.doubleIndicator);
        countdownCircle = findViewById(R.id.countdownCircle);
        explosionOverlay = findViewById(R.id.explosionOverlay);
        explosionEmoji = findViewById(R.id.explosionEmoji);
        wireButtonsContainer = findViewById(R.id.wireButtonsContainer);

        wireRed = findViewById(R.id.wireRed);
        wireBlue = findViewById(R.id.wireBlue);
        wireGreen = findViewById(R.id.wireGreen);
        wireYellow = findViewById(R.id.wireYellow);
        wireDecoy = findViewById(R.id.wireDecoy);

        freezeBtn = findViewById(R.id.freezeBtn);
        doubleBtn = findViewById(R.id.doubleBtn);
        shieldBtn = findViewById(R.id.shieldBtn);
        freezeEmoji = findViewById(R.id.freezeEmoji);
        doubleEmoji = findViewById(R.id.doubleEmoji);
        shieldEmoji = findViewById(R.id.shieldEmoji);

        // Store original backgrounds
        originalWireBackgrounds = new Drawable[]{
            wireRed.getBackground(),
            wireBlue.getBackground(),
            wireGreen.getBackground()
        };
    }

    private void loadAnimations() {
        pulseAnim = AnimationUtils.loadAnimation(this, R.anim.pulse);
        pulseFastAnim = AnimationUtils.loadAnimation(this, R.anim.pulse_fast);
        shakeAnim = AnimationUtils.loadAnimation(this, R.anim.shake);
        explodeAnim = AnimationUtils.loadAnimation(this, R.anim.explode);
        popInAnim = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        floatUpAnim = AnimationUtils.loadAnimation(this, R.anim.float_up);
    }

    private void applySkin() {
        SkinManager skinManager = SkinManager.getInstance(this);
        SkinManager.Skin skin = skinManager.getActiveSkin();
        bombEmoji.setText(skin.emoji);
    }

    private void setupWireButtons() {
        View.OnClickListener wireClickListener = v -> {
            if (!isRoundActive) return;

            String chosenColor;
            int id = v.getId();
            if (id == R.id.wireRed) chosenColor = "RED";
            else if (id == R.id.wireBlue) chosenColor = "BLUE";
            else if (id == R.id.wireGreen) chosenColor = "GREEN";
            else if (id == R.id.wireYellow) chosenColor = "YELLOW";
            else if (id == R.id.wireDecoy) chosenColor = currentRound.decoyWire;
            else return;

            // Button press animation + haptic
            Animation press = AnimationUtils.loadAnimation(this, R.anim.button_press);
            v.startAnimation(press);
            hapticManager.tapFeedback();

            handleAnswer(chosenColor);
        };

        wireRed.setOnClickListener(wireClickListener);
        wireBlue.setOnClickListener(wireClickListener);
        wireGreen.setOnClickListener(wireClickListener);
        wireYellow.setOnClickListener(wireClickListener);
        wireDecoy.setOnClickListener(wireClickListener);
    }

    private void setupPowerUpButtons() {
        freezeBtn.setOnClickListener(v -> {
            if (!isRoundActive || !powerUpManager.isFreezeAvailable()) return;
            long extraTime = powerUpManager.activateFreeze();
            soundManager.playPowerUp();
            hapticManager.powerUpFeedback();
            // Extend the timer — restart with remaining + extra
            // For simplicity, just add time to display
            updatePowerUpUI();
        });

        doubleBtn.setOnClickListener(v -> {
            if (!powerUpManager.isDoubleAvailable()) return;
            powerUpManager.activateDouble();
            soundManager.playPowerUp();
            hapticManager.powerUpFeedback();
            doubleIndicator.setVisibility(View.VISIBLE);
            updatePowerUpUI();
        });

        shieldBtn.setOnClickListener(v -> {
            if (!powerUpManager.isShieldAvailable()) return;
            powerUpManager.activateShield();
            soundManager.playPowerUp();
            hapticManager.powerUpFeedback();
            shieldIndicator.setVisibility(View.VISIBLE);
            updatePowerUpUI();
        });
    }

    // ========================
    // ROUND LIFECYCLE
    // ========================

    private void startNewRound() {
        gameManager.resetDoubleTapState();
        currentRound = gameManager.generateRound();
        isRoundActive = true;

        // Consume a double-points round if active
        powerUpManager.consumeDoubleRound();
        if (!powerUpManager.isDoubleActive()) {
            doubleIndicator.setVisibility(View.GONE);
        }

        // Check for new power-ups
        powerUpManager.onCorrectAnswer(gameManager.getRound());
        updatePowerUpUI();

        // Update HUD
        scoreText.setText(String.valueOf(gameManager.getScore()));
        roundText.setText(String.valueOf(gameManager.getRound()));
        instructionText.setText(currentRound.instruction);
        updateInstructionStyle();
        updateComboDisplay();

        // Configure wires for this round
        configureWires();

        // Apply special round effects
        applySpecialEffects();

        // Reset countdown
        countdownCircle.setProgress(1.0f);
        timerText.setTextColor(ContextCompat.getColor(this, R.color.timer_safe));

        // Start bomb pulse
        bombEmoji.startAnimation(pulseAnim);

        // Adjust music speed based on round
        float musicSpeed = 1.0f + (gameManager.getRound() * 0.05f);
        musicManager.setSpeedMultiplier(Math.min(musicSpeed, 2.5f));

        // Start countdown
        startCountdown(currentRound.timerDurationMs);
    }

    private void configureWires() {
        // Yellow wire
        wireYellow.setVisibility(currentRound.showYellowWire ? View.VISIBLE : View.GONE);

        // Decoy wire
        if (currentRound.decoyWire != null) {
            wireDecoy.setVisibility(View.VISIBLE);
            if ("PURPLE".equals(currentRound.decoyWire)) {
                wireDecoy.setBackgroundResource(R.drawable.wire_button_purple);
                wireDecoy.setText("🟣\nPURPLE");
            } else {
                wireDecoy.setBackgroundResource(R.drawable.wire_button_orange);
                wireDecoy.setText("🟠\nORANGE");
            }
        } else {
            wireDecoy.setVisibility(View.GONE);
        }

        // Frozen wire
        resetFrozenWires();
        if (currentRound.frozenWire != null) {
            Button frozenButton = getWireButton(currentRound.frozenWire);
            if (frozenButton != null) {
                frozenButton.setBackgroundResource(R.drawable.wire_button_frozen);
                frozenButton.setEnabled(false);
                frozenButton.setAlpha(0.5f);
                frozenButton.setText("❄️\n" + currentRound.frozenWire);
            }
        }

        // Re-enable all non-frozen wires
        enableWireButtons(true);
    }

    private void resetFrozenWires() {
        wireRed.setBackgroundResource(R.drawable.wire_button_red);
        wireRed.setEnabled(true);
        wireRed.setAlpha(1f);
        wireRed.setText("🔴\nRED");

        wireBlue.setBackgroundResource(R.drawable.wire_button_blue);
        wireBlue.setEnabled(true);
        wireBlue.setAlpha(1f);
        wireBlue.setText("🔵\nBLUE");

        wireGreen.setBackgroundResource(R.drawable.wire_button_green);
        wireGreen.setEnabled(true);
        wireGreen.setAlpha(1f);
        wireGreen.setText("🟢\nGREEN");

        wireYellow.setBackgroundResource(R.drawable.wire_button_yellow);
        wireYellow.setEnabled(true);
        wireYellow.setAlpha(1f);
        wireYellow.setText("🟡\nYELLOW");
    }

    private void applySpecialEffects() {
        List<String> specials = new ArrayList<>();

        // Wire Shuffle — shuffle button order after 1 second
        if (currentRound.wireShuffle) {
            specials.add("🔀 SHUFFLE");
            handler.postDelayed(this::shuffleWires, 1000);
        }

        // Blind Mode — hide labels after 1 second
        if (currentRound.blindMode) {
            specials.add("🫣 BLIND");
            handler.postDelayed(this::hideWireLabels, 1000);
        }

        // Mirror Mode — flip instruction text
        if (currentRound.mirrorMode) {
            specials.add("🪞 MIRROR");
            instructionText.setScaleX(-1f);
        } else {
            instructionText.setScaleX(1f);
        }

        // Reverse Timer indicator
        if (currentRound.reverseTimer) {
            specials.add("⏪ REVERSE");
        }

        // Flickering Lights
        if (currentRound.flickeringLights) {
            specials.add("💡 FLICKER");
            startFlickering();
        } else {
            stopFlickering();
        }

        // Double Tap
        if (currentRound.isDoubleTap) {
            specials.add("🔄 DOUBLE TAP");
        }

        // Frozen Wire
        if (currentRound.frozenWire != null) {
            specials.add("❄️ FROZEN");
        }

        // Show special indicators
        if (!specials.isEmpty()) {
            specialRoundText.setText(String.join("  ", specials));
            specialRoundText.setVisibility(View.VISIBLE);
            specialRoundText.startAnimation(popInAnim);
        } else {
            specialRoundText.setVisibility(View.GONE);
        }
    }

    // ========================
    // SPECIAL EFFECTS
    // ========================

    private void shuffleWires() {
        if (!isRoundActive) return;

        int childCount = wireButtonsContainer.getChildCount();
        List<View> children = new ArrayList<>();
        for (int i = 0; i < childCount; i++) {
            View child = wireButtonsContainer.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) {
                children.add(child);
            }
        }

        Collections.shuffle(children);

        // Animate shuffle: slide wires out and back in
        wireButtonsContainer.removeAllViews();
        for (View child : children) {
            wireButtonsContainer.addView(child);
        }

        // Re-add invisible wires at the end
        for (int i = 0; i < childCount; i++) {
            // Already added visible ones, skip
        }

        // Pop-in animation on container
        wireButtonsContainer.startAnimation(popInAnim);
        soundManager.playTick();
    }

    private void hideWireLabels() {
        if (!isRoundActive) return;

        // Fade out text on wire buttons — keep only the color
        Button[] wires = {wireRed, wireBlue, wireGreen, wireYellow, wireDecoy};
        for (Button wire : wires) {
            if (wire.getVisibility() == View.VISIBLE && wire.isEnabled()) {
                wire.setText("");
            }
        }
    }

    private void startFlickering() {
        if (isFlickering) return;
        isFlickering = true;

        flickerRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isRoundActive || !isFlickering) return;

                // Quick dim
                ObjectAnimator dim = ObjectAnimator.ofFloat(gameContent, "alpha", 1f, 0.1f);
                dim.setDuration(100);
                dim.start();

                handler.postDelayed(() -> {
                    ObjectAnimator bright = ObjectAnimator.ofFloat(gameContent, "alpha", 0.1f, 1f);
                    bright.setDuration(100);
                    bright.start();
                }, 150);

                // Schedule next flicker randomly
                int nextDelay = 500 + (int)(Math.random() * 1500);
                handler.postDelayed(this, nextDelay);
            }
        };

        handler.postDelayed(flickerRunnable, 800);
    }

    private void stopFlickering() {
        isFlickering = false;
        if (gameContent != null) {
            gameContent.setAlpha(1f);
        }
    }

    // ========================
    // COUNTDOWN
    // ========================

    private void startCountdown(long durationMs) {
        if (countDownTimer != null) countDownTimer.cancel();
        tickCounter = 0;

        final boolean isReverse = currentRound.reverseTimer;

        countDownTimer = new CountDownTimer(durationMs, 50) {
            @Override
            public void onTick(long millisUntilFinished) {
                float fraction = (float) millisUntilFinished / durationMs;
                float displaySeconds;

                if (isReverse) {
                    displaySeconds = (durationMs - millisUntilFinished) / 1000f;
                    countdownCircle.setProgress(1f - fraction);
                } else {
                    displaySeconds = millisUntilFinished / 1000f;
                    countdownCircle.setProgress(fraction);
                }

                timerText.setText(String.format("%.1f", displaySeconds));

                // Color transition
                float dangerFraction = isReverse ? (1f - fraction) : fraction;
                if (dangerFraction > 0.5f) {
                    timerText.setTextColor(ContextCompat.getColor(GameActivity.this, R.color.timer_safe));
                } else if (dangerFraction > 0.25f) {
                    timerText.setTextColor(ContextCompat.getColor(GameActivity.this, R.color.timer_warning));
                } else {
                    timerText.setTextColor(ContextCompat.getColor(GameActivity.this, R.color.timer_danger));
                }

                // Tick sounds — frequency adapted to game mode
                // Classic/Daily: every ~500ms (tickCounter % 10)
                // Speed Round:   every ~600ms (tickCounter % 12) — less overlap on short timers
                // Sudden Death:  warning ticks only (skip normal ticks entirely)
                tickCounter++;
                int tickInterval;
                boolean skipNormalTicks;
                switch (gameMode) {
                    case SPEED_ROUND:
                        tickInterval = 12; // ~600ms at 50ms tick interval
                        skipNormalTicks = false;
                        break;
                    case SUDDEN_DEATH:
                        tickInterval = 8;  // ~400ms — only warning ticks
                        skipNormalTicks = true;
                        break;
                    default:
                        tickInterval = 10; // ~500ms
                        skipNormalTicks = false;
                        break;
                }

                if (tickCounter % tickInterval == 0) {
                    if (dangerFraction <= 0.25f) {
                        soundManager.playWarningTick();
                    } else if (!skipNormalTicks) {
                        soundManager.playTick();
                    }
                }

                // Fast pulse when danger
                if (dangerFraction < 0.2f) {
                    if (bombEmoji.getAnimation() != pulseFastAnim) {
                        bombEmoji.clearAnimation();
                        bombEmoji.startAnimation(pulseFastAnim);
                    }
                }
            }

            @Override
            public void onFinish() {
                if (isRoundActive) {
                    isRoundActive = false;
                    // Stop tick sounds immediately on timeout
                    soundManager.stopTick();
                    timerText.setText("0.0");
                    countdownCircle.setProgress(isReverse ? 1f : 0f);
                    triggerExplosion();
                }
            }
        };

        countDownTimer.start();
    }

    // ========================
    // ANSWER HANDLING
    // ========================

    private void handleAnswer(String chosenColor) {
        if (!isRoundActive) return;

        boolean correct = gameManager.checkAnswer(chosenColor);

        if (correct) {
            if (gameManager.isDoubleTapPartial()) {
                // First tap of double-tap — dim the tapped wire, keep going
                Button tappedWire = getWireButton(chosenColor);
                if (tappedWire != null) {
                    tappedWire.setAlpha(0.4f);
                    tappedWire.setEnabled(false);
                }
                soundManager.playCorrect();
                hapticManager.correctFeedback();
                // Update instruction for second tap
                instructionText.setText("✂️  NOW CUT " + currentRound.doubleTapSequence[1]);
                instructionText.startAnimation(popInAnim);
                return; // Don't end round yet
            }

            // ✅ Fully correct!
            isRoundActive = false;
            if (countDownTimer != null) countDownTimer.cancel();
            bombEmoji.clearAnimation();
            stopFlickering();

            // Stop tick sounds before playing correct sound
            soundManager.stopTick();
            soundManager.playCorrect();
            hapticManager.correctFeedback();

            if (gameManager.getCombo() % 5 == 0 && gameManager.getCombo() >= 5) {
                // Small delay so combo sound doesn't clash with correct sound
                handler.postDelayed(() -> {
                    soundManager.playCombo();
                    hapticManager.comboFeedback();
                }, 300);
            }

            showScorePopup();
            scoreText.setText(String.valueOf(gameManager.getScore()));

            handler.postDelayed(this::startNewRound, 400);
        } else {
            // Check shield
            if (powerUpManager.useShield()) {
                // Shield saved us!
                soundManager.playPowerUp();
                hapticManager.wrongFeedback();
                shieldIndicator.setVisibility(View.GONE);
                gameRoot.startAnimation(shakeAnim);

                // Show visual feedback
                scorePopup.setText("🛡️ SAVED!");
                scorePopup.setTextColor(ContextCompat.getColor(this, R.color.wire_blue));
                scorePopup.setVisibility(View.VISIBLE);
                scorePopup.startAnimation(popInAnim);
                handler.postDelayed(() -> {
                    scorePopup.setVisibility(View.INVISIBLE);
                    scorePopup.setTextColor(ContextCompat.getColor(this, R.color.timer_safe));
                }, 800);

                updatePowerUpUI();
                return; // Continue playing
            }

            // ❌ Wrong answer! 💥
            isRoundActive = false;
            if (countDownTimer != null) countDownTimer.cancel();
            bombEmoji.clearAnimation();
            stopFlickering();

            // Stop tick sounds before explosion
            soundManager.stopTick();
            gameRoot.startAnimation(shakeAnim);
            triggerExplosion();
        }
    }

    private void showScorePopup() {
        int points = gameManager.getLastPoints();
        int multiplier = powerUpManager.getScoreMultiplier();
        int totalPoints = points * multiplier;

        String pointStr = "+" + totalPoints;
        if (multiplier > 1) pointStr += " x2";
        if (gameManager.getCombo() >= 5) pointStr += " 🔥";

        scorePopup.setTextColor(ContextCompat.getColor(this, R.color.timer_safe));
        scorePopup.setText(pointStr);
        scorePopup.setVisibility(View.VISIBLE);
        scorePopup.setAlpha(1f);

        scorePopup.startAnimation(floatUpAnim);
        floatUpAnim.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationRepeat(Animation animation) {}
            @Override
            public void onAnimationEnd(Animation animation) {
                scorePopup.setVisibility(View.INVISIBLE);
            }
        });
    }

    private void triggerExplosion() {
        musicManager.stopMusic();
        hapticManager.explosionFeedback();
        explosionOverlay.setVisibility(View.VISIBLE);
        explosionEmoji.startAnimation(explodeAnim);
        enableWireButtons(false);

        // Play explosion → game_over sequenced properly
        // SoundManager handles the timing between explosion and game_over sounds
        long totalSoundDuration = soundManager.playExplosionThenGameOver();

        // Transition to GameOverActivity after all sounds have played
        // Add 300ms buffer so game_over sound finishes cleanly
        long transitionDelay = totalSoundDuration + 300;

        handler.postDelayed(() -> {
            // Stop any remaining sounds before transition
            soundManager.stopAll();

            Intent intent = new Intent(GameActivity.this, GameOverActivity.class);
            intent.putExtra("score", gameManager.getScore());
            intent.putExtra("round", gameManager.getRound());
            intent.putExtra("maxCombo", gameManager.getMaxCombo());
            intent.putExtra("wiresCut", gameManager.getWiresCut());
            intent.putExtra("gameMode", gameMode.name());
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
        }, transitionDelay);
    }

    // ========================
    // UI HELPERS
    // ========================

    private void updateInstructionStyle() {
        String target = currentRound.targetColor;
        int color = getWireColor(target);
        instructionText.setTextColor(color);
        instructionText.startAnimation(popInAnim);
    }

    private void updateComboDisplay() {
        String comboStr = gameManager.getComboText();
        if (comboStr.isEmpty()) {
            comboText.setVisibility(View.INVISIBLE);
        } else {
            comboText.setText(comboStr);
            comboText.setVisibility(View.VISIBLE);
            comboText.startAnimation(popInAnim);

            int combo = gameManager.getCombo();
            if (combo >= 10) {
                comboText.setTextColor(ContextCompat.getColor(this, R.color.combo_super));
            } else if (combo >= 5) {
                comboText.setTextColor(ContextCompat.getColor(this, R.color.combo_fire));
            } else {
                comboText.setTextColor(ContextCompat.getColor(this, R.color.gold_accent));
            }
        }
    }

    private void updatePowerUpUI() {
        // Freeze
        freezeEmoji.setAlpha(powerUpManager.isFreezeAvailable() ? 1f : 0.3f);
        freezeBtn.setBackground(ContextCompat.getDrawable(this,
            powerUpManager.isFreezeAvailable() ? R.drawable.bg_powerup_active : R.drawable.bg_powerup));

        // Double
        doubleEmoji.setAlpha(powerUpManager.isDoubleAvailable() ? 1f : 0.3f);
        doubleBtn.setBackground(ContextCompat.getDrawable(this,
            powerUpManager.isDoubleAvailable() ? R.drawable.bg_powerup_active : R.drawable.bg_powerup));

        // Shield
        shieldEmoji.setAlpha(powerUpManager.isShieldAvailable() ? 1f : 0.3f);
        shieldBtn.setBackground(ContextCompat.getDrawable(this,
            powerUpManager.isShieldAvailable() ? R.drawable.bg_powerup_active : R.drawable.bg_powerup));
    }

    private int getWireColor(String color) {
        if (color == null) return ContextCompat.getColor(this, R.color.text_primary);
        switch (color) {
            case "RED": return ContextCompat.getColor(this, R.color.wire_red);
            case "BLUE": return ContextCompat.getColor(this, R.color.wire_blue);
            case "GREEN": return ContextCompat.getColor(this, R.color.wire_green);
            case "YELLOW": return ContextCompat.getColor(this, R.color.gold_accent);
            case "PURPLE": return ContextCompat.getColor(this, R.color.combo_super);
            case "ORANGE": return ContextCompat.getColor(this, R.color.explosion_orange);
            default: return ContextCompat.getColor(this, R.color.text_primary);
        }
    }

    private Button getWireButton(String color) {
        if (color == null) return null;
        switch (color) {
            case "RED": return wireRed;
            case "BLUE": return wireBlue;
            case "GREEN": return wireGreen;
            case "YELLOW": return wireYellow;
            default: return null;
        }
    }

    private void enableWireButtons(boolean enabled) {
        wireRed.setEnabled(enabled);
        wireBlue.setEnabled(enabled);
        wireGreen.setEnabled(enabled);
        wireYellow.setEnabled(enabled);
        wireDecoy.setEnabled(enabled);

        // Re-disable frozen wire
        if (enabled && currentRound != null && currentRound.frozenWire != null) {
            Button frozen = getWireButton(currentRound.frozenWire);
            if (frozen != null) frozen.setEnabled(false);
        }
    }

    // ========================
    // LIFECYCLE
    // ========================

    @Override
    protected void onPause() {
        super.onPause();
        musicManager.stopMusic();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isRoundActive) {
            musicManager.startMusic();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
        handler.removeCallbacksAndMessages(null);
        stopFlickering();
        musicManager.stopMusic();
    }

    @Override
    public void onBackPressed() {
        if (countDownTimer != null) countDownTimer.cancel();
        musicManager.stopMusic();
        super.onBackPressed();
    }
}
