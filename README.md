# NutriSnap — AI-Powered Personalised Nutrition & Diet Tracking

NutriSnap is a data-driven Android application engineered in Kotlin and Jetpack Compose. It bridges verified scientific nutrition data (ICMR-NIN Indian Food Composition Tables & USDA FoodData Central) with on-device computer vision (TensorFlow Lite), explainable recommendation algorithms, and comprehensive meal tracking.

---

## Key Highlights

- **Strict Nutritional Truthfulness**: NutriSnap never generates fabricated calorie estimates, fake database records, or ungrounded recommendations. If a micronutrient value is unavailable in verified databases, it remains transparently labeled as `Unavailable` / `N/A`.
- **Verified Offline Nutrition Dataset**: Embedded pre-populated Room database containing 150+ staple Indian foods from the **Indian Food Composition Tables (IFCT 2017)** published by ICMR-NIN, complete with authentic Indian standard household measures (katoris, rotis, cups).
- **USDA FoodData Central Integration**: Live REST API integration querying foundation and legacy datasets with custom API key configuration.
- **On-Device Food Vision Pipeline**: CameraX capture interface and TensorFlow Lite classifier with confidence scoring, label-to-nutrition resolution, and an intuitive manual fallback.
- **Scientific Nutrition Engine**: Grounded in the **ICMR-NIN 2020 Recommended Dietary Allowances (RDA)** and Mifflin-St Jeor energy expenditure equations.
- **Explainable Recommendations & Diet Planner**: Traceable rule-based engine that identifies actual intake shortfalls and generates 7-day meal plans adhering to strict zero-tolerance allergen restrictions.

---

## Application Screens

1. **Splash Screen**: Brand identity and automatic onboarding verification.
2. **Onboarding Flow**: 4-step wizard collecting biometrics (Sex, Age, Height, Weight), PAL, Goals, Preferences, Allergies, and live BMR/TDEE calculation preview.
3. **Home Dashboard**: Real-time calorie ring, animated macro progress bars, quick meal log actions, today's logged meals list, and smart suggestions.
4. **Camera / Food Capture**: CameraX viewfinder with autofocus, flash control, lens flipping, and gallery image picker.
5. **Food Recognition Results**: Displays detected dishes with match confidence percentages, neural/heuristic detection badges, and quick confirmation.
6. **Portion Confirmation**: Standard household measures selector (katori, roti, cup, grams) and real-time mathematically scaled nutrition preview.
7. **Nutritional Breakdown**: Complete macro and micronutrient table (calcium, iron, sodium, potassium, sugars, saturated fat) with database provenance badge.
8. **Meal Logging**: Assigns portions to Breakfast, Lunch, Dinner, or Snacks with timestamp and Room persistence.
9. **Meal History & Diary**: Day-by-day calendar navigation, logged food diary with deletion options, and 7-day calorie adherence trend.
10. **Daily Nutrition Dashboard**: Energy distribution bar (% Carbs, % Protein, % Fat) and micronutrient adequacy status.
11. **Personalised Recommendations**: Categorized suggestions (Protein, Fibre, Iron, Calcium) with traceable explanations and 1-tap logging.
12. **Diet Planner**: 7-day daily meal plan (Breakfast, Lunch, Dinner, Snack) with exact ingredient weights and alternative meal swapping.
13. **Food Search & Manual Entry**: Instant offline search over IFCT staples, online USDA FoodData Central lookup, and custom food creator.
14. **Personal Profile**: Biometric summary, BMI calculation with Asian Indian cut-offs, BMR, TDEE, and ICMR-NIN RDA targets.
15. **Settings & Methodology**: Profile editor, USDA FDC API key configuration, database licensing details, and clinical safety disclaimers.

---

## Tech Stack & Architecture

- **Language**: Kotlin 2.1
- **UI Framework**: Jetpack Compose with Material 3 Design
- **Architecture**: Clean Architecture + MVVM (Presentation, Domain, Data)
- **Dependency Injection**: Hilt (Dagger)
- **Persistence**: Room Database with pre-populated asset loading
- **Networking**: Retrofit 2 + OkHttp 3 + Gson
- **Camera**: CameraX (Camera2, Lifecycle, View)
- **Machine Learning**: TensorFlow Lite / LiteRT
- **Asynchronous**: Kotlin Coroutines & StateFlow

---

## Documentation Index

- [Architecture & Design Details](ARCHITECTURE.md)
- [Nutrition Data Sources & Provenance](DATA_SOURCES.md)
- [Scientific Nutrition Methodology](NUTRITION_METHODOLOGY.md)
- [Food Recognition Model Documentation](MODEL_DOCUMENTATION.md)
- [Build & Setup Guide](SETUP.md)
