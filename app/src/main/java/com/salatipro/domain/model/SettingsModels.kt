package com.salatipro.domain.model

import kotlinx.serialization.Serializable

enum class AppThemeMode(val arabicName: String) {
    SYSTEM("تلقائي حسب النظام"),
    LIGHT("الوضع النهاري"),
    DARK("الوضع الليلي")
}

enum class AppColorAccent(val arabicName: String, val primaryHex: Long, val deepHex: Long) {
    EMERALD("الأخضر الإسلامي الأصيل", 0xFF0F5B42, 0xFF0B3B2A),
    DEEP_FOREST("أخضر الحرم العميق", 0xFF0B583B, 0xFF052E1E),
    SAGE_EMERALD("الأخضر الزمردي الهادئ", 0xFF147D55, 0xFF09422C),
    OLIVE_GREEN("الأخضر الزيتوني الهادئ", 0xFF2B6E4B, 0xFF153D28)
}

enum class AppLanguage(val arabicName: String, val code: String) {
    ARABIC("العربية", "ar"),
    ENGLISH("English", "en")
}

enum class AiRoutingMode(val arabicName: String) {
    LOCAL_ONLY("الذكاء المحلي المستقل (خصوصية كاملة)"),
    AUTOMATIC("تلقائي (محلي موثّق)"),
    CLOUD_ONLY("خادم خاص اختياري")
}

enum class DhikrAlertStyle(val arabicName: String) {
    SOUND("نغمة تنبيه"),
    VIBRATE("اهتزاز فقط"),
    SILENT("إشعار صامت")
}

@Serializable
data class AdhkarSchedulePlan(
    val id: String,
    val titleArabic: String,
    val categoryId: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val repeatDaily: Boolean = true,
    val lastCompletedDateIso: String = ""
)

object AuthenticDhikrCatalog {
    data class Option(
        val id: String,
        val text: String,
        val category: String,
        val reference: String
    )

    val ALL = listOf(
        Option("subhanallah", "سبحان الله", "تسبيح", "صحيح مسلم 2695"),
        Option("alhamdulillah", "الحمد لله", "تحميد", "صحيح مسلم 223"),
        Option("allahu_akbar", "الله أكبر", "تكبير", "صحيح مسلم 2695"),
        Option("tahlil", "لا إله إلا الله", "تهليل", "صحيح البخاري 6403"),
        Option("astaghfirullah", "أستغفر الله", "استغفار", "صحيح مسلم 591"),
        Option("astaghfirullah_azim", "أستغفر الله العظيم وأتوب إليه", "استغفار", "صحيح البخاري 6307"),
        Option("subhan_bihamdih", "سبحان الله وبحمده", "تسبيح", "صحيح البخاري 6405"),
        Option("subhan_azim", "سبحان الله العظيم", "تسبيح", "صحيح البخاري 6406"),
        Option("hawqala", "لا حول ولا قوة إلا بالله", "توكل", "صحيح البخاري 6409"),
        Option("salawat", "اللهم صل وسلم على نبينا محمد", "صلاة على النبي ﷺ", "صحيح مسلم 408"),
        Option("hasbiyallah", "حسبي الله ونعم الوكيل", "توكل", "سورة آل عمران: 173 • صحيح البخاري 4563"),
        Option("yunus_dua", "لا إله إلا أنت سبحانك إني كنت من الظالمين", "دعاء قرآني", "سورة الأنبياء: 87 • سنن الترمذي 3505 (صحيح)"),
        Option("muadh_dua", "اللهم أعني على ذكرك وشكرك وحسن عبادتك", "دعاء نبوي", "سنن أبي داود 1522 (صحيح)"),
        Option("morning_rem", "أصبحنا وأصبح الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له", "أذكار الصباح", "صحيح مسلم 2723"),
        Option("evening_rem", "أمسينا وأمسى الملك لله، والحمد لله، لا إله إلا الله وحده لا شريك له", "أذكار المساء", "صحيح مسلم 2723"),
        Option("sleep_rem", "باسمك اللهم أموت وأحيا", "أذكار النوم", "صحيح البخاري 6324"),
        Option("wakeup_rem", "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور", "أذكار الاستيقاظ", "صحيح البخاري 6312"),
        Option("after_prayer_rem", "اللهم أنت السلام ومنك السلام تباركت يا ذا الجلال والإكرام", "أذكار بعد الصلاة", "صحيح مسلم 591")
    )

    fun defaultIds(): List<String> = ALL.map { it.id }
}

@Serializable
data class DhikrReminderSettings(
    val enabled: Boolean = true,
    val intervalHours: Int = 2,
    val dailyCount: Int = 8,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 6,
    val morningEveningEnabled: Boolean = true,
    val afterPrayerEnabled: Boolean = true,
    val istighfarSalawatEnabled: Boolean = true,
    val avoidConsecutiveRepeat: Boolean = true,
    val randomizeRotation: Boolean = true,
    val alertStyle: DhikrAlertStyle = DhikrAlertStyle.VIBRATE,
    val selectedDhikrIds: List<String> = AuthenticDhikrCatalog.defaultIds(),
    val favoriteReminderIds: List<String> = listOf("subhan_bihamdih", "salawat", "muadh_dua"),
    val schedules: List<AdhkarSchedulePlan> = defaultAdhkarSchedules()
) {
    companion object {
        fun defaultAdhkarSchedules(): List<AdhkarSchedulePlan> = listOf(
            AdhkarSchedulePlan("sched_wakeup", "أذكار الاستيقاظ", "morning", 5, 30, true, true),
            AdhkarSchedulePlan("sched_morning", "أذكار الصباح", "morning", 6, 30, true, true),
            AdhkarSchedulePlan("sched_after_prayer", "أذكار بعد الصلاة", "after_prayer", 12, 45, true, true),
            AdhkarSchedulePlan("sched_evening", "أذكار المساء", "evening", 17, 15, true, true),
            AdhkarSchedulePlan("sched_sleep", "أذكار النوم", "sleep", 22, 0, true, true)
        )
    }
}

@Serializable
data class AppSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val colorAccent: AppColorAccent = AppColorAccent.EMERALD,
    val quranFontSizeSp: Float = 24f,
    val quranNightMode: Boolean = false,
    val quranMushafContinuousMode: Boolean = true,
    val quranDailyGoalAyahs: Int = 20,
    val quranDailyReadAyahs: Int = 0,
    val quranDailyReadDateIso: String = "",
    val selectedReciterId: String = "ar.alafasy",
    val useGpsLocation: Boolean = false,
    val selectedCity: CityInfo = DEFAULT_CITY,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMethod: AsrJuristicMethod = AsrJuristicMethod.SHAFI,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    val manualOffsets: ManualTimeOffsets = ManualTimeOffsets(),
    val hijriDayOffset: Int = 0,
    val adhanVolumePercent: Int = 85,
    val vibrationEnabled: Boolean = true,
    val vibrationPattern: VibrationPattern = VibrationPattern.STANDARD,
    val respectSilentMode: Boolean = false,
    val respectDndMode: Boolean = false,
    val tasbihSoundEnabled: Boolean = false,
    val showMuezzinAnimation: Boolean = true,
    val adhanVideoEnabled: Boolean = true,
    val adhanVideoAudioEnabled: Boolean = true,
    val customAdhanVideoUri: String? = null,
    val reducedMotion: Boolean = false,
    val showAyahOnHome: Boolean = true,
    val showWorshipOnHome: Boolean = true,
    val aiMemoryEnabled: Boolean = true,
    val preferGpuForLlm: Boolean = true,
    val aiRoutingMode: AiRoutingMode = AiRoutingMode.LOCAL_ONLY,
    val cloudProxyUrl: String = "",
    val cloudAppToken: String = "",
    val cloudModelId: String = "salati-local-v5",
    val fridayReminderEnabled: Boolean = true,
    val suhoorAlertEnabled: Boolean = true,
    val iftarAlertEnabled: Boolean = true,
    val imsakMinutesBeforeFajr: Int = 10,
    val dhikrReminders: DhikrReminderSettings = DhikrReminderSettings(),
    val prayerAlerts: Map<PrayerType, PrayerAlertConfig> = defaultPrayerAlerts()
) {
    companion object {
        val DEFAULT_CITY = CityInfo(
            id = "makkah",
            arabicName = "مكة المكرمة",
            englishName = "Makkah",
            countryArabic = "المملكة العربية السعودية",
            countryEnglish = "Saudi Arabia",
            latitude = 21.4225,
            longitude = 39.8262,
            timeZoneId = "Asia/Riyadh"
        )

        fun defaultPrayerAlerts(): Map<PrayerType, PrayerAlertConfig> = mapOf(
            PrayerType.FAJR to PrayerAlertConfig(
                prayerType = PrayerType.FAJR,
                mode = AlertMode.FULL_ADHAN,
                soundId = "adhan_fajr",
                preAdhanMinutes = 15,
                preAdhanEnabled = true,
                vibrate = true
            ),
            PrayerType.DHUHR to PrayerAlertConfig(PrayerType.DHUHR, AlertMode.FULL_ADHAN, "adhan_default"),
            PrayerType.ASR to PrayerAlertConfig(PrayerType.ASR, AlertMode.FULL_ADHAN, "adhan_default"),
            PrayerType.MAGHRIB to PrayerAlertConfig(PrayerType.MAGHRIB, AlertMode.FULL_ADHAN, "adhan_default"),
            PrayerType.ISHA to PrayerAlertConfig(PrayerType.ISHA, AlertMode.FULL_ADHAN, "adhan_default")
        )
    }
}

@Serializable
data class PrayerLogEntry(
    val dateIso: String,
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false
) {
    fun completedCount(): Int = listOf(fajr, dhuhr, asr, maghrib, isha).count { it }
}

@Serializable
data class FastingLogEntry(
    val dateIso: String,
    val fasted: Boolean = false,
    val note: String = ""
)
