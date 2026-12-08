package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.KitabSrsEntity
import com.example.data.local.SubjectEntity
import com.example.data.model.SrsInterval
import com.example.domain.SimpleDate
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.components.SprintDatePickerDialog
import com.example.ui.motion.StudyIconMapper
import com.example.ui.viewmodel.TrackerUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MotionKitabSrsSubTab(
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
                        leadingIcon = {
                            Icon(
                                imageVector = StudyIconMapper.subjectIcon(subject.id),
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text(subject.nameBn, maxLines = 1) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty_kitab_srs") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_notes_empty_1796706014718),
                            contentDescription = "খালি রিভিশন তালিকা",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = "কোনো কিতাব টপিক যোগ করা হয়নি। উপরে ট্যাপ করে +১, +৩, +৭, +২১ রিভিশন শুরু করো।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val baseDate = SimpleDate.parseIso(item.completedDateIso)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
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
                                InfoPill(
                                    text = subjectNameMap[item.subjectId] ?: item.subjectId,
                                    leadingIcon = StudyIconMapper.subjectIcon(item.subjectId)
                                )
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
