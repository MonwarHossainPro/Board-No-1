package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppTab
import com.example.data.model.DayMode
import com.example.data.model.DueSrsAlert
import com.example.data.model.ErrorCategory
import com.example.domain.SimpleDate
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.components.QuickDifficultNoteCard
import com.example.ui.components.SprintAndKhatamProgressCard
import com.example.ui.components.SprintDatePickerDialog
import com.example.ui.motion.AnimatedCounterText
import com.example.ui.motion.AppMotion
import com.example.ui.motion.SlidingSegmentedPill
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.StreakMomentumCard
import com.example.ui.motion.bouncyClickable
import com.example.ui.viewmodel.TrackerUiState

@Composable
fun DashboardModule(
    uiState: TrackerUiState,
    onSelectDate: (SimpleDate) -> Unit,
    onSelectDayMode: (DayMode) -> Unit,
    onToggleRoutineBlock: (String) -> Unit,
    onCompleteDueAlert: (DueSrsAlert) -> Unit,
    onLaunchTenMinRestart: () -> Unit,
    onLaunchGamingTimer: () -> Unit,
    onAddQuickNote: (String, String, String, ErrorCategory, String, String) -> Unit,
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

        // 2. Horizontal Calendar Ribbon (43 Days)
        item(key = "calendar_ribbon") {
            StaggeredEntrance(index = 1) {
                SprintCalendarRibbon(
                    selectedDate = uiState.selectedDate,
                    onSelectDate = onSelectDate,
                    onOpenFullCalendar = { showDatePicker = true }
                )
            }
        }

        // 3. Dual-Track Visual Progress (43-Day Board Prep & 1.5 Quran Khatam)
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

        // 4. Animated Flame Streak Momentum Card
        item(key = "streak_momentum") {
            StaggeredEntrance(index = 3) {
                StreakMomentumCard(
                    streakCount = uiState.streakCount,
                    todayCompletedCount = completedBlocksCount
                )
            }
        }

        // 5. Never Miss Twice Guardian (Animated Reveal)
        item(key = "never_miss_twice") {
            AnimatedVisibility(
                visible = uiState.showNeverMissTwiceBanner,
                enter = fadeIn(AppMotion.effectsSpring()) + expandVertically(AppMotion.snappySpring()),
                exit = fadeOut(AppMotion.effectsSpring()) + shrinkVertically(AppMotion.snappySpring())
            ) {
                CleanGuardianStrip(onStartRestart = onLaunchTenMinRestart)
            }
        }

        // 6. Compact Tactile 10-Min Restart Bar
        item(key = "quick_restart") {
            StaggeredEntrance(index = 4) {
                CompactRestartStrip(onStartRestart = onLaunchTenMinRestart)
            }
        }

        // 7. Spring Sliding Day Mode Switcher
        item(key = "day_mode_switcher") {
            StaggeredEntrance(index = 5) {
                SlidingSegmentedPill(
                    items = DayMode.entries.map { it.shortTitleBn },
                    selectedIndex = DayMode.entries.indexOf(uiState.dayMode),
                    onSelect = { idx -> onSelectDayMode(DayMode.entries[idx]) },
                    tagPrefix = "day_mode"
                )
            }
        }

        // 8. Animated 3-Column Rotation Strip
        item(key = "rotation_card") {
            StaggeredEntrance(index = 6) {
                AnimatedRotationGrid(
                    rotation = uiState.rotation,
                    onOpenSubjects = { onNavigateTab(AppTab.SUBJECTS) }
                )
            }
        }

        // 9. Routine Section Header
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

        // 10. Tactile Routine Checklist
        items(uiState.routineBlocks, key = { "routine_${uiState.dayMode.code}_${it.id}" }) { block ->
            MotionRoutineRow(
                block = block,
                checked = block.id in uiState.checkedBlockIds,
                onToggle = { onToggleRoutineBlock(block.id) },
                modifier = Modifier.animateItem()
            )
        }

        // 11. Morphing Gaming Lock / Unlock Card
        item(key = "gaming_lock_card") {
            MotionGamingCard(
                mode = uiState.dayMode,
                isUnlocked = uiState.isGamingUnlocked,
                onLaunchGamingTimer = onLaunchGamingTimer
            )
        }

        // 12. Quick Difficult-Topic Note-Taking Card (Quran Daur & Study)
        item(key = "dashboard_quick_note") {
            QuickDifficultNoteCard(
                subjects = uiState.subjects,
                recentNotes = uiState.errorNotes,
                defaultToQuran = false,
                initiallyExpanded = false,
                tagPrefix = "dash_note",
                onSaveNote = onAddQuickNote,
                onOpenAllNotes = { onNavigateTab(AppTab.ERROR_VAULT) }
            )
        }

        // 13. 1-3-7-21 Due Alerts Header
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
                    onMarkDone = { onCompleteDueAlert(alert) },
                    modifier = Modifier.animateItem()
                )
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}
