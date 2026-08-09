<div align="center">

# 📱 Numerix – Calculator App
### **Prodigy InfoTech Android App Development Internship (Task-01)**

**A native, high-performance Android calculator engineered with Kotlin, Jetpack Compose, and Material Design 3.**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![UI Framework](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Architecture](https://img.shields.io/badge/Architecture-ViewModel%20%2B%20StateFlow-0052CC?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/topic/architecture)
[![Build System](https://img.shields.io/badge/Build-Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org)

</div>

---

## 📌 Executive Summary

**Numerix** is an everyday calculator application developed for the **Prodigy InfoTech Android Development Internship Program (Task-01)** under repository naming convention **`PRODIGY_AD_01`**.

Built using modern **Jetpack Compose**, **Material 3**, **ViewModel & StateFlow** architecture, and spring physics micro-animations, Numerix provides real-time mathematical expression evaluation, continuous operation chaining, robust error handling (such as division by zero), and automatic adaptation to system Light/Dark mode and Material You dynamic wallpaper accent colors.

---

## 📸 Screenshots

<div align="center">

| ☀️ Light Mode | 🌙 Dark Mode |
| :---: | :---: |
| <img src="assets/light.png" width="360" alt="Numerix Light Mode" /> | <img src="assets/dark.png" width="360" alt="Numerix Dark Mode" /> |

</div>

---

## ✨ Key Features & Technical Highlights

- 🧮 **Basic & Extended Operations**: Supports Addition (`+`), Subtraction (`-`), Multiplication (`×`), Division (`÷`), Percentage (`%`), Sign Toggle (`±`), and Decimal (`.`).
- ⚡ **Continuous Calculation Chaining**: Allows continuous evaluation chaining (e.g. `5 + 3 = 8`, then tapping `× 2` evaluates `8 × 2 = 16`).
- 🎯 **Operator Precedence Handling**: Evaluates standard infix expressions enforcing operator hierarchy (`×` and `÷` prior to `+` and `-`).
- ⚠️ **Robust Error Handling**: Displays a non-blocking animated error banner (e.g., *"Cannot divide by zero"*) when performing illegal operations without application crashes.
- 🎨 **Auto System Light / Dark Theme**: Automatically synchronizes with system-wide Light and Dark mode settings (`isSystemInDarkTheme()`) and system status/navigation bar contrast.
- 🎨 **Material You Dynamic Color Accents**: Adapts to Android 12+ wallpaper dynamic color schemes (`dynamicDarkColorScheme` / `dynamicLightColorScheme`).
- 🔮 **Spring Physics Micro-animations**: Keypad buttons feature reactive spring scale physics (`0.93x`) on press state with custom rounded elevation surfaces (`28.dp`).
- 📜 **Calculation History Log**: Built-in history drawer recording past expressions and results with options to tap to reload or clear history.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin 2.x
- **UI Framework**: Jetpack Compose (Material Design 3)
- **State Management**: AndroidX `ViewModel`, `MutableStateFlow`, `StateFlow`
- **Build Tooling**: Gradle Kotlin DSL (`build.gradle.kts`) with R8 / ProGuard optimization
- **Min SDK**: 24 (Android 7.0 Nougat) | **Target SDK**: 37 (Android 15+)

---

## 📂 Repository Structure

```text
PRODIGY_AD_01/
 ├── assets/
 │   ├── light.png                      # Light mode app screenshot
 │   └── dark.png                       # Dark mode app screenshot
 ├── app/
 │   ├── src/
 │   │   ├── main/java/com/maheswara660/numerix/
 │   │   │   ├── MainActivity.kt        # Activity entry point with edge-to-edge
 │   │   │   ├── CalculatorViewModel.kt # ViewModel, expression evaluator & state logic
 │   │   │   ├── CalculatorUiState.kt   # UI State & History models
 │   │   │   └── ui/
 │   │   │       ├── CalculatorScreen.kt# Compose UI layout, header, grid & history sheet
 │   │   │       └── theme/             # Color tokens, Theme & Typography
 │   │   └── test/java/com/maheswara660/numerix/
 │   │       └── CalculatorViewModelTest.kt # Comprehensive unit test suite
 │   ├── proguard-rules.pro             # Production R8/ProGuard rules
 │   └── build.gradle.kts               # Module build configuration
 ├── build.gradle.kts                   # Root build script
 ├── settings.gradle.kts                # Project settings
 ├── .gitignore                         # Version control ignore rules
 └── README.md                          # Repository documentation
```

---

## 💻 Build & Run Instructions

### Prerequisites
- **Android Studio** (Ladybug / Koala / 2024.1+ recommended)
- **JDK 17** or **JDK 21**
- **Android SDK Platform 34+**

### Steps
1. **Clone the repository**:
   ```bash
   git clone https://github.com/Maheswara660/PRODIGY_AD_01.git
   cd PRODIGY_AD_01
   ```
2. **Open in Android Studio**: Select **Open** and choose the `PRODIGY_AD_01` project directory.
3. **Gradle Sync**: Allow Android Studio to sync dependencies automatically.
4. **Run**: Connect an Android physical device or start an emulator and click **Run** (`Shift + F10`).
5. **Run Unit Tests**:
   ```bash
   ./gradlew test
   ```

---

## 📜 Internship Compliance & Acknowledgment

This repository satisfies all requirements and submission criteria for **Task-01 (Calculator App)** of the **Prodigy InfoTech Android App Development Internship**:
- ✅ 100% functional, bug-free native Android app built with **Kotlin** and **Jetpack Compose**.
- ✅ Clean architecture, continuous calculation logic, error prevention, and unit test coverage.
- ✅ Standardized internship repository structure (**`PRODIGY_AD_01`**).

Special thanks to **Prodigy InfoTech** for providing this practical development opportunity.

---

## 👤 Author

**Rakamanda Maheswara Rao**  
GitHub: [@Maheswara660](https://github.com/Maheswara660)  
Internship Domain: **Android App Development (Prodigy InfoTech)**
