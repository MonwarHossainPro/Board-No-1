package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ErrorNoteEntity
import com.example.data.local.SubjectEntity
import com.example.data.local.TimerSessionEntity
import com.example.data.model.ErrorCategory
import com.example.data.model.TimerPreset
import com.example.domain.SimpleDate
import com.example.domain.toBengali
import com.example.domain.toBengaliDigits
import com.example.ui.components.InfoPill
import com.example.ui.components.QuickDifficultNoteCard
import com.example.ui.components.animatedAccentBorder
import com.example.ui.motion.AppMotion
import com.example.ui.motion.BreathingTimerHalo
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.StudyIconMapper
import com.example.ui.motion.bouncyClickable
import com.example.ui.viewmodel.TimerUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerModule(
    timerState: TimerUiState,
    sessions: List<TimerSessionEntity>,
    subjects: List<SubjectEntity>,
    recentNotes: List<ErrorNoteEntity>,
    onSelectPreset: (TimerPreset) -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onNextMicroGoal: () -> Unit,
    onAddQuickNote: (String, String, String, ErrorCategory, String, String) -> Unit,
    onOpenNotesTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mins = timerState.remainingSeconds / 60
    val secs = timerState.remainingSeconds % 60
    val formattedClock = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}".toBengaliDigits()
    val totalMinutesLogged = sessions.sumOf { it.durationMinutes }

    val smoothProgress by animateFloatAsState(
        targetValue = timerState.progress.coerceIn(0f, 1f),
        animationSpec = AppMotion.effectsSpring(),
        label = "timer_ring_sweep"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Focus Breathing Dial Card
        item(key = "timer_dial_card") {
            StaggeredEntrance(index = 0) {
                val shape = RoundedCornerShape(24.dp)
                Surface(
                    shape = shape,
                    color = MaterialTheme.colorScheme.surface,
                    border = if (!timerState.isRunning) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (timerState.isRunning) Modifier.animatedAccentBorder(true, 1.6.dp, shape)
                            else Modifier
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoPill(text = timerState.activePreset.labelBn)

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(220.dp)
                        ) {
                            BreathingTimerHalo(
                                active = timerState.isRunning,
                                color = MaterialTheme.colorScheme.primary,
                                size = 212.dp
                            )
                            CircularProgressIndicator(
                                progress = { 1f },
                                modifier = Modifier.size(196.dp),
                                strokeWidth = 10.dp,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                            CircularProgressIndicator(
                                progress = { smoothProgress },
                                modifier = Modifier.size(196.dp),
                                strokeWidth = 10.dp,
                                color = MaterialTheme.colorScheme.primary,
                                strokeCap = StrokeCap.Round
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formattedClock,
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("timer_clock_text")
                                )
                                if (timerState.finishedRecently) {
                                    Text(
                                        text = "সম্পন্ন!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (timerState.activePreset == TimerPreset.ANTI_SLUMP) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    AnimatedContent(
                                        targetState = timerState.currentMicroGoalBn,
                                        transitionSpec = { fadeIn(AppMotion.effectsSpring()) togetherWith fadeOut() },
                                        label = "micro_goal_swap",
                                        modifier = Modifier.weight(1f)
                                    ) { goal ->
                                        Text(
                                            text = goal,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    IconButton(
                                        onClick = onNextMicroGoal,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "পরিবর্তন",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = if (timerState.isRunning) onPause else onStart,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.4f)
                                    .heightIn(min = 52.dp)
                                    .testTag("timer_start_pause_button")
                            ) {
                                AnimatedContent(
                                    targetState = timerState.isRunning,
                                    transitionSpec = {
                                        (scaleIn(AppMotion.spatialSpring()) + fadeIn())
                                            .togetherWith(scaleOut() + fadeOut())
                                    },
                                    label = "play_pause_morph"
                                ) { running ->
                                    Icon(
                                        imageVector = if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = null
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(if (timerState.isRunning) "বিরতি" else "শুরু")
                            }

                            OutlinedButton(
                                onClick = onReset,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("timer_reset_button")
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("রিসেট")
                            }
                        }
                    }
                }
            }
        }

        // 2. Tactile Preset Pills
        item(key = "timer_presets") {
            StaggeredEntrance(index = 1) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TimerPreset.entries.forEach { preset ->
                        val selected = preset == timerState.activePreset
                        val bg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface,
                            animationSpec = AppMotion.effectsSpring(),
                            label = "preset_bg"
                        )
                        val fg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface,
                            animationSpec = AppMotion.effectsSpring(),
                            label = "preset_fg"
                        )
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = bg,
                            border = if (selected) null
                            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(13.dp))
                                .bouncyClickable(pressedScale = 0.93f) { onSelectPreset(preset) }
                                .heightIn(min = 44.dp)
                                .testTag("timer_preset_${preset.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = StudyIconMapper.timerPresetIcon(preset),
                                    contentDescription = null,
                                    tint = fg,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = preset.labelBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2b. Mid-Session Quick Note Capture (jot down tricky topics without stopping the timer)
        item(key = "timer_quick_note") {
            StaggeredEntrance(index = 2) {
                QuickDifficultNoteCard(
                    subjects = subjects,
                    recentNotes = recentNotes,
                    defaultToQuran = timerState.activePreset == TimerPreset.QURAN_DAUR,
                    initiallyExpanded = false,
                    tagPrefix = "timer_note",
                    onSaveNote = onAddQuickNote,
                    onOpenAllNotes = onOpenNotesTab
                )
            }
        }

        // 3. Session History
        if (sessions.isNotEmpty()) {
            item(key = "session_log_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "সেশন লগ",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${totalMinutesLogged.toBengali()} মি.",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            items(sessions, key = { it.id }) { session ->
                val dateLabel = SimpleDate.parseIso(session.dateIso)?.formatBengaliShort() ?: session.dateIso
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${session.labelBn} • $dateLabel",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        InfoPill(text = "${session.durationMinutes.toBengali()} মি.")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}
