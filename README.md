# Tap Before It Explodes 💣

**Tap Before It Explodes** is a fast-paced, high-stakes Android game where you must defuse bombs by tapping the correct wires before the time runs out! Featuring a sleek Neon Cyberpunk Bomb Lab aesthetic, the game tests your reflexes, pattern recognition, and ability to stay calm under pressure.

## 🚀 Features

*   **Intense Gameplay:** Defuse bombs by following instructions and tapping the correct colored wires.
*   **Multiple Game Modes:**
    *   **💣 Classic:** The standard bomb defusal experience. Survive as many rounds as you can.
    *   **⚡ Speed Round:** Less time on the clock. Think fast, tap faster!
    *   **💀 Sudden Death:** One mistake, and it's game over. Precision is key.
    *   **🎯 Daily Challenge:** A unique setup each day to test your skills against the world.
*   **Strategic Power-ups:**
    *   **❄️ Freeze:** Temporarily halts the countdown timer.
    *   **2️⃣ Double Points:** Doubles the score earned for a successful defusal.
    *   **🛡️ Shield:** Protects you from a single wrong tap.
*   **Neon Cyberpunk UI:** A visually stunning interface with rich gradient backgrounds, glowing neon wire buttons, glassmorphism cards, and dynamic entrance animations.
*   **Progression & Customization:**
    *   Track your **Stats** and high scores.
    *   Unlock **Achievements** and earn badges.
    *   Compete on the **Leaderboard**.
    *   Customize your experience with unlockable **Skins**.

## 🎨 Design & UI

The game recently underwent a comprehensive UI overhaul to achieve a "Neon Cyberpunk" feel:
*   Vibrant neon glows on interactive elements.
*   Premium gradient buttons and backgrounds.
*   Glassmorphism overlays for cards and overlays.
*   Smooth, dramatic animations (pulsing bomb, staggered UI entrances).

## 🛠️ Built With

*   **Android SDK (Java)**
*   **XML Layouts & Drawables**
*   **Custom Views** (e.g., Animated Countdown Arc)

## 🎮 How to Play

1.  Select a **Game Mode** from the Main Menu.
2.  Pay close attention to the **Instruction** (e.g., "CUT THE RED WIRE").
3.  Tap the corresponding **Wire Button** before the **Countdown Timer** reaches zero.
4.  Use **Power-ups** strategically to survive longer rounds.
5.  Don't tap the wrong wire, or... **BOOM!** 💥

## 📋 Prerequisites

To effectively build and run this project, make sure you have the following installed:
*   **Android Studio** (Koala or later recommended)
*   **Java Development Kit (JDK) 11** or higher
*   **Android SDK Requirements:**
    *   Minimum SDK: `API 21` (Android 5.0 Lollipop)
    *   Target SDK: `API 36`

## 🚀 Building & Running

1.  **Clone the Repository:**
    ```bash
    git clone https://github.com/yourusername/TapBeforeExplode.git
    ```
2.  **Open in Android Studio:**
    *   Launch Android Studio.
    *   Select `File > Open...` and choose the cloned `TapBeforeExplode` directory.
3.  **Sync Gradle:**
    *   Wait for Android Studio to index the project and sync Gradle dependencies automatically.
    *   If it doesn't run automatically, click `File > Sync Project with Gradle Files` (or the elephant icon in the toolbar).
4.  **Run the App:**
    *   Connect an Android device with USB Debugging enabled, or start an Android Emulator (AVD) running at least API 21.
    *   Click the **▶ Run (Shift + F10)** button in the top toolbar to build and deploy the app.

## 🏗️ Project Structure & Important Details

This project follows a clean architecture within the standard Android structural pattern:

*   **`activities/`**: Contains all the UI controllers (`MainActivity`, `GameActivity`, `GameOverActivity`, etc.). They manage interactions, screen transitions, and handle business logic delegation.
*   **`game/`**: Holds core game logic and enumerations (e.g., `GameMode`).
*   **`managers/`**: Contains helper singletons to deal with persistance and logical handling cleanly:
    *   `StatsManager`: Tracks player statistics and high scores securely via `SharedPreferences`.
    *   `DailyChallengeManager`: Controls logic for unique daily presets.
*   **`views/`**: Houses all custom-drawn Android Views (like the smooth `CountdownCircleView` wrapping the bomb emoji).
*   **`res/`**: A heavily customized resources folder including XML files for Neon Cybermorphism themes:
    *   `drawable/` contains our layered `<layer-list>` files powering the glowing button aesthetics, gradients, and glassmorphism.
    *   `anim/` hosts definitions for our custom pulsing, zooming, and staggered entrance animations.

---
*Defuse. Survive. Repeat.*
