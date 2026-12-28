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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.components.RoyalSectionHeader
import com.example.ui.components.TrackSelectorRow
import com.example.ui.components.WhiteContentCard
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.DarkPurpleBorder
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LightLavenderBackgroundBrush
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PurpleInk
import com.example.ui.theme.RoyalHeaderBrush
import com.example.ui.theme.RoyalPurpleDeep
import com.example.ui.theme.SlateMuted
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
    onOpenLibrary: () -> Unit = {},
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
            .background(LightLavenderBackgroundBrush)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Curved Royal Purple Profile Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp), spotColor = RoyalPurpleDeep.copy(alpha = 0.4f))
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(RoyalHeaderBrush)
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(listOf(GoldPrimary.copy(alpha = 0.25f), GoldHighlight.copy(alpha = 0.85f), GoldPrimary.copy(alpha = 0.25f))),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                )
                .padding(horizontal = 20.dp, vertical = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ملفي الشخصي",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GoldHighlight,
                )

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .size(98.dp)
                        .shadow(14.dp, CircleShape, spotColor = GoldPrimary.copy(alpha = 0.55f))
                        .clip(CircleShape)
                        .background(RoyalPurpleDeep)
                        .border(2.5.dp, Brush.linearGradient(listOf(GoldHighlight, GoldPrimary, GoldHighlight)), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = shownName,
                        tint = GoldHighlight,
                        modifier = Modifier.size(54.dp),
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = shownName,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                )

                if (!email.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedTextOnNavy,
                    )
                }

                Spacer(Modifier.height(12.dp))

                GoldPillBadge(
                    text = selectedTrack.labelAr,
                    icon = Icons.Outlined.School,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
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
                RoyalSectionHeader(title = "الصف الدراسي المحفوظ", onDarkSurface = false)
                TrackSelectorRow(
                    selectedTrack = selectedTrack,
                    onSelectTrack = onSelectTrack,
                )
            }

            // Crisp White Actions Card matching Royal Purple & Gold reference
            WhiteContentCard(
                shape = RoundedCornerShape(24.dp),
                glowingPurpleBorder = true,
                contentPadding = PaddingValues(vertical = 6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileActionRow(
                        icon = Icons.Outlined.LibraryBooks,
                        label = "مكتبتي والمحفوظات",
                        subtitle = "الأسئلة المحفوظة والوحدات الدراسية",
                        tint = GoldHighlight,
                        onClick = onOpenLibrary,
                    )
                    HorizontalDivider(color = DarkPurpleBorder.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileActionRow(
                        icon = Icons.Outlined.Analytics,
                        label = "نتائجي وإحصائياتي",
                        subtitle = "تقرير الدقة وسجل الاختبارات",
                        tint = SubjectBlue,
                        onClick = onOpenStats,
                    )
                    HorizontalDivider(color = DarkPurpleBorder.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileActionRow(
                        icon = Icons.Outlined.MenuBook,
                        label = "بنك الأسئلة",
                        subtitle = "تصفح الأسئلة الوزارية مع الحل والشرح",
                        tint = GoldLight,
                        onClick = onOpenBank,
                    )
                    if (isAdmin) {
                        HorizontalDivider(color = DarkPurpleBorder.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileActionRow(
                            icon = Icons.Outlined.AdminPanelSettings,
                            label = "لوحة الإدارة",
                            subtitle = "إدارة المحتوى وغرفة المالك الذكية",
                            tint = GoldHighlight,
                            onClick = onOpenAdmin,
                            testTag = "profile_admin_button",
                        )
                    }
                    HorizontalDivider(color = DarkPurpleBorder.copy(alpha = 0.45f), modifier = Modifier.padding(horizontal = 16.dp))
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
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (tint == ErrorCrimson) ErrorCrimson.copy(alpha = 0.16f) else DarkGlassElevated),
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
                color = PurpleInk,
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
            tint = GoldHighlight,
        )
    }
}
