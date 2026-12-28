package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AiStreamState
import com.example.data.StudyTrack
import com.example.ui.StudentAiTutorViewModel
import androidx.compose.material3.SuggestionChipDefaults
import com.example.ui.theme.DarkGlassCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkGlassSurface
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.DarkPurpleBorderBright
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorSoftContainer
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.OnErrorContainer
import com.example.ui.theme.OnGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalPurpleDark
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftTextOnNavy

/**
 * Independent Student AI Tutor screen.
 * Completely separated from the Owner Smart AI Room — zero admin, upload, or publish controls.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentAiTutorScreen(
    tutorViewModel: StudentAiTutorViewModel,
    selectedTrack: StudyTrack,
    contextSubjectName: String?,
    initialPrompt: String?,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val messages by tutorViewModel.messages.collectAsStateWithLifecycle()
    val streamState by tutorViewModel.streamState.collectAsStateWithLifecycle()
    var input by rememberSaveable(initialPrompt) { mutableStateOf(initialPrompt.orEmpty()) }

    val quickPrompts = listOf(
        "اشرح لي هذا الدرس بأسلوب مبسّط مع مثال",
        "بسّط خطوات حل هذه المسألة",
        "كيف أتجنب الأخطاء الشائعة في الامتحان؟",
        "أعطني 3 أسئلة تدريبية قصيرة مع الحل",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(RoyalPurpleDeep, RoyalPurpleDark, RoyalPurplePrimary)))
                .padding(horizontal = 12.dp, vertical = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("student_ai_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = GoldHighlight)
                }
                Surface(
                    color = GoldPrimary.copy(alpha = 0.2f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = GoldHighlight, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "المساعد الذكي للطلاب",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GoldHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            append(selectedTrack.shortLabelAr)
                            if (!contextSubjectName.isNullOrBlank()) append(" • $contextSubjectName")
                            else append(" • شرح الدروس وتبسيط المسائل")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftTextOnNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (messages.isNotEmpty()) {
                    IconButton(onClick = tutorViewModel::clearConversation) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "مسح المحادثة", tint = SoftTextOnNavy)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.65f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldHighlight)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "كيف أستطيع مساعدتك اليوم؟",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldHighlight,
                                )
                            }
                            Text(
                                text = "أنا مساعدك الدراسي الخاص ب${selectedTrack.labelAr}. اسألني عن أي فكرة أو مسألة أو خطأ واجهك في الاختبارات.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                quickPrompts.forEach { qp ->
                                    SuggestionChip(
                                        onClick = { input = qp },
                                        label = { Text(qp, style = MaterialTheme.typography.labelSmall) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = DarkGlassElevated,
                                            labelColor = PureWhite,
                                        ),
                                        border = BorderStroke(1.dp, DarkPurpleBorder),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUser) Alignment.CenterStart else Alignment.CenterEnd,
                ) {
                    Surface(
                        color = if (isUser) RoyalPurplePrimary else DarkGlassCard,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 4.dp else 18.dp,
                            bottomEnd = if (isUser) 18.dp else 4.dp,
                        ),
                        border = BorderStroke(
                            0.9.dp,
                            if (isUser) DarkPurpleBorderBright else GoldBorder.copy(alpha = 0.55f),
                        ),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth(0.9f),
                    ) {
                        Text(
                            text = msg.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }

            when (val st = streamState) {
                is AiStreamState.Loading -> item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GoldHighlight)
                        Spacer(Modifier.width(8.dp))
                        Text("جاري تحضير الشرح...", style = MaterialTheme.typography.bodySmall, color = GoldHighlight)
                    }
                }
                is AiStreamState.Streaming -> item {
                    Surface(
                        color = DarkGlassCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(0.8.dp, GoldBorder),
                        modifier = Modifier.fillMaxWidth(0.9f),
                    ) {
                        Text(st.text, style = MaterialTheme.typography.bodyMedium, color = PurpleInk, modifier = Modifier.padding(14.dp))
                    }
                }
                is AiStreamState.Error -> item {
                    Surface(
                        color = ErrorSoftContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("student_ai_error_banner"),
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = ErrorCrimson, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(st.message, style = MaterialTheme.typography.bodySmall, color = OnErrorContainer)
                        }
                    }
                }
                else -> Unit
            }
        }

        // Input Composer
        Surface(
            color = DarkGlassSurface,
            border = BorderStroke(1.dp, DarkPurpleBorder),
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("اسأل عن درس أو مسألة أو خطأ...", color = SlateMuted) },
                    modifier = Modifier.weight(1f).testTag("student_ai_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkInputBg,
                        unfocusedContainerColor = DarkInputBg,
                        focusedBorderColor = GoldLight,
                        unfocusedBorderColor = DarkPurpleBorder,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        cursorColor = GoldHighlight,
                    ),
                )
                val sendEnabled = input.isNotBlank() && streamState !is AiStreamState.Streaming
                IconButton(
                    onClick = {
                        tutorViewModel.sendMessage(input, selectedTrack, contextSubjectName)
                        input = ""
                    },
                    enabled = sendEnabled,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (sendEnabled) GoldPrimary else DarkGlassElevated)
                        .testTag("student_ai_send_button"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "إرسال",
                        tint = if (sendEnabled) OnGold else SlateMuted,
                    )
                }
            }
        }
    }
}
