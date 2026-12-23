package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PrayerDay
import com.example.model.PrayerName
import com.example.model.timeFor
import com.example.ui.components.EditorialMasthead
import com.example.ui.components.GeometricArchWatermark
import com.example.ui.components.PrayerPhaseIcon
import com.example.ui.components.WarmPaperSurface
import com.example.ui.theme.AlmanacTheme
import com.example.ui.theme.DetailTimeTextStyle
import com.example.ui.theme.EditorialSerifFont
import kotlinx.coroutines.delay

/**
 * Screen Two — Daily Prayer Details (Focused Prayer Broadsheet).
 *
 * Strictly displays ONLY:
 * - Multan, Pakistan
 * - Selected Gregorian date (e.g., 01 January 2027)
 * - The five prayers (Fajr, Dhuhr, Asr, Maghrib, Isha) with 24-hour times & PKT
 */
@Composable
fun DailyDetailsScreen(
    day: PrayerDay?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        EditorialMasthead(
            showBackButton = true,
            onBackClick = onBackClick,
        )

        WarmPaperSurface(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                if (day == null) {
                    MissingDayNotice(
                        onBackClick = onBackClick,
                        modifier = Modifier
                            .padding(24.dp)
                            .widthIn(max = 520.dp)
                            .navigationBarsPadding(),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 580.dp)
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                            .testTag("daily_details_content"),
                    ) {
                        DailyHeroDateSpread(day = day)

                        Spacer(modifier = Modifier.height(26.dp))

                        PrayerScheduleBroadsheet(day = day)

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyHeroDateSpread(day: PrayerDay) {
    val extended = AlmanacTheme.extended
    val monthAndYear = day.gregorianDate.substringAfter(' ').ifBlank {
        stringResource(R.string.month_year_january_2027)
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // Subtle architectural arch framing behind the hero spread
        GeometricArchWatermark(
            lineColor = extended.hairline.copy(alpha = 0.9f),
            accentColor = extended.antiqueGold.copy(alpha = 0.6f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 8.dp, y = 8.dp)
                .size(width = 132.dp, height = 124.dp),
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            // Fixed Location Indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = stringResource(R.string.cd_location_pin),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.location_multan),
                    style = MaterialTheme.typography.titleSmall.copy(
                        letterSpacing = 0.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Monumental Gregorian Date Spread
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = day.dayNumber,
                    fontFamily = EditorialSerifFont,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 68.sp,
                    lineHeight = 62.sp,
                    letterSpacing = (-2.0).sp,
                    color = extended.forestDeep,
                )

                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(48.dp)
                        .background(extended.antiqueGold),
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = monthAndYear,
                        fontFamily = EditorialSerifFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 26.sp,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = day.gregorianDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.inkTertiary,
                        modifier = Modifier.testTag("selected_gregorian_date"),
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerScheduleBroadsheet(day: PrayerDay) {
    val extended = AlmanacTheme.extended
    val prayers = PrayerName.entries

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_prayer_card"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Refined architectural top accent bar (emerald flanked by antique gold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(MaterialTheme.colorScheme.primary),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(52.dp)
                        .height(3.dp)
                        .background(extended.antiqueGold),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 10.dp),
            ) {
                prayers.forEachIndexed { index, prayer ->
                    val time = day.timings.timeFor(prayer)
                    val rowProgress = remember(prayer, day.dayNumber) { Animatable(0f) }
                    LaunchedEffect(prayer, day.dayNumber) {
                        delay(index * 42L)
                        rowProgress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                        )
                    }

                    PrayerDetailRow(
                        prayer = prayer,
                        time = time,
                        modifier = Modifier.graphicsLayer {
                            alpha = rowProgress.value
                            translationY = (1f - rowProgress.value) * 8.dp.toPx()
                        },
                    )

                    if (index < prayers.lastIndex) {
                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = extended.hairline.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerDetailRow(
    prayer: PrayerName,
    time: String,
    modifier: Modifier = Modifier,
) {
    val extended = AlmanacTheme.extended
    val phaseAccent: Color = when (prayer) {
        PrayerName.FAJR -> extended.amberDawn
        PrayerName.DHUHR -> extended.antiqueGold
        PrayerName.ASR -> extended.amberDawn
        PrayerName.MAGHRIB -> extended.terracotta
        PrayerName.ISHA -> extended.antiqueGold
    }
    val rowDescription = stringResource(R.string.cd_prayer_time_item, prayer.displayName, time)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .padding(vertical = 14.dp)
            .semantics(mergeDescendants = true) { contentDescription = rowDescription }
            .testTag("detail_row_${prayer.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Framed quiet astronomical phase glyph
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = MaterialTheme.shapes.small,
                ),
            contentAlignment = Alignment.Center,
        ) {
            PrayerPhaseIcon(
                prayer = prayer,
                color = extended.forestDeep,
                accentColor = phaseAccent,
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = prayer.displayName,
            fontFamily = EditorialSerifFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            color = extended.forestDeep,
        )

        // Subtle fine hairline leader bridging prayer name to tabular time
        Spacer(modifier = Modifier.width(14.dp))
        HorizontalDivider(
            thickness = 0.75.dp,
            color = extended.hairline.copy(alpha = 0.75f),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(14.dp))

        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = time,
                style = DetailTimeTextStyle,
                color = extended.greenDark,
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.timezone_pkt),
                style = MaterialTheme.typography.labelMedium,
                color = extended.inkTertiary,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
    }
}

@Composable
private fun MissingDayNotice(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = AlmanacTheme.extended
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.empty_title),
                style = MaterialTheme.typography.headlineMedium,
                color = extended.forestDeep,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onBackClick,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(text = stringResource(R.string.cd_navigate_back))
            }
        }
    }
}
