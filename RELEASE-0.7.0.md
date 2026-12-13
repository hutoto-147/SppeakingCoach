# English Coach 0.7.0
- Preserves application ID, signing-cache key and prior progress storage.
- GitHub Actions downloads Vosk small US English model and packages it with APK. First use extracts the model to internal storage. Microphone permission is requested only on use. No API key needed for this recognition screen.
- Offline Speaking, conversation microphone, pronunciation transcript comparison and story shadowing use Vosk. Transcript word match is not acoustic pronunciation scoring. Other legacy screens may still use Android speech services.
- 700 curriculum-derived flashcards, 10 original short reading passages, 2100 additional vocabulary questions in 160 checkpoint sets. These are optional practice alongside the original course exams, not a replacement for full skills assessment. Generated content requires pedagogical review.
- Audio generation includes reading passages; MP3 bitrate 32 kbps mono to reduce package size. Actual APK size depends on CI output.
- Local checks: Python validation and JVM rubric/word-match tests. Android build, Vosk model download and device microphone behavior not verified locally.
- Not included: generative LLM, semantic embedding model, acoustic phoneme scoring, full Room migration, Material 3 redesign, large illustrated story corpus. No API keys or unofficial Copilot endpoints used.
