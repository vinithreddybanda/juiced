# Juiced

An Android-first music experience built with Kotlin and Jetpack Compose.

## Current milestone: UI foundation

- Animated kinetic-type splash screen.
- Liquid-glass-inspired surfaces and floating five-item dock.
- Three accent palettes: Mint, Violet and Amber.
- Light and dark appearance.
- Five destinations only: Home, Library, Search, Charts and Account.
- No backend, provider integration, or sample music data in this milestone.

## Build

Requires JDK 17 and Android SDK 35.

```bash
gradle :app:assembleDebug
```

The GitHub Actions workflow builds a debug APK on pushes to `main` and retains the artifact for three days.

## Glass and motion research

The visual direction is informed by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) (Apache-2.0, approximately 4.6k stars in the research snapshot) and [NEORUAA/Glasmio](https://github.com/NEORUAA/Glasmio). This first milestone uses native Compose surfaces and gradients rather than adding an unverified rendering dependency. Dedicated shader-backed backdrop rendering can be evaluated after baseline UI and device performance are validated.

## Scope

This is a front-end foundation only. Search is an input-only surface; library and charts show honest empty states. No fake tracks, fabricated listening stats, network calls, accounts, or playback are included yet.
