package com.example.data

/**
 * Official Syrian Ministry curriculum taxonomy across Grade 9, Scientific Baccalaureate,
 * and Literary Baccalaureate.
 *
 * Strictly defines subjects, units, and lesson structure WITHOUT inventing fake questions.
 * Empty subjects/lessons display «لم تتم إضافة الأسئلة بعد» until real questions are published.
 */
object SyrianCurriculumCatalog {
    data class CatalogSubject(
        val id: String,
        val nameAr: String,
        val track: String,
        val iconKey: String,
        val colorHex: String,
        val orderIndex: Long,
        val units: List<CatalogUnit> = emptyList(),
    )

    data class CatalogUnit(
        val id: String,
        val title: String,
        val lessons: List<String> = emptyList(),
    )

    val allSubjects: List<CatalogSubject> = listOf(
        // ============================================================
        // 1. الصف التاسع الأساسي (grade_9)
        // ============================================================
        CatalogSubject(
            id = "subj_g9_math", nameAr = "الرياضيات", track = StudyTrack.GRADE_9.code,
            iconKey = "math", colorHex = "#4B0099", orderIndex = 1,
            units = listOf(
                CatalogUnit("u_g9_math_1", "الجبر — الأعداد والحساب", listOf("الأعداد الطبيعية والقاسم المشترك الأكبر", "الجذور التربيعية والعمليات عليها")),
                CatalogUnit("u_g9_math_2", "الجبر — المعادلات والمتراجحات", listOf("النشر والتحليل والمتطابقات", "المعادلات من الدرجة الأولى والمجال")),
                CatalogUnit("u_g9_math_3", "الهندسة — المثلث والدائرة", listOf("مبرهنة تالس وعكسها", "النسب المثلثية في المثلث القائم")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_sci", nameAr = "العلوم العامة", track = StudyTrack.GRADE_9.code,
            iconKey = "biology", colorHex = "#2E7D32", orderIndex = 2,
            units = listOf(
                CatalogUnit("u_g9_sci_1", "الجهاز العصبي والحواس", listOf("بنية الجهاز العصبي والعصبون", "المستقبلات الحسية")),
                CatalogUnit("u_g9_sci_2", "الأجهزة الحيوية والتكاثر", listOf("الدوران والتنفس", "علم الوراثة والأرض")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_physchem", nameAr = "الفيزياء والكيمياء", track = StudyTrack.GRADE_9.code,
            iconKey = "physics", colorHex = "#1A5E7A", orderIndex = 3,
            units = listOf(
                CatalogUnit("u_g9_pc_1", "الكهرباء والمغناطيسية", listOf("الحقل المغناطيسي والتيار الكهربائي", "العمل والطاقة")),
                CatalogUnit("u_g9_pc_2", "المحاليل والتفاعلات الكيميائية", listOf("الحموض والأسس والأملاح", "المعادلات الكيميائية")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_arab", nameAr = "اللغة العربية", track = StudyTrack.GRADE_9.code,
            iconKey = "arabic", colorHex = "#7A4B1A", orderIndex = 4,
            units = listOf(
                CatalogUnit("u_g9_arab_1", "الوحدة الأولى — قضايا وطنية وإنسانية", listOf("النصوص والقراءة", "القواعد والصرف")),
                CatalogUnit("u_g9_arab_2", "الوحدة الثانية — الأدب والبلاغة", listOf("الصور البيانية", "التعبير والإملاء")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_eng", nameAr = "اللغة الإنكليزية", track = StudyTrack.GRADE_9.code,
            iconKey = "english", colorHex = "#1E40AF", orderIndex = 5,
            units = listOf(
                CatalogUnit("u_g9_eng_1", "Units 1–6", listOf("Grammar & Tenses", "Reading Comprehension & Vocabulary")),
                CatalogUnit("u_g9_eng_2", "Units 7–12", listOf("Passive & Reported Speech", "Writing Tasks")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_fr", nameAr = "اللغة الفرنسية", track = StudyTrack.GRADE_9.code,
            iconKey = "french", colorHex = "#7C2D12", orderIndex = 6,
            units = listOf(
                CatalogUnit("u_g9_fr_1", "Compréhension & Grammaire", listOf("Textes et vocabulaire", "Conjugaison et grammaire")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_hist", nameAr = "التاريخ", track = StudyTrack.GRADE_9.code,
            iconKey = "history", colorHex = "#8B5A2B", orderIndex = 7,
            units = listOf(
                CatalogUnit("u_g9_hist_1", "تاريخ سوريا والوطن العربي الحديث", listOf("اليقظة العربية", "النضال ضد الانتداب والاستقلال")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_geo", nameAr = "الجغرافيا", track = StudyTrack.GRADE_9.code,
            iconKey = "geography", colorHex = "#0E7490", orderIndex = 8,
            units = listOf(
                CatalogUnit("u_g9_geo_1", "جغرافية سوريا والعالم العربي", listOf("التضاريس والمناخ", "السكان والاقتصاد")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_nat", nameAr = "التربية الوطنية", track = StudyTrack.GRADE_9.code,
            iconKey = "national", colorHex = "#4338CA", orderIndex = 9,
            units = listOf(
                CatalogUnit("u_g9_nat_1", "المواطنة والمجتمع", listOf("الدولة والقانون", "الحقوق والواجبات")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_rel", nameAr = "التربية الدينية", track = StudyTrack.GRADE_9.code,
            iconKey = "religion", colorHex = "#0F766E", orderIndex = 10,
            units = listOf(
                CatalogUnit("u_g9_rel_1", "القيم والأخلاق والعقيدة", listOf("النصوص المقررة", "الفقه والسيرة")),
            ),
        ),
        CatalogSubject(
            id = "subj_g9_it", nameAr = "المعلوماتية", track = StudyTrack.GRADE_9.code,
            iconKey = "it", colorHex = "#6D28D9", orderIndex = 11,
            units = listOf(
                CatalogUnit("u_g9_it_1", "أساسيات الحاسوب والخوارزميات", listOf("نظم التشغيل والملفات", "مدخل إلى البرمجة")),
            ),
        ),

        // ============================================================
        // 2. البكالوريا العلمي (bac_sci)
        // ============================================================
        CatalogSubject(
            id = "subj_sci_math", nameAr = "الرياضيات", track = StudyTrack.BAC_SCI.code,
            iconKey = "math", colorHex = "#4B0099", orderIndex = 1,
            units = listOf(
                CatalogUnit("u_sci_math_1", "التحليل الرياضي — النهايات والاشتقاق", listOf("النهايات والاستمرار", "الاشتقاق وتطبيقاته")),
                CatalogUnit("u_sci_math_2", "التابع اللوغاريتمي والأسّي", listOf("التابع اللوغاريتمي النيبري", "التابع الأسّي النيبري")),
                CatalogUnit("u_sci_math_3", "التكامل والمتتاليات والأعداد العقدية", listOf("الحساب التكاملي", "المتتاليات العددية", "الأعداد العقدية")),
                CatalogUnit("u_sci_math_4", "الهندسة في الفضاء والاحتمالات", listOf("الأشعة والجداء السلمي في الفضاء", "التحليل التوافقي والاحتمالات")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_phys", nameAr = "الفيزياء", track = StudyTrack.BAC_SCI.code,
            iconKey = "physics", colorHex = "#1A5E7A", orderIndex = 2,
            units = listOf(
                CatalogUnit("u_sci_phys_1", "الحركة والتحريك والاهتزازات", listOf("النواس المرن", "نواس الفتل والنواس الثقلي")),
                CatalogUnit("u_sci_phys_2", "الكهرباء والمغناطيسية", listOf("التحريض الكهرطيسي", "التيار المتناوب الجيبي")),
                CatalogUnit("u_sci_phys_3", "الأمواج والإلكترونيات والذرية", listOf("الأمواج المستقرة", "الفيزياء الذرية والنووية")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_chem", nameAr = "الكيمياء", track = StudyTrack.BAC_SCI.code,
            iconKey = "chemistry", colorHex = "#7A4B1A", orderIndex = 3,
            units = listOf(
                CatalogUnit("u_sci_chem_1", "الكيمياء التحليلية والفيزيائية", listOf("سرعة التفاعل والتوازن الكيميائي", "الحموض والأسس والأملاح", "المعايرة الحجمية")),
                CatalogUnit("u_sci_chem_2", "الكيمياء النووية والعضوية", listOf("الكيمياء النووية", "المشتقات العضوية والأسترة")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_bio", nameAr = "علم الأحياء", track = StudyTrack.BAC_SCI.code,
            iconKey = "biology", colorHex = "#2E7D32", orderIndex = 4,
            units = listOf(
                CatalogUnit("u_sci_bio_1", "التنسيق العصبي والهرموني", listOf("الجهاز العصبي والمستقبلات الحسية", "التنسيق الهرموني")),
                CatalogUnit("u_sci_bio_2", "التكاثر والوراثة", listOf("التكاثر عند النبات والإنسان", "علم الوراثة")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_arab", nameAr = "اللغة العربية", track = StudyTrack.BAC_SCI.code,
            iconKey = "arabic", colorHex = "#8B5A2B", orderIndex = 5,
            units = listOf(
                CatalogUnit("u_sci_arab_1", "الوحدات الأدبية واللغوية", listOf("الأدب والنصوص", "القواعد والصرف والبلاغة")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_eng", nameAr = "اللغة الإنكليزية", track = StudyTrack.BAC_SCI.code,
            iconKey = "english", colorHex = "#1E40AF", orderIndex = 6,
            units = listOf(
                CatalogUnit("u_sci_eng_1", "Book Modules 1–6", listOf("Reading & Vocabulary", "Grammar & Writing")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_fr", nameAr = "اللغة الفرنسية", track = StudyTrack.BAC_SCI.code,
            iconKey = "french", colorHex = "#7C2D12", orderIndex = 7,
            units = listOf(
                CatalogUnit("u_sci_fr_1", "Dossiers & Grammaire", listOf("Compréhension écrite", "Langue et production")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_nat", nameAr = "التربية الوطنية", track = StudyTrack.BAC_SCI.code,
            iconKey = "national", colorHex = "#4338CA", orderIndex = 8,
            units = listOf(
                CatalogUnit("u_sci_nat_1", "الوحدات الوطنية", listOf("القضايا الوطنية المعاصرة", "المنظمات الدولية والقانون")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_rel", nameAr = "التربية الدينية", track = StudyTrack.BAC_SCI.code,
            iconKey = "religion", colorHex = "#0F766E", orderIndex = 9,
            units = listOf(
                CatalogUnit("u_sci_rel_1", "الدراسات الدينية والأخلاق", listOf("التلاوة والتفسير", "العقيدة والفكر")),
            ),
        ),
        CatalogSubject(
            id = "subj_sci_it", nameAr = "المعلوماتية", track = StudyTrack.BAC_SCI.code,
            iconKey = "it", colorHex = "#6D28D9", orderIndex = 10,
            units = listOf(
                CatalogUnit("u_sci_it_1", "الشبكات والبرمجة", listOf("أساسيات الشبكات", "الخوارزميات وقواعد البيانات")),
            ),
        ),

        // ============================================================
        // 3. البكالوريا الأدبي (bac_lit)
        // ============================================================
        CatalogSubject(
            id = "subj_lit_arab", nameAr = "اللغة العربية", track = StudyTrack.BAC_LIT.code,
            iconKey = "arabic", colorHex = "#4B0099", orderIndex = 1,
            units = listOf(
                CatalogUnit("u_lit_arab_1", "الأدب العربي الحديث والمعاصر", listOf("الأدب الوطني والاجتماعي", "الأدب المهجري والإنساني")),
                CatalogUnit("u_lit_arab_2", "النحو والصرف والبلاغة والعروض", listOf("الإعراب وتطبيقاته", "البيان والبديع والعروض")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_hist", nameAr = "التاريخ", track = StudyTrack.BAC_LIT.code,
            iconKey = "history", colorHex = "#8B5A2B", orderIndex = 2,
            units = listOf(
                CatalogUnit("u_lit_hist_1", "تاريخ سوريا والوطن العربي الحديث", listOf("العصر العثماني واليقظة", "الانتداب والثورات والاستقلال")),
                CatalogUnit("u_lit_hist_2", "القضايا العربية المعاصرة", listOf("القضية الفلسطينية", "التاريخ المعاصر")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_geo", nameAr = "الجغرافيا", track = StudyTrack.BAC_LIT.code,
            iconKey = "geography", colorHex = "#0E7490", orderIndex = 3,
            units = listOf(
                CatalogUnit("u_lit_geo_1", "الجغرافيا الطبيعية والبشرية", listOf("المناخ والبيئة", "السكان والتنمية")),
                CatalogUnit("u_lit_geo_2", "الجغرافيا الاقتصادية والسياسية", listOf("الموارد الطبيعية", "التكتلات الاقتصادية")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_phil", nameAr = "الفلسفة والعلوم الإنسانية", track = StudyTrack.BAC_LIT.code,
            iconKey = "philosophy", colorHex = "#5D4570", orderIndex = 4,
            units = listOf(
                CatalogUnit("u_lit_phil_1", "الفلسفة والمعرفة", listOf("المعرفة العلمية والفلسفية", "الأخلاق والقيم")),
                CatalogUnit("u_lit_phil_2", "علم النفس وعلم الاجتماع", listOf("الدوافع والانفعالات", "المجتمع والثقافة")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_eng", nameAr = "اللغة الإنكليزية", track = StudyTrack.BAC_LIT.code,
            iconKey = "english", colorHex = "#1E40AF", orderIndex = 5,
            units = listOf(
                CatalogUnit("u_lit_eng_1", "Literary Book Modules", listOf("Reading & Literary Texts", "Grammar & Composition")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_fr", nameAr = "اللغة الفرنسية", track = StudyTrack.BAC_LIT.code,
            iconKey = "french", colorHex = "#7C2D12", orderIndex = 6,
            units = listOf(
                CatalogUnit("u_lit_fr_1", "Textes & Expression", listOf("Analyse de texte", "Grammaire et rédaction")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_nat", nameAr = "التربية الوطنية", track = StudyTrack.BAC_LIT.code,
            iconKey = "national", colorHex = "#4338CA", orderIndex = 7,
            units = listOf(
                CatalogUnit("u_lit_nat_1", "القضايا الوطنية والفكرية", listOf("الدستور والسيادة", "الحقوق والواجبات")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_rel", nameAr = "التربية الدينية", track = StudyTrack.BAC_LIT.code,
            iconKey = "religion", colorHex = "#0F766E", orderIndex = 8,
            units = listOf(
                CatalogUnit("u_lit_rel_1", "الفكر والقيم الدينية", listOf("النصوص والتفسير", "الفقه والأخلاق")),
            ),
        ),
        CatalogSubject(
            id = "subj_lit_it", nameAr = "المعلوماتية", track = StudyTrack.BAC_LIT.code,
            iconKey = "it", colorHex = "#6D28D9", orderIndex = 9,
            units = listOf(
                CatalogUnit("u_lit_it_1", "تقانة المعلومات والمجتمع", listOf("التطبيقات المكتبية", "الإنترنت والأمان الرقمي")),
            ),
        ),
    )

    fun subjectsForTrack(track: StudyTrack): List<CatalogSubject> =
        allSubjects.filter { it.track == track.code }.sortedBy { it.orderIndex }
}
