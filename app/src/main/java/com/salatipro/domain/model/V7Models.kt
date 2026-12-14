package com.salatipro.domain.model

import kotlinx.serialization.Serializable

/**
 * Exact Quran structural constants (Madani Mushaf / Hafs 'an 'Asim verified counts).
 */
object QuranStructure {
    const val TOTAL_SURAHS = 114
    const val TOTAL_AYAHS = 6236
    const val TOTAL_PAGES = 604
    const val TOTAL_JUZ = 30

    data class KhatmaDailyPlan(
        val activeDays: Int,
        val remainingAyahs: Int,
        val remainingPages: Int,
        val ayahsPerDay: Int,
        val pagesPerDay: Double,
        val estimatedMinutesPerDay: Int,
        val sessionsPerDay: Int,
        val ayahsPerSession: Int
    )

    fun computePlan(
        totalDays: Int,
        restDaysPerWeek: Int,
        completedAyahs: Int,
        sessionsPerDay: Int = 2
    ): KhatmaDailyPlan {
        val safeDays = totalDays.coerceAtLeast(1)
        val restRatio = (restDaysPerWeek.coerceIn(0, 6)) / 7.0
        val activeDays = (safeDays * (1.0 - restRatio)).toInt().coerceAtLeast(1)
        val remAyahs = (TOTAL_AYAHS - completedAyahs.coerceIn(0, TOTAL_AYAHS)).coerceAtLeast(0)
        val remPages = ((remAyahs.toDouble() / TOTAL_AYAHS) * TOTAL_PAGES).toInt().coerceAtLeast(if (remAyahs > 0) 1 else 0)
        val ayahsPerDay = if (remAyahs == 0) 0 else ((remAyahs + activeDays - 1) / activeDays)
        val pagesPerDay = if (remAyahs == 0) 0.0 else (remPages.toDouble() / activeDays.toDouble())
        val estMinutes = (pagesPerDay * 2.5).toInt().coerceAtLeast(if (remAyahs > 0) 5 else 0)
        val safeSessions = sessionsPerDay.coerceIn(1, 5)
        val ayahsPerSession = if (ayahsPerDay == 0) 0 else ((ayahsPerDay + safeSessions - 1) / safeSessions)
        return KhatmaDailyPlan(
            activeDays = activeDays,
            remainingAyahs = remAyahs,
            remainingPages = remPages,
            ayahsPerDay = ayahsPerDay,
            pagesPerDay = pagesPerDay,
            estimatedMinutesPerDay = estMinutes,
            sessionsPerDay = safeSessions,
            ayahsPerSession = ayahsPerSession
        )
    }
}

@Serializable
data class KhatmaGoal(
    val id: String,
    val title: String,
    val targetDays: Int,
    val restDaysPerWeek: Int = 0,
    val workScheduleNote: String = "أعمل صباحاً وأفضل القراءة قبل النوم",
    val preferredSlot: String = "قبل النوم",
    val sessionsPerDay: Int = 2,
    val completedAyahs: Int = 0,
    val missedDaysCount: Int = 0
)

@Serializable
data class PersonalDuaPin(
    val id: String,
    val title: String,
    val duaText: String,
    val note: String,
    val dateIso: String,
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double
)

@Serializable
data class CharityDeedEntry(
    val id: String,
    val title: String,
    val category: String,
    val dateIso: String,
    val note: String = ""
)

data class VerifiedVerseRef(
    val text: String,
    val surahArabic: String,
    val ayahNumber: Int
)

data class VerifiedHadithRef(
    val text: String,
    val source: String,
    val grading: String
)

data class EmotionGuidance(
    val id: String,
    val labelArabic: String,
    val verses: List<VerifiedVerseRef>,
    val hadith: VerifiedHadithRef,
    val dua: String,
    val explanation: String
)

data class PropheticPeriodLesson(
    val id: String,
    val periodTitle: String,
    val prayerAnchor: String,
    val hadith: VerifiedHadithRef,
    val explanation: String,
    val practicalSunnah: String
)

data class VirtualRitualStage(
    val index: Int,
    val title: String,
    val category: String,
    val summary: String,
    val steps: List<String>,
    val sourceNote: String
)

data class IslamicQuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val reference: String
)

object V7VerifiedIslamicContent {

    val EMOTIONS: List<EmotionGuidance> = listOf(
        EmotionGuidance(
            id = "anxious",
            labelArabic = "متوتر",
            verses = listOf(
                VerifiedVerseRef("الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "الرعد", 28),
                VerifiedVerseRef("فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا", "الشرح", 5),
                VerifiedVerseRef("وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ", "الطلاق", 3)
            ),
            hadith = VerifiedHadithRef(
                text = "ما أصاب أحداً قط همٌّ ولا حزنٌ فقال: اللهم إني عبدك وابن عبدك وابن أمتك...",
                source = "مسند أحمد 3712",
                grading = "صحيح (صححه الألباني)"
            ),
            dua = "اللهم إني أعوذ بك من الهم والحزن، والعجز والكسل، والجبن والبخل، وضلع الدين وغلبة الرجال.",
            explanation = "يُذكّر الذكر والتوكل القلبَ بأن الطمأنينة تُستمد من القرب من الله، مع الأخذ بالأسباب العملية لتخفيف الضغط."
        ),
        EmotionGuidance(
            id = "sad",
            labelArabic = "حزين",
            verses = listOf(
                VerifiedVerseRef("قَالَ إِنَّمَا أَشْكُو بَثِّي وَحُزْنِي إِلَى اللَّهِ", "يوسف", 86),
                VerifiedVerseRef("لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا", "التوبة", 40),
                VerifiedVerseRef("وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضَىٰ", "الضحى", 5)
            ),
            hadith = VerifiedHadithRef(
                text = "ما يُصيبُ المسلمَ من نَصَبٍ ولا وَصَبٍ ولا هَمٍّ ولا حُزْنٍ ولا أذًى ولا غَمٍّ حتى الشوكةِ يُشاكُها إلَّا كفَّرَ اللهُ بها من خطاياه.",
                source = "صحيح البخاري 5641 • صحيح مسلم 2573",
                grading = "متفق عليه (صحيح)"
            ),
            dua = "يا حي يا قيوم برحمتك أستغيث، أصلح لي شأني كله ولا تكلني إلى نفسي طرفة عين.",
            explanation = "الحزن شعور إنساني طبيعي مرّ به الأنبياء؛ ومناجاة الله وتفويض الأمر إليه تمنح القلب سكينة وأجراً."
        ),
        EmotionGuidance(
            id = "afraid",
            labelArabic = "خائف",
            verses = listOf(
                VerifiedVerseRef("قَالَ لَا تَخَافَا ۖ إِنَّنِي مَعَكُمَا أَسْمَعُ وَأَرَىٰ", "طه", 46),
                VerifiedVerseRef("الَّذِينَ قَالَ لَهُمُ النَّاسُ إِنَّ النَّاسَ قَدْ جَمَعُوا لَكُمْ فَاخْشَوْهُمْ فَزَادَهُمْ إِيمَانًا وَقَالُوا حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "آل عمران", 173),
                VerifiedVerseRef("فَاللَّهُ خَيْرٌ حَافِظًا ۖ وَهُوَ أَرْحَمُ الرَّاحِمِينَ", "يوسف", 64)
            ),
            hadith = VerifiedHadithRef(
                text = "احفظ الله يحفظك، احفظ الله تجده تجاهك، إذا سألت فاسأل الله، وإذا استعنت فاستعن بالله.",
                source = "سنن الترمذي 2516",
                grading = "حسن صحيح"
            ),
            dua = "حسبي الله ونعم الوكيل، بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم.",
            explanation = "استحضار معية الله وحفظه يهدّئ الخوف ويعين المؤمن على الثبات والاتزان."
        ),
        EmotionGuidance(
            id = "confused",
            labelArabic = "محتار",
            verses = listOf(
                VerifiedVerseRef("عَسَىٰ رَبِّي أَن يَهْدِيَنِي سَوَاءَ السَّبِيلِ", "القصص", 22),
                VerifiedVerseRef("وَشَاوِرْهُمْ فِي الْأَمْرِ ۖ فَإِذَا عَزَمْتَ فَتَوَكَّلْ عَلَى اللَّهِ", "آل عمران", 159),
                VerifiedVerseRef("وَالَّذِينَ جَاهَدُوا فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا", "العنكبوت", 69)
            ),
            hadith = VerifiedHadithRef(
                text = "كان رسول الله ﷺ يعلّمنا الاستخارة في الأمور كلها كما يعلّمنا السورة من القرآن.",
                source = "صحيح البخاري 1162",
                grading = "صحيح"
            ),
            dua = "اللهم إني أستخيرك بعلمك وأستقدرك بقدرتك وأسألك من فضلك العظيم، اللهم اهدني وسددني.",
            explanation = "يجمع المنهج النبوي عند الحيرة بين الاستخارة الصادقة واستشارة أهل الخبرة ثم التوكل."
        ),
        EmotionGuidance(
            id = "happy",
            labelArabic = "سعيد",
            verses = listOf(
                VerifiedVerseRef("قُلْ بِفَضْلِ اللَّهِ وَبِرَحْمَتِهِ فَبِذَٰلِكَ فَلْيَفْرَحُوا هُوَ خَيْرٌ مِّمَّا يَجْمَعُونَ", "يونس", 58),
                VerifiedVerseRef("لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ", "إبراهيم", 7),
                VerifiedVerseRef("وَأَمَّا بِنِعْمَةِ رَبِّكَ فَحَدِّثْ", "الضحى", 11)
            ),
            hadith = VerifiedHadithRef(
                text = "عجباً لأمر المؤمن، إن أمره كله خير... إن أصابته سراء شكر فكان خيراً له.",
                source = "صحيح مسلم 2999",
                grading = "صحيح"
            ),
            dua = "الحمد لله الذي بنعمته تتم الصالحات، اللهم أوزعني أن أشكر نعمتك التي أنعمت عليّ.",
            explanation = "شكر الله عند الفرح والنعمة يحفظ القلب من الغفلة ويحول اللحظة السعيدة إلى عبادة."
        ),
        EmotionGuidance(
            id = "hopeless",
            labelArabic = "فاقد الأمل",
            verses = listOf(
                VerifiedVerseRef("لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ۚ إِنَّ اللَّهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا", "الزمر", 53),
                VerifiedVerseRef("وَلَا تَيْأَسُوا مِن رَّوْحِ اللَّهِ ۖ إِنَّهُ لَا يَيْأَسُ مِن رَّوْحِ اللَّهِ إِلَّا الْقَوْمُ الْكَافِرُونَ", "يوسف", 87),
                VerifiedVerseRef("وَرَحْمَتِي وَسِعَتْ كُلَّ شَيْءٍ", "الأعراف", 156)
            ),
            hadith = VerifiedHadithRef(
                text = "يقول الله تعالى: أنا عند ظن عبدي بي، وأنا معه إذا ذكرني.",
                source = "صحيح البخاري 7405 • صحيح مسلم 2675",
                grading = "متفق عليه (صحيح)"
            ),
            dua = "رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ.",
            explanation = "مهما ضاقت السبل فإن رحمة الله واسعة، وحسن الظن بالله يفتح باب الأمل والعمل من جديد."
        ),
        EmotionGuidance(
            id = "tranquility",
            labelArabic = "يحتاج إلى الطمأنينة",
            verses = listOf(
                VerifiedVerseRef("هُوَ الَّذِي أَنزَلَ السَّكِينَةَ فِي قُلُوبِ الْمُؤْمِنِينَ لِيَزْدَادُوا إِيمَانًا مَّعَ إِيمَانِهِمْ", "الفتح", 4),
                VerifiedVerseRef("أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "الرعد", 28),
                VerifiedVerseRef("وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ", "البقرة", 186)
            ),
            hadith = VerifiedHadithRef(
                text = "ما اجتمع قوم في بيت من بيوت الله يتلون كتاب الله ويتدارسونه بينهم إلا نزلت عليهم السكينة وغشيتهم الرحمة.",
                source = "صحيح مسلم 2699",
                grading = "صحيح"
            ),
            dua = "اللهم أنزل على قلبي السكينة والطمأنينة والرضا بقضائك.",
            explanation = "تلاوة القرآن والذكر الهادئ من أعظم أسباب نزول السكينة على القلب."
        ),
        EmotionGuidance(
            id = "patience",
            labelArabic = "يريد الصبر",
            verses = listOf(
                VerifiedVerseRef("يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ ۚ إِنَّ اللَّهَ مَعَ الصَّابِرِينَ", "البقرة", 153),
                VerifiedVerseRef("إِنَّمَا يُوَفَّى الصَّابِرُونَ أَجْرَهُم بِغَيْرِ حِسَابٍ", "الزمر", 10),
                VerifiedVerseRef("فَاصْبِرْ صَبْرًا جَمِيلًا", "المعارج", 5)
            ),
            hadith = VerifiedHadithRef(
                text = "ومَن يَتَصَبَّرْ يُصَبِّرْهُ اللهُ، وما أُعطيَ أحدٌ عطاءً خيراً وأوسعَ من الصبر.",
                source = "صحيح البخاري 1469 • صحيح مسلم 1053",
                grading = "متفق عليه (صحيح)"
            ),
            dua = "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا.",
            explanation = "الصبر يُكتسب بالاستعانة بالله والصلاة والمجاهدة، وثمرته أجر عظيم وثبات في النفس."
        ),
        EmotionGuidance(
            id = "decision",
            labelArabic = "مقبل على قرار مهم",
            verses = listOf(
                VerifiedVerseRef("فَإِذَا عَزَمْتَ فَتَوَكَّلْ عَلَى اللَّهِ ۚ إِنَّ اللَّهَ يُحِبُّ الْمُتَوَكِّلِينَ", "آل عمران", 159),
                VerifiedVerseRef("وَقُل رَّبِّ أَدْخِلْنِي مُدْخَلَ صِدْقٍ وَأَخْرِجْنِي مُخْرَجَ صِدْقٍ وَاجْعَل لِّي مِن لَّدُنكَ سُلْطَانًا نَّصِيرًا", "الإسراء", 80),
                VerifiedVerseRef("وَعَسَىٰ أَن تَكْرَهُوا شَيْئًا وَهُوَ خَيْرٌ لَّكُمْ", "البقرة", 216)
            ),
            hadith = VerifiedHadithRef(
                text = "احرص على ما ينفعك، واستعن بالله ولا تعجز.",
                source = "صحيح مسلم 2664",
                grading = "صحيح"
            ),
            dua = "اللهم خِرْ لي واختر لي، وبارك لي في أمري كله.",
            explanation = "دراسة القرار بعقلانية مع الاستخارة والاستشارة ثم العزم والتوكل هي سنة راسخة للنجاح."
        )
    )

    val PROPHETIC_DAY: List<PropheticPeriodLesson> = listOf(
        PropheticPeriodLesson(
            id = "wakeup",
            periodTitle = "عند الاستيقاظ",
            prayerAnchor = "قبل الفجر",
            hadith = VerifiedHadithRef(
                text = "كان النبي ﷺ إذا استيقظ من منامه قال: الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور.",
                source = "صحيح البخاري 6312",
                grading = "صحيح"
            ),
            explanation = "استفتاح اليوم بحمد الله على نعمة الحياة يجدد النية ويشعر المسلم بقيمة يومه.",
            practicalSunnah = "ابدأ لحظة استيقاظك بذكر الاستيقاظ ثم الوضوء."
        ),
        PropheticPeriodLesson(
            id = "fajr",
            periodTitle = "صلاة الفجر وسنتها",
            prayerAnchor = "وقت الفجر",
            hadith = VerifiedHadithRef(
                text = "ركعتا الفجر خيرٌ من الدنيا وما فيها.",
                source = "صحيح مسلم 725",
                grading = "صحيح"
            ),
            explanation = "المحافظة على سنة الفجر وصلاة الصبح في وقتها تمنح البركة والسكينة طوال اليوم.",
            practicalSunnah = "صلِّ ركعتي سنة الفجر الخفيفتين قبل الفريضة."
        ),
        PropheticPeriodLesson(
            id = "morning_adhkar",
            periodTitle = "أذكار الصباح والذكر",
            prayerAnchor = "بعد صلاة الفجر",
            hadith = VerifiedHadithRef(
                text = "كان النبي ﷺ إذا صلى الغداة جلس في مصلاه حتى تطلع الشمس حسناء.",
                source = "صحيح مسلم 670",
                grading = "صحيح"
            ),
            explanation = "تخصيص دقائق هادئة للذكر والقرآن في الصباح يهيئ القلب لمواجهة مشاغل اليوم.",
            practicalSunnah = "اقرأ أذكار الصباح ولو لبضع دقائق مع وردك القرآني."
        ),
        PropheticPeriodLesson(
            id = "people_ethics",
            periodTitle = "التعامل مع الناس والأخلاق",
            prayerAnchor = "فترة العمل والضحى",
            hadith = VerifiedHadithRef(
                text = "تبسُّمك في وجه أخيك لك صدقة.",
                source = "سنن الترمذي 1956",
                grading = "صحيح (صححه الألباني)"
            ),
            explanation = "كان ﷺ ألين الناس جانباً وأكثرهم تبسماً ورحمة في تعامله مع أهله وأصحابه.",
            practicalSunnah = "القَ من حولك اليوم بابتسامة وكلمة طيبة وإتقان في العمل."
        ),
        PropheticPeriodLesson(
            id = "food_sunnah",
            periodTitle = "آداب الطعام والشكر",
            prayerAnchor = "وقت الغداء / الظهر",
            hadith = VerifiedHadithRef(
                text = "يا غلام، سمِّ الله، وكل بيمينك، وكل مما يليك.",
                source = "صحيح البخاري 5376 • صحيح مسلم 2022",
                grading = "متفق عليه (صحيح)"
            ),
            explanation = "التسمية قبل الطعام وحمد الله بعده تحوّل العادة اليومية إلى عبادة وامتنان.",
            practicalSunnah = "سمِّ الله قبل الطعام واحمده بعده وتجنب الإسراف."
        ),
        PropheticPeriodLesson(
            id = "asr_mercy",
            periodTitle = "الرحمة وصلة الأهل",
            prayerAnchor = "وقت العصر",
            hadith = VerifiedHadithRef(
                text = "الراحمون يرحمهم الرحمن، ارحموا من في الأرض يرحمكم من في السماء.",
                source = "سنن أبي داود 4941 • سنن الترمذي 1924",
                grading = "صحيح"
            ),
            explanation = "الرحمة بالأسرة والأطفال والضعفاء سمة جوهرية في السيرة النبوية اليومية.",
            practicalSunnah = "تواصل مع أحد والديك أو أهلك اليوم واسأل عن حالهم بلطف."
        ),
        PropheticPeriodLesson(
            id = "evening_maghrib",
            periodTitle = "أذكار المساء والمحاسبة",
            prayerAnchor = "وقت المغرب",
            hadith = VerifiedHadithRef(
                text = "من قال حين يصبح وحين يمسي: سبحان الله وبحمده مائة مرة، لم يأت أحد يوم القيامة بأفضل مما جاء به إلا أحد قال مثل ما قال أو زاد عليه.",
                source = "صحيح مسلم 2692",
                grading = "صحيح"
            ),
            explanation = "ختام النهار بالذكر وحمد الله يجلب الطمأنينة ويُصلح ما مضى من اليوم.",
            practicalSunnah = "اقرأ أذكار المساء وراجع إنجازك في صلواتك اليوم."
        ),
        PropheticPeriodLesson(
            id = "sleep_sunnah",
            periodTitle = "آداب النوم والوتر",
            prayerAnchor = "بعد العشاء وقبل النوم",
            hadith = VerifiedHadithRef(
                text = "إذا أتيت مضجعك فتوضأ وضوءك للصلاة، ثم اضطجع على شقك الأيمن...",
                source = "صحيح البخاري 247 • صحيح مسلم 2710",
                grading = "متفق عليه (صحيح)"
            ),
            explanation = "كان ﷺ ينام على طهارة وذكر، ويحافظ على صلاة الوتر قبل النوم أو آخر الليل.",
            practicalSunnah = "توضأ قبل النوم واقرأ آية الكرسي والمعوذات وصلِّ الوتر."
        )
    )

    val VIRTUAL_RITUAL_STAGES: List<VirtualRitualStage> = listOf(
        VirtualRitualStage(1, "الاستعداد والمطار", "ما قبل السفر", "التجهيز الروحي والعملي قبل التوجه للميقات.", listOf("تأكد من الوثائق والتصاريح الرسمية.", "تعلّم أحكام الإحرام والمحظورات قبل السفر.", "أحضر ملابس الإحرام للرجال وملابس ساترة مريحة للنساء."), "إرشاد تنظيمي وفقهي عام"),
        VirtualRitualStage(2, "الإحرام من الميقات", "العمرة والحج", "الدخول في النسك بنية العمرة أو الحج من الميقات المعتبر.", listOf("الاغتسال والتطيب في البدن قبل عقد النية.", "لبس الإزار والرداء للرجال.", "التلفظ بالنية: لبيك اللهم عمرة (أو حجاً) ثم الإكثار من التلبية."), "صحيح البخاري 1524 • صحيح مسلم 1181"),
        VirtualRitualStage(3, "الوصول للفندق والتهيؤ", "مكة المكرمة", "الراحة اليسيرة وترتيب الأمتعة قبل التوجه للمسجد الحرام.", listOf("حافظ على محظورات الإحرام بعد الوصول.", "توضأ وتوجه إلى المسجد الحرام بسكينة ووقار.", "أكثر من التلبية حتى تبدأ الطواف."), "فقه المناسك المعتمد"),
        VirtualRitualStage(4, "دخول المسجد الحرام", "المسجد الحرام", "دخول المسجد بالقدم اليمنى ودعاء الدخول المأثور.", listOf("قدّم رجلك اليمنى وقل: اللهم افتح لي أبواب رحمتك.", "عند رؤية الكعبة اشكر الله وادعُ بما شئت من خير.", "اقطع التلبية عند بدء الطواف."), "صحيح مسلم 713"),
        VirtualRitualStage(5, "الطواف حول الكعبة (7 أشواط)", "العمرة والحج", "سبعة أشواط تبدأ من الحجر الأسود وتنتهي به مع جعل الكعبة عن اليسار.", listOf("استقبل الحجر الأسود وأشر إليه قائلاً: الله أكبر.", "اطف 7 أشواط كاملة حول الكعبة المشرفة.", "لا يوجد دعاء مخصص واجب لكل شوط؛ ادعُ بما شئت، وبين الركن اليماني والحجر الأسود قل: ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة وقنا عذاب النار.", "صلِّ ركعتين خلف مقام إبراهيم أو في أي موضع بالمسجد."), "صحيح مسلم 1218 • سنن أبي داود 1892"),
        VirtualRitualStage(6, "السعي بين الصفا والمروة (7 أشواط)", "العمرة والحج", "سبعة أشواط تبدأ بالصفا وتنتهي بالمروة.", listOf("عند الصفا اقرأ: إن الصفا والمروة من شعائر الله، وابدأ بما بدأ الله به.", "توجه من الصفا إلى المروة (الشوط 1) ثم من المروة إلى الصفا (الشوط 2) حتى تكمل 7 أشواط.", "أكثر من الذكر والدعاء طوال السعي."), "صحيح مسلم 1218"),
        VirtualRitualStage(7, "الحلق أو التقصير (التحلل)", "إتمام العمرة", "إتمام مناسك العمرة بالتحلل من الإحرام.", listOf("يحلق الرجل رأسه أو يقصّره (والحلق أفضل).", "تقصّر المرأة قدر أنملة من أطراف شعرها.", "بذلك تتم العمرة بحمد الله وتحل محظورات الإحرام."), "صحيح البخاري 1727"),
        VirtualRitualStage(8, "رحلة الحج التعليمية", "مناسك الحج", "نظرة شاملة مرتبة لأيام الحج المباركة.", listOf("8 ذو الحجة (يوم التروية): التوجه إلى منى.", "9 ذو الحجة (يوم عرفة): الوقوف بعرفة والدعاء، ثم المبيت بمزدلفة.", "10 ذو الحجة (يوم النحر): رمي جمرة العقبة، الهدي، الحلق، طواف الإفاضة.", "11–13 ذو الحجة (أيام التشريق): رمي الجمرات الثلاث وطواف الوداع عند السفر."), "حديث جابر في صفة حج النبي ﷺ — صحيح مسلم 1218")
    )

    val QUIZ_QUESTIONS: List<IslamicQuizQuestion> = listOf(
        IslamicQuizQuestion("q1", "كم عدد أشواط الطواف حول الكعبة المشرفة؟", listOf("5 أشواط", "7 أشواط", "9 أشواط", "3 أشواط"), 1, "صحيح مسلم 1218"),
        IslamicQuizQuestion("q2", "ما هي السورة التي تُعرف بقلب القرآن في الأثر أو تُسمى أم الكتاب؟ (أي سورة هي أم الكتاب؟)", listOf("سورة البقرة", "سورة الفاتحة", "سورة الإخلاص", "سورة الكهف"), 1, "صحيح البخاري 4474"),
        IslamicQuizQuestion("q3", "من أين يبدأ السعي في العمرة والحج؟", listOf("من المروة", "من الصفا", "من مقام إبراهيم", "من باب السلام"), 1, "صحيح مسلم 1218 — نبدأ بما بدأ الله به"),
        IslamicQuizQuestion("q4", "كم عدد سور القرآن الكريم؟", listOf("110 سورة", "112 سورة", "114 سورة", "120 سورة"), 2, "المصحف الشريف"),
        IslamicQuizQuestion("q5", "ما الذكر المأثور بين الركن اليماني والحجر الأسود في الطواف؟", listOf("ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة وقنا عذاب النار", "دعاء السفر", "دعاء الاستفتاح", "سورة الفلق"), 0, "سنن أبي داود 1892 (حسن)")
    )

    val HAJJ_CHECKLIST_ITEMS: List<String> = listOf(
        "جواز السفر وتصريح العمرة / الحج الرسمي",
        "ملابس الإحرام (إزار ورداء غير مخيط للرجال)",
        "حذاء مريح للمشي الطويل ومظلة شمسية",
        "حقيبة صغيرة لحفظ الجوال والأوراق أثناء الطواف",
        "أدوية شخصية أساسية وعبوة ماء قابلة لإعادة التعبئة",
        "مراجعة أحكام الإحرام والطواف والسعي قبل السفر",
        "شاحن متنقل (Power Bank) وتفعيل الوضع الصامت بالمسجد"
    )
}
