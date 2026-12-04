# Gym Tracker

An Android university coursework project built with Kotlin and Jetpack Compose. This is the original baseline before the planned UI/UX redesign.

## Features
- Record exercises, weights, repetitions and sets; calculate training volume.
- Mark exercises complete, finish workouts and view session history and weekly progress.
- Configure a weekly goal, profile photo and portfolio entries.
- Lithuanian and English resources, portrait and landscape layouts.
- Author business card, portfolio links and contact form using an email intent.

## Running
Open the root folder in Android Studio, install Android SDK 37, sync using the included Gradle wrapper (9.6.0; AGP 9.4.1), and run on a device or emulator (minimum API 24). Use a compatible JDK.

## Current limitations
Workout history and weekly goal are held in Compose memory and are not durably persisted. Profile portfolio entries use SharedPreferences and the profile photo is stored locally. The baseline has not been built or tested by the reviewer. A volume-calculation unit test is included; the example instrumentation test expects the namespace rather than the configured application ID and may fail.

## Publication review
This private baseline retains the original author profile photo, contact address, app ID and links; confirm consent before public release. The signed release bundle is excluded. No app-wide license is asserted. Preserve the existing application ID and signing setup for future Google Play updates. Document AI assistance and third-party resources before publication.
