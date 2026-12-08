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
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.data.local.SubjectEntity
import com.example.data.model.SrsInterval
import com.example.domain.SimpleDate
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.components.SprintAndKhatamProgressCard
import com.example.ui.components.SprintDatePickerDialog
import com.example.ui.motion.AnimatedCheckCircle
import com.example.ui.motion.AnimatedCounterText
import com.example.ui.motion.AppMotion
import com.example.ui.motion.SlidingSegmentedPill
import com.example.ui.motion.SmoothProgressBar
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
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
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
                    onUpdateParaNote = onUpdateParaNote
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
    onUpdateParaNote: (QuranParaEntity, String) -> Unit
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
                    onSaveNote = { note -> onUpdateParaNote(para, note) }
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
    onSaveNote: (String) -> Unit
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
        modifier = Modifier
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
private fun MotionSrsChip(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MotionKitabSrsSubTab(
    uiState: TrackerUiState,
    onAddKitabSrs: (String, String, String) -> Unit,
    onToggleKitabSrs: (KitabSrsEntity, SrsInterval) -> Unit,
    onDeleteKitabSrs: (Long) -> Unit
) {
    var selectedSubjectFilter by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val subjectNameMap = remember(uiState.subjects) {
        uiState.subjects.associate { it.id to it.nameBn }
    }
    val filtered = remember(uiState.kitabSrsItems, selectedSubjectFilter) {
        if (selectedSubjectFilter == null) uiState.kitabSrsItems
        else uiState.kitabSrsItems.filter { it.subjectId == selectedSubjectFilter }
    }

    if (showAddDialog) {
        AddKitabSrsDialog(
            subjects = uiState.subjects,
            defaultDate = uiState.selectedDate,
            onAdd = { subjectId, topic, dateIso ->
                onAddKitabSrs(subjectId, topic, dateIso)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "add_kitab_srs_cta") {
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("add_kitab_srs_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("টপিক যোগ করো")
            }
        }

        item(key = "kitab_srs_filters") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubjectFilter == null,
                        onClick = { selectedSubjectFilter = null },
                        label = { Text("সব (${uiState.kitabSrsItems.size.toBengali()})") }
                    )
                }
                items(uiState.subjects, key = { it.id }) { subject ->
                    FilterChip(
                        selected = selectedSubjectFilter == subject.id,
                        onClick = { selectedSubjectFilter = subject.id },
                        label = { Text(subject.nameBn, maxLines = 1) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty_kitab_srs") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "কোনো টপিক যোগ করা হয়নি।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val baseDate = SimpleDate.parseIso(item.completedDateIso)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                InfoPill(text = subjectNameMap[item.subjectId] ?: item.subjectId)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = item.topicTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = { onDeleteKitabSrs(item.id) }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "মুছো",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MotionSrsChip(SrsInterval.DAY_1, item.rev1Done, baseDate?.plusDays(1), uiState.selectedDate) {
                                onToggleKitabSrs(item, SrsInterval.DAY_1)
                            }
                            MotionSrsChip(SrsInterval.DAY_3, item.rev3Done, baseDate?.plusDays(3), uiState.selectedDate) {
                                onToggleKitabSrs(item, SrsInterval.DAY_3)
                            }
                            MotionSrsChip(SrsInterval.DAY_7, item.rev7Done, baseDate?.plusDays(7), uiState.selectedDate) {
                                onToggleKitabSrs(item, SrsInterval.DAY_7)
                            }
                            MotionSrsChip(SrsInterval.DAY_21, item.rev21Done, baseDate?.plusDays(21), uiState.selectedDate) {
                                onToggleKitabSrs(item, SrsInterval.DAY_21)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun AddKitabSrsDialog(
    subjects: List<SubjectEntity>,
    defaultDate: SimpleDate,
    onAdd: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSubjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "") }
    var topicTitle by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(defaultDate) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        SprintDatePickerDialog(
            selectedDate = selectedDate,
            onSelectDate = { selectedDate = it },
            onDismiss = { showDatePicker = false }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("টপিক যোগ করো") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(subjects, key = { it.id }) { subj ->
                        FilterChip(
                            selected = selectedSubjectId == subj.id,
                            onClick = { selectedSubjectId = subj.id },
                            label = { Text(subj.nameBn, maxLines = 1) }
                        )
                    }
                }
                OutlinedTextField(
                    value = topicTitle,
                    onValueChange = { topicTitle = it },
                    placeholder = { Text("অধ্যায় বা টপিকের নাম") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                FilledTonalButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(selectedDate.formatBengaliDayMonthYear())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(selectedSubjectId, topicTitle, selectedDate.toIsoString()) },
                enabled = topicTitle.isNotBlank() && selectedSubjectId.isNotBlank()
            ) {
                Text("সেভ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}
