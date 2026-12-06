package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.BetterAlternative
import com.example.domain.model.ClaimVerdict
import com.example.domain.model.MatchStatus
import com.example.domain.model.RiskTier
import com.example.domain.model.ScoredProduct
import com.example.ui.components.ScoreShieldIllustration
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
fun ProductScoreScreen(
    product: ScoredProduct?,
    alternatives: List<BetterAlternative>,
    onBack: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenProduct: (Long) -> Unit,
    onLogToday: (ScoredProduct) -> Unit,
    onOpenTia: (ScoredProduct) -> Unit,
    modifier: Modifier = Modifier
) {
    if (product == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SageCanvas),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Loading product analysis...",
                style = MaterialTheme.typography.titleMedium,
                color = Obsidian
            )
        }
        return
    }

    var selectedTab by remember(product.id) { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Ingredients", "Claim Check", "Swaps")

    val matchAccent = when (product.matchMeter.status) {
        MatchStatus.GREEN -> BrandLime
        MatchStatus.YELLOW -> WarmAmber
        MatchStatus.RED -> CoralRed
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SageCanvas)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
        ) {
            // Top Nav Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Obsidian)
                        .clickable { onBack() }
                        .testTag("product_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }

                Text(
                    text = stringResource(R.string.product_score_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Obsidian
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BrandLime)
                        .clickable { onOpenTia(product) }
                        .testTag("product_tia_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Ask TIA about this product",
                        tint = Obsidian
                    )
                }
            }

            // 4 Filter Pills (Overview / Ingredients / Claim Check / Swaps)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val isSelected = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 42.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) BrandLime else SageFraming)
                            .clickable { selectedTab = idx }
                            .padding(horizontal = 4.dp)
                            .testTag("product_tab_${label.lowercase().replace(" ", "_")}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = Obsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Main Scrollable Body
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dark Hero Score Card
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
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VegNonVegDotBadge(mark = product.data.vegNonVegMark, size = 16.dp)
                                    Text(
                                        text = product.data.brandName.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrandLime,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = product.data.productName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(matchAccent.copy(alpha = 0.2f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = product.matchMeter.headline,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = matchAccent
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                val metaLine = buildString {
                                    append(product.data.netWeightOrVolume)
                                    product.data.fssaiLicenseNumber?.let { append(" • FSSAI $it") }
                                }
                                Text(
                                    text = metaLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftOnDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                // Pagination indicator dots reflecting active tab
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    repeat(tabs.size) { dotIdx ->
                                        Box(
                                            modifier = Modifier
                                                .size(
                                                    width = if (dotIdx == selectedTab) 18.dp else 6.dp,
                                                    height = 6.dp
                                                )
                                                .clip(CircleShape)
                                                .background(if (dotIdx == selectedTab) BrandLime else SoftOnDark.copy(alpha = 0.35f))
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BrandLime)
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "${product.objectiveScore} / 100",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Obsidian
                                    )
                                }
                                ScoreShieldIllustration(
                                    accentColor = matchAccent,
                                    modifier = Modifier.size(64.dp)
                                )
                            }
                        }
                    }
                }

                // Dynamic Tab Content
                when (selectedTab) {
                    0 -> {
                        // MatchMeter Personalized Reasons
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(PureWhite)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Personalized MatchMeter (${product.matchMeter.status.label})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Obsidian
                                )
                                product.matchMeter.reasons.forEach { reason ->
                                    Row(verticalAlignment = Alignment.Top) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 6.dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(matchAccent)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = reason,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedCharcoal
                                        )
                                    }
                                }
                            }
                        }

                        // Nutrition Facts Compact Bento Strip
                        item {
                            val n = product.data.nutritionPer100g
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(SageFraming)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Nutrition per 100g (Serving ${product.data.servingSizeG.roundToInt()}g)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Obsidian
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NutrientPill("Calories", "${n.caloriesKcal.roundToInt()}", Modifier.weight(1f))
                                    NutrientPill("Protein", "${n.proteinG}g", Modifier.weight(1f))
                                    NutrientPill("Fibre", "${n.fiberG}g", Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NutrientPill("Add Sugar", "${n.addedSugarG}g", Modifier.weight(1f), highlightBad = n.addedSugarG > 5.0)
                                    NutrientPill("Sat Fat", "${n.saturatedFatG}g", Modifier.weight(1f), highlightBad = n.saturatedFatG > 5.0)
                                    NutrientPill("Sodium", "${n.sodiumMg.roundToInt()}mg", Modifier.weight(1f), highlightBad = n.sodiumMg > 400.0)
                                }
                            }
                        }

                        // Alternating stacked highlight rows
                        itemsIndexed(product.summaryHighlights) { idx, hl ->
                            AlternatingBadgeRow(
                                badge = hl.badge,
                                title = hl.title,
                                detail = hl.detail,
                                badgeBg = riskBadgeBg(hl.riskTier),
                                badgeFg = riskBadgeFg(hl.riskTier),
                                rowIndex = idx
                            )
                        }

                        if (product.data.allergenWarnings.isNotEmpty()) {
                            item {
                                AlternatingBadgeRow(
                                    badge = "ALLERGEN",
                                    title = "Allergen Advisory",
                                    detail = product.data.allergenWarnings.joinToString("; "),
                                    badgeBg = WarmAmber,
                                    badgeFg = Obsidian,
                                    rowIndex = product.summaryHighlights.size
                                )
                            }
                        }
                    }

                    1 -> {
                        if (product.ingredientAnalyses.isEmpty()) {
                            item {
                                AlternatingBadgeRow(
                                    badge = "INFO",
                                    title = "No Ingredients Listed",
                                    detail = "Scan the back ingredients panel with Photo Label mode for complete additive decoding.",
                                    badgeBg = Obsidian,
                                    badgeFg = PureWhite,
                                    rowIndex = 0
                                )
                            }
                        } else {
                            itemsIndexed(product.ingredientAnalyses) { idx, ing ->
                                AlternatingBadgeRow(
                                    badge = ing.badge,
                                    title = ing.rawText,
                                    detail = ing.explanation,
                                    badgeBg = riskBadgeBg(ing.riskTier),
                                    badgeFg = riskBadgeFg(ing.riskTier),
                                    rowIndex = idx
                                )
                            }
                        }
                    }

                    2 -> {
                        if (product.claimChecks.isEmpty()) {
                            item {
                                AlternatingBadgeRow(
                                    badge = "CLEAN PACK",
                                    title = "No Front Cover Claims Detected",
                                    detail = "This product did not make special front-of-pack marketing claims to fact-check.",
                                    badgeBg = BrandLime,
                                    badgeFg = Obsidian,
                                    rowIndex = 0
                                )
                            }
                        } else {
                            itemsIndexed(product.claimChecks) { idx, check ->
                                val (bg, fg) = when (check.verdict) {
                                    ClaimVerdict.VERIFIED -> BrandLime to Obsidian
                                    ClaimVerdict.MISLEADING -> WarmAmber to Obsidian
                                    ClaimVerdict.BUSTED -> CoralRed to PureWhite
                                }
                                AlternatingBadgeRow(
                                    badge = check.badge,
                                    title = "\"${check.claim}\"",
                                    detail = check.explanation,
                                    badgeBg = bg,
                                    badgeFg = fg,
                                    rowIndex = idx
                                )
                            }
                        }
                    }

                    3 -> {
                        if (alternatives.isEmpty()) {
                            item {
                                AlternatingBadgeRow(
                                    badge = "TOP PICK",
                                    title = "Already a Category Leader",
                                    detail = "This product is among the highest-scoring items in ${product.data.category.label}.",
                                    badgeBg = BrandLime,
                                    badgeFg = Obsidian,
                                    rowIndex = 0
                                )
                            }
                        } else {
                            itemsIndexed(alternatives) { idx, alt ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(if (idx % 2 == 0) BrandLime else Obsidian)
                                        .clickable { onOpenProduct(alt.product.id) }
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "BETTER ALTERNATIVE • +${alt.scoreDelta} PTS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (idx % 2 == 0) Obsidian else BrandLime
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = alt.product.data.productName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (idx % 2 == 0) Obsidian else PureWhite
                                        )
                                        Text(
                                            text = alt.reason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (idx % 2 == 0) Obsidian.copy(alpha = 0.78f) else SoftOnDark
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${alt.product.objectiveScore}/100",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = if (idx % 2 == 0) Obsidian else BrandLime
                                        )
                                        Text(
                                            text = "${alt.cleanerPercent}% cleaner",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (idx % 2 == 0) Obsidian else PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Sticky Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SageCanvas)
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(CircleShape)
                        .background(BrandLime)
                        .clickable { onLogToday(product) }
                        .testTag("product_log_today_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Log to today's intake",
                            tint = Obsidian,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Log Today",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Obsidian
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .height(56.dp)
                        .clip(CircleShape)
                        .background(Obsidian)
                        .clickable { onOpenScanner() }
                        .testTag("product_scan_another_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Scan another package",
                            tint = BrandLime,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Scan Another",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NutrientPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlightBad: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (highlightBad) Obsidian else PureWhite)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = if (highlightBad) CoralRed else Obsidian
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlightBad) SoftOnDark else MutedCharcoal
        )
    }
}

@Composable
private fun AlternatingBadgeRow(
    badge: String,
    title: String,
    detail: String,
    badgeBg: Color,
    badgeFg: Color,
    rowIndex: Int
) {
    val rowBg = if (rowIndex % 2 == 0) PureWhite else SageFraming
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(rowBg)
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(badgeBg)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = badgeFg
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Obsidian
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MutedCharcoal
            )
        }
    }
}

private fun riskBadgeBg(tier: RiskTier): Color = when (tier) {
    RiskTier.SAFE -> BrandLime
    RiskTier.MODERATE -> WarmAmber
    RiskTier.AVOID -> Obsidian
}

private fun riskBadgeFg(tier: RiskTier): Color = when (tier) {
    RiskTier.SAFE -> Obsidian
    RiskTier.MODERATE -> Obsidian
    RiskTier.AVOID -> CoralRed
}
