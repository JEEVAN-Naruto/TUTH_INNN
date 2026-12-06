package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.VegNonVegMark
import com.example.ui.theme.BrandLime
import com.example.ui.theme.CoralRed
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageFraming
import com.example.ui.theme.WarmAmber

/**
 * Screen 1 — Stacked flat geometric semi-circles & play-wedge motif in #1E1F1D, #A3C653, and #FFFFFF.
 */
@Composable
fun OnboardingGeometricHero(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.semantics { contentDescription = "TruthIn geometric nutrition art" }
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        // Soft sage circular halo behind the stack
        drawCircle(
            color = SageFraming,
            radius = minOf(w, h) * 0.45f,
            center = Offset(cx, h * 0.50f)
        )

        // Top stacked dark semi-circle dome
        val topW = w * 0.62f
        val topH = h * 0.34f
        drawArc(
            color = Obsidian,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - topW / 2f, h * 0.14f),
            size = Size(topW, topH)
        )

        // Middle white horizontal capsule bar with dark dot accents
        val pillW = w * 0.66f
        val pillH = h * 0.16f
        val pillTop = h * 0.34f
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(cx - pillW / 2f, pillTop),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(pillH / 2f, pillH / 2f)
        )
        drawCircle(
            color = BrandLime,
            radius = pillH * 0.28f,
            center = Offset(cx - pillW * 0.30f, pillTop + pillH * 0.5f)
        )
        drawRoundRect(
            color = Obsidian,
            topLeft = Offset(cx - pillW * 0.14f, pillTop + pillH * 0.34f),
            size = Size(pillW * 0.42f, pillH * 0.32f),
            cornerRadius = CornerRadius(pillH * 0.16f, pillH * 0.16f)
        )

        // Lower-left brand lime semi-circle bowl
        val limeW = w * 0.54f
        val limeH = h * 0.36f
        drawArc(
            color = BrandLime,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - limeW * 0.58f, h * 0.44f),
            size = Size(limeW, limeH)
        )

        // Right-side bold play-wedge triangle in Obsidian
        val wedgePath = Path().apply {
            moveTo(cx + w * 0.04f, h * 0.52f)
            lineTo(cx + w * 0.34f, h * 0.67f)
            lineTo(cx + w * 0.04f, h * 0.82f)
            close()
        }
        drawPath(path = wedgePath, color = Obsidian)

        // Crisp white checkmark cutout inside the lime dome
        val checkPath = Path().apply {
            moveTo(cx - w * 0.19f, h * 0.65f)
            lineTo(cx - w * 0.11f, h * 0.72f)
            lineTo(cx - w * 0.01f, h * 0.59f)
        }
        drawPath(
            path = checkPath,
            color = PureWhite,
            style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
        )

        // Floating geometric dots
        drawCircle(color = BrandLime, radius = w * 0.045f, center = Offset(w * 0.82f, h * 0.24f))
        drawCircle(color = PureWhite, radius = w * 0.035f, center = Offset(w * 0.18f, h * 0.27f))
        drawCircle(color = WarmAmber, radius = w * 0.03f, center = Offset(w * 0.22f, h * 0.80f))
    }
}

/**
 * Screen 2 Left Bento Card — Flat vector camera/package label scan graphic.
 */
@Composable
fun ScanPackageIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.07f, cap = StrokeCap.Round)

        // Package outline box
        drawRoundRect(
            color = Obsidian,
            topLeft = Offset(w * 0.22f, h * 0.18f),
            size = Size(w * 0.56f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )

        // White label strip inside package
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(w * 0.32f, h * 0.30f),
            size = Size(w * 0.36f, h * 0.22f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Barcode stripes
        val barTop = h * 0.58f
        val barH = h * 0.14f
        listOf(0.34f, 0.42f, 0.48f, 0.56f, 0.63f).forEachIndexed { i, xFrac ->
            drawLine(
                color = if (i % 2 == 0) PureWhite else BrandLime,
                start = Offset(w * xFrac, barTop),
                end = Offset(w * xFrac, barTop + barH),
                strokeWidth = if (i == 2) w * 0.045f else w * 0.025f,
                cap = StrokeCap.Round
            )
        }

        // Corner viewfinder brackets
        val m = w * 0.08f
        val len = w * 0.16f
        // Top-left
        drawLine(PureWhite, Offset(m, m + len), Offset(m, m), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(PureWhite, Offset(m, m), Offset(m + len, m), strokeWidth = stroke.width, cap = StrokeCap.Round)
        // Bottom-right
        drawLine(PureWhite, Offset(w - m - len, h - m), Offset(w - m, h - m), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(PureWhite, Offset(w - m, h - m - len), Offset(w - m, h - m), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

/**
 * Screen 2 Right Bento Card — Flat coral/amber flame vector graphic.
 */
@Composable
fun StreakFlameIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val outerFlame = Path().apply {
            moveTo(w * 0.52f, h * 0.06f)
            cubicTo(w * 0.86f, h * 0.34f, w * 0.94f, h * 0.68f, w * 0.72f, h * 0.88f)
            cubicTo(w * 0.56f, h * 0.98f, w * 0.24f, h * 0.94f, w * 0.16f, h * 0.70f)
            cubicTo(w * 0.09f, h * 0.50f, w * 0.28f, h * 0.38f, w * 0.32f, h * 0.24f)
            cubicTo(w * 0.36f, h * 0.34f, w * 0.44f, h * 0.20f, w * 0.52f, h * 0.06f)
            close()
        }
        drawPath(outerFlame, color = CoralRed)

        val innerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.38f)
            cubicTo(w * 0.72f, h * 0.54f, w * 0.74f, h * 0.78f, w * 0.54f, h * 0.88f)
            cubicTo(w * 0.36f, h * 0.92f, w * 0.28f, h * 0.74f, w * 0.34f, h * 0.58f)
            cubicTo(w * 0.38f, h * 0.48f, w * 0.46f, h * 0.46f, w * 0.50f, h * 0.38f)
            close()
        }
        drawPath(innerFlame, color = WarmAmber)

        drawCircle(
            color = PureWhite,
            radius = w * 0.09f,
            center = Offset(w * 0.50f, h * 0.74f)
        )
    }
}

/**
 * Screen 3 Hero Card — Flat geometric shield/trophy graphic.
 */
@Composable
fun ScoreShieldIllustration(
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawCircle(
            color = ObsidianElevated,
            radius = minOf(w, h) * 0.48f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.80f, h * 0.26f)
            lineTo(w * 0.76f, h * 0.60f)
            quadraticTo(w * 0.68f, h * 0.80f, w * 0.50f, h * 0.88f)
            quadraticTo(w * 0.32f, h * 0.80f, w * 0.24f, h * 0.60f)
            lineTo(w * 0.20f, h * 0.26f)
            close()
        }
        drawPath(shield, color = accentColor)

        val check = Path().apply {
            moveTo(w * 0.36f, h * 0.50f)
            lineTo(w * 0.47f, h * 0.62f)
            lineTo(w * 0.66f, h * 0.40f)
        }
        drawPath(
            path = check,
            color = Obsidian,
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Authentic Indian FSSAI Veg (Green dot in square) / Non-Veg (Brown dot in square) mark.
 */
@Composable
fun VegNonVegDotBadge(
    mark: VegNonVegMark,
    size: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    val dotColor = when (mark) {
        VegNonVegMark.GREEN_DOT_VEG -> Color(0xFF2E8B57)
        VegNonVegMark.BROWN_DOT_NON_VEG -> Color(0xFF8B4513)
        VegNonVegMark.UNKNOWN -> Color(0xFF8D9288)
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(4.dp))
            .background(PureWhite)
            .border(1.5.dp, dotColor, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.46f)
                .clip(CircleShape)
                .background(dotColor)
        )
    }
}

/**
 * Reusable high-contrast segmented pill switcher matching the reference UI kit.
 */
@Composable
fun SegmentedPillToggle(
    leftLabel: String,
    rightLabel: String,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    leftTestTag: String = "segment_left",
    rightTestTag: String = "segment_right"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(SageFraming)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(leftLabel to leftTestTag, rightLabel to rightTestTag).forEachIndexed { idx, (label, tag) ->
            val selected = selectedIndex == idx
            val bg by animateColorAsState(
                targetValue = if (selected) Obsidian else Color.Transparent,
                label = "segment_bg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) PureWhite else Obsidian,
                label = "segment_fg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable { onSelect(idx) }
                    .testTag(tag),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = fg
                )
            }
        }
    }
}
