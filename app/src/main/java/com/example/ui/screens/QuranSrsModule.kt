package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.data.model.ErrorCategory
import com.example.data.model.SrsInterval
import com.example.domain.SimpleDate
import com.example.domain.toBengali
import com.example.ui.components.QuickDifficultNoteCard
import com.example.ui.components.SprintAndKhatamProgressCard
import com.example.ui.components.SrsNotificationControlCard
import com.example.ui.motion.AnimatedCheckCircle
import com.example.ui.motion.AppMotion
import com.example.ui.motion.SlidingSegmentedPill
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.viewmodel.TrackerUiState

private enum class ParaFilter(val labelBn: String) {
    ALL("সব"),
    PENDING("বাকি"),
    DONE("সম্পন্ন"),
    WEAK("দুর্বল")
}

@Composable
fun QuranSrsModule(
    uiState: TrackerUiState,
    onAutoSchedule30Paras: () -> Unit,
    onToggleParaInitial: (QuranParaEntity) -> Unit,
    onToggleParaSrs: (QuranParaEntity, SrsInterval) -> Unit,
    onToggleWeakPara: (QuranParaEntity) -> Unit,
    onUpdateParaNote: (QuranParaEntity, String) -> Unit,
    onAddKitabSrs: (String, String, String) -> Unit,
    onToggleKitabSrs: (KitabSrsEntity, SrsInterval) -> Unit,
    onDeleteKitabSrs: (Long) -> Unit,
    onSetSrsNotificationsEnabled: (Boolean) -> Unit,
    onSetSrsReminderTime: (Int, Int) -> Unit,
    onTriggerNotificationNow: () -> Unit,
    onAddQuickNote: (String, String, String, ErrorCategory, String, String) -> Unit,
    onNavigateToNotes: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        SrsNotificationControlCard(
            enabled = uiState.srsNotificationsEnabled,
            reminderHour = uiState.srsReminderHour,
            reminderMinute = uiState.srsReminderMinute,
            upcomingDatesCount = uiState.upcomingSrsDatesCount,
            nextDueDateBn = uiState.nextSrsDateBn,
            todayDueCount = uiState.dueSrsAlerts.size,
            onSetEnabled = onSetSrsNotificationsEnabled,
            onSelectTime = onSetSrsReminderTime,
            onTriggerNow = onTriggerNotificationNow,
            onNotify = onNotify,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
        )

        SlidingSegmentedPill(
            items = listOf("কুরআন (৩০ পারা)", "কিতাব ১-৩-৭-২১"),
            selectedIndex = selectedSubTab,
            onSelect = { selectedSubTab = it },
            tagPrefix = "quran_subtab",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )

        AnimatedContent(
            targetState = selectedSubTab,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(AppMotion.snappySpring()) { dir * it / 5 } + fadeIn(AppMotion.effectsSpring()))
                    .togetherWith(
                        slideOutHorizontally(AppMotion.snappySpring()) { -dir * it / 5 } + fadeOut(AppMotion.effectsSpring())
                    )
            },
            label = "quran_kitab_switch",
            modifier = Modifier.weight(1f)
        ) { tabIdx ->
            if (tabIdx == 0) {
                MotionQuranDaurSubTab(
                    uiState = uiState,
                    onAutoSchedule30Paras = onAutoSchedule30Paras,
                    onToggleParaInitial = onToggleParaInitial,
                    onToggleParaSrs = onToggleParaSrs,
                    onToggleWeakPara = onToggleWeakPara,
                    onUpdateParaNote = onUpdateParaNote,
                    onAddQuickNote = onAddQuickNote,
                    onNavigateToNotes = onNavigateToNotes
                )
            } else {
                MotionKitabSrsSubTab(
                    uiState = uiState,
                    onAddKitabSrs = onAddKitabSrs,
                    onToggleKitabSrs = onToggleKitabSrs,
                    onDeleteKitabSrs = onDeleteKitabSrs
                )
            }
        }
    }
}

@Composable
private fun MotionQuranDaurSubTab(
    uiState: TrackerUiState,
    onAutoSchedule30Paras: () -> Unit,
    onToggleParaInitial: (QuranParaEntity) -> Unit,
    onToggleParaSrs: (QuranParaEntity, SrsInterval) -> Unit,
    onToggleWeakPara: (QuranParaEntity) -> Unit,
    onUpdateParaNote: (QuranParaEntity, String) -> Unit,
    onAddQuickNote: (String, String, String, ErrorCategory, String, String) -> Unit,
    onNavigateToNotes: () -> Unit
) {
    var filter by remember { mutableStateOf(ParaFilter.ALL) }
    val doneCount = uiState.quranParas.count { it.initialCompleted }
    val weakCount = uiState.quranParas.count { it.isWeakPara }

    val filteredParas = remember(uiState.quranParas, filter) {
        when (filter) {
            ParaFilter.ALL -> uiState.quranParas
            ParaFilter.PENDING -> uiState.quranParas.filterNot { it.initialCompleted }
            ParaFilter.DONE -> uiState.quranParas.filter { it.initialCompleted }
            ParaFilter.WEAK -> uiState.quranParas.filter { it.isWeakPara }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "quran_editorial_banner") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_quran_banner_1796706005154),
                        contentDescription = "কুরআন দোর",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x220F2E23), Color(0xCC0F2E23))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "রমজান প্রস্তুতি • ১.৫ খতম দোর",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "প্রতিদিন ১ পারা + ১-৩-৭-২১ রিভিশন",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${doneCount.toBengali()}/৩০ পারা",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF86EFAC),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        item(key = "khatam_progress") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SprintAndKhatamProgressCard(
                    sprintDayNumber = uiState.sprintDayNumber,
                    daysUntilExam = uiState.daysUntilExam,
                    quranParas = uiState.quranParas
                )
                Button(
                    onClick = onAutoSchedule30Paras,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("auto_schedule_30_paras_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("অটো শিডিউল (৮ ডিসে. – ৬ জানু.)")
                }
            }
        }

        item(key = "quran_quick_note") {
            QuickDifficultNoteCard(
                subjects = uiState.subjects,
                recentNotes = uiState.errorNotes.filter { it.targetType == "QURAN_PARA" },
                defaultToQuran = true,
                initiallyExpanded = false,
                tagPrefix = "quran_note",
                onSaveNote = onAddQuickNote,
                onOpenAllNotes = onNavigateToNotes
            )
        }

        item(key = "salah_reminder") {
            val semantic = LocalSemanticColors.current
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = semantic.goldBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = null,
                        tint = semantic.goldText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "সুন্নত ও নফল নামাজে আজকের দোর তিলাওয়াত করো।",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.goldText
                    )
                }
            }
        }

        item(key = "para_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ParaFilter.entries) { pf ->
                    FilterChip(
                        selected = filter == pf,
                        onClick = { filter = pf },
                        label = {
                            val label = if (pf == ParaFilter.WEAK && weakCount > 0) {
                                "${pf.labelBn} (${weakCount.toBengali()})"
                            } else pf.labelBn
                            Text(label)
                        }
                    )
                }
            }
        }

        if (filteredParas.isEmpty()) {
            item(key = "empty_paras") {
                Text(
                    text = "কোনো পারা পাওয়া যায়নি।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            items(filteredParas, key = { it.paraNumber }) { para ->
                MotionQuranParaCard(
                    para = para,
                    referenceDate = uiState.selectedDate,
                    onToggleInitial = { onToggleParaInitial(para) },
                    onToggleSrs = { interval -> onToggleParaSrs(para, interval) },
                    onToggleWeak = { onToggleWeakPara(para) },
                    onSaveNote = { note -> onUpdateParaNote(para, note) },
                    modifier = Modifier.animateItem()
                )
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MotionQuranParaCard(
    para: QuranParaEntity,
    referenceDate: SimpleDate,
    onToggleInitial: () -> Unit,
    onToggleSrs: (SrsInterval) -> Unit,
    onToggleWeak: () -> Unit,
    onSaveNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val baseDate = remember(para.initialDateIso) { para.initialDateIso?.let { SimpleDate.parseIso(it) } }
    var noteExpanded by remember { mutableStateOf(false) }
    var noteDraft by remember(para.mutashabihatNote) { mutableStateOf(para.mutashabihatNote) }

    val cardBg by animateColorAsState(
        targetValue = if (para.initialCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = AppMotion.effectsSpring(),
        label = "para_bg"
    )
    val flagScale by animateFloatAsState(
        targetValue = if (para.isWeakPara) 1.15f else 1f,
        animationSpec = AppMotion.spatialSpring(),
        label = "flag_pop"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (para.isWeakPara) semantic.redText.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = AppMotion.snappySpring())
            .testTag("quran_para_card_${para.paraNumber}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .bouncyClickable(pressedScale = 0.97f, onClick = onToggleInitial)
                ) {
                    AnimatedCheckCircle(
                        checked = para.initialCompleted,
                        onToggle = onToggleInitial,
                        size = 24.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "পারা ${para.paraNumber.toBengali()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (baseDate != null) {
                            Text(
                                text = baseDate.formatBengaliShort(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { noteExpanded = !noteExpanded }) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = "মুতাশাবিহাত নোট",
                            tint = if (para.mutashabihatNote.isNotBlank()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleWeak) {
                        Icon(
                            imageVector = if (para.isWeakPara) Icons.Default.Flag else Icons.Outlined.Flag,
                            contentDescription = "দুর্বল পারা",
                            tint = if (para.isWeakPara) semantic.redText
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.graphicsLayer {
                                scaleX = flagScale
                                scaleY = flagScale
                            }
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MotionSrsChip(SrsInterval.DAY_1, para.rev1Done, baseDate?.plusDays(1), referenceDate) {
                    onToggleSrs(SrsInterval.DAY_1)
                }
                MotionSrsChip(SrsInterval.DAY_3, para.rev3Done, baseDate?.plusDays(3), referenceDate) {
                    onToggleSrs(SrsInterval.DAY_3)
                }
                MotionSrsChip(SrsInterval.DAY_7, para.rev7Done, baseDate?.plusDays(7), referenceDate) {
                    onToggleSrs(SrsInterval.DAY_7)
                }
                MotionSrsChip(SrsInterval.DAY_21, para.rev21Done, baseDate?.plusDays(21), referenceDate) {
                    onToggleSrs(SrsInterval.DAY_21)
                }
            }

            if (para.mutashabihatNote.isNotBlank() && !noteExpanded) {
                Text(
                    text = para.mutashabihatNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(
                visible = noteExpanded,
                enter = fadeIn(AppMotion.effectsSpring()) + expandVertically(AppMotion.snappySpring()),
                exit = fadeOut(AppMotion.effectsSpring()) + shrinkVertically(AppMotion.snappySpring())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        placeholder = { Text("মুতাশাবিহাত নোট...") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onSaveNote(noteDraft)
                            noteExpanded = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("সেভ")
                    }
                }
            }
        }
    }
}

@Composable
internal fun MotionSrsChip(
    interval: SrsInterval,
    done: Boolean,
    dueDate: SimpleDate?,
    referenceDate: SimpleDate,
    onClick: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val isDue = !done && dueDate != null && dueDate <= referenceDate

    val bg by animateColorAsState(
        targetValue = when {
            done -> semantic.greenBg
            isDue -> semantic.yellowBg
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = AppMotion.effectsSpring(),
        label = "srs_bg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            done -> semantic.greenText
            isDue -> semantic.yellowText
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = AppMotion.effectsSpring(),
        label = "srs_fg"
    )

    Surface(
        shape = RoundedCornerShape(9.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = if (done || isDue) 0.42f else 0.14f)),
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .bouncyClickable(pressedScale = 0.92f, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (done) {
                Icon(Icons.Default.Check, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = if (dueDate != null) "${interval.labelBn} (${dueDate.formatBengaliShort()})" else interval.labelBn,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (done || isDue) FontWeight.Bold else FontWeight.Medium,
                color = fg
            )
        }
    }
}
