# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Android sample app demonstrating the ML Kit GenAI Prompt API (`com.google.mlkit:genai-prompt:1.0.0-beta1`) for on-device Gemini Nano inference. Targets Pixel 9a and similar devices with Gemini Nano support. **Requires a physical device** — emulators do not support Gemini Nano.

## Build Commands

```bash
export JAVA_HOME=/home/mraz/android-studio/jbr
export ANDROID_HOME=/home/mraz/Android/Sdk

./gradlew assembleDebug          # Build debug APK
./gradlew installDebug           # Build and install on connected device
./gradlew clean                  # Clean build outputs
```

JAVA_HOME and ANDROID_HOME must be set — they are not in the default shell profile.

No tests are configured in this project.

## Architecture

Single-module (`app`) project with two Activities connected in a linear flow:

- **MainActivity** — Checks Gemini Nano model availability via `GenerativeModel.checkStatus()` (returns `@FeatureStatus Int`). Handles model download via `GenerativeModel.download()` which emits `DownloadStatus` sealed class through a Flow. Navigates to PromptActivity when model is AVAILABLE.

- **PromptActivity** — Sends prompts to Gemini Nano. Supports both non-streaming (`generateContent()`) and streaming (`generateContentStream()`) modes toggled by a switch. Both return `GenerateContentResponse` — extract text via `response.candidates[0].text`.

## ML Kit GenAI API Notes

- Client: `Generation.getClient()` returns `GenerativeModel`
- `checkStatus()` and `generateContent()` are suspend functions — use inside `lifecycleScope.launch`
- `download()` and `generateContentStream()` return `Flow` — use `.collect`
- `FeatureStatus` is an `@IntDef` annotation, not an enum — compare with `FeatureStatus.AVAILABLE`, `DOWNLOADABLE`, `DOWNLOADING`, `UNAVAILABLE`
- `DownloadStatus` sealed class subclasses: `DownloadStarted(bytesToDownload: Long)`, `DownloadProgress(totalBytesDownloaded: Long)`, `DownloadCompleted`, `DownloadFailed(e: GenAiException)` — `when` blocks must be exhaustive over all four
- `GenerateContentResponse` has no `.text` convenience property — use `candidates[0].text`
- Input limit: ~4000 tokens; output: ≤256 tokens recommended
- Does not work on bootloader-unlocked devices

## Tech Stack

- Kotlin 2.1.0, Java 17, AGP 8.9.1
- minSdk 31, compileSdk/targetSdk 35
- XML layouts (no Compose), Material3 theme
- UI strings are in Japanese
