# Architecture & Engineering Guide: NutriSnap

NutriSnap is structured following the principles of **Clean Architecture** and **MVVM (Model-View-ViewModel)** to ensure strict separation of concerns, maintainability, testability, and deterministic data flow.

---

## 1. Architectural Layers

### Presentation Layer (`com.nutrisnap.presentation`)
- **Jetpack Compose & Material 3**: Declarative UI, reactive state binding.
- **Navigation Compose**: Centralized single-activity routing via `NavGraph` and `Screen` sealed hierarchy.
- **ViewModels (`@HiltViewModel`)**: Expose read-only `StateFlow<UiState>` to composables. State transitions are deterministic and thread-safe.
- **Components**: Reusable design components (`NutriCards`, `NutrientProgressBars`, `AttributionBadge`, `NutriSnapBottomBar`).

### Domain Layer (`com.nutrisnap.domain`)
- **Entities & Models**: Pure Kotlin models devoid of Android framework dependencies (`FoodItem`, `MealRecord`, `UserProfile`, `NutritionTarget`, `DailyNutritionSummary`, `Recommendation`, `WeeklyDietPlan`).
- **Calculators**:
  - `NutritionCalculator`: Implements Mifflin-St Jeor BMR, PAL multiplier, TDEE, and ICMR-NIN 2020 RDA targets.
  - `PortionScaler`: Implements linear nutrient scaling formula:
    \[
    \text{Nutrient}_{\text{portion}} = \frac{\text{Nutrient}_{100\text{g}} \times \text{Quantity (g)}}{100}
    \]
    Strictly preserves `null` values when nutrient data is missing from source tables.
- **Engines**:
  - `AllergyFilter`: Pure deterministic hard restriction filter eliminating foods containing allergens or violating dietary preferences.
  - `RecommendationEngine`: Identifies nutrient gaps and generates traceable recommendation records.
  - `DietPlannerEngine`: Generates weekly meal plans with specified gram weights and meal substitutions.
- **Repository Interfaces**: Clean contracts decoupling the domain from the data layer (`FoodRepository`, `MealRepository`, `UserProfileRepository`).

### Data Layer (`com.nutrisnap.data`)
- **Local Persistence (`com.nutrisnap.data.local`)**:
  - Room database (`NutriSnapDatabase`) with tables: `user_profile`, `food_items`, `meal_records`, and `meal_food_items`.
  - Type converters for enumerations, lists, and standard measures.
  - Database pre-population callback populating verified IFCT 2017 foods from `assets/database/ifct_foods.json`.
- **Remote Networking (`com.nutrisnap.data.remote`)**:
  - Retrofit 2 interface `UsdaFdcApiService` querying USDA FoodData Central search endpoints.
  - DTO mapping converting remote JSON payloads to internal `FoodItem` models while preserving USDA FDC IDs.
- **Machine Learning (`com.nutrisnap.data.ml`)**:
  - `ImagePreprocessor`: Exif rotation correction, square center-cropping, and bilinear scaling to 224×224 RGB tensors.
  - `FoodClassifier`: TensorFlow Lite Interpreter executing the on-device model, paired with an image-feature heuristic fallback.
- **Repository Implementations (`com.nutrisnap.data.repository`)**:
  - `FoodRepositoryImpl`, `MealRepositoryImpl`, `UserProfileRepositoryImpl` orchestrating data sources.

---

## 2. Data Flow Architecture

```
User Action (Compose UI)
       │
       ▼
ViewModel.event()
       │
       ▼
Domain UseCase / Calculator / Repository Contract
       │
       ▼
Data Layer (Room Database / Retrofit API / TFLite Classifier)
       │
       ▼
Domain Models (FoodItem, MealRecord, DailyNutritionSummary)
       │
       ▼
ViewModel updates StateFlow<UiState>
       │
       ▼
Compose UI recomposes reactively
```

---

## 3. Dependency Injection Graph (Hilt)

- `DatabaseModule`: Provides application `CoroutineScope`, `NutriSnapDatabase`, and DAOs (`UserProfileDao`, `FoodItemDao`, `MealRecordDao`).
- `NetworkModule`: Provides configured `OkHttpClient` with logging, `Retrofit` instance, and `UsdaFdcApiService`.
- `RepositoryModule`: Binds domain repository interfaces to data layer implementations as singletons.
