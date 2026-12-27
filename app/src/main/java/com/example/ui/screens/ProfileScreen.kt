package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudyTrack
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.RoyalGoldCard
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.NavyInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBackgroundBrush
import com.example.ui.theme.RoyalNavyCard
import com.example.ui.theme.RoyalNavyDeep
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftAlabaster
import com.example.ui.theme.SubjectBlue

@Composable
fun ProfileScreen(
    displayName: String,
    email: String?,
    profileState: UiState<UserProfile?>,
    selectedTrack: StudyTrack,
    isAdmin: Boolean,
    onSelectTrack: (StudyTrack) -> Unit,
    onOpenStats: () -> Unit,
    onOpenBank: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
) {
    val profile = (profileState as? UiState.Success)?.data
    val shownName = profile?.displayName?.takeIf { it.isNotBlank() }
        ?: displayName.takeIf { it.isNotBlank() }
        ?: "طالب منصة الاختبارات"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBackgroundBrush)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = "ملفي الشخصي",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = GoldHighlight,
        )

        // Top Avatar Section matching reference Profile screen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(GoldPrimary.copy(alpha = 0.2f), Color.Transparent),
                        radius = 340f,
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .shadow(14.dp, CircleShape, spotColor = GoldPrimary.copy(alpha = 0.45f))
                        .clip(CircleShape)
                        .background(RoyalNavyCard)
                        .border(2.5.dp, GoldPrimary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = shownName,
                        tint = GoldHighlight,
                        modifier = Modifier.size(58.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = shownName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                )

                if (!email.isNullOrBlank()) {
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTextOnNavy,
                    )
                }

                Spacer(Modifier.height(10.dp))

                GoldPillBadge(
                    text = selectedTrack.labelAr,
                    icon = Icons.Outlined.School,
                )
            }
        }

        // Quick real KPI bar
        RoyalGoldCard(
            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ProfileStatCell("${profile?.totalExamsTaken ?: 0}", "اختبار")
                ProfileStatCell("${profile?.accuracyPercent ?: 0}%", "الدقة")
                ProfileStatCell("${profile?.bestScorePercent ?: 0}%", "الأفضل")
            }
        }

        // Saved grade selector persisted to Firestore
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "الصف الدراسي المحفوظ",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = GoldHighlight,
            )
            TrackSelectorRow(
                selectedTrack = selectedTrack,
                onSelectTrack = onSelectTrack,
            )
        }

        // Crisp White Actions Card matching reference Profile screen
        WhiteContentCard(
            shape = RoundedCornerShape(24.dp),
            contentPadding = PaddingValues(vertical = 6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileActionRow(
                    icon = Icons.Outlined.Analytics,
                    label = "نتائجي وإحصائياتي",
                    subtitle = "تقرير الدقة وسجل الاختبارات",
                    tint = SubjectBlue,
                    onClick = onOpenStats,
                )
                HorizontalDivider(color = SoftAlabaster, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileActionRow(
                    icon = Icons.Outlined.MenuBook,
                    label = "بنك الأسئلة والمحفوظات",
                    subtitle = "تصفح الأسئلة الوزارية مع الحل والشرح",
                    tint = GoldDeep,
                    onClick = onOpenBank,
                )
                if (isAdmin) {
                    HorizontalDivider(color = SoftAlabaster, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileActionRow(
                        icon = Icons.Outlined.AdminPanelSettings,
                        label = "لوحة الإدارة",
                        subtitle = "إدارة المواد والاختبارات والأسئلة",
                        tint = RoyalNavyDeep,
                        onClick = onOpenAdmin,
                        testTag = "profile_admin_button",
                    )
                }
                HorizontalDivider(color = SoftAlabaster, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileActionRow(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    label = stringResource(R.string.sign_out),
                    subtitle = "الخروج الآمن من الحساب الحالي",
                    tint = ErrorCrimson,
                    onClick = onSignOut,
                    testTag = "profile_sign_out_button",
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ProfileStatCell(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = GoldHighlight,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedTextOnNavy,
        )
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    label: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    val mod = if (testTag != null) Modifier.testTag(testTag) else Modifier
    Row(
        modifier = mod
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = NavyInk,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SlateMuted,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronLeft,
            contentDescription = null,
            tint = SlateMuted,
        )
    }
}
