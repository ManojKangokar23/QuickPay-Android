# QUICKPAY — Smart Supermarket Self-Checkout (Android Prototype)

**Tagline:** Shop More. Wait Less.  
**Category:** Retail Technology / Smart Self-Checkout (B2B2C)  
**Target Region (Pilot Concept):** Mysuru & Karnataka, India

QuickPay is a native **Kotlin + Jetpack Compose** Android prototype demonstrating how supermarket shoppers can scan packaged products, weigh loose staples via a simulated smart scale, track their budget, apply promo codes, complete simulated digital payments, and exit using an HMAC-signed QR Exit Pass.

> **Prototype Disclaimer:** OTP login, Bluetooth/Wi-Fi weighing scale readings, UPI/card payment authorizations, store POS sync indicators, and EAS/RFID security notices are simulated locally for demonstration purposes. Do not use this prototype for real payments or live store security.

---

## Key Features

- **Onboarding & Demo Sign-In:** Multi-slide walkthrough with instant one-tap demo login and simulated OTP flow.
- **Home Dashboard:** Demo store switcher (Mysuru, Mangaluru, Bengaluru), live cart progress, interactive budget tracker, loose-staples banner, promo offers hub, and popular/recommended carousels.
- **Smart Barcode Scanner:** Real-time **CameraX + ML Kit** scanning (EAN-13, EAN-8, UPC-A, UPC-E, Code 128, QR) at 720p for smooth performance, flashlight toggle, manual barcode lookup, and demo scan presets.
- **Demo Barcodes Screen:** Searchable, filterable list of sample product barcodes with one-tap **Copy**, a high-contrast large **Display** dialog (scannable by another device), and **Test in Scanner** shortcut. Includes an unknown barcode (`9999999999999`) for negative testing.
- **Product Catalogue:** 34 realistic supermarket SKUs across 10 categories with search (English & Kannada), category filters, loose-grocery filter, and price sorting.
- **Simulated Smart Weighing Scale:** Pair simulated BLE/Wi-Fi store scales, tare/adjust loose grocery weights (`rice`, `wheat`, `dal`, `produce`), and edit loose weights directly in the cart (`-0.25 kg` / `+0.25 kg`).
- **Digital Cart & Checkout:** Automatic basket discounts + interactive promo codes (`MYSURU10`, `QUICK50`, `FRESH20`), budget exceedance alerts, and simulated UPI/Card/Wallet checkout.
- **HMAC-Signed QR Exit Pass & Verification:** Generates single-use expiring QR exit passes with SHA-256 HMAC demo signatures, live countdown timer, optional live QR camera scanner for gate staff, anti-reuse checks, and tamper detection.
- **History, Digital Receipts & Buy Again:** Persistent local receipts with itemized breakdown, Android share intent, and one-tap reorder.
- **Bilingual & Adaptive Theming:** Full **English** and **Kannada (`ಕನ್ನಡ`)** localization plus **Light**, **Dark**, and **System** Material 3 themes.
- **B2B Store Impact Preview:** Projected queue time savings, paper receipt reductions, and POS adapter overview in Profile & Settings.

---

## Tech Stack & Architecture

- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **Architecture:** MVVM (`QuickPayViewModel`, `StateFlow`, `QuickPayRepository`)
- **Local Persistence:** Room (`QuickPayDatabase` with KSP + indexed queries) & DataStore Preferences
- **Scanning & Codes:** CameraX 1.5, Google ML Kit Barcode Scanning, ZXing Core (with LRU bitmap caching)
- **Concurrency:** Kotlin Coroutines & Flow (`Dispatchers.Default` for DB mapping, search, and QR/barcode encoding)

```text
app/src/main/java/com/example/
├── components/   # Reusable Compose UI, CameraX preview, custom Canvas logo/badges, QR card
├── data/         # SeedCatalog (34 SKUs), DataStore prefs, hardware/payment/POS bridges
├── database/     # Room entities, indexed DAOs, QuickPayDatabase
├── models/       # @Immutable domain models & enums
├── navigation/   # NavHost, bottom tabs, routes
├── repository/   # QuickPayRepository & cart/verification logic
├── ui/
│   ├── screens/  # Home, Catalog, Scanner, Scale, Demo Barcodes, Cart, Checkout, Pass, Verify, History, Profile
│   └── theme/    # Material 3 ColorScheme, Typography, Shapes
├── utils/        # AppStrings (EN/KN), FormatUtils (ThreadLocal), QrCodeUtils (HMAC + LRU cache)
└── viewmodel/    # QuickPayViewModel & memoized UI state
```

---

## Getting Started

### Prerequisites
- **Android Studio** (recent version supporting AGP 9.1 / Kotlin 2.4 / JDK 11+)
- **Android SDK 36** (minimum device API 24)

### Build & Run Locally
1. Clone this repository and open it in **Android Studio**.
2. Sync Gradle and let dependencies download automatically.
3. No paid API keys are required to run the core QuickPay demo. (Optional: if you extend the app with secrets later, copy `.env.example` to `.env`.)
4. Run the `app` configuration on an emulator or physical Android device.

### Running Automated Tests
Run all unit and Robolectric Compose UI tests on the JVM (no emulator required):

```bash
./gradlew :app:testDebugUnitTest
```

Or to assemble a debug APK:

```bash
./gradlew :app:assembleDebug
```

---

## Competition Demo Flow (2–3 Minutes)
1. **Splash & Onboarding:** Swipe or tap **Skip / Get Started**, then tap **Instant Demo Login**.
2. **Home Dashboard:** Show **QuickMart Supermarket (Mysuru — Demo Store)**, Shopping Progress, Budget Tracker, and Promo Offers.
3. **Scan & Demo Barcodes:** Open **Scan** -> tap **Demo Barcodes** to copy/display large scannable barcodes or tap **Test in Scanner** (e.g., Amul Milk `8901262010016`).
4. **Smart Scale:** Weigh *Mysore Sona Masoori Rice (Loose)* (`₹65/kg`) at `2.50 kg` (`₹162.50`) and add to cart.
5. **Cart & Checkout:** Adjust loose weight, apply `MYSURU10` or `QUICK50`, and tap **Proceed to Checkout → Simulate Successful Payment**.
6. **Exit Verification:** Show the HMAC-signed QR Exit Pass -> open **Exit Verification** -> verify once (`VERIFIED`), scan again (`ALREADY REDEEMED`), and tap **Test Tampered QR** (`TAMPERED QR SIGNATURE`).
7. **Localization & Theme:** Switch between **English / ಕನ್ನಡ** and **Light / Dark** in **Profile & Settings**.

---

## Publishing Checklist for GitHub
- `.env`, keystores (`*.jks`, `*.keystore`, `debug.keystore*`), APKs/AABs, and build outputs are excluded via `.gitignore`.
- No hardcoded private API keys or credentials exist in the codebase.
- `.github/workflows/android-ci.yml` runs `./gradlew :app:testDebugUnitTest` automatically on pushes and pull requests.
