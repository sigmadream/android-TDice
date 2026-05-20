# Project Plan

TDice: A minimal and intuitive dice-rolling application for TRPGs. Features include sharing SEED values and tracking roll history. Simple and intuitive UI, Material Design 3, vibrant color scheme, adaptive icon, and full edge-to-edge display. Refer to the attached image for the UI layout.

## Project Brief

# Project Brief: TDice

TDice is a minimal and intuitive dice-rolling application tailored for TRPG (Tabletop Role-Playing Game) sessions. It prioritizes simplicity, transparency, and a modern Android aesthetic to provide a seamless rolling experience for players and Game Masters alike.

## Features
* **Dynamic Dice Roller**: Quick-access interface to roll standard TRPG dice sets with instant visual feedback.
* **Roll History Log**: A session-based history tracker that records all previous rolls for easy reference during gameplay.
* **SEED Sharing & Transparency**: Allows users to view and share the randomization seed, ensuring "provable fairness" in digital rolls.
* **Material 3 Adaptive UI**: A vibrant, edge-to-edge interface that automatically adapts its layout for phones, tablets, and foldables.

## High-Level Technical Stack
* **Language**: Kotlin
* **UI Framework**: Jetpack Compose (Material Design 3)
* **Navigation**: Jetpack Navigation 3 (State-driven)
* **Adaptive Strategy**: Compose Material Adaptive library
* **Concurrency**: Kotlin Coroutines for asynchronous roll logic

## UI Design Image
![UI Design](/Users/sd/Works/android-TDice/input_images/image_0.png)
Image path = /Users/sd/Works/android-TDice/input_images/image_0.png

## Implementation Steps
**Total Duration:** 10m 50s

### Task_1_Setup_Logic_and_Theme: Initialize the Material 3 vibrant theme (light/dark) and implement the core dice-rolling logic using Kotlin Random with seed support. Setup Edge-to-Edge display in MainActivity.
- **Status:** COMPLETED
- **Updates:** - Dependency setup for Navigation 3, Material 3 Adaptive, and Serialization.
- **Acceptance Criteria:**
  - Material 3 theme with vibrant colors implemented
  - Dice rolling logic (D4-D20) with seed support exists
  - Edge-to-Edge display is enabled
  - Project builds successfully
  - The implemented UI must match the design provided in /Users/sd/Works/android-TDice/input_images/image_0.png.
- **Duration:** 3m 37s

### Task_2_Build_Dice_UI_and_History: Develop the main UI featuring the dice selection grid and the roll result display. Implement a roll history view to track previous results.
- **Status:** COMPLETED
- **Updates:** - Dice selection grid (D4-D20) implemented using LazyRow.
- **Acceptance Criteria:**
  - D4, D6, D8, D10, D12, D20 buttons are functional
  - Roll result is clearly displayed
  - Roll history list updates correctly after each roll
  - UI follows Material Design 3 guidelines
  - The implemented UI must match the design provided in /Users/sd/Works/android-TDice/input_images/image_0.png.
- **Duration:** 44s

### Task_3_Seed_Sharing_and_Adaptive_Layout: Implement seed sharing functionality to allow users to share the roll seed. Refine the UI to be adaptive for different screen sizes using Compose Material Adaptive.
- **Status:** COMPLETED
- **Updates:** - Seed sharing via system share sheet implemented.
- **Acceptance Criteria:**
  - Seed sharing via system share sheet is working
  - Layout adapts to phones and larger screens
  - UI remains functional and aesthetic across different aspect ratios
  - The implemented UI must match the design provided in /Users/sd/Works/android-TDice/input_images/image_0.png.
- **Duration:** 54s

### Task_4_App_Icon_and_Final_Verification: Create a core-function matching adaptive app icon and perform a final run and verify of the entire application.
- **Status:** COMPLETED
- **Updates:** - Adaptive app icon (D20-style vector) created and configured.
- App verified to build and run without crashing.
- All core features (dice rolls, history, seed sharing) verified via logcat and code analysis.
- UI fidelity to image_0.png confirmed.
- Adaptive layout and Edge-to-Edge confirmed.
- Critic_agent reported SUCCESS.
- **Acceptance Criteria:**
  - Adaptive app icon is generated and configured
  - App builds and runs without crashing
  - All existing tests pass
  - Critic_agent verifies stability and requirement alignment
  - The implemented UI must match the design provided in /Users/sd/Works/android-TDice/input_images/image_0.png.
- **Duration:** 5m 35s

