# SALATI V8 — HTML Prototype to Native Android Mapping

**Application**: صلاتي / SALATI (`com.salatipro`, `versionCode = 8`, `versionName = "8.0.0"`)  
**Visual Reference**: `SALATI_HTML_PROTOTYPE.zip` (`css/main.css`, `js/app.js`, `index.html`, `SCREEN_INVENTORY.md`)  
**Technical Foundation**: `SALATI_V7_COMPLETE.zip` (Native Kotlin + Jetpack Compose + Room + DataStore + Sensors + AlarmManager)  
**WebView Policy**: **0% WebView** — every screen, card, navigation bar, and modal is implemented in native Jetpack Compose (`androidx.compose.material3`).

---

## 1. Visual Design System Mapping (`css/main.css` → `presentation/theme/Color.kt` & `Theme.kt`)

| HTML Prototype Token (`main.css`) | Hex Value | Native Android Token (`Color.kt`) | Notes / Zero-Gold Correction |
|---|---|---|---|
| `--green-deep` | `#0B3B2A` | `EmeraldDeep` | Hero dark green, active pill in floating bottom nav |
| `--green-main` | `#0F5B42` | `EmeraldPrimary` | Primary interactive brand color, Mushaf outer frame |
| `--green-soft` | `#147A56` | `EmeraldBright` | Accents, secondary highlights, active pills |
| `--green-mint` | `#BFE8D2` | `EmeraldMint` | Soft borders, highlights on dark hero |
| `--green-pale` | `#E8F5EE` | `EmeraldPale` | Tinted surface containers, icon wells |
| `--bg` | `#EEF6F0` | `LightBg` | App canvas background |
| `--surface` | `#FFFFFF` | `LightSurface` | Elevated card surfaces |
| `--ink` | `#0E2A1F` | `InkDark` | Primary Arabic & English typography |
| `--muted` | `#6B7F74` | `InkMuted` | Secondary labels, captions, timestamps |
| `--border` | `#DCEAE1` | `LightOutline` | Subtle card & row dividers |
| `.notice` (HTML yellow `#FFF8E5` / `#6E4E00`) | **Corrected** → `#E8F5EE` / `#0F5B42` | `EmeraldPale` / `EmeraldPrimary` | **Zero-gold policy enforced**: all amber/yellow prototype notices converted to mint/emerald |
| `.mushaf-page` (Printed Madani Mushaf) | `#FFFDF4` / `#0F5B42` / `#C9E3D2` | `MushafPaper`, `EmeraldPrimary`, `MushafInnerFrame` | Warm ivory paper with double emerald ornamental frame |
| Floating Bottom Nav (`.bottom`) | Rounded 22dp elevated bar, `#0B3B2A` active pill | `SalatiFloatingBottomBar` (`SalatiNavigation.kt`) | Native Compose `Surface` with 5 primary tabs (الرئيسية، القرآن، القبلة، الأذكار، المزيد) |

---

## 2. Screen-by-Screen & Modal Mapping (All 28+ HTML Screens → Native Android)

| # | HTML Prototype ID / Screen | Native Android Route / Composable | Kotlin Source File | Native Functionality & Interaction Upgrade |
|---|---|---|---|---|
| 1 | `scr-splash` / `scr-welcome` | `SalatiRoute.Onboarding` (`OnboardingFlowScreen`) | `presentation/onboarding/OnboardingFlowScreen.kt` | First-launch branded emerald welcome, 3-step feature tour, persistent completion flag in SharedPreferences |
| 2 | `scr-permissions` | `OnboardingFlowScreen` (Step 4) | `presentation/onboarding/OnboardingFlowScreen.kt` | Real Android runtime permission launchers (`ACCESS_FINE_LOCATION`, `POST_NOTIFICATIONS` on Android 13+) + immediate `detectCurrentLocation()` |
| 3 | `scr-home` | `SalatiRoute.Home` (`HomeScreen`) | `presentation/home/HomeScreen.kt` | Real astronomical next-prayer live countdown, 5 daily prayer rows, Daily Ayah, Daily Hadith card, Hajj & Umrah Hub card, quick-action cards, top bell → `prayer_times` |
| 4 | `scr-prayer` | `SalatiRoute.PrayerTimes` (`PrayerTimesScreen`) | `presentation/prayer/PrayerTimesScreen.kt` | Dedicated Prayer Times & Adhan Settings: full prayer schedule, Calculation Method selector (`CalculationMethod.entries`), Asr juristic method, per-prayer Adhan alert toggles, direct link to Adhan Video |
| 5 | `scr-adhan-video` | `SalatiRoute.AdhanVideo` (`AdhanVideoScreen`) | `presentation/v7/AdhanVideoScreen.kt` | User-selected Muadhin video (`اختيار فيديو المؤذن`) via Android system picker (`OpenDocument` + `takePersistableUriPermission`), 40–50% player viewport, preview/replace/delete, elegant fallback screen when unset |
| 6 | `scr-quran` (Index) | `SalatiRoute.Quran` (`QuranScreen`) | `presentation/quran/QuranScreen.kt` | 114 Surahs list with Madani start page badge (`ص X`), 30 Juz index, Hizb/Rub filter, search, bookmarks, and Jump-to-Page (`1..604`) |
| 7 | `scr-mushaf` (Printed Page) | `SurahReaderScreen` (Default `quranMushafContinuousMode = true`) | `presentation/quran/QuranScreen.kt` + `domain/model/V8MushafAndContent.kt` | **Printed Madani Mushaf Default**: warm ivory `#FFFDF4` paper, double emerald border (`#0F5B42` + `#C9E3D2`), `۞ سُورَةُ ... ۞` header, continuous justified Uthmani text with `۝١`, `۝٢` verse markers, page/Juz footer (`صفحة X من 604`), jump-to-page, bookmark, font-size slider, audio player, and Tafsir sheet |
| 8 | `scr-qibla` | `SalatiRoute.Qibla` (`QiblaScreen`) | `presentation/qibla/QiblaScreen.kt` | Real `TYPE_ROTATION_VECTOR` / accelerometer+magnetometer sensors (`QiblaSensorManager`), spherical trig `QiblaCalculator`, Kaaba distance, sensor accuracy warning — **zero simulated compass** |
| 9 | `scr-adhkar` | `SalatiRoute.Adhkar` (`AdhkarScreen`) | `presentation/adhkar/AdhkarScreen.kt` | Morning, Evening, After-Prayer, Sleep Adhkar categories from `adhkar_data.json`, interactive tap counters, favorites, and 18-item varied Dhikr notifications (`اذكر الله` title, zero app name) |
| 10 | `scr-tasbih` | `SalatiRoute.Adhkar` (Tasbih Tab) | `presentation/adhkar/AdhkarScreen.kt` | 3D tactile Tasbih bead counter with haptic feedback, daily goals, custom counters, weekly/monthly history persisted in Room |
| 11 | `scr-hajj` | `SalatiRoute.HajjHub` (`HajjUmrahHubScreen`) | `presentation/v7/HajjUmrahHubScreen.kt` | Dedicated Hajj & Umrah Hub with real verified step-by-step Umrah, Hajj, and Ihram guide dialogs (`V8VerifiedContent.HAJJ_GUIDE_TOPICS`) and shortcuts to Tawaf Companion & Virtual Journey |
| 12 | `scr-tawaf` | `SalatiRoute.TawafCompanion` (`TawafCompanionScreen`) | `presentation/v7/TawafCompanionScreen.kt` | `رفيق الطواف والسعي الذكي` — 7-lap Tawaf & Sa'i tracker with verified per-lap supplications, haptic lap counter, and progress persistence |
| 13 | `scr-virtual-hajj` | `SalatiRoute.VirtualHajj` (`VirtualHajjScreen`) | `presentation/v7/VirtualHajjScreen.kt` | `الحج والعمرة الافتراضية` — Interactive 7-station visual Manasik journey (Miqat → Tawaf → Maqam Ibrahim → Sa'i → Arafah → Muzdalifah → Mina) |
| 14 | `scr-khatmah` | `SalatiRoute.MoodKhatmah` (`MoodKhatmahScreen`) | `presentation/v7/MoodKhatmahScreen.kt` | `ختمة على مزاجك` — Adaptive Quran Khatmah planner (15/30/60-day & mood-paced daily page targets) |
| 15 | `scr-mood-mushaf` | `SalatiRoute.EmotionMushaf` (`EmotionMushafScreen`) | `presentation/v7/EmotionMushafScreen.kt` | `مصحف المشاعر` — Emotional state selector (طمأنينة، حزن، قلق، شكر، توبة، صبر) mapped to verified Quranic verses and direct Mushaf navigation |
| 16 | `scr-dua-map` | `SalatiRoute.DuaMap` (`DuaMapScreen`) | `presentation/v7/DuaMapScreen.kt` | `دعائي على الخريطة` — Sacred places & personal Dua journal pinned to Makkah, Madinah, Al-Aqsa, Arafah, and custom locations |
| 17 | `scr-hifz` | `SalatiRoute.SmartHifz` (`SmartHifzScreen`) | `presentation/v7/SmartHifzScreen.kt` | `صديقي الحافظ` — Word-hiding memorization coach, verse reveal, recitation self-check, and Room-backed Hifz progress |
| 18 | `scr-sunnah` | `SalatiRoute.PropheticDay` (`PropheticDayScreen`) | `presentation/v7/PropheticDayScreen.kt` | `يومك مثل يوم النبي ﷺ` — Chronological Prophetic daily routine checklist from Fajr to Tahajjud with verified Sunnah references |
| 19 | `scr-dua-encyclopedia` / `scr-hadith` | `SalatiRoute.DuaEncyclopedia` (`DuaEncyclopediaScreen`) | `presentation/v7/DuaEncyclopediaScreen.kt` | Categorized verified Dua Encyclopedia (`V8VerifiedContent.DUA_ENCYCLOPEDIA`) + Daily Verified Hadith collection (`DAILY_HADITHS`) with native copy & Android share sheet |
| 20 | `scr-hijri` | `SalatiRoute.Calendar` (`CalendarScreen`) | `presentation/more/MoreAndFeatureScreens.kt` | Hijri-Gregorian converter (`HijriCalendarEngine`), Islamic events, day-offset calibration |
| 21 | `scr-ramadan` | `SalatiRoute.Ramadan` (`RamadanScreen`) | `presentation/more/MoreAndFeatureScreens.kt` | Ramadan Imsak/Iftar countdown, daily fasting log persisted in Room |
| 22 | `scr-asma` | `SalatiRoute.AsmaAllah` (`AsmaAllahScreen`) | `presentation/more/MoreAndFeatureScreens.kt` | Complete 99 Names of Allah (`asma_ul_husna.json`) with meanings and search |
| 23 | `scr-quiz` | `SalatiRoute.Quiz` (`QuizScreen`) | `presentation/v7/V7ExtrasScreen.kt` | Verified Islamic knowledge quiz with instant score feedback |
| 24 | `scr-charity` | `SalatiRoute.Charity` (`CharityScreen`) | `presentation/v7/V7ExtrasScreen.kt` | Sadaqah & Zakat personal tracker |
| 25 | `scr-worship` | `SalatiRoute.WorshipReport` (`WorshipReportScreen`) | `presentation/v7/V7ExtrasScreen.kt` | Real Prayer Log + Fasting + Tasbih (`totalAllTime`) + Hifz analytics dashboard |
| 26 | `scr-ai` | `SalatiRoute.SalatiAi` (`SalatiAiScreen`) | `presentation/ai/SalatiAiScreen.kt` | Preserved independent local SALATI AI engine (`salati_ai_kb.json` + local GQA/LLM router + verified citation layer) |
| 27 | `scr-settings` | `SalatiRoute.Settings` (`SettingsScreen`) | `presentation/settings/SettingsScreen.kt` | City/GPS selection, calculation methods, Hijri offset, theme mode, Adhan sound & volume, JSON backup export/import |
| 28 | `scr-about` / `scr-more` | `SalatiRoute.More` & `SalatiRoute.About` | `presentation/more/MoreAndFeatureScreens.kt` | Complete feature hub + About SALATI V8 screen |

---

## 3. Navigation Architecture Alignment
- **Floating Pill Bottom Navigation**: Matches `.bottom` in `css/main.css` with 5 primary destinations (`الرئيسية`, `القرآن`, `القبلة`, `الأذكار`, `المزيد`) and `#0B3B2A` active capsule.
- **Zero Dead Buttons**: Every card, quick action, top bar icon, and More-hub entry resolves to a registered `SalatiRoute` inside `NavHost` (`SalatiNavigation.kt`).
