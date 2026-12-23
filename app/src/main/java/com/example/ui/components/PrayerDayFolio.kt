package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PrayerDay
import com.example.model.PrayerName
import com.example.model.timeFor
import com.example.ui.theme.CompactTimeTextStyle
import com.example.ui.theme.EditorialSerifFont
import com.example.ui.theme.AlmanacTheme

/**
 * Unconventional editorial day folio replacing puffy generic shadow cards.
 * Pairs a monumental serif day numeral anchor on the left with a crisp
 * hairline-divided responsive prayer timing ledger on the right.
 */
@Composable
fun PrayerDayFolio(
    day: PrayerDay,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = AlmanacTheme.extended
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val surfaceColor by animateColorAsState(
        targetValue = if (isPressed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        animationSpec = tween(durationMillis = 120),
        label = "folio_surface",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) extended.antiqueGold else extended.hairline,
        animationSpec = tween(durationMillis = 120),
        label = "folio_border",
    )
    val cardDescription = stringResource(R.string.cd_open_day_details, day.gregorianDate)

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
    ) {
        val isWide = maxWidth >= 554.dp

        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = MaterialTheme.shapes.medium,
            color = surfaceColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("day_folio_${day.dayNumber}")
                .semantics { contentDescription = cardDescription },
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left architectural numeral anchor
            Column(
                modifier = Modifier
                    .width(66.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
                    .padding(vertical = 14.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = day.dayNumber,
                    fontFamily = EditorialSerifFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 31.sp,
                    lineHeight = 32.sp,
                    color = extended.forestDeep,
                )
                Spacer(modifier = Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(1.5.dp)
                        .background(extended.antiqueGold),
                )
            }

            VerticalDivider(
                thickness = 1.dp,
                color = extended.hairline,
                modifier = Modifier.fillMaxHeight(),
            )

            // Right editorial schedule ledger
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                // Gregorian date header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = day.gregorianDate,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.35.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = extended.antiqueGold,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(thickness = 0.75.dp, color = extended.hairline.copy(alpha = 0.75f))
                Spacer(modifier = Modifier.height(10.dp))

                // Responsive 5-prayer layout: 3+2 compact grid or 5-across on wide viewports
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PrayerName.entries.forEach { prayer ->
                            CompactPrayerCell(
                                prayer = prayer,
                                time = day.timings.timeFor(prayer),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            CompactPrayerCell(
                                prayer = PrayerName.FAJR,
                                time = day.timings.fajr,
                                modifier = Modifier.weight(1f),
                            )
                            CompactPrayerCell(
                                prayer = PrayerName.DHUHR,
                                time = day.timings.dhuhr,
                                modifier = Modifier.weight(1f),
                            )
                            CompactPrayerCell(
                                prayer = PrayerName.ASR,
                                time = day.timings.asr,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            CompactPrayerCell(
                                prayer = PrayerName.MAGHRIB,
                                time = day.timings.maghrib,
                                modifier = Modifier.weight(1f),
                            )
                            CompactPrayerCell(
                                prayer = PrayerName.ISHA,
                                time = day.timings.isha,
                                modifier = Modifier.weight(1f),
                            )
                            // Invisible balance spacer keeping columns optically aligned
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun CompactPrayerCell(
    prayer: PrayerName,
    time: String,
    modifier: Modifier = Modifier,
) {
    val extended = AlmanacTheme.extended
    val accentDotColor: Color? = when (prayer) {
        PrayerName.FAJR -> extended.amberDawn
        PrayerName.MAGHRIB -> extended.terracotta
        else -> null
    }

    Column(
        modifier = modifier.padding(end = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = prayer.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.8.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (accentDotColor != null) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(accentDotColor.copy(alpha = 0.85f)),
                )
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = time,
                style = CompactTimeTextStyle,
                color = extended.forestDeep,
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.timezone_pkt),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    letterSpacing = 0.4.sp,
                ),
                color = extended.inkTertiary,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }
    }
}
