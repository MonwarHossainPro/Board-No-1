package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.ErrorNoteEntity
import com.example.data.local.SubjectEntity
import com.example.data.model.ErrorCategory
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.motion.AnimatedCheckCircle
import com.example.ui.motion.AppMotion
import com.example.ui.motion.SlidingSegmentedPill
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.viewmodel.TrackerUiState

@Composable
fun ErrorNotebookModule(
    uiState: TrackerUiState,
    onAddErrorNote: (String, String, String, ErrorCategory, String, String) -> Unit,
    onToggleMastered: (ErrorNoteEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ErrorCategory?>(null) }
    var masteredFilter by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    val masteredCount = uiState.errorNotes.count { it.isMastered }
    val pendingCount = uiState.errorNotes.size - masteredCount

    val filteredNotes = remember(uiState.errorNotes, searchQuery, selectedCategory, masteredFilter) {
        uiState.errorNotes.filter { note ->
            val matchMastered = when (masteredFilter) {
                1 -> !note.isMastered
                2 -> note.isMastered
                else -> true
            }
            val matchCategory = selectedCategory == null || note.categoryCode == selectedCategory?.code
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() ||
                note.title.contains(q, ignoreCase = true) ||
                note.detail.contains(q, ignoreCase = true) ||
                note.targetLabelBn.contains(q, ignoreCase = true) ||
                ErrorCategory.fromCode(note.categoryCode).labelBn.contains(q, ignoreCase = true)
            matchMastered && matchCategory && matchQuery
        }
    }

    if (showAddDialog) {
        AddErrorNoteDialog(
            subjects = uiState.subjects,
            onSave = { targetType, targetKey, targetLabel, category, title, detail ->
                onAddErrorNote(targetType, targetKey, targetLabel, category, title, detail)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "add_error_btn") {
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("add_error_note_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("নোট যোগ করো")
            }
        }

        item(key = "error_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("খুঁজুন...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "খুঁজুন") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "মুছুন")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("error_search_input")
            )
        }

        item(key = "mastered_filter_row") {
            SlidingSegmentedPill(
                items = listOf(
                    "সব (${uiState.errorNotes.size.toBengali()})",
                    "বাকি (${pendingCount.toBengali()})",
                    "আয়ত্ত (${masteredCount.toBengali()})"
                ),
                selectedIndex = masteredFilter,
                onSelect = { masteredFilter = it },
                tagPrefix = "error_filter"
            )
        }

        item(key = "category_filter_row") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("সব ধরন") }
                    )
                }
                items(ErrorCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.labelBn) }
                    )
                }
            }
        }

        if (filteredNotes.isEmpty()) {
            item(key = "empty_errors") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (uiState.errorNotes.isEmpty()) "খাতা খালি।" else "কোনো নোট পাওয়া যায়নি।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filteredNotes, key = { it.id }) { note ->
                MotionErrorNoteCard(
                    note = note,
                    onToggleMastered = { onToggleMastered(note) },
                    onDelete = { onDeleteNote(note.id) }
                )
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun MotionErrorNoteCard(
    note: ErrorNoteEntity,
    onToggleMastered: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val category = ErrorCategory.fromCode(note.categoryCode)
    val cardBg by animateColorAsState(
        targetValue = if (note.isMastered) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = AppMotion.effectsSpring(),
        label = "err_bg"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .bouncyClickable(pressedScale = 0.98f, onClick = onToggleMastered)
            .testTag("toggle_mastered_${note.id}")
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    InfoPill(text = note.targetLabelBn)
                    InfoPill(
                        text = category.labelBn,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "মুছুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.Top) {
                AnimatedCheckCircle(
                    checked = note.isMastered,
                    onToggle = onToggleMastered,
                    size = 22.dp,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textDecoration = if (note.isMastered) TextDecoration.LineThrough else TextDecoration.None
                    )
                    if (note.detail.isNotBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = note.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (note.isMastered) {
                    Text(
                        text = "আয়ত্ত",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.greenText
                    )
                }
            }
        }
    }
}

@Composable
private fun AddErrorNoteDialog(
    subjects: List<SubjectEntity>,
    onSave: (String, String, String, ErrorCategory, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var targetType by remember { mutableStateOf("SUBJECT") }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull()) }
    var selectedPara by remember { mutableIntStateOf(1) }
    var selectedCategory by remember { mutableStateOf(ErrorCategory.QAIDA_TARKIB) }
    var title by remember { mutableStateOf("") }
    var detail by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন নোট") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = targetType == "SUBJECT",
                        onClick = { targetType = "SUBJECT" },
                        label = { Text("কিতাব") }
                    )
                    FilterChip(
                        selected = targetType == "QURAN_PARA",
                        onClick = {
                            targetType = "QURAN_PARA"
                            selectedCategory = ErrorCategory.MUTASHABIHAT
                        },
                        label = { Text("পারা ১–৩০") }
                    )
                }

                if (targetType == "SUBJECT") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subjects, key = { it.id }) { s ->
                            FilterChip(
                                selected = selectedSubject?.id == s.id,
                                onClick = { selectedSubject = s },
                                label = { Text(s.nameBn, maxLines = 1) }
                            )
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items((1..30).toList()) { p ->
                            FilterChip(
                                selected = selectedPara == p,
                                onClick = { selectedPara = p },
                                label = { Text("পারা ${p.toBengali()}") }
                            )
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ErrorCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.labelBn) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("ভুলের বিষয় / আয়াত") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    placeholder = { Text("সঠিক সমাধান (ঐচ্ছিক)") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val key = if (targetType == "SUBJECT") selectedSubject?.id ?: "w1_hedayatun_nahu"
                    else selectedPara.toString()
                    val label = if (targetType == "SUBJECT") selectedSubject?.nameBn ?: "কিতাব"
                    else "পারা ${selectedPara.toBengali()}"
                    onSave(targetType, key, label, selectedCategory, title, detail)
                },
                enabled = title.isNotBlank()
            ) { Text("সেভ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}
