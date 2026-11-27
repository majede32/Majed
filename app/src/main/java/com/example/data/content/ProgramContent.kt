package com.example.data.content

import com.example.domain.DayPhase
import com.example.domain.LibraryDestination
import com.example.domain.ProgramItem

object ProgramContent {
    val items: List<ProgramItem> = listOf(
        // Phase 1: قبل العمل (6:30 إلى 8:30)
        ProgramItem(
            id = "fajr_prayer",
            phase = DayPhase.BEFORE_WORK,
            title = "صلاة الفجر في وقتها",
            description = "افتتح يومك في ذمة الله وحفظه، بخشوع وطمأنينة قبل انشغال النهار.",
            scholarNote = "القدوة ﷺ: «من صلّى الصبح فهو في ذمّة الله» (رواه مسلم)"
        ),
        ProgramItem(
            id = "morning_adhkar",
            phase = DayPhase.BEFORE_WORK,
            title = "أذكار الصباح",
            description = "تحصين القلب والبدن بأذكار الصباح الموثقة بتأنٍّ وحضور قلب.",
            isCoreFive = true,
            coreTitle = "أذكار الصباح",
            scholarNote = "ابن القيم (الوابل الصيب): الذكر للقلب مثل الماء للسمك.",
            linkedDestination = LibraryDestination.MORNING_ADHKAR
        ),
        ProgramItem(
            id = "quran_wird",
            phase = DayPhase.BEFORE_WORK,
            title = "ورد القرآن (صفحة أو صفحتان بتدبر)",
            description = "قراءة متدبرة لآيات يسيرة والوقوف عند معانيها العملية ليومك.",
            isCoreFive = true,
            coreTitle = "ورد القرآن",
            scholarNote = "الشيخ الشعراوي: تدبر آية واحدة يفتح لك باب عمل ليوم كامل.",
            linkedDestination = LibraryDestination.QURAN_HADITH
        ),
        ProgramItem(
            id = "work_intention",
            phase = DayPhase.BEFORE_WORK,
            title = "استحضار نية صالحة للعمل",
            description = "انوِ بعملك طلب الرزق الحلال، وإعفاف النفس والأهل، ونفع الناس.",
            isCoreFive = true,
            coreTitle = "نية صالحة للعمل",
            restDayTitle = "نية صالحة لليوم وصلة الرحم",
            restDayDescription = "في يوم الراحة: انوِ باستراحتك الترويح المباح لتتقوّى على الطاعة وصلة أهلك.",
            scholarNote = "الإمام الغزالي: العادات بالنيات الصالحة تنقلب قربات."
        ),
        ProgramItem(
            id = "daily_single_goal",
            phase = DayPhase.BEFORE_WORK,
            title = "مراجعة هدف واحد تريد تحقيقه اليوم",
            description = "تحديد أولوية واحدة واضحة يبعد التشتت ويعينك على الإتقان.",
            restDayTitle = "هدف هادئ ليوم الراحة",
            restDayDescription = "اختر أمرًا واحدًا يريح قلبك أو يصلح شأن بيتك اليوم."
        ),

        // Phase 2: أثناء العمل (9:00 إلى 17:00)
        ProgramItem(
            id = "work_start_dua",
            phase = DayPhase.DURING_WORK,
            title = "دعاء بداية العمل واستحضار النية",
            description = "ابدأ يومك العملي بقول: «بسم الله، توكلت على الله» وسؤال الله البركة والرزق الطيب.",
            restDayTitle = "دعاء الخروج أو بداية النشاط اليومي",
            restDayDescription = "استحضر التوكل على الله في قضاء حوائجك وزيارة أهلك.",
            linkedDestination = LibraryDestination.WORK_ADHKAR
        ),
        ProgramItem(
            id = "work_excellence_character",
            phase = DayPhase.DURING_WORK,
            title = "التركيز والأمانة وتجنب الغيبة والغضب",
            description = "مراقبة اللسان، وإتقان المهمة بين يديك، وكظم الغيظ عند الضغوط.",
            restDayTitle = "الرفق في البيت وكف اللسان",
            restDayDescription = "اجعل يوم إجازتك خاليًا من الجدل والغيبة، عامرًا بحسن الخلق.",
            scholarNote = "الإمام الغزالي: مجاهدة الغضب وحفظ اللسان أصل تهذيب الأخلاق."
        ),
        ProgramItem(
            id = "work_break_dhikr",
            phase = DayPhase.DURING_WORK,
            title = "استراحة ذكر واستغفار وفائدة قصيرة",
            description = "دقيقتان في منتصف الدوام للاستغفار وتجديد النشاط بعيدًا عن الضجيج.",
            restDayTitle = "لحظة سكينة وتأمل في منتصف النهار",
            restDayDescription = "اجعل لنفسك وقفة تسبيح واستغفار وقراءة فائدة إيمانية خفيفة.",
            linkedDestination = LibraryDestination.WORK_ADHKAR
        ),
        ProgramItem(
            id = "prayers_on_time",
            phase = DayPhase.DURING_WORK,
            title = "المحافظة على الصلوات في أوقاتها",
            description = "رتب استراحاتك حول الظهر والعصر؛ فالصلاة في وقتها مقدمة على الجدول.",
            isCoreFive = true,
            coreTitle = "المحافظة على الصلوات",
            scholarNote = "الهدي النبوي ﷺ: الصلاة عمود اليوم وهي الراحة الحقيقية من تعب الدنيا."
        ),

        // Phase 3: بعد العمل (17:00 إلى 21:00)
        ProgramItem(
            id = "family_rest_balance",
            phase = DayPhase.AFTER_WORK,
            title = "وقت للأسرة والراحة باعتدال",
            description = "التزام حق الأهل والنفس بالراحة والسرور، فالدين يسر لا إرهاق فيه.",
            scholarNote = "الهدي النبوي ﷺ: «إن لربك عليك حقًا، ولنفسك عليك حقًا، ولأهلك عليك حقًا» (البخاري)"
        ),
        ProgramItem(
            id = "tazkiyah_reading",
            phase = DayPhase.AFTER_WORK,
            title = "قراءة أو سماع درس قصير في تزكية النفس",
            description = "خمس إلى عشر دقائق في فهم القرآن أو تهذيب الأخلاق من مكتبة التطبيق.",
            linkedDestination = LibraryDestination.SCHOLARS
        ),
        ProgramItem(
            id = "evening_adhkar",
            phase = DayPhase.AFTER_WORK,
            title = "صلاة العشاء وأذكار المساء",
            description = "تختم نهارك بأذكار المساء لتبيت في طمأنينة وشكر.",
            linkedDestination = LibraryDestination.EVENING_ADHKAR
        ),

        // Phase 4: قبل النوم (5 إلى 10 دقائق)
        ProgramItem(
            id = "nightly_muhasabah",
            phase = DayPhase.BEFORE_SLEEP,
            title = "محاسبة النفس قبل النوم",
            description = "وقفة صادقة دون قسوة: موقف أحسنت فيه، وموقف تصلحه برفق، واستغفار.",
            isCoreFive = true,
            coreTitle = "محاسبة النفس قبل النوم",
            scholarNote = "الحسن البصري: المؤمن قوّام على نفسه يحاسبها لله في يسر ولين."
        ),
        ProgramItem(
            id = "sleep_adhkar_early",
            phase = DayPhase.BEFORE_SLEEP,
            title = "أذكار النوم والنوم في وقت مناسب",
            description = "نَم طاهر القلب، خاليًا من الغل، مستعدًا لصلاة الفجر بنشاط.",
            linkedDestination = LibraryDestination.SLEEP_ADHKAR
        )
    )
}
