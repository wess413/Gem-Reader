# Gem Reader Kokoro integration patch

This patch replaces the current selected-text placeholder with Sherpa-ONNX + Kokoro English int8 speech synthesis.

## Minimal phone-only installation

1. Upload `GemReader-Kokoro-Patch.zip` to the root of `wess413/Gem-Reader`.
2. Replace `.github/workflows/android.yml` with the workflow file included in this patch (`GemReader-Kokoro-Patch/.github/workflows/android.yml`). This workflow applies the ZIP's files to the repository, commits the changes, and builds the APK in the same run.
3. The workflow needs `contents: write` permission so it can commit the patch. GitHub Actions may ask you to approve write permissions in repository Settings → Actions → General → Workflow permissions.

## Behavior
- First selected-text use downloads the official English int8 Kokoro model archive and US English lexicon to app-private storage.
- It extracts only the required model, voice, token and license files; the archive's unrelated phoneme-data folder is not extracted.
- Subsequent speech generation is offline and local.
- The model contains 11 speakers, mapped to the displayed voice choices.
- Text is split into chunks and played through a foreground playback service with a stop action in the notification.

## Important
- First model download needs internet and several hundred MB of temporary storage. It is a one-time download.
- The APK contains the runtime, not the large model archive. This keeps the APK smaller; the model is downloaded on first use.
- This is a development build. Test the first download and playback on the target phone before relying on it.
