NutriPlan (FitFusion) — Smart Diet Planner & Fitness Analyzer
Overview
NutriPlan is a JavaFX desktop application that helps users calculate their Body Mass Index (BMI), understand their health category, and receive personalized diet and fitness recommendations. The app features a polished, animated UI with both Dark (Aurora Dark) and Light (Crystal Light) themes.
Features
    • Welcome Screen — Landing page with app overview, feature highlights, and navigation
    • Profile Screen — Input form for personal details (name, age, gender, height, weight)
    • Results Screen — Animated BMI gauge, health category, and metric breakdown
    • Diet Plan Screen — Personalized meal recommendations organized by meal type (Breakfast, Lunch, Dinner, Snacks)
    • Saved Profiles Screen — View, search, and manage previously saved health profiles
    • Theme Toggle — Switch between Dark and Light themes across the entire app
    • Smooth Animations — Slide, fade, scale, and spring-based transitions throughout
Tech Stack
    • Language: Java
    • UI Framework: JavaFX
    • Styling: CSS (custom Aurora Dark & Crystal Light themes)
    • Data Persistence: Java Object Serialization (profiles.txt)
Project Structure
src/
├── analysis/        # BMI calculation and fitness recommendation logic
├── application/      # App entry point, scene/theme management
├── components/       # Reusable UI components and animation utilities
├── model/             # Data models (Person, Male, Female, UserProfile)
├── screens/          # Individual screen implementations
└── module-info.java
How to Run
Prerequisites
    • JDK 17 or later
    • JavaFX SDK (matching your JDK version)
Steps
    1. Download and extract the JavaFX SDK from openjfx.io
    2. Open the project in your IDE (Eclipse / IntelliJ)
    3. Configure the JavaFX library/module path to point to the SDK's lib folder
    4. Run Main.java located in src/application/
Running from command line
javac --module-path "<path-to-javafx-sdk>/lib" --add-modules javafx.controls,javafx.fxml -d out src/module-info.java src/**/*.java

java --module-path "<path-to-javafx-sdk>/lib" --add-modules javafx.controls,javafx.fxml -cp out application.Main
Usage
    1. Launch the app — you'll land on the Welcome screen
    2. Click Start Analysis to enter your profile details
    3. View your BMI results with category and recommendations
    4. Explore your personalized Diet Plan
    5. Save your profile to revisit it later from Saved Profiles
    6. Toggle between Dark/Light themes using the icon in the navigation bar
Notes
    • Saved profiles are stored locally in profiles.txt using Java serialization
    • All five screens share a single application window with smooth directional transitions
Authors
    • Muzammil — [25-SE-20]   25-se-20@students.uettaxila.edu.pk
    • Syed Aahid Ali — [25-SE-06] 25-se-6@students.uettaxila.edu.pk
   2nd Semester Students of Software Engineering Department at University of Engineering & Technology (UET-Taxila)

