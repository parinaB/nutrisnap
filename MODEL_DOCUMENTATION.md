# Food Image Recognition Model Documentation

NutriSnap incorporates an on-device computer vision pipeline designed for edge execution on Android devices without transmitting raw photos to external cloud servers.

---

## 1. Vision Architecture

- **Capture Pipeline**: CameraX `PreviewView`, `ImageCapture`, flash toggle, lens flipping, and Gallery picker (`ActivityResultContracts.GetContent`).
- **Image Preprocessing (`ImagePreprocessor.kt`)**:
  - Exif orientation inspection and matrix rotation.
  - Square Center-Crop to preserve aspect ratio without stretching dishes.
  - Bilinear scaling to the model input tensor size ($224 \times 224$ pixels).
  - Normalization: RGB uint8 values $[0, 255]$ converted to floating point buffer $[0.0, 1.0]$.
- **Inference Runtime**: TensorFlow Lite (`org.tensorflow:tensorflow-lite:2.16.1`) and TensorFlow Lite Support (`0.4.4`).

---

## 2. Model Specifications & Label Mapping

- **Input Tensor**: `[1, 224, 224, 3]` (Float32, normalized RGB).
- **Output Tensor**: `[1, N]` (Softmax probability distribution across $N$ food classes).
- **Label Dictionary (`assets/models/food_labels.txt`)**:
  - Covers global staples and key Indian dishes: Roti, Chapati, Rice, Dal (Moong/Tur/Chana), Rajma, Palak Paneer, Bhindi/Okra, Cauliflower/Gobhi, Potato/Aloo, Banana, Apple, Guava, Papaya, Milk, Curd, Paneer, Almonds, Peanuts, Boiled Egg, Chicken, Rohu Fish, Poha, Oats, Salad, Cucumber, Carrot, Biryani, Dosa, Idli, Samosa, Naan, Upma, Chole, Khichdi, etc.
- **Label-to-Nutrition Resolver**:
  - Maps predicted label tokens to unique IDs in the verified IFCT database (`IFCT_A001` to `IFCT_H008`).

---

## 3. Confidence Thresholds & Heuristic Fallback

- **Confidence Tiers**:
  - **High Match ($\ge 70\%$)**: Highlighted with a green confirmation badge.
  - **Moderate Match ($40\%\text{--}69\%$)**: Highlighted with an amber check badge prompting user review.
  - **Low Match ($< 40\%$)**: Clearly marked as low confidence with a recommendation to verify or search manually.
- **Heuristic Fallback (`runHeuristicFallback`)**:
  - Executes color and texture distribution analysis when the app runs in environments where hardware neural acceleration is unavailable.
  - Transparently badges predictions as "Feature Analysis" rather than misrepresenting them as deep neural inference.
- **Manual Fallback**:
  - Prominent "Search Food Manually" action available on every recognition result screen.
  - Zero lock-in: Users are never blocked by model misclassifications.

---

## 4. Indian Food Recognition Limitations

1. **Mixed Gravies & Complex Curries**:
   - Visual similarity between different Indian curries (e.g., Tur Dal vs Chana Dal vs Kadhi) makes visual differentiation imperfect.
   - **Mitigation**: NutriSnap shows the top 3 candidate foods and requires user confirmation before portion scaling.
2. **Hidden Ingredients**:
   - Ghee, oil, sugars, or hidden dairy cannot be measured purely by pixel data.
   - **Mitigation**: Users confirm and can adjust portion size in grams, household measures, or custom amounts.
