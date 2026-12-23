package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AlmanacSansFont
import com.example.ui.theme.AlmanacTheme

/**
 * Architectural deep-emerald masthead bar shared across both screens.
 * Uses restrained small-caps wordmark, fine-line geometric monogram, and a
 * crisp 1.dp antique gold bottom rule.
 */
@Composable
fun EditorialMasthead(
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
) {
    val extended = AlmanacTheme.extended
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(extended.greenDark, primary),
                ),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(60.dp)
                .padding(horizontal = if (showBackButton) 8.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            if (showBackButton && onBackClick != null) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back),
                        tint = onPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            ArchMonogram(
                tint = extended.antiqueGold,
                innerTint = onPrimary,
                modifier = Modifier.size(26.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = stringResource(R.string.app_name).uppercase(),
                color = onPrimary,
                fontFamily = AlmanacSansFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                letterSpacing = 3.2.sp,
                modifier = Modifier.semantics { heading() },
            )
        }

        // Razor-thin antique gold rule anchoring the masthead edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            extended.antiqueGold.copy(alpha = 0.55f),
                            extended.antiqueGold,
                            extended.antiqueGold.copy(alpha = 0.45f),
                        ),
                    ),
                ),
        )
    }
}

/**
 * Minimal architectural pointed-arch monogram drawn mathematically so it
 * remains razor sharp at every display density.
 */
@Composable
fun ArchMonogram(
    tint: Color,
    innerTint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.065f

        val archPath = Path().apply {
            moveTo(w * 0.16f, h * 0.88f)
            lineTo(w * 0.16f, h * 0.46f)
            quadraticTo(w * 0.18f, h * 0.22f, w * 0.50f, h * 0.10f)
            quadraticTo(w * 0.82f, h * 0.22f, w * 0.84f, h * 0.46f)
            lineTo(w * 0.84f, h * 0.88f)
        }
        drawPath(
            path = archPath,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Base plinth line
        drawLine(
            color = tint,
            start = Offset(w * 0.08f, h * 0.88f),
            end = Offset(w * 0.92f, h * 0.88f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )

        // Minimal centered crescent dot & vertical axis tick
        drawCircle(
            color = innerTint,
            radius = w * 0.10f,
            center = Offset(w * 0.50f, h * 0.55f),
        )
        drawCircle(
            color = tint,
            radius = w * 0.032f,
            center = Offset(w * 0.50f, h * 0.29f),
        )
    }
}

/**
 * Quiet Mughal-arch geometric compass watermark drawn with hairline strokes
 * to bring subtle architectural character without cluttering readable text.
 */
@Composable
fun GeometricArchWatermark(
    lineColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val fineStroke = 1.dp.toPx()

        // Outer pointed arch
        val outer = Path().apply {
            moveTo(w * 0.08f, h)
            lineTo(w * 0.08f, h * 0.44f)
            quadraticTo(w * 0.12f, h * 0.18f, w * 0.50f, h * 0.04f)
            quadraticTo(w * 0.88f, h * 0.18f, w * 0.92f, h * 0.44f)
            lineTo(w * 0.92f, h)
        }
        drawPath(outer, color = lineColor, style = Stroke(width = fineStroke))

        // Inner concentric arch
        val inner = Path().apply {
            moveTo(w * 0.20f, h)
            lineTo(w * 0.20f, h * 0.48f)
            quadraticTo(w * 0.23f, h * 0.26f, w * 0.50f, h * 0.14f)
            quadraticTo(w * 0.77f, h * 0.26f, w * 0.80f, h * 0.48f)
            lineTo(w * 0.80f, h)
        }
        drawPath(inner, color = accentColor, style = Stroke(width = fineStroke * 0.85f))

        // Vertical axis & delicate apex star point
        drawLine(
            color = lineColor.copy(alpha = 0.55f),
            start = Offset(w * 0.50f, h * 0.04f),
            end = Offset(w * 0.50f, h * 0.26f),
            strokeWidth = fineStroke * 0.8f,
        )
        drawCircle(
            color = accentColor,
            radius = 2.5.dp.toPx(),
            center = Offset(w * 0.50f, h * 0.28f),
        )
    }
}

/**
 * Adds a restrained warm cotton-paper radial ambient wash behind screens so
 * the Warm Ivory background feels physical and editorial rather than flat.
 */
@Composable
fun WarmPaperSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val bg = MaterialTheme.colorScheme.background
    val cream = MaterialTheme.colorScheme.surfaceVariant
    val gold = AlmanacTheme.extended.antiqueGold

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to bg,
                    0.55f to bg,
                    1.0f to cream.copy(alpha = 0.72f),
                ),
            ),
        ),
    ) {
        // Subtle sunlit upper-right corner glow on the parchment
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        gold.copy(alpha = 0.055f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.06f),
                    radius = size.width * 0.72f,
                ),
                center = Offset(size.width * 0.92f, size.height * 0.06f),
                radius = size.width * 0.72f,
            )
        }
        content()
    }
}
