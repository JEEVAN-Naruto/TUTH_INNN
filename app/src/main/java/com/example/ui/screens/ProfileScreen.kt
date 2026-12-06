package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NoFood
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.HealthCondition
import com.example.domain.model.UserHealthProfile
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserHealthProfile,
    safeCount: Int,
    moderateCount: Int,
    avoidCount: Int,
    onToggleNoAddedSugar: () -> Unit,
    onToggleVegOnly: () -> Unit,
    onToggleLowSodium: () -> Unit,
    onToggleGlutenFree: () -> Unit,
    onToggleDairyFree: () -> Unit,
    onToggleKidsSafe: () -> Unit,
    onToggleCondition: (HealthCondition) -> Unit,
    onAddBlacklisted: (String) -> Unit,
    onRemoveBlacklisted: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddBlacklistDialog by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = stringResource(R.string.profile_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Obsidian
                    )
                    Text(
                        text = "Personalize your MatchMeter flags & ingredient blacklist",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedCharcoal
                    )
                }
            }

            // 1. Dark Top Summary Card — 3 Vertical Rounded Rectangles (Safe / Moderate / Avoid)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(Obsidian)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Catalog MatchMeter Summary",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileSummaryColumn(
                            count = safeCount,
                            label = "Safe",
                            accentColor = BrandLime,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileSummaryColumn(
                            count = moderateCount,
                            label = "Moderate",
                            accentColor = WarmAmber,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileSummaryColumn(
                            count = avoidCount,
                            label = "Avoid",
                            accentColor = CoralRed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. 3x2 Bento Grid of Health & Diet Toggles
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Dietary Rules (Tap to Toggle)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Obsidian
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileToggleTile(
                            label = "No Added\nSugar",
                            icon = Icons.Rounded.NoFood,
                            active = profile.noAddedSugar,
                            onClick = onToggleNoAddedSugar,
                            modifier = Modifier.weight(1f),
                            testTag = "toggle_no_added_sugar"
                        )
                        ProfileToggleTile(
                            label = "100%\nVeg",
                            icon = Icons.Rounded.Eco,
                            active = profile.vegOnly,
                            onClick = onToggleVegOnly,
                            modifier = Modifier.weight(1f),
                            testTag = "toggle_veg_only"
                        )
                        ProfileToggleTile(
                            label = "Low\nSodium",
                            icon = Icons.Rounded.WaterDrop,
                            active = profile.lowSodium,
                            onClick = onToggleLowSodium,
                            modifier = Modifier.weight(1f),
                            testTag = "toggle_low_sodium"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileToggleTile(
                            label = "Gluten\nFree",
                            icon = Icons.Rounded.Grain,
                            active = profile.glutenFree,
                            onClick = onToggleGlutenFree,
                            modifier = Modifier.weight(1f),
                            testTag = "toggle_gluten_free"
                        )
                        ProfileToggleTile(
                            label = "Dairy\nFree",
                            icon = Icons.Rounded.LocalDrink,
                            active = profile.dairyFree,
                            onClick = onToggleDairyFree,
                            modifier = Modifier.weight(1f),
                            testTag = "toggle_dairy_free"
                        )
                        ProfileToggleTile(
                            label = "Kids\nSafe",
                            icon = Icons.Rounded.ChildCare,
                            active = profile.kidsSafe,
                            onClick = onToggleKidsSafe,
                            modifier = Modifier.weight(1f),
                            testTag = "toggle_kids_safe"
                        )
                    }
                }
            }

            // 3. Health Conditions Selector
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(PureWhite)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Health Goals & Conditions",
                        style = MaterialTheme.typography.titleMedium,
                        color = Obsidian
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HealthCondition.entries.forEach { cond ->
                            val selected = cond in profile.conditions
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) BrandLime else SageFraming)
                                    .clickable { onToggleCondition(cond) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("condition_${cond.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cond.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Obsidian
                                )
                            }
                        }
                    }
                }
            }

            // 4. Custom Blacklisted Ingredients
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(PureWhite)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Blacklisted Ingredients (${profile.blacklistedIngredients.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Obsidian
                    )
                    if (profile.blacklistedIngredients.isEmpty()) {
                        Text(
                            text = "No blacklisted ingredients yet. Tap the lime + button below to flag any ingredient or INS number.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedCharcoal
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            profile.blacklistedIngredients.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .clip(CircleShape)
                                        .background(Obsidian)
                                        .clickable { onRemoveBlacklisted(item) }
                                        .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PureWhite
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove $item",
                                        tint = CoralRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Full-width Lime Pill CTA (+) matching Screen 6 reference
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(CircleShape)
                            .background(BrandLime)
                            .clickable { showAddBlacklistDialog = true }
                            .testTag("profile_add_blacklist_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.profile_add_blacklist),
                                tint = Obsidian,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.profile_add_blacklist),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Obsidian
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddBlacklistDialog) {
        AddBlacklistDialog(
            onDismiss = { showAddBlacklistDialog = false },
            onAdd = { value ->
                onAddBlacklisted(value)
                showAddBlacklistDialog = false
            }
        )
    }
}

@Composable
private fun ProfileSummaryColumn(
    count: Int,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianElevated)
            .padding(vertical = 16.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 32.sp),
            color = PureWhite
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = SoftOnDark
        )
    }
}

@Composable
private fun ProfileToggleTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    val bg by animateColorAsState(if (active) PureWhite else Obsidian, label = "tile_bg")
    val iconCircleBg by animateColorAsState(if (active) BrandLime else ObsidianElevated, label = "tile_circle")
    val iconTint by animateColorAsState(if (active) Obsidian else SoftOnDark, label = "tile_icon")
    val textColor by animateColorAsState(if (active) Obsidian else PureWhite, label = "tile_text")

    Column(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(12.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconCircleBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label.replace("\n", " "),
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = textColor
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddBlacklistDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    val suggestions = listOf("INS 211", "TBHQ", "Maida", "Liquid Glucose", "Invert Syrup", "INS 102")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SageCanvas,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Blacklist an Ingredient",
                style = MaterialTheme.typography.titleLarge,
                color = Obsidian
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Any product containing this ingredient or INS number will immediately be flagged RED on MatchMeter.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedCharcoal
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("e.g. Palm Oil, INS 621, Aspartame") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blacklist_input_field")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    suggestions.forEach { s ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SageFraming)
                                .clickable { text = s }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "+ $s",
                                style = MaterialTheme.typography.labelSmall,
                                color = Obsidian
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(CircleShape)
                    .background(Obsidian)
                    .clickable(enabled = text.isNotBlank()) { onAdd(text.trim()) }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("blacklist_confirm_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Add Rule",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandLime
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedCharcoal)
            }
        }
    )
}
