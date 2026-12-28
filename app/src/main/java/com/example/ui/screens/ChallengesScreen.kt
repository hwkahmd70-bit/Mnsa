package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ExamAttempt
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.MetallicGoldButton
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.RoyalPageHeader
import com.example.ui.components.RoyalSectionHeader
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkInputBg
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldOnLightContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalPurpleGlow
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen

private data class AchievementItem(
    val title: String,
    val description: String,
    val progress: Int,
    val target: Int,
    val icon: ImageVector,
)

/**
 * «التحديات والإنجازات» (Challenges & Achievements) driven purely by the student's real
 * exam attempts, accuracy, and saved progress — zero fake leaderboards or mock scores.
 */
@Composable
fun ChallengesScreen(
    profileState: UiState<UserProfile?>,
    attemptsState: UiState<List<ExamAttempt>>,
    onStartChallenge: () -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()

    val examsTaken = (profile?.totalExamsTaken ?: attempts.size.toLong()).toInt()
    val answered = (profile?.totalAnswered ?: attempts.sumOf { it.totalQuestions }).toInt()
    val bestPercent = (profile?.bestScorePercent ?: (attempts.maxOfOrNull { it.scorePercent } ?: 0L)).toInt()
    val streakDays = (profile?.streakDays ?: 0L).toInt()

    val achievements = listOf(
        AchievementItem(
            title = "الانطلاقة الأولى",
            description = "أكمل أول اختبار لك بنجاح",
            progress = examsTaken.coerceAtMost(1),
            target = 1,
            icon = Icons.Rounded.Star,
        ),
        AchievementItem(
            title = "المثابر",
            description = "أكمل 5 اختبارات في مختلف المواد",
            progress = examsTaken.coerceAtMost(5),
            target = 5,
            icon = Icons.Rounded.LocalFireDepartment,
        ),
        AchievementItem(
            title = "بطل الدقة",
            description = "حقق نسبة 80% أو أكثر في اختبار واحد",
            progress = bestPercent.coerceAtMost(80),
            target = 80,
            icon = Icons.Rounded.Verified,
        ),
        AchievementItem(
            title = "بنك المعلومات",
            description = "أجب على 25 سؤالاً في الاختبارات",
            progress = answered.coerceAtMost(25),
            target = 25,
            icon = Icons.Rounded.AutoAwesome,
        ),
    )
    val unlockedCount = achievements.count { it.progress >= it.target }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightLavenderBackgroundBrush),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            RoyalPageHeader(
                title = "التحديات والإنجازات",
                subtitle = "إنجازاتك المحسوبة فعلياً من نتائج اختباراتك",
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = GoldHighlight,
                        )
                    }
                },
            )
        }

        // Daily Challenge Royal Purple Card
        item {
            RoyalGoldCard(
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = GoldHighlight,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تحدي اليوم السريع",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldHighlight,
                            )
                            Text(
                                text = "أجب على مجموعة أسئلة سريعة وارفع نسبتك الأفضل!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ChallengeMiniStat("$unlockedCount/${achievements.size}", "الإنجازات")
                        ChallengeMiniStat("$bestPercent%", "الأفضل")
                        ChallengeMiniStat("$streakDays", "أيام التزام")
                    }

                    MetallicGoldButton(
                        text = "ابدأ التحدي الآن",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onStartChallenge,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "start_challenge_button",
                    )
                }
            }
        }

        item {
            Box(Modifier.padding(horizontal = 16.dp)) {
                RoyalSectionHeader(title = "أوسمة التفوق")
            }
        }

        items(achievements) { item ->
            val unlocked = item.progress >= item.target
            val ratio = (item.progress.toFloat() / item.target.coerceAtLeast(1)).coerceIn(0f, 1f)
            WhiteContentCard(
                shape = RoundedCornerShape(20.dp),
                glowingPurpleBorder = unlocked,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) GoldOnLightContainer else DarkGlassElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = if (unlocked) GoldHighlight else GoldLight,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PurpleInk,
                            )
                            if (unlocked) {
                                Surface(
                                    color = SuccessContainer,
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = " مكتمل",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SuccessGreen,
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted,
                        )
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = if (unlocked) GoldHighlight else RoyalPurpleGlow,
                            trackColor = DarkInputBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${item.progress} / ${item.target}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeMiniStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = PureWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GoldHighlight,
        )
    }
}
