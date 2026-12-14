# SALATI V7 — Asset & Content Licenses (`docs/ASSET_LICENSES.md`)

1. **Quranic Text & Structure**: Standard Uthmani Quranic text and Madani structural metadata (`114` Surahs, `6,236` Ayahs, `604` pages) bundled locally under `app/src/main/assets/` for offline reading.
2. **Hadith & Dhikr References**: Verified authentic excerpts from Sahih al-Bukhari, Sahih Muslim, Sunan Abi Dawud, Sunan al-Tirmidhi, and Musnad Ahmad with explicit source & grading citations in `SettingsModels.kt` and `V7Models.kt`.
3. **Icons & Vector Graphics**: Material Symbols / Material Icons Rounded (Apache 2.0) and custom Jetpack Compose Canvas procedural vector art (mosque dome silhouettes, 3D Kaaba projection, Qibla compass, private Dua map grid) authored directly in Kotlin source code with zero third-party copyrighted artwork.
4. **Adhan Video & Audio**: User-selected local device video files (`OpenDocument` URI) remain 100% user-owned on device; bundled fallback tone/assets are lightweight royalty-free app resources.
5. **Open-Source Libraries**: Jetpack Compose, Material 3, Room, DataStore, WorkManager, Media3 ExoPlayer, Kotlinx Coroutines/Serialization, and Google AI Edge MediaPipe Tasks GenAI (all Apache 2.0).
