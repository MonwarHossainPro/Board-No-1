package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppTab
import com.example.data.model.DayMode
import com.example.data.model.DueSrsAlert
import com.example.data.model.RotationPlan
import com.example.data.model.RoutineBlock
import com.example.domain.SimpleDate
import com.example.domain.SprintCalendarEngine
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.components.SprintAndKhatamProgressCard
import com.example.ui.components.SprintDatePickerDialog
import com.example.ui.components.animatedAccentBorder
import com.example.ui.motion.AnimatedCheckCircle
import com.example.ui.motion.AnimatedCounterText
import com.example.ui.motion.AppMotion
import com.example.ui.motion.SlidingSegmentedPill
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.viewmodel.TimerUiState
import com.example.ui.viewmodel.TrackerUiState

@Composable
fun DashboardModule(
    uiState: TrackerUiState,
    timerState: TimerUiState,
    onSelectDate: (SimpleDate) -> Unit,
    onShiftDate: (Long) -> Unit,
    onSelectDayMode: (DayMode) -> Unit,
    onToggleRoutineBlock: (String) -> Unit,
    onCompleteDueAlert: (DueSrsAlert) -> Unit,
    onLaunchTenMinRestart: () -> Unit,
    onNextMicroGoal: () -> Unit,
    onLaunchGamingTimer: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val actionableBlocks = remember(uiState.routineBlocks) {
        uiState.routineBlocks.filterNot { it.isBufferInfo }
    }
    val completedBlocksCount = remember(actionableBlocks, uiState.checkedBlockIds) {
        actionableBlocks.count { it.id in uiState.checkedBlockIds }
    }
    val dailyProgress = if (actionableBlocks.isEmpty()) 0f
    else completedBlocksCount.toFloat() / actionableBlocks.size.toFloat()

    if (showDatePicker) {
        SprintDatePickerDialog(
            selectedDate = uiState.selectedDate,
            onSelectDate = onSelectDate,
            onDismiss = { showDatePicker = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Editorial Hero Countdown + Live Completion Ring
        item(key = "hero_countdown") {
            StaggeredEntrance(index = 0) {
                EditorialHeroCard(
                    daysUntilExam = uiState.daysUntilExam,
                    sprintDay = uiState.sprintDayNumber,
                    streakCount = uiState.streakCount,
                    dailyProgress = dailyProgress,
                    completedCount = completedBlocksCount,
                    totalCount = actionableBlocks.size
                )
            }
        }

        // 2. Mobbin-Inspired Horizontal Calendar Ribbon (43 Days)
        item(key = "calendar_ribbon") {
            StaggeredEntrance(index = 1) {
                SprintCalendarRibbon(
                    selectedDate = uiState.selectedDate,
                    onSelectDate = onSelectDate,
                    onOpenFullCalendar = { showDatePicker = true }
                )
            }
        }

        // 2b. Dual-Track Visual Progress (43-Day Board Prep & 1.5 Quran Khatam)
        item(key = "sprint_khatam_progress") {
            StaggeredEntrance(index = 2) {
                SprintAndKhatamProgressCard(
                    sprintDayNumber = uiState.sprintDayNumber,
                    daysUntilExam = uiState.daysUntilExam,
                    quranParas = uiState.quranParas,
                    onClickSprint = { onNavigateTab(AppTab.SUBJECTS) },
                    onClickQuran = { onNavigateTab(AppTab.QURAN_SRS) }
                )
            }
        }

        // 3. Never Miss Twice Guardian (Animated Reveal)
        item(key = "never_miss_twice") {
            AnimatedVisibility(
                visible = uiState.showNeverMissTwiceBanner,
                enter = fadeIn(AppMotion.effectsSpring()) + expandVertically(AppMotion.snappySpring()),
                exit = fadeOut(AppMotion.effectsSpring()) + shrinkVertically(AppMotion.snappySpring())
            ) {
                CleanGuardianStrip(onStartRestart = onLaunchTenMinRestart)
            }
        }

        // 4. Compact Tactile 10-Min Restart Bar
        item(key = "quick_restart") {
            StaggeredEntrance(index = 2) {
                CompactRestartStrip(onStartRestart = onLaunchTenMinRestart)
            }
        }

        // 5. Spring Sliding Day Mode Switcher
        item(key = "day_mode_switcher") {
            StaggeredEntrance(index = 3) {
                SlidingSegmentedPill(
                    items = DayMode.entries.map { it.shortTitleBn },
                    selectedIndex = DayMode.entries.indexOf(uiState.dayMode),
                    onSelect = { idx -> onSelectDayMode(DayMode.entries[idx]) },
                    tagPrefix = "day_mode"
                )
            }
        }

        // 6. Animated 3-Column Rotation Strip
        item(key = "rotation_card") {
            StaggeredEntrance(index = 4) {
                AnimatedRotationGrid(
                    rotation = uiState.rotation,
                    onOpenSubjects = { onNavigateTab(AppTab.SUBJECTS) }
                )
            }
        }

        // 7. Minimal Routine Section Title
        item(key = "routine_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "আজকের রুটিন",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AnimatedCounterText(
                    text = "${completedBlocksCount.toBengali()}/${actionableBlocks.size.toBengali()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 8. Tactile Routine Checklist
        items(uiState.routineBlocks, key = { "routine_${uiState.dayMode.code}_${it.id}" }) { block ->
            MotionRoutineRow(
                block = block,
                checked = block.id in uiState.checkedBlockIds,
                onToggle = { onToggleRoutineBlock(block.id) }
            )
        }

        // 9. Morphing Gaming Lock / Unlock Card
        item(key = "gaming_lock_card") {
            MotionGamingCard(
                mode = uiState.dayMode,
                isUnlocked = uiState.isGamingUnlocked,
                onLaunchGamingTimer = onLaunchGamingTimer
            )
        }

        // 10. 1-3-7-21 Due Alerts Header
        item(key = "srs_alerts_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "১-৩-৭-২১ রিভিশন",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                InfoPill(
                    text = if (uiState.dueSrsAlerts.isEmpty()) "ক্লিয়ার"
                    else "${uiState.dueSrsAlerts.size.toBengali()}টি ডিউ",
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .bouncyClickable(pressedScale = 0.94f) { onNavigateTab(AppTab.QURAN_SRS) }
                )
            }
        }

        if (uiState.dueSrsAlerts.isEmpty()) {
            item(key = "srs_alerts_empty") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "আজকের সব রিভিশন সম্পন্ন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.dueSrsAlerts, key = { it.id }) { alert ->
                MotionDueAlertRow(
                    alert = alert,
                    onMarkDone = { onCompleteDueAlert(alert) }
                )
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun EditorialHeroCard(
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
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            color = semantic.terracotta.copy(alpha = 0.28f),
                            border = BorderStroke(0.8.dp, Color(0xFFFDBA74).copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "স্ট্রিক",
                                    tint = Color(0xFFFDBA74),
                                    modifier = Modifier.size(14.dp)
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

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedCounterText(
                            text = "${daysUntilExam.toBengali()} দিন বাকি",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    AnimatedCounterText(
                        text = "স্প্রিন্ট দিন ${sprintDay.toBengali()} / ৪৩",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                // Live Animated Daily Completion Ring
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
private fun SprintCalendarRibbon(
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

        // Full Calendar Grid Jump Button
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
private fun CleanGuardianStrip(onStartRestart: () -> Unit) {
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
private fun CompactRestartStrip(onStartRestart: () -> Unit) {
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
private fun AnimatedRotationGrid(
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
private fun MotionRoutineRow(
    block: RoutineBlock,
    checked: Boolean,
    onToggle: () -> Unit
) {
    if (block.isBufferInfo) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth()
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
        modifier = Modifier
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
                Text(
                    text = block.timeLabelBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
private fun MotionGamingCard(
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
private fun MotionDueAlertRow(
    alert: DueSrsAlert,
    onMarkDone: () -> Unit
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
        modifier = Modifier.fillMaxWidth()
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
