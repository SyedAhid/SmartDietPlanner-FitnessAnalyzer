# SmartDietPlanner-FitnessAnalyzer
JavaFX desktop app for BMI-based diet planning and fitness analysis — OOP Semester 2 project
## Team
- Syed Aahid Ali (25-SE-06)
- Muzammil Khan (25-SE-20)

**Course:** Object Oriented Programming
**Instructor:** Engr. Sidra Shafi
**Institution:** University of Engineering and Technology (UET) Taxila

## Features
- User profile creation (Male/Female inheritance hierarchy)
- BMI-based diet plan generation
- Fitness analysis with abstract `FitnessAnalyzer` class
- File-based data persistence (saved profiles)
- Smooth JavaFX UI with custom animations and theming

## Tech Stack
- Java (JDK 25)
- JavaFX 25 (Controls, FXML, Graphics)
- Built and run using VS Code (Java Extension Pack)

## Project Structure
src/
├── application/    → Main app, SceneManager, AppState, ThemeManager
├── components/     → Reusable UI components & animations
├── model/          → Data models
├── screens/        → App screens (Welcome, Profile, Diet, Result, etc.)
└── analysis/       → FitnessAnalyzer and related logic

## Setup & Running (VS Code)

1. **Install prerequisites:**
   - JDK 25 or later
   - [VS Code](https://code.visualstudio.com/) with the **Extension Pack for Java**
   - [JavaFX SDK](https://openjfx.io/) (extract it anywhere, e.g. `D:/JavaFX25`)

2. **Clone this repository:**
git clone https://github.com/SyedAhid/SmartDietPlanner-FitnessAnalyzer.git

3. **Update JavaFX path:**
   Open `.vscode/settings.json` and point it to your local JavaFX `lib` folder:
```json
   {
       "java.project.referencedLibraries": [
           "YOUR_PATH/JavaFX25/lib/javafx.base.jar",
           "YOUR_PATH/JavaFX25/lib/javafx.controls.jar",
           "YOUR_PATH/JavaFX25/lib/javafx.fxml.jar",
           "YOUR_PATH/JavaFX25/lib/javafx.graphics.jar"
       ]
   }
```
   Also update `.vscode/launch.json` → `vmArgs` `--module-path` to match the same path.

4. **Run:**
   Open the project folder in VS Code, then press `F5` (or use the Run panel → "Run JavaFX").

## Screenshots
See the `/screenshots` folder for UI previews.

## Report
See the full project report included in this repository.

## Notes
This project was originally scaffolded in Eclipse and later migrated to VS Code. The `.vscode` configuration in this repo reflects the working, non-modular JavaFX setup (no `module-info.java`) used for the final build.
