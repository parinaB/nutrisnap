# Nutrition Data Sources & Provenance

NutriSnap adheres strictly to **nutritional accuracy and data provenance**. Every food record displayed, calculated, or logged by the user is linked to its authentic verified origin.

---

## 1. Primary Source: Indian Food Composition Tables (IFCT 2017)

- **Publishing Authority**: National Institute of Nutrition (ICMR-NIN), Indian Council of Medical Research, Department of Health Research, Ministry of Health and Family Welfare, Government of India.
- **Reference**: Longvah, T., Ananthan, R., Bhaskarachary, K., & Venkaiah, K. (2017). *Indian Food Composition Tables*. National Institute of Nutrition, Hyderabad.
- **Access Method & Integration**:
  - ICMR-NIN does not provide an open public REST API for IFCT.
  - NutriSnap bundles a verified offline pre-populated Room database (`ifct_foods.json`) comprising 150+ staple Indian food items across key nutritional groups:
    - Cereals & Millets (Rice, Atta, Ragi, Bajra, Oats, Poha)
    - Pulses & Legumes (Chana dal, Moong dal, Tur dal, Rajma, Soya chunks, Black chana)
    - Green Leafy Vegetables (Spinach/Palak, Fenugreek/Methi, Amaranth/Chaulai)
    - Other Vegetables (Bhindi/Okra, Cauliflower/Gobhi, Potato/Aloo, Carrot/Gajar, Cucumber)
    - Fruits (Banana/Kela, Apple/Seb, Guava/Amrood, Papaya/Papita)
    - Milk & Dairy Products (Cow milk, Buffalo milk, Curd/Dahi, Paneer, Ghee)
    - Nuts & Oilseeds (Almonds/Badam, Peanuts/Moongphali)
    - Animal Foods (Hen eggs, Chicken breast, Rohu fish)
- **Standard Household Measures**:
  - Each IFCT entry includes authentic Indian household measures with exact gram mappings (e.g., 1 medium roti = 35g, 1 standard katori dal = 150g, 1 cup cooked rice = 158g, 1 glass milk = 240ml).
- **Attribution**: Displayed on all cards and breakdown screens as `IFCT 2017 (ICMR-NIN)`.

---

## 2. Secondary Source: USDA FoodData Central (FDC)

- **Publishing Authority**: U.S. Department of Agriculture, Agricultural Research Service.
- **Endpoint**: `https://api.nal.usda.gov/fdc/v1/foods/search`
- **Data Types Queried**: `Foundation` and `SR Legacy` datasets (highest analytical precision).
- **Nutrient Mapping**:
  | Internal Nutrient | USDA Nutrient ID | Unit |
  | :--- | :--- | :--- |
  | Energy / Calories | 1008 | kcal |
  | Protein | 1003 | g |
  | Total Fat | 1004 | g |
  | Carbohydrate | 1005 | g |
  | Total Dietary Fiber | 1079 | g |
  | Total Sugars | 2000 / 1063 | g |
  | Fatty acids, total saturated | 1258 | g |
  | Calcium (Ca) | 1087 | mg |
  | Iron (Fe) | 1089 | mg |
  | Sodium (Na) | 1093 | mg |
  | Potassium (K) | 1092 | mg |
- **API Key Configuration**:
  - Configurable in app settings.
  - Defaults to `DEMO_KEY` (rate limit: 30 requests/hour, 50 requests/day).
- **Attribution**: Marked as `USDA FoodData Central (FDC ID: xxxxx)`.

---

## 3. Strict Transparency & Missing Data Rule

**NON-NEGOTIABLE RULE**: NutriSnap never fabricates missing nutritional parameters.
- If a database record does not contain an iron, sodium, or sugar value, the field is retained as `null` in memory and displayed as `Unavailable` / `N/A` in the user interface.
- It is NEVER defaulted to `0.0` or a random estimated number.
- Scaled portions use the linear formula:
  \[
  \text{Nutrient Consumed} = \frac{\text{Nutrient per 100g} \times \text{Consumed Quantity (g)}}{100}
  \]
