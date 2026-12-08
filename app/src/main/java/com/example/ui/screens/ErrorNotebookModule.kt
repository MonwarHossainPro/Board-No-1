package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ErrorNoteEntity
import com.example.data.model.ErrorCategory
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.components.QuickDifficultNoteCard
import com.example.ui.motion.AnimatedCheckCircle
import com.example.ui.motion.AppMotion
import com.example.ui.motion.SlidingSegmentedPill
import com.example.ui.motion.StudyIconMapper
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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "quick_note_composer") {
            QuickDifficultNoteCard(
                subjects = uiState.subjects,
                recentNotes = uiState.errorNotes,
                defaultToQuran = false,
                initiallyExpanded = true,
                tagPrefix = "vault_quick_note",
                onSaveNote = onAddErrorNote,
                onOpenAllNotes = null
            )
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
                        leadingIcon = {
                            Icon(
                                imageVector = StudyIconMapper.errorCategoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text(cat.labelBn) }
                    )
                }
            }
        }

        if (filteredNotes.isEmpty()) {
            item(key = "empty_errors") {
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
                            contentDescription = "খালি নোটখাতা",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = if (uiState.errorNotes.isEmpty()) "কঠিন টপিক বা মুতাশাবিহাত এখানে দ্রুত নোট করে রাখো।"
                            else "এই ফিল্টারে কোনো নোট পাওয়া যায়নি।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredNotes, key = { it.id }) { note ->
                MotionErrorNoteCard(
                    note = note,
                    onToggleMastered = { onToggleMastered(note) },
                    onDelete = { onDeleteNote(note.id) },
                    modifier = Modifier.animateItem()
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
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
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
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = AppMotion.snappySpring())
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
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        leadingIcon = StudyIconMapper.errorCategoryIcon(category)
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
