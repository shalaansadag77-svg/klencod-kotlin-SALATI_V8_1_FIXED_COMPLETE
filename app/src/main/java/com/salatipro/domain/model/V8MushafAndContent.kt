package com.salatipro.domain.model

/**
 * Verified Madani Mushaf (604-page standard Hafs 'an 'Asim) page index and V8 verified Islamic content.
 * Zero fabricated Quran text or Hadith.
 */
object MadaniMushafIndex {
    const val TOTAL_PAGES = 604
    const val TOTAL_JUZ = 30

    // Verified standard Madani Mushaf start page for all 114 Surahs (1-indexed)
    val SURAH_START_PAGES: IntArray = intArrayOf(
        1, 2, 50, 77, 106, 128, 151, 177, 187, 208,
        221, 235, 249, 255, 262, 267, 282, 293, 305, 312,
        322, 332, 342, 350, 359, 367, 377, 385, 396, 404,
        411, 415, 418, 428, 434, 440, 446, 453, 458, 467,
        477, 483, 489, 496, 499, 502, 507, 511, 515, 518,
        520, 523, 526, 528, 531, 534, 537, 542, 545, 549,
        551, 553, 554, 556, 558, 560, 562, 564, 566, 568,
        570, 572, 574, 575, 577, 578, 580, 582, 583, 585,
        586, 587, 587, 589, 590, 591, 591, 592, 593, 594,
        595, 595, 596, 596, 597, 597, 598, 598, 599, 599,
        600, 600, 601, 601, 601, 602, 602, 602, 603, 603,
        603, 604, 604, 604
    )

    // Verified standard Madani Mushaf start page for all 30 Juz (1-indexed)
    val JUZ_START_PAGES: IntArray = intArrayOf(
        1, 22, 42, 62, 82, 102, 121, 142, 162, 182,
        201, 222, 242, 262, 282, 302, 322, 342, 362, 382,
        402, 422, 442, 462, 482, 502, 522, 542, 562, 582
    )

    fun startPageForSurah(surahNumber: Int): Int {
        val idx = (surahNumber - 1).coerceIn(0, SURAH_START_PAGES.lastIndex)
        return SURAH_START_PAGES[idx]
    }

    fun startPageForJuz(juzNumber: Int): Int {
        val idx = (juzNumber - 1).coerceIn(0, JUZ_START_PAGES.lastIndex)
        return JUZ_START_PAGES[idx]
    }

    fun surahNumberForPage(page: Int): Int {
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        var matched = 1
        for (i in SURAH_START_PAGES.indices) {
            if (SURAH_START_PAGES[i] <= safePage) {
                matched = i + 1
            } else {
                break
            }
        }
        return matched
    }

    fun juzNumberForPage(page: Int): Int {
        val safePage = page.coerceIn(1, TOTAL_PAGES)
        var matched = 1
        for (i in JUZ_START_PAGES.indices) {
            if (JUZ_START_PAGES[i] <= safePage) {
                matched = i + 1
            } else {
                break
            }
        }
        return matched
    }

    fun toArabicDigits(number: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }
}

data class DuaEncyclopediaEntry(
    val id: String,
    val category: String,
    val title: String,
    val arabicText: String,
    val reference: String
)

data class HajjGuideTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val points: List<String>,
    val reference: String
)

object V8VerifiedContent {

    val DAILY_HADITHS: List<VerifiedHadithRef> = listOf(
        VerifiedHadithRef(
            text = "إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى.",
            source = "صحيح البخاري 1 • صحيح مسلم 1907",
            grading = "متفق عليه (صحيح)"
        ),
        VerifiedHadithRef(
            text = "خيركم من تعلّم القرآن وعلّمه.",
            source = "صحيح البخاري 5027",
            grading = "صحيح"
        ),
        VerifiedHadithRef(
            text = "أحب الأعمال إلى الله أدومها وإن قلّ.",
            source = "صحيح البخاري 6464 • صحيح مسلم 783",
            grading = "متفق عليه (صحيح)"
        ),
        VerifiedHadithRef(
            text = "الصلوات الخمس، والجمعة إلى الجمعة، ورمضان إلى رمضان، مكفرات ما بينهن إذا اجتُنبت الكبائر.",
            source = "صحيح مسلم 233",
            grading = "صحيح"
        ),
        VerifiedHadithRef(
            text = "كلمتان خفيفتان على اللسان، ثقيلتان في الميزان، حبيبتان إلى الرحمن: سبحان الله وبحمده، سبحان الله العظيم.",
            source = "صحيح البخاري 6406 • صحيح مسلم 2694",
            grading = "متفق عليه (صحيح)"
        ),
        VerifiedHadithRef(
            text = "من سلك طريقاً يلتمس فيه علماً سهّل الله له به طريقاً إلى الجنة.",
            source = "صحيح مسلم 2699",
            grading = "صحيح"
        ),
        VerifiedHadithRef(
            text = "اتق الله حيثما كنت، وأتبع السيئة الحسنة تمحها، وخالق الناس بخلق حسن.",
            source = "سنن الترمذي 1987",
            grading = "حسن صحيح"
        )
    )

    fun hadithOfTheDay(dayOfYear: Int): VerifiedHadithRef {
        return DAILY_HADITHS[dayOfYear.coerceAtLeast(0) % DAILY_HADITHS.size]
    }

    val DUA_ENCYCLOPEDIA: List<DuaEncyclopediaEntry> = listOf(
        DuaEncyclopediaEntry("d1", "أدعية قرآنية", "جامع خيري الدنيا والآخرة", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "سورة البقرة: 201"),
        DuaEncyclopediaEntry("d2", "أدعية قرآنية", "الثبات على الهداية", "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً ۚ إِنَّكَ أَنتَ الْوَهَّابُ", "سورة آل عمران: 8"),
        DuaEncyclopediaEntry("d3", "أدعية قرآنية", "شرح الصدر وتيسير الأمر", "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي", "سورة طه: 25-26"),
        DuaEncyclopediaEntry("d4", "أدعية قرآنية", "بر الوالدين", "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا", "سورة الإسراء: 24"),
        DuaEncyclopediaEntry("d5", "أدعية نبوية", "دعاء الهم والحزن", "اللهم إني أعوذ بك من الهم والحزن، والعجز والكسل، والجبن والبخل، وضلع الدين وغلبة الرجال.", "صحيح البخاري 6369"),
        DuaEncyclopediaEntry("d6", "أدعية نبوية", "طلب العفو والعافية", "اللهم إني أسألك العفو والعافية في الدنيا والآخرة.", "سنن ابن ماجه 3871 (صحيح)"),
        DuaEncyclopediaEntry("d7", "أدعية نبوية", "العلم والرزق والعمل", "اللهم إني أسألك علماً نافعاً، ورزقاً طيباً، وعملاً متقبلاً.", "سنن ابن ماجه 925 (صحيح)"),
        DuaEncyclopediaEntry("d8", "أدعية السفر", "دعاء الركوب والسفر", "سبحان الذي سخّر لنا هذا وما كنا له مقرنين، وإنا إلى ربنا لمنقلبون، اللهم إنا نسألك في سفرنا هذا البر والتقوى ومن العمل ما ترضى.", "صحيح مسلم 1342"),
        DuaEncyclopediaEntry("d9", "أدعية الاستخارة", "دعاء صلاة الاستخارة", "اللهم إني أستخيرك بعلمك، وأستقدرك بقدرتك، وأسألك من فضلك العظيم، فإنك تقدر ولا أقدر، وتعلم ولا أعلم، وأنت علام الغيوب.", "صحيح البخاري 1162"),
        DuaEncyclopediaEntry("d10", "أدعية الشفاء", "الدعاء للمريض", "أذهب الباس رب الناس، اشف وأنت الشافي، لا شفاء إلا شفاؤك، شفاءً لا يغادر سقماً.", "صحيح البخاري 5675 • صحيح مسلم 2191")
    )

    val HAJJ_GUIDE_TOPICS: List<HajjGuideTopic> = listOf(
        HajjGuideTopic(
            id = "umrah_guide",
            title = "دليل العمرة خطوة بخطوة",
            subtitle = "الأركان والواجبات والسنن",
            points = listOf(
                "1. الإحرام من الميقات: الاغتسال والتطيب في البدن ثم لبس الإزار والرداء للرجال، والنية: «لبيك اللهم عمرة» مع التلبية.",
                "2. الطواف بالبيت 7 أشواط تبدأ وتنتهي بالحجر الأسود، ثم ركعتان خلف مقام إبراهيم أو في أي موضع بالمسجد.",
                "3. السعي بين الصفا والمروة 7 أشواط تبدأ بالصفا وتنتهي بالمروة.",
                "4. الحلق أو التقصير للرجل (والحلق أفضل)، وتقصير قدر أنملة للمرأة، وبذلك تتم العمرة."
            ),
            reference = "صحيح البخاري 1524 • صحيح مسلم 1218"
        ),
        HajjGuideTopic(
            id = "hajj_guide",
            title = "دليل مناسك الحج الكاملة",
            subtitle = "من 8 إلى 13 ذو الحجة",
            points = listOf(
                "يوم التروية (8 ذو الحجة): الإحرام بالحج والتوجه إلى منى والمبيت بها.",
                "يوم عرفة (9 ذو الحجة): الوقوف بعرفة من الزوال حتى الغروب مع الإكثار من الدعاء والذكر، ثم الدفع إلى مزدلفة والمبيت بها.",
                "يوم النحر (10 ذو الحجة): رمي جمرة العقبة بسبع حصيات، ذبح الهدي (للمتمتع والقارن)، الحلق أو التقصير، طواف الإفاضة وسعي الحج.",
                "أيام التشريق (11–13 ذو الحجة): المبيت بمنى ورمي الجمرات الثلاث بعد الزوال، ثم طواف الوداع قبل مغادرة مكة."
            ),
            reference = "حديث جابر بن عبد الله — صحيح مسلم 1218"
        ),
        HajjGuideTopic(
            id = "ihram_rules",
            title = "أحكام الإحرام ومحظوراته",
            subtitle = "الضوابط الشرعية للمُحرِم",
            points = listOf(
                "تجنب قص الشعر أو تقليم الأظافر بعد عقد نية الإحرام.",
                "تجنب استعمال الطيب في الثوب أو البدن بعد الإحرام.",
                "للرجال: عدم لبس المخيط المفصّل على هيئة البدن وعدم تغطية الرأس بملاصق.",
                "للنساء: تلبس ما شاءت من الثياب الساترة دون نقاب أو قفازين (وتسدل على وجهها عند مرور الأجانب).",
                "تجنب الجدال والرفث والفسوق وصيد البر."
            ),
            reference = "صحيح البخاري 1542 • صحيح مسلم 1177"
        )
    )
}
