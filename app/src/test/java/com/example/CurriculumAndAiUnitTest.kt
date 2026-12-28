package com.example

import com.example.data.AiQuestionDraft
import com.example.data.AiService
import com.example.data.QuestionType
import com.example.data.StudyTrack
import com.example.data.Subject
import com.example.data.SyrianCurriculumCatalog
import com.example.ui.OwnerAiViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumAndAiUnitTest {

    @Test
    fun officialCurriculumCoversAllThreeTracksWithoutDuplicateIds() {
        val allIds = SyrianCurriculumCatalog.allSubjects.map { it.id }
        assertEquals("Subject IDs must be unique", allIds.size, allIds.toSet().size)

        val g9 = SyrianCurriculumCatalog.subjectsForTrack(StudyTrack.GRADE_9)
        val sci = SyrianCurriculumCatalog.subjectsForTrack(StudyTrack.BAC_SCI)
        val lit = SyrianCurriculumCatalog.subjectsForTrack(StudyTrack.BAC_LIT)

        assertTrue("Grade 9 must include core official subjects", g9.size >= 11)
        assertTrue("Scientific Bac must include core official subjects", sci.size >= 10)
        assertTrue("Literary Bac must include core official subjects", lit.size >= 9)

        assertTrue(g9.all { it.units.isNotEmpty() })
        assertTrue(sci.all { it.units.isNotEmpty() })
        assertTrue(lit.all { it.units.isNotEmpty() })
    }

    @Test
    fun duplicateNormalizationMatchesTashkeelAndHamzaVariants() {
        val a = AiService.normalizeArabicForDuplicateCheck("ما هي أَهَمِّيَّةُ الطَّاقَةُ المِيكانِيكِيَّةُ؟")
        val b = AiService.normalizeArabicForDuplicateCheck("ما هي اهميه الطاقه الميكانيكيه")
        assertEquals(a, b)
    }

    @Test
    fun questionTypesIncludeAllTwelveRequiredFormats() {
        val codes = QuestionType.entries.map { it.code }.toSet()
        assertEquals(12, QuestionType.entries.size)
        assertTrue(
            codes.containsAll(
                setOf(
                    "mcq",
                    "true_false",
                    "explain",
                    "define",
                    "fill_blank",
                    "compare",
                    "comprehension",
                    "problem",
                    "diagram_table",
                    "interpret",
                    "list_items",
                    "synthesis",
                )
            )
        )
    }

    @Test
    fun autoQualityCheckFiltersInvalidAndAcceptsValidDrafts() {
        val target = Subject(id = "phys_sci", nameAr = "الفيزياء", track = StudyTrack.BAC_SCI.code)

        val validMcq = AiQuestionDraft(
            id = "d1",
            track = StudyTrack.BAC_SCI.code,
            subjectId = "phys_sci",
            questionType = QuestionType.MCQ.code,
            text = "ما وحدة قياس القوة في الجملة الدولية؟",
            options = listOf("نيوتن", "جول", "واط", "باسكال"),
            correctIndex = 0L,
        )
        assertTrue(OwnerAiViewModel.passesAutoQualityCheck(validMcq, target))

        assertFalse(OwnerAiViewModel.passesAutoQualityCheck(validMcq.copy(isDuplicate = true), target))
        assertFalse(OwnerAiViewModel.passesAutoQualityCheck(validMcq.copy(text = "قصير"), target))
        assertFalse(OwnerAiViewModel.passesAutoQualityCheck(validMcq.copy(track = StudyTrack.BAC_LIT.code), target))
        assertFalse(OwnerAiViewModel.passesAutoQualityCheck(validMcq.copy(subjectId = "math_sci"), target))
        assertFalse(OwnerAiViewModel.passesAutoQualityCheck(validMcq.copy(options = listOf("نيوتن")), target))
        assertFalse(OwnerAiViewModel.passesAutoQualityCheck(validMcq.copy(correctIndex = 5L), target))

        val validOpen = AiQuestionDraft(
            id = "d2",
            track = StudyTrack.BAC_SCI.code,
            subjectId = "phys_sci",
            questionType = QuestionType.INTERPRET.code,
            text = "فسّر سبب تناقص سعة الاهتزاز في النواس المتخامد.",
            modelAnswer = "بسبب ضياع الطاقة الميكانيكية بفعل قوى الاحتكاك.",
        )
        assertTrue(OwnerAiViewModel.passesAutoQualityCheck(validOpen, target))
        assertFalse(OwnerAiViewModel.passesAutoQualityCheck(validOpen.copy(modelAnswer = "", explanation = ""), target))
    }
}
