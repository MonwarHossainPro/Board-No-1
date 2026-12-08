package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DayMode
import com.example.data.model.DueSrsAlert
import com.example.data.model.RotationPlan
import com.example.data.model.RoutineBlock
import com.example.domain.SimpleDate
import com.example.domain.SprintCalendarEngine
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.components.animatedAccentBorder
import com.example.ui.motion.AnimatedCheckCircle
import com.example.ui.motion.AnimatedCounterText
import com.example.ui.motion.AnimatedStreakFlame
import com.example.ui.motion.AppMotion
import com.example.ui.motion.StudyIconMapper
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors

@Composable
internal fun EditorialHeroCard(
    daysUntilExam: Long,
    sprintDay: Int,
    streakCount: Int,
    dailyProgress: Float,
    completedCount: Int,
    totalCount: Int
) {
    val semantic = LocalSemanticColors.current
    val animatedRing by animateFloatAsState(
        targetValue = dailyProgress.coerceIn(0f, 1f),
        animationSpec = AppMotion.snappySpring(),
        label = "hero_ring"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_countdown_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(semantic.heroStart, semantic.heroMid, semantic.heroEnd)
                    )
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_lantern_1796706033076),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.42f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                semantic.heroStart.copy(alpha = 0.88f),
                                semantic.heroMid.copy(alpha = 0.56f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "২০ জানু. ২০২৭",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = semantic.terracotta.copy(alpha = 0.30f),
                            border = BorderStroke(0.8.dp, Color(0xFFFDBA74).copy(alpha = 0.52f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AnimatedStreakFlame(
                                    active = streakCount > 0,
                                    size = 18.dp
                                )
                                Spacer(Modifier.width(3.dp))
                                AnimatedCounterText(
                                    text = "${streakCount.toBengali()} দিন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    AnimatedCounterText(
                        text = "${daysUntilExam.toBengali()} দিন বাকি",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    AnimatedCounterText(
                        text = "স্প্রিন্ট দিন ${sprintDay.toBengali()} / ৪৩",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(66.dp)
                ) {
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 6.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        strokeCap = StrokeCap.Round
                    )
                    CircularProgressIndicator(
                        progress = { animatedRing },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 6.dp,
                        color = Color(0xFF86EFAC),
                        strokeCap = StrokeCap.Round
                    )
                    AnimatedCounterText(
                        text = "${completedCount.toBengali()}/${totalCount.toBengali()}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
internal fun SprintCalendarRibbon(
    selectedDate: SimpleDate,
    onSelectDate: (SimpleDate) -> Unit,
    onOpenFullCalendar: () -> Unit
) {
    val allDates = SprintCalendarEngine.allSprintDates
    val selectedIndex = remember(selectedDate) {
        allDates.indexOf(selectedDate).coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 2).coerceAtLeast(0))

    LaunchedEffect(selectedIndex) {
        listState.animateScrollToItem((selectedIndex - 2).coerceAtLeast(0))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(allDates, key = { _, d -> d.toIsoString() }) { idx, date ->
                val isSelected = date == selectedDate
                val bg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surface,
                    animationSpec = AppMotion.effectsSpring(),
                    label = "cal_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                    animationSpec = AppMotion.effectsSpring(),
                    label = "cal_fg"
                )
                val subFg by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = AppMotion.effectsSpring(),
                    label = "cal_sub"
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .width(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .bouncyClickable(pressedScale = 0.92f) { onSelectDate(date) }
                        .testTag("ribbon_day_${idx + 1}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = if (date.month == 12) "ডিসে." else "জানু.",
                            style = MaterialTheme.typography.labelSmall,
                            color = subFg
                        )
                        Text(
                            text = date.day.toBengali(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .bouncyClickable(pressedScale = 0.92f, onClick = onOpenFullCalendar)
                .testTag("date_picker_trigger")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "সব তারিখ",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
internal fun CleanGuardianStrip(onStartRestart: () -> Unit) {
    val semantic = LocalSemanticColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = semantic.terracottaBg,
        border = BorderStroke(1.dp, semantic.terracotta.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("never_miss_twice_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "পরপর ২ দিন গ্যাপ নয় — আজ ১০ মিনিট শুরু করো!",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = semantic.terracotta,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onStartRestart,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("guardian_restart_button")
            ) {
                Text("শুরু", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
internal fun CompactRestartStrip(onStartRestart: () -> Unit) {
    val semantic = LocalSemanticColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .bouncyClickable(pressedScale = 0.98f, onClick = onStartRestart)
            .testTag("quick_restart_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(semantic.terracottaBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = semantic.terracotta,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "১০-মিনিট রিস্টার্ট",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "শুরু",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
internal fun AnimatedRotationGrid(
    rotation: RotationPlan,
    onOpenSubjects: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .bouncyClickable(pressedScale = 0.98f, onClick = onOpenSubjects)
    ) {
        AnimatedContent(
            targetState = rotation,
            transitionSpec = {
                (fadeIn(AppMotion.effectsSpring()) + slideInHorizontally(AppMotion.snappySpring()) { it / 6 })
                    .togetherWith(
                        fadeOut(AppMotion.effectsSpring()) + slideOutHorizontally(AppMotion.snappySpring()) { -it / 6 }
                    )
            },
            label = "rotation_swap"
        ) { plan ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RotationMiniCell(label = "সকাল", value = plan.morningSubject, modifier = Modifier.weight(1f))
                RotationMiniCell(label = "বিকেল", value = plan.afternoonSubject, modifier = Modifier.weight(1f))
                RotationMiniCell(label = "রাত", value = plan.nightSubject, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RotationMiniCell(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 9.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun MotionRoutineRow(
    block: RoutineBlock,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (block.isBufferInfo) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            modifier = modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = block.titleBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = block.timeLabelBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val containerBg by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = AppMotion.effectsSpring(),
        label = "routine_bg"
    )
    val borderCol by animateColorAsState(
        targetValue = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = AppMotion.effectsSpring(),
        label = "routine_border"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerBg,
        border = BorderStroke(1.dp, borderCol),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .bouncyClickable(pressedScale = 0.98f, onClick = onToggle)
            .testTag("routine_block_${block.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedCheckCircle(
                checked = checked,
                onToggle = onToggle,
                size = 24.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = block.titleBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (checked) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = StudyIconMapper.routineBlockIcon(block.id),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = block.timeLabelBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (block.requiredForGaming) {
                InfoPill(
                    text = "গেম শর্ত",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
internal fun MotionGamingCard(
    mode: DayMode,
    isUnlocked: Boolean,
    onLaunchGamingTimer: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val activeUnlock = isUnlocked && mode != DayMode.EMERGENCY
    val bg by animateColorAsState(
        targetValue = if (activeUnlock) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = AppMotion.effectsSpring(),
        label = "game_bg"
    )

    Surface(
        shape = shape,
        color = bg,
        border = if (!activeUnlock) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = AppMotion.snappySpring())
            .then(
                if (activeUnlock) Modifier.animatedAccentBorder(true, 1.8.dp, shape)
                else Modifier
            )
            .testTag("gaming_reward_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (activeUnlock) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = activeUnlock,
                        transitionSpec = {
                            (scaleIn(AppMotion.spatialSpring()) + fadeIn(AppMotion.effectsSpring()))
                                .togetherWith(scaleOut() + fadeOut())
                        },
                        label = "lock_morph"
                    ) { unlocked ->
                        Icon(
                            imageVector = if (unlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (unlocked) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = when {
                            mode == DayMode.EMERGENCY -> "গেম বিরতি"
                            activeUnlock -> "গেমিং আনলক (${mode.gamingMinutes.toBengali()} মি.)"
                            else -> "গেমিং লকড"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!activeUnlock && mode != DayMode.EMERGENCY) {
                        Text(
                            text = if (mode == DayMode.NORMAL) "ব্লক ১ ও ২ সম্পন্ন করো" else "ব্লক ১ সম্পন্ন করো",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = activeUnlock,
                enter = scaleIn(AppMotion.spatialSpring()) + fadeIn(AppMotion.effectsSpring()),
                exit = scaleOut() + fadeOut()
            ) {
                Button(
                    onClick = onLaunchGamingTimer,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("start_gaming_timer_button")
                ) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("চালু")
                }
            }
        }
    }
}

@Composable
internal fun MotionDueAlertRow(
    alert: DueSrsAlert,
    onMarkDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val isOverdue = alert.overdueDays > 0

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isOverdue) semantic.redText.copy(alpha = 0.42f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.titleBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isOverdue) "${alert.overdueDays.toBengali()} দিন বাকি" else "আজ ডিউ",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOverdue) semantic.redText else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onMarkDone,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier
                    .heightIn(min = 42.dp)
                    .testTag("complete_srs_${alert.id}")
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("ডান")
            }
        }
    }
}
