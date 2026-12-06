package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.DailyMacroSummary
import com.example.domain.model.DayCleanGoal
import com.example.domain.model.MatchStatus
import com.example.domain.model.ScoredProduct
import com.example.ui.components.ScanPackageIllustration
import com.example.ui.components.StreakFlameIllustration
import com.example.ui.components.VegNonVegDotBadge
import com.example.ui.theme.BrandLime
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MutedCharcoal
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageCanvas
import com.example.ui.theme.SageFraming
import com.example.ui.theme.SoftOnDark
import com.example.ui.theme.WarmAmber
import kotlin.math.roundToInt

@Composable
fun HomeDashboardScreen(
    userName: String,
    weeklyGoals: List<DayCleanGoal>,
    streakDays: Int,
    macroSummary: DailyMacroSummary,
    recentProducts: List<ScoredProduct>,
    onOpenScanner: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenProduct: (Long) -> Unit,
    onOpenTia: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDayLabel by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SageCanvas),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_user_avatar_1796559258638),
                            contentDescription = "User profile avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SageFraming)
                                .clickable { onOpenProfile() }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hi, $userName",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Obsidian
                            )
                            Text(
                                text = stringResource(R.string.home_welcome_back),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedCharcoal
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(CircleShape)
                                .background(SageFraming)
                                .clickable { onOpenTia() }
                                .padding(horizontal = 12.dp)
                                .testTag("home_tia_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Open TIA Nutrition Assistant",
                                    tint = Obsidian,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "TIA",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Obsidian
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(CircleShape)
                                .background(Obsidian)
                                .clickable { onOpenProfile() }
                                .padding(horizontal = 12.dp)
                                .testTag("home_profile_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Health Profile",
                                tint = BrandLime,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 2. Dark Hero Tracker Card — Weekly Clean Eating Goal
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Obsidian)
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.home_weekly_goal_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                            val cleanCount = weeklyGoals.count { it.isClean }
                            Text(
                                text = selectedDayLabel ?: "$cleanCount of 7 clean-label days achieved",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftOnDark
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BrandLime)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${(weeklyGoals.count { it.isClean } * 100 / 7)}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = Obsidian
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weeklyGoals.forEach { day ->
                            val isActiveBg = if (day.isToday) BrandLime else PureWhite
                            Column(
                                modifier = Modifier
                                    .width(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(isActiveBg)
                                    .clickable {
                                        selectedDayLabel = "${day.dayLabel}: ${
                                            if (day.isClean) "${day.loggedCount.coerceAtLeast(1)} clean scan logged"
                                            else "No clean scan logged yet"
                                        }"
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = day.dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Obsidian
                                )
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                day.isClean && day.isToday -> Obsidian
                                                day.isClean -> BrandLime
                                                else -> SageFraming
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (day.isClean) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "${day.dayLabel} completed",
                                            tint = if (day.isToday) BrandLime else Obsidian,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. 2-Column Bento Row (Lime Scan Label + Dark Healthy Streak)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left Lime Card — Scan Label
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(154.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(BrandLime)
                            .clickable { onOpenScanner() }
                            .padding(16.dp)
                            .testTag("home_scan_bento_card"),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Obsidian)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "AI + BARCODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                            ScanPackageIllustration(modifier = Modifier.size(56.dp))
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.home_scan_label),
                                style = MaterialTheme.typography.titleLarge,
                                color = Obsidian
                            )
                            Text(
                                text = "Front, Back & EAN",
                                style = MaterialTheme.typography.bodySmall,
                                color = Obsidian.copy(alpha = 0.78f)
                            )
                        }
                    }

                    // Right Dark Card — Healthy Streak
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(154.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Obsidian)
                            .clickable { onOpenCategories() }
                            .padding(16.dp)
                            .testTag("home_streak_bento_card"),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = streakDays.toString(),
                                style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                                color = PureWhite
                            )
                            StreakFlameIllustration(modifier = Modifier.size(58.dp))
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.home_healthy_streak),
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandLime
                            )
                            Text(
                                text = "Days clean choices",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftOnDark
                            )
                        }
                    }
                }
            }

            // 4. White Macro & Additive Balance Board
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(PureWhite)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.home_macro_board_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = Obsidian
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LegendDot(
                                    color = BrandLime,
                                    label = "${stringResource(R.string.home_legend_healthy)} (${macroSummary.healthyScanCount})"
                                )
                                LegendDot(
                                    color = Obsidian,
                                    label = "${stringResource(R.string.home_legend_avoid)} (${macroSummary.avoidScanCount})"
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SageFraming)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_today_badge),
                                style = MaterialTheme.typography.labelLarge,
                                color = Obsidian
                            )
                        }
                    }

                    MacroProgressRow(
                        label = "Sugar",
                        valueText = "${macroSummary.sugarG.roundToInt()}g / ${macroSummary.sugarLimitG.roundToInt()}g",
                        fraction = (macroSummary.sugarG / macroSummary.sugarLimitG).toFloat(),
                        isLimitMetric = true
                    )
                    MacroProgressRow(
                        label = "Sodium",
                        valueText = "${macroSummary.sodiumMg.roundToInt()}mg / ${macroSummary.sodiumLimitMg.roundToInt()}mg",
                        fraction = (macroSummary.sodiumMg / macroSummary.sodiumLimitMg).toFloat(),
                        isLimitMetric = true
                    )
                    MacroProgressRow(
                        label = "Protein",
                        valueText = "${macroSummary.proteinG.roundToInt()}g / ${macroSummary.proteinTargetG.roundToInt()}g",
                        fraction = (macroSummary.proteinG / macroSummary.proteinTargetG).toFloat(),
                        isLimitMetric = false
                    )
                    MacroProgressRow(
                        label = "Fibre",
                        valueText = "${macroSummary.fiberG.roundToInt()}g / ${macroSummary.fiberTargetG.roundToInt()}g",
                        fraction = (macroSummary.fiberG / macroSummary.fiberTargetG).toFloat(),
                        isLimitMetric = false
                    )
                }
            }

            // 5. Recent Scans & Catalog Highlights
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent & Featured Labels",
                        style = MaterialTheme.typography.titleLarge,
                        color = Obsidian
                    )
                    Text(
                        text = "Explore All",
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedCharcoal,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenCategories() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            items(recentProducts.take(5), key = { it.id }) { item ->
                RecentProductRow(
                    product = item,
                    onClick = { onOpenProduct(item.id) }
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MutedCharcoal
        )
    }
}

@Composable
private fun MacroProgressRow(
    label: String,
    valueText: String,
    fraction: Float,
    isLimitMetric: Boolean
) {
    val clamped = fraction.coerceIn(0.04f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(stiffness = 220f),
        label = "macro_bar"
    )
    val barColor = when {
        isLimitMetric && fraction > 0.85f -> CoralRed
        isLimitMetric && fraction > 0.55f -> Obsidian
        else -> BrandLime
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = Obsidian
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall,
                color = MutedCharcoal
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(SageFraming)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
fun RecentProductRow(
    product: ScoredProduct,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeBg = when (product.matchMeter.status) {
        MatchStatus.GREEN -> BrandLime
        MatchStatus.YELLOW -> WarmAmber
        MatchStatus.RED -> CoralRed
    }
    val badgeFg = if (product.matchMeter.status == MatchStatus.RED) PureWhite else Obsidian

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(PureWhite)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("product_card_${product.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Obsidian),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.objectiveScore.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = badgeBg
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegNonVegDotBadge(mark = product.data.vegNonVegMark, size = 14.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = product.data.brandName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.data.productName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Obsidian,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.matchMeter.headline,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeBg)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = product.matchMeter.status.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeFg
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "View product score",
                tint = ObsidianElevated,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
