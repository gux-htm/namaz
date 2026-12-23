package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PrayerDay
import com.example.ui.components.EditorialMasthead
import com.example.ui.components.EmptyBroadsheet
import com.example.ui.components.ErrorBroadsheet
import com.example.ui.components.GeometricArchWatermark
import com.example.ui.components.LoadingAlmanacSkeleton
import com.example.ui.components.PrayerDayFolio
import com.example.ui.components.WarmPaperSurface
import com.example.ui.theme.AlmanacTheme
import com.example.ui.theme.EditorialSerifFont
import com.example.viewmodel.PrayerUiState
import kotlinx.coroutines.delay

/**
 * Screen One — Monthly Prayer Timings (The Almanac Ledger).
 * Fixed location (Multan, Pakistan) and fixed period (January 2027, PKT).
 */
@Composable
fun MonthlyTimingsScreen(
    uiState: PrayerUiState,
    listState: LazyListState,
    onDaySelected: (PrayerDay) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        EditorialMasthead(showBackButton = false)

        WarmPaperSurface(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 18.dp,
                        end = 18.dp,
                        top = 20.dp,
                        bottom = 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .navigationBarsPadding()
                        .testTag("monthly_schedule_list"),
                ) {
                    item(key = "almanac_header") {
                        MonthlyAlmanacHeader()
                    }

                    when (uiState) {
                        PrayerUiState.Loading -> {
                            item(key = "state_loading") {
                                AnimatedContent(
                                    targetState = uiState,
                                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                                    label = "loading_transition",
                                ) {
                                    LoadingAlmanacSkeleton(modifier = Modifier.padding(top = 6.dp))
                                }
                            }
                        }

                        is PrayerUiState.Error -> {
                            item(key = "state_error") {
                                ErrorBroadsheet(
                                    errorKind = uiState.errorKind,
                                    onRetry = onRetry,
                                    modifier = Modifier.padding(top = 12.dp),
                                )
                            }
                        }

                        PrayerUiState.Empty -> {
                            item(key = "state_empty") {
                                EmptyBroadsheet(
                                    onRetry = onRetry,
                                    modifier = Modifier.padding(top = 12.dp),
                                )
                            }
                        }

                        is PrayerUiState.Success -> {
                            itemsIndexed(
                                items = uiState.days,
                                key = { _, day -> day.dayNumber },
                            ) { index, day ->
                                StaggeredFolioEntrance(index = index) {
                                    PrayerDayFolio(
                                        day = day,
                                        onClick = { onDaySelected(day) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyAlmanacHeader() {
    val extended = AlmanacTheme.extended

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle architectural arch watermark anchored at far right
            GeometricArchWatermark(
                lineColor = extended.hairline.copy(alpha = 0.85f),
                accentColor = extended.antiqueGold.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 12.dp, y = 4.dp)
                    .size(width = 112.dp, height = 104.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                // Left monumental month/year spread
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.schedule_edition_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.antiqueGold,
                        letterSpacing = 1.4.sp,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.month_january),
                        fontFamily = EditorialSerifFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 48.sp,
                        lineHeight = 46.sp,
                        letterSpacing = (-1.0).sp,
                        color = extended.forestDeep,
                    )
                    Text(
                        text = stringResource(R.string.year_2027),
                        fontFamily = EditorialSerifFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 30.sp,
                        lineHeight = 32.sp,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Right non-editable location & timezone badge
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.padding(bottom = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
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
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(1.dp)
                            .background(extended.antiqueGold),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.timezone_meta),
                        style = MaterialTheme.typography.labelSmall,
                        color = extended.inkTertiary,
                        letterSpacing = 1.0.sp,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Architectural double rule closing the masthead spread
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = extended.hairline,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.primary)
                    .align(Alignment.CenterStart),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

/**
 * Restrained staggered ink-reveal entrance for the initial visible folios.
 * Scrolled items beyond the first viewport render immediately at full opacity.
 */
@Composable
private fun StaggeredFolioEntrance(
    index: Int,
    content: @Composable () -> Unit,
) {
    if (index >= 8) {
        content()
        return
    }

    val progress = remember(index) { Animatable(0f) }
    LaunchedEffect(index) {
        delay(index * 32L)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        )
    }

    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * 14.dp.toPx()
        },
    ) {
        content()
    }
}
