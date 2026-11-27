package com.example.data

import com.example.domain.AuthenticPause
import com.example.domain.DayPhase
import com.example.domain.DhikrCategory
import com.example.domain.DhikrItem
import com.example.domain.LibraryDestination
import com.example.domain.ProgramItem
import com.example.domain.ScholarGuide
import com.example.domain.ScholarInsight
import com.example.domain.WisdomTopic

object AuthenticContentRepository {

    val programItems: List<ProgramItem> = listOf(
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

    val scholars: List<ScholarGuide> = listOf(
        ScholarGuide(
            id = "prophet_muhammad",
            name = "النبي محمد ﷺ",
            roleBadge = "القدوة اليومية",
            domainFocus = "الأساس: الصلاة، الرفق، الأمانة، والاعتدال",
            classicWork = "الصحيحان: البخاري ومسلم",
            summary = "السنة النبوية هي الأصل الجامع لهذا البرنامج؛ تعلمنا أن الدين سلوك وحسن خلق وإتقان ورفق بالناس واعتدال دون غلو أو تفريط.",
            dailyQuestion = "هل كنت اليوم رفيقًا في معاملتي، أمينًا فيما اؤتمنت عليه؟",
            insights = listOf(
                ScholarInsight(
                    title = "أحب الأعمال أدومها وإن قلّ",
                    guidance = "قال النبي ﷺ: «اكلفوا من العمل ما تطيقون، فإن الله لا يملّ حتى تملّوا، وإن أحبّ الأعمال إلى الله أدومها وإن قلّ».",
                    practicalStep = "التزم بخطوات ثابتة يسيرة يوميًا بدل الحماس المؤقت المرهق.",
                    reference = "متفق عليه (البخاري ومسلم)"
                ),
                ScholarInsight(
                    title = "إعطاء كل ذي حق حقه",
                    guidance = "قال ﷺ: «إن لربك عليك حقًا، ولنفسك عليك حقًا، ولأهلك عليك حقًا، فأعطِ كل ذي حق حقه».",
                    practicalStep = "وازن بين ساعات عملك وعبادتك ووقتك الهادئ مع أسرتك.",
                    reference = "صحيح البخاري"
                ),
                ScholarInsight(
                    title = "الرفق يزين العمل كله",
                    guidance = "قال ﷺ: «إن الرفق لا يكون في شيء إلا زانه، ولا يُنزع من شيء إلا شانه».",
                    practicalStep = "تعامل بلين وابتسامة مع زملائك والمراجعين وأهل بيتك.",
                    reference = "صحيح مسلم"
                )
            )
        ),
        ScholarGuide(
            id = "hasan_basri",
            name = "الحسن البصري",
            roleBadge = "تزكية النفس",
            domainFocus = "محاسبة النفس، الإخلاص، وعدم الاغترار بالدنيا",
            classicWork = "مأثورات الزهد ومحاسبة النفس الموثقة",
            summary = "يركز منهج الحسن البصري على صدق النية ومراقبة القلب قبل العمل وبعده، وأن قيمة اليوم تقاس بما قدّمته فيه من خير وإخلاص.",
            dailyQuestion = "هل كان عملي اليوم خالصًا وأمينًا؟ وهل ظلمت أحدًا؟",
            insights = listOf(
                ScholarInsight(
                    title = "حفظ الوقت وحقيقة العمر",
                    guidance = "مما اشتُهر عن الحسن البصري في موعظته المأثورة تذكيره بأن الإنسان عبارة عن أيام، كلما ذهب يوم ذهب بعضه.",
                    practicalStep = "لا تؤجل كلمة طيبة أو مهمة متقنة؛ فالساعة التي تمر لا تعود.",
                    reference = "سير أعلام النبلاء / حلية الأولياء"
                ),
                ScholarInsight(
                    title = "محاسبة النفس في الرخاء",
                    guidance = "بيّن الحسن أن المؤمن يحاسب نفسه في الدنيا قبل أن يُحاسب، فيخفف حسابه بالصدق والتوبة السريعة.",
                    practicalStep = "خصص 5 دقائق قبل النوم تسأل فيها نفسك بهدوء: هل كان عملي خالصًا وأمينًا؟",
                    reference = "إغاثة اللهفان / الزهد"
                )
            )
        ),
        ScholarGuide(
            id = "imam_ghazali",
            name = "الإمام أبو حامد الغزالي",
            roleBadge = "تهذيب الأخلاق",
            domainFocus = "مراقبة القلب، ضبط الغضب، وآداب الكسب",
            classicWork = "إحياء علوم الدين",
            summary = "يعلمنا الإمام الغزالي كيف تتحول العبادة إلى خلق يومي ظاهر في التعامل، في ضبط الغضب، وحفظ اللسان، والتحري في الكسب الحلال.",
            dailyQuestion = "كيف تعاملت اليوم عند الاستفزاز أو ضغط العمل؟",
            insights = listOf(
                ScholarInsight(
                    title = "تحويل المباحات والعمل إلى قُربات",
                    guidance = "أوضح الغزالي في «كتاب النية» و«آداب الكسب والمعاش» أن السعي على العيال وإعفاف النفس إذا صحبته النية الصالحة صار عبادة.",
                    practicalStep = "جدد نيتك كل صباح قبل بدء الدوام في 9:00 صباحًا.",
                    reference = "إحياء علوم الدين — كتاب آداب الكسب والمعاش"
                ),
                ScholarInsight(
                    title = "علاج الغضب بالعلم والعمل",
                    guidance = "ذكر الغزالي أن كظم الغيظ لا يُنال دفعة واحدة، بل بتدريب النفس عند الغضب على السكوت، وتذكّر حلم الله عليك، وتغيير الحال.",
                    practicalStep = "عند التوتر في العمل: اصمت عشر ثوانٍ واستعذ بالله قبل الرد.",
                    reference = "إحياء علوم الدين — كتاب ذم الغضب والحقد والحسد"
                )
            )
        ),
        ScholarGuide(
            id = "sheikh_shaarawi",
            name = "الشيخ محمد متولي الشعراوي",
            roleBadge = "فهم القرآن",
            domainFocus = "ربط الآية بالواقع اليومي والعمل والرزق",
            classicWork = "خواطر حول القرآن الكريم",
            summary = "يقرّب الشيخ الشعراوي معاني القرآن إلى حياة الإنسان المعاصر، ليرى في كل آية منهج عمل، وسكينة عند القلق، وشكرًا عند النعمة.",
            dailyQuestion = "أي آية لامست موقفًا مررت به اليوم في عملك أو بيتك؟",
            insights = listOf(
                ScholarInsight(
                    title = "العمل الصالح يراه الله ورسوله",
                    guidance = "في تدبر قوله تعالى: ﴿وَقُلِ اعْمَلُوا فَسَيَرَى اللَّهُ عَمَلَكُمْ﴾: يبين أن مراقبة الله للعمل تجعل المؤمن متقنًا حتى لو لم يراقبه مدير أو زميل.",
                    practicalStep = "أتمّ مهمتك اليوم كما لو أن الله ينظر إلى إتقانك فيها — وهو سبحانه يراك.",
                    reference = "تفسير سورة التوبة — الآية 105"
                ),
                ScholarInsight(
                    title = "التوكل والأخذ بالأسباب",
                    guidance = "يفرّق الشيخ الشعراوي بين التواكل والتوكل: فالأول ترك للأسباب، أما التوكل الحق فهو أن تعمل جوارحك بالأسباب ويستريح قلبك لرب الأسباب.",
                    practicalStep = "ابذل جهدك المنظم في ساعات عملك، ثم فوّض النتائج إلى الله باطمئنان.",
                    reference = "خواطر حول التوكل والرزق"
                )
            )
        ),
        ScholarGuide(
            id = "ibn_qayyim",
            name = "الإمام ابن قيم الجوزية",
            roleBadge = "تقوية الإرادة",
            domainFocus = "بناء العادات الصالحة، الصبر، الذكر، والتوكل",
            classicWork = "مدارج السالكين • الوابل الصيب",
            summary = "يربي ابن القيم إرادة المسلم على الصبر الجميل، والذكر المستمر الذي يحيي القلب، والتدرج في مدارج السالكين دون يأس من الهفوات.",
            dailyQuestion = "ما العادة الصغيرة الصالحة التي ثبتّ عليها اليوم؟",
            insights = listOf(
                ScholarInsight(
                    title = "الذكر جلاء القلوب ومصدر السكينة",
                    guidance = "في «الوابل الصيب» يبيّن ابن القيم أن الذكر يطرد الهم والغم عن القلب، ويجلب له الفرح والسرور والنشاط في طاعة الله والعمل.",
                    practicalStep = "اجعل في استراحة منتصف النهار دقيقة استغفار وتسبيح تعيد لقلبك صفاءه.",
                    reference = "الوابل الصيب من الكلم الطيب"
                ),
                ScholarInsight(
                    title = "الصبر والثبات على الطريق",
                    guidance = "في «مدارج السالكين»: الصبر حبس النفس عن الجزع واللسان عن الشكوى، وهو رفيق المؤمن في بناء أي عادة نافعة.",
                    practicalStep = "إذا فاتك ورد أو مهمة يومًا، لا تبتئس؛ ارجع بهدوء في اليوم التالي.",
                    reference = "مدارج السالكين — منزلة الصبر"
                )
            )
        )
    )

    val adhkarList: List<DhikrItem> = listOf(
        // Morning
        DhikrItem(
            id = "m_kursi",
            category = DhikrCategory.MORNING,
            text = "﴿اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ﴾",
            targetCount = 1,
            source = "سورة البقرة: 255",
            benefit = "من قرأها حين يصبح أُجير من الجن حتى يمسي."
        ),
        DhikrItem(
            id = "m_sayyid_istighfar",
            category = DhikrCategory.MORNING,
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            targetCount = 1,
            source = "صحيح البخاري",
            benefit = "سيد الاستغفار، يفتتح به العبد يومه باعتراف بالفضل وتوبة صادقة."
        ),
        DhikrItem(
            id = "m_asbahna",
            category = DhikrCategory.MORNING,
            text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ.",
            targetCount = 1,
            source = "صحيح مسلم",
            benefit = "تسليم اليوم كله لله وطلب الخير والبركة فيه."
        ),
        DhikrItem(
            id = "m_ilman_nafian",
            category = DhikrCategory.MORNING,
            text = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا.",
            targetCount = 1,
            source = "سنن ابن ماجه (صحيح)",
            benefit = "يقال بعد صلاة الصبح، ويجمع بين بركة العلم والرزق الحلال والعمل."
        ),
        DhikrItem(
            id = "m_hasbi_allah",
            category = DhikrCategory.MORNING,
            text = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            targetCount = 7,
            source = "حصن المسلم (أبو داود مرفوعًا وموقوفًا)",
            benefit = "يعين على الطمأنينة وتفويض الأمور عند الهم والعمل."
        ),

        // Work & Break
        DhikrItem(
            id = "w_tawakkul",
            category = DhikrCategory.WORK,
            text = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.",
            targetCount = 1,
            source = "سنن أبي داود والترمذي (صحيح)",
            benefit = "دعاء الخروج إلى العمل؛ يُقال لقائله: هُديت وكُفيت ووُقيت."
        ),
        DhikrItem(
            id = "w_istighfar_break",
            category = DhikrCategory.WORK,
            text = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ.",
            targetCount = 10,
            source = "الصحيحان (كان النبي ﷺ يستغفر في اليوم أكثر من سبعين مرة)",
            benefit = "يجدد صفاء القلب أثناء استراحة العمل ويخفف التوتر."
        ),
        DhikrItem(
            id = "w_subhan_bihamdih",
            category = DhikrCategory.WORK,
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            targetCount = 10,
            source = "متفق عليه (البخاري ومسلم)",
            benefit = "كلمتان خفيفتان على اللسان ثقيلتان في الميزان، تناسب استراحة دقيقة."
        ),
        DhikrItem(
            id = "w_halal_suffice",
            category = DhikrCategory.WORK,
            text = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ.",
            targetCount = 3,
            source = "سنن الترمذي (حسن)",
            benefit = "ترسيخ العفة والأمانة وطلب الرزق الحلال في المعاملات."
        ),

        // Evening
        DhikrItem(
            id = "e_amsayna",
            category = DhikrCategory.EVENING,
            text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            targetCount = 1,
            source = "صحيح مسلم",
            benefit = "ختام النهار بحمد الله والاعتراف بنعمه بعد انتهاء العمل."
        ),
        DhikrItem(
            id = "e_bismillah_la_yadurr",
            category = DhikrCategory.EVENING,
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            targetCount = 3,
            source = "أبو داود والترمذي (صحيح)",
            benefit = "حفظ من كل سوء في المساء والليل."
        ),
        DhikrItem(
            id = "e_raditu",
            category = DhikrCategory.EVENING,
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا.",
            targetCount = 3,
            source = "أبو داود وأحمد",
            benefit = "تجدد الرضا والطمأنينة بما قسم الله لك في يومك."
        ),

        // Sleep
        DhikrItem(
            id = "s_bismika",
            category = DhikrCategory.SLEEP,
            text = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ.",
            targetCount = 1,
            source = "متفق عليه (البخاري ومسلم)",
            benefit = "سكينة النوم وتسليم النفس لخالقها."
        ),
        DhikrItem(
            id = "s_tasbih_fatimah",
            category = DhikrCategory.SLEEP,
            text = "سُبْحَانَ اللَّهِ (33) • الْحَمْدُ لِلَّهِ (33) • اللَّهُ أَكْبَرُ (34).",
            targetCount = 33,
            source = "متفق عليه (البخاري ومسلم)",
            benefit = "وصية النبي ﷺ لعلي وفاطمة؛ تعين على الراحة وقوة البدن في الغد."
        ),
        DhikrItem(
            id = "s_muawwidhat",
            category = DhikrCategory.SLEEP,
            text = "قراءة سورة الإخلاص والمعوذتين (الفلق والناس) والنفث في الكفين ومسح ما استطاع من الجسد.",
            targetCount = 3,
            source = "صحيح البخاري",
            benefit = "هدي النبي ﷺ عند إتيان فراشه كل ليلة."
        )
    )

    val authenticPauses: List<AuthenticPause> = listOf(
        AuthenticPause(
            id = "p_tawbah_105",
            isQuran = true,
            arabicText = "﴿وَقُلِ اعْمَلُوا فَسَيَرَى اللَّهُ عَمَلَكُمْ وَرَسُولُهُ وَالْمُؤْمِنُونَ﴾",
            source = "سورة التوبة، الآية 105",
            practicalReflection = "اجعل إتقان عملك اليوم وسيلة لطلب الحلال ونفع الناس، واستحضر أن الله يرى صدقك وإتقانك.",
            scholarLens = "تدبر الشعراوي: استحضار نظر الله يرتقي بأدق تفاصيل عملك.",
            topic = WisdomTopic.WORK_EXCELLENCE
        ),
        AuthenticPause(
            id = "p_itqan",
            isQuran = false,
            arabicText = "«إِنَّ اللَّهَ عَزَّ وَجَلَّ يُحِبُّ إِذَا عَمِلَ أَحَدُكُمْ عَمَلًا أَنْ يُتْقِنَهُ»",
            source = "البيهقي في شعب الإيمان (حسنه الألباني)",
            practicalReflection = "الإتقان ليس مجرد جودة مهنية، بل هو عبادة ومحبة من الله إذا اقترن بنية صالحة.",
            scholarLens = "القدوة ﷺ: العمل المتقن الأمانة فيه بركة.",
            topic = WisdomTopic.WORK_EXCELLENCE
        ),
        AuthenticPause(
            id = "p_tawakkul_talaq",
            isQuran = true,
            arabicText = "﴿وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ ۚ إِنَّ اللَّهَ بَالِغُ أَمْرِهِ﴾",
            source = "سورة الطلاق، الآية 3",
            practicalReflection = "خُذ بالأسباب في وقت عملك، ولا تدع القلق يسرق طمأنينة قلبك؛ فالرزاق هو الله.",
            scholarLens = "ابن القيم: التوكل نصف الدين، والنصف الثاني الإنابة.",
            topic = WisdomTopic.TRUST_PATIENCE
        ),
        AuthenticPause(
            id = "p_anger",
            isQuran = false,
            arabicText = "«لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ»",
            source = "متفق عليه (البخاري ومسلم)",
            practicalReflection = "القوة الحقيقية في ساعات الضغط ليست في رفع الصوت، بل في ضبط النفس وحفظ المودة.",
            scholarLens = "الإمام الغزالي: ضبط الغضب مفتاح تهذيب الأخلاق.",
            topic = WisdomTopic.CHARACTER_ANGER
        ),
        AuthenticPause(
            id = "p_shukr",
            isQuran = true,
            arabicText = "﴿لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ﴾",
            source = "سورة إبراهيم، الآية 7",
            practicalReflection = "اشكر الله على نعمة الصحة والعمل والأسرة؛ فالشكر بالقلب واللسان والعمل الصالح سبب للبركة.",
            scholarLens = "الشيخ الشعراوي: الشكر أن تستعمل النعمة فيما يُرضي من أنعم بها.",
            topic = WisdomTopic.GRATITUDE_FAMILY
        ),
        AuthenticPause(
            id = "p_halal_food",
            isQuran = false,
            arabicText = "«مَا أَكَلَ أَحَدٌ طَعَامًا قَطُّ، خَيْرًا مِنْ أَنْ يَأْكُلَ مِنْ عَمَلِ يَدِهِ»",
            source = "صحيح البخاري",
            practicalReflection = "تعبك الشريف في طلب الرزق الحلال باب عظيم من أبواب الكرامة والقرب من الله.",
            scholarLens = "الحسن البصري: الأمانة في الكسب أصل صلاح القلب.",
            topic = WisdomTopic.LAWFUL_PROVISION
        ),
        AuthenticPause(
            id = "p_family_best",
            isQuran = false,
            arabicText = "«خَيْرُكُمْ خَيْرُكُمْ لِأَهْلِهِ، وَأَنَا خَيْرُكُمْ لِأَهْلِي»",
            source = "سنن الترمذي وابن ماجه (صحيح)",
            practicalReflection = "بعد انتهاء الدوام، اترك هموم العمل عند الباب وادخل على أهلك بوجه بشوش ورفق.",
            scholarLens = "الهدي النبوي ﷺ: التوازن بين العمل وحق الأسرة.",
            topic = WisdomTopic.GRATITUDE_FAMILY
        ),
        AuthenticPause(
            id = "p_asr_ease",
            isQuran = true,
            arabicText = "﴿يُرِيدُ اللَّهُ بِكُمُ الْيُسْرَ وَلَا يُرِيدُ بِكُمُ الْعُسْرَ﴾",
            source = "سورة البقرة، الآية 185",
            practicalReflection = "إذا فاتك جزء من برنامجك بسبب انشغال أو تعب، فارجع بهدوء دون جلد للذات؛ فربك رحيم.",
            scholarLens = "ابن القيم: السير إلى الله يكون بالرفق والثبات.",
            topic = WisdomTopic.TRUST_PATIENCE
        )
    )
}
