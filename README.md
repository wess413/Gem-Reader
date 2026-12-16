# Gem Reader

Early Android prototype for the selected-text reading workflow.

**Important:** This is not yet a working Kokoro TTS app. The Android `ACTION_PROCESS_TEXT` entry point is present, but the Kokoro/Sherpa-ONNX runtime and a matching English model pack still need to be integrated and tested. The first CI build is a scaffold build, not a usable offline reader.

## Build from a phone
1. Create/open `https://github.com/wess413/Gem-Reader`.
2. Upload the *contents* of this folder to the repository root, including the hidden `.github` folder.
3. Open Actions → Build Gem Reader APK → Run workflow.
4. Download the `GemReader-debug-apk` artifact from the completed run.

No Gemini API key, Google Cloud backend, or subscription is used by this scaffold.
