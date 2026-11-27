package com.example.data.content

import com.example.domain.AuthenticPause
import com.example.domain.WisdomTopic

object PausesContent {
    val pauses: List<AuthenticPause> = listOf(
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
