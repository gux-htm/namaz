package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.PrayerName
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bespoke single-weight astronomical prayer glyphs drawn mathematically for
 * crisp editorial consistency across every screen density.
 */
@Composable
fun PrayerPhaseIcon(
    prayer: PrayerName,
    color: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.068f).coerceAtLeast(1.4f)
        val strokeStyle = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (prayer) {
            PrayerName.FAJR -> {
                // First light rising just over the horizon line
                val horizonY = h * 0.66f
                drawLine(
                    color = color,
                    start = Offset(w * 0.14f, horizonY),
                    end = Offset(w * 0.86f, horizonY),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                drawArc(
                    color = accentColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.28f, horizonY - h * 0.22f),
                    size = Size(w * 0.44f, h * 0.44f),
                    style = strokeStyle,
                )
                // Quiet dawn rays
                drawLine(color = accentColor, Offset(w * 0.50f, h * 0.21f), Offset(w * 0.50f, h * 0.30f), stroke, StrokeCap.Round)
                drawLine(color = accentColor, Offset(w * 0.24f, h * 0.34f), Offset(w * 0.31f, h * 0.41f), stroke, StrokeCap.Round)
                drawLine(color = accentColor, Offset(w * 0.76f, h * 0.34f), Offset(w * 0.69f, h * 0.41f), stroke, StrokeCap.Round)
                // Sub-horizon reflection rule
                drawLine(color = color.copy(alpha = 0.45f), Offset(w * 0.32f, h * 0.79f), Offset(w * 0.68f, h * 0.79f), stroke * 0.9f, StrokeCap.Round)
            }

            PrayerName.DHUHR -> {
                // High meridian sun with balanced eight-ray geometry
                val center = Offset(w * 0.50f, h * 0.50f)
                val r = w * 0.19f
                drawCircle(color = color, radius = r, center = center, style = strokeStyle)
                for (i in 0 until 8) {
                    val angle = i * (PI / 4.0)
                    val inner = r + w * 0.08f
                    val outer = w * 0.40f
                    drawLine(
                        color = if (i % 2 == 0) color else accentColor,
                        start = Offset(
                            center.x + (cos(angle) * inner).toFloat(),
                            center.y + (sin(angle) * inner).toFloat(),
                        ),
                        end = Offset(
                            center.x + (cos(angle) * outer).toFloat(),
                            center.y + (sin(angle) * outer).toFloat(),
                        ),
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }

            PrayerName.ASR -> {
                // Declining afternoon sun casting gentle diagonal shadow lines
                val sunCenter = Offset(w * 0.38f, h * 0.38f)
                drawCircle(color = color, radius = w * 0.15f, center = sunCenter, style = strokeStyle)
                drawLine(color = accentColor, Offset(w * 0.38f, h * 0.11f), Offset(w * 0.38f, h * 0.17f), stroke, StrokeCap.Round)
                drawLine(color = accentColor, Offset(w * 0.13f, h * 0.38f), Offset(w * 0.19f, h * 0.38f), stroke, StrokeCap.Round)
                drawLine(color = accentColor, Offset(w * 0.20f, h * 0.20f), Offset(w * 0.24f, h * 0.24f), stroke, StrokeCap.Round)
                // Ground plane + long shadow tick
                drawLine(color = color, Offset(w * 0.14f, h * 0.72f), Offset(w * 0.86f, h * 0.72f), stroke, StrokeCap.Round)
                drawLine(color = accentColor, Offset(w * 0.46f, h * 0.50f), Offset(w * 0.76f, h * 0.72f), stroke * 0.9f, StrokeCap.Round)
            }

            PrayerName.MAGHRIB -> {
                // Setting sun dipping below dusk horizon with warm terracotta crescent arch
                val horizonY = h * 0.62f
                drawLine(color = color, Offset(w * 0.14f, horizonY), Offset(w * 0.86f, horizonY), stroke, StrokeCap.Round)
                drawArc(
                    color = accentColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.28f, horizonY - h * 0.20f),
                    size = Size(w * 0.44f, h * 0.40f),
                    style = strokeStyle,
                )
                // Downward settling ripple lines below horizon
                drawLine(color = accentColor.copy(alpha = 0.85f), Offset(w * 0.26f, h * 0.74f), Offset(w * 0.74f, h * 0.74f), stroke * 0.9f, StrokeCap.Round)
                drawLine(color = color.copy(alpha = 0.45f), Offset(w * 0.38f, h * 0.85f), Offset(w * 0.62f, h * 0.85f), stroke * 0.9f, StrokeCap.Round)
            }

            PrayerName.ISHA -> {
                // Slender serene crescent with quiet four-point evening star
                val crescent = Path().apply {
                    moveTo(w * 0.58f, h * 0.18f)
                    cubicTo(w * 0.24f, h * 0.20f, w * 0.18f, h * 0.74f, w * 0.58f, h * 0.82f)
                    cubicTo(w * 0.36f, h * 0.70f, w * 0.36f, h * 0.30f, w * 0.58f, h * 0.18f)
                    close()
                }
                drawPath(crescent, color = color, style = strokeStyle)

                // Four-point evening star
                val sx = w * 0.72f
                val sy = h * 0.36f
                val sr = w * 0.11f
                drawLine(color = accentColor, Offset(sx, sy - sr), Offset(sx, sy + sr), stroke * 0.9f, StrokeCap.Round)
                drawLine(color = accentColor, Offset(sx - sr, sy), Offset(sx + sr, sy), stroke * 0.9f, StrokeCap.Round)
            }
        }
    }
}
