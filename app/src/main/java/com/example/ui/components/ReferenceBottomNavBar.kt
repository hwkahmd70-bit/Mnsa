package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AppTab
import com.example.ui.theme.CosmicBlack
import com.example.ui.theme.DarkGlassElevated
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedTextOnNavy
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBottomBarBrush
import com.example.ui.theme.RoyalPurplePrimary

private data class ReferenceNavTab(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val referenceBottomTabs = listOf(
    ReferenceNavTab(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    ReferenceNavTab(AppTab.LIBRARY, R.string.nav_library, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    ReferenceNavTab(AppTab.STUDY_ROOMS, R.string.nav_study_rooms, Icons.Rounded.Timer, Icons.Outlined.Timer),
    ReferenceNavTab(AppTab.CHALLENGES, R.string.nav_challenges, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
)

private fun mappedBottomTab(activeTab: AppTab): AppTab? = when (activeTab) {
    AppTab.HOME -> AppTab.HOME
    AppTab.LIBRARY, AppTab.SUBJECTS, AppTab.SUBJECT_DETAIL, AppTab.EXAMS, AppTab.BANK -> AppTab.LIBRARY
    AppTab.STUDY_ROOMS -> AppTab.STUDY_ROOMS
    AppTab.CHALLENGES, AppTab.STATS -> AppTab.CHALLENGES
    AppTab.PROFILE, AppTab.ADMIN, AppTab.STUDENT_AI_TUTOR, AppTab.OWNER_AI_ROOM -> null
}

/**
 * Dark royal purple & metallic gold 4-tab bottom bar matching the reference Home screen:
 * - Luminous golden top glow edge
 * - Deep royal purple gradient background with subtle vertical dividers
 * - Active tab wrapped inside a glowing purple-gold rounded pill
 */
@Composable
fun ReferenceBottomNavBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedRootTab = mappedBottomTab(activeTab)
    val barShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(18.dp, barShape, spotColor = CosmicBlack)
            .clip(barShape)
            .background(RoyalBottomBarBrush)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            GoldPrimary.copy(alpha = 0.2f),
                            GoldLight.copy(alpha = 0.9f),
                            GoldHighlight,
                            GoldLight.copy(alpha = 0.9f),
                            GoldPrimary.copy(alpha = 0.2f),
                        )
                    )
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            referenceBottomTabs.forEachIndexed { idx, item ->
                val isSelected = selectedRootTab == item.tab
                val label = stringResource(item.labelRes)

                if (idx > 0) {
                    val prevSelected = selectedRootTab == referenceBottomTabs[idx - 1].tab
                    if (!isSelected && !prevSelected) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(30.dp)
                                .background(GoldHighlight.copy(alpha = 0.22f)),
                        )
                    } else {
                        Spacer(Modifier.width(4.dp))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(listOf(Color(0xFF4B0F96), DarkGlassElevated))
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .border(
                            width = if (isSelected) 1.3.dp else 0.dp,
                            brush = if (isSelected) {
                                Brush.horizontalGradient(listOf(GoldPrimary, GoldHighlight, RoyalPurplePrimary))
                            } else {
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            },
                            shape = RoundedCornerShape(18.dp),
                        )
                        .clickable { onSelectTab(item.tab) }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                        .testTag("nav_tab_${item.tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = label,
                            tint = if (isSelected) GoldHighlight else MutedTextOnNavy,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isSelected) PureWhite else MutedTextOnNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
