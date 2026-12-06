package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BetterAlternative
import com.example.domain.model.CategoryBreakdown
import com.example.domain.model.FoodCategory
import com.example.domain.model.MatchStatus
import com.example.domain.model.ScoredProduct
import com.example.ui.components.SegmentedPillToggle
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
fun CategoriesScreen(
    breakdowns: List<CategoryBreakdown>,
    products: List<ScoredProduct>,
    topAlternatives: List<BetterAlternative>,
    onOpenProduct: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = Categories, 1 = Compare
    var selectedCategory by remember { mutableStateOf<FoodCategory?>(null) }
    var leftProductId by remember(products) { mutableStateOf(products.firstOrNull()?.id) }
    var rightProductId by remember(products) { mutableStateOf(products.getOrNull(1)?.id ?: products.firstOrNull()?.id) }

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
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Categories & Swaps",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Obsidian
                    )
                    SegmentedPillToggle(
                        leftLabel = stringResource(R.string.categories_tab),
                        rightLabel = stringResource(R.string.compare_tab),
                        selectedIndex = tabIndex,
                        onSelect = { tabIndex = it },
                        leftTestTag = "categories_tab_button",
                        rightTestTag = "compare_tab_button"
                    )
                }
            }

            if (tabIndex == 0) {
                // Horizontal Split-Tone Bar Chart List
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(PureWhite)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Healthy vs Ultra-Processed",
                                style = MaterialTheme.typography.titleMedium,
                                color = Obsidian
                            )
                            Text(
                                text = "Tap row to filter",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedCharcoal
                            )
                        }

                        breakdowns.forEach { row ->
                            val isSelected = selectedCategory == row.category
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) SageFraming else PureWhite)
                                    .clickable {
                                        selectedCategory = if (isSelected) null else row.category
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("category_row_${row.category.name.lowercase()}"),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(if (row.healthyRatio >= 0.5f) BrandLime else Obsidian),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = row.category.label,
                                                tint = if (row.healthyRatio >= 0.5f) Obsidian else BrandLime,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = row.category.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Obsidian
                                        )
                                    }
                                    Text(
                                        text = "${(row.healthyRatio * 100).roundToInt()}% clean • avg ${row.averageScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedCharcoal
                                    )
                                }

                                // Split-tone bar: Brand Lime healthy vs Obsidian ultra-processed
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(14.dp)
                                        .clip(CircleShape)
                                        .background(Obsidian)
                                ) {
                                    val healthyFraction = row.healthyRatio.coerceIn(0.08f, 0.96f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(healthyFraction)
                                            .height(14.dp)
                                            .clip(CircleShape)
                                            .background(BrandLime)
                                    )
                                }
                            }
                        }
                    }
                }

                // Filtered category product list (if a category is tapped)
                val filteredProducts = selectedCategory?.let { cat ->
                    products.filter { it.data.category == cat }
                }.orEmpty()

                if (selectedCategory != null) {
                    item {
                        Text(
                            text = "${selectedCategory!!.label} (${filteredProducts.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = Obsidian
                        )
                    }
                    items(filteredProducts, key = { it.id }) { p ->
                        RecentProductRow(product = p, onClick = { onOpenProduct(p.id) })
                    }
                }

                // Bottom Overlapping Stacked Folder Cards — Better Rated Alternatives
                if (topAlternatives.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Better Rated Alternatives",
                                style = MaterialTheme.typography.titleLarge,
                                color = Obsidian
                            )
                            StackedAlternativeFolders(
                                alternatives = topAlternatives.take(2),
                                onOpenProduct = onOpenProduct
                            )
                        }
                    }
                }
            } else {
                // COMPARE TAB — Side-by-side Nutrient & Additive Comparison
                val left = products.firstOrNull { it.id == leftProductId } ?: products.firstOrNull()
                val right = products.firstOrNull { it.id == rightProductId } ?: products.getOrNull(1) ?: left

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(PureWhite)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Select Product A",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedCharcoal
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            products.forEach { p ->
                                val active = p.id == left?.id
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .clip(CircleShape)
                                        .background(if (active) Obsidian else SageFraming)
                                        .clickable { leftProductId = p.id }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = p.data.productName.take(22),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) BrandLime else Obsidian
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Select Product B",
                            style = MaterialTheme.typography.labelLarge,
                            color = MutedCharcoal
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            products.forEach { p ->
                                val active = p.id == right?.id
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .clip(CircleShape)
                                        .background(if (active) BrandLime else SageFraming)
                                        .clickable { rightProductId = p.id }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = p.data.productName.take(22),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Obsidian
                                    )
                                }
                            }
                        }
                    }
                }

                if (left != null && right != null) {
                    item {
                        CompareProductsBoard(
                            left = left,
                            right = right,
                            onOpenProduct = onOpenProduct
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StackedAlternativeFolders(
    alternatives: List<BetterAlternative>,
    onOpenProduct: (Long) -> Unit
) {
    val first = alternatives.getOrNull(0) ?: return
    val second = alternatives.getOrNull(1)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Back Lime Folder Card
        FolderCard(
            alternative = first,
            isDark = false,
            tabAlignedEnd = false,
            onClick = { onOpenProduct(first.product.id) }
        )

        // Front Overlapping Obsidian Folder Card
        if (second != null) {
            Box(modifier = Modifier.offset(y = (-24).dp)) {
                FolderCard(
                    alternative = second,
                    isDark = true,
                    tabAlignedEnd = true,
                    onClick = { onOpenProduct(second.product.id) }
                )
            }
        }
    }
}

@Composable
private fun FolderCard(
    alternative: BetterAlternative,
    isDark: Boolean,
    tabAlignedEnd: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isDark) Obsidian else BrandLime
    val primaryText = if (isDark) PureWhite else Obsidian
    val secondaryText = if (isDark) SoftOnDark else Obsidian.copy(alpha = 0.78f)
    val accentPillBg = if (isDark) BrandLime else Obsidian
    val accentPillFg = if (isDark) Obsidian else PureWhite

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("alternative_folder_${alternative.product.id}")
    ) {
        // Top folder tab
        Box(
            modifier = Modifier
                .align(if (tabAlignedEnd) Alignment.End else Alignment.Start)
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(bg)
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = "BETTER ALTERNATIVE",
                style = MaterialTheme.typography.labelSmall,
                color = if (isDark) BrandLime else Obsidian
            )
        }

        // Main folder body
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(bg)
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accentPillBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Score: ${alternative.product.objectiveScore}/100",
                        style = MaterialTheme.typography.labelMedium,
                        color = accentPillFg
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = alternative.product.data.productName,
                    style = MaterialTheme.typography.titleLarge,
                    color = primaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = alternative.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryText
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${alternative.cleanerPercent}%",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp),
                    color = if (isDark) BrandLime else Obsidian
                )
                Text(
                    text = "cleaner",
                    style = MaterialTheme.typography.labelMedium,
                    color = secondaryText
                )
            }
        }
    }
}

@Composable
private fun CompareProductsBoard(
    left: ScoredProduct,
    right: ScoredProduct,
    onOpenProduct: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Obsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompareHeaderPill(left, Modifier.weight(1f)) { onOpenProduct(left.id) }
            Icon(
                imageVector = Icons.Rounded.SwapHoriz,
                contentDescription = "Versus",
                tint = BrandLime
            )
            CompareHeaderPill(right, Modifier.weight(1f)) { onOpenProduct(right.id) }
        }

        val ln = left.data.nutritionPer100g
        val rn = right.data.nutritionPer100g
        val rows = listOf(
            Triple("TruthIn Score", "${left.objectiveScore}/100", "${right.objectiveScore}/100"),
            Triple("MatchMeter", left.matchMeter.status.name, right.matchMeter.status.name),
            Triple("Added Sugar", "${ln.addedSugarG}g", "${rn.addedSugarG}g"),
            Triple("Sodium", "${ln.sodiumMg.roundToInt()}mg", "${rn.sodiumMg.roundToInt()}mg"),
            Triple("Protein", "${ln.proteinG}g", "${rn.proteinG}g"),
            Triple("Fibre", "${ln.fiberG}g", "${rn.fiberG}g"),
            Triple("Sat Fat", "${ln.saturatedFatG}g", "${rn.saturatedFatG}g"),
            Triple("NOVA Tier", "NOVA ${left.novaGroup}", "NOVA ${right.novaGroup}")
        )

        rows.forEach { (metric, lv, rv) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianElevated)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = lv,
                    style = MaterialTheme.typography.titleSmall,
                    color = BrandLime,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = metric,
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftOnDark,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = rv,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
    }
}

@Composable
private fun CompareHeaderPill(
    product: ScoredProduct,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = when (product.matchMeter.status) {
        MatchStatus.GREEN -> BrandLime
        MatchStatus.YELLOW -> WarmAmber
        MatchStatus.RED -> CoralRed
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianElevated)
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "${product.objectiveScore}/100",
            style = MaterialTheme.typography.titleLarge,
            color = accent
        )
        Text(
            text = product.data.productName,
            style = MaterialTheme.typography.labelMedium,
            color = PureWhite,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
