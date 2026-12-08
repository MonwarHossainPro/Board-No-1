package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ErrorNoteEntity
import com.example.data.local.SubjectEntity
import com.example.data.model.ErrorCategory
import com.example.domain.toBengali
import com.example.ui.motion.AppMotion
import com.example.ui.motion.StudyIconMapper
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors

/**
 * Frictionless quick note-taking card so students can jot down difficult Quran ayahs,
 * Mutashabihat, or tricky Kitab topics in seconds during study or Quran Daur sessions.
 * Saves directly into the offline Room Error/Notes vault.
 */
@Composable
fun QuickDifficultNoteCard(
    subjects: List<SubjectEntity>,
    recentNotes: List<ErrorNoteEntity>,
    defaultToQuran: Boolean = false,
    initiallyExpanded: Boolean = false,
    tagPrefix: String = "quick_note",
    onSaveNote: (String, String, String, ErrorCategory, String, String) -> Unit,
    onOpenAllNotes: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var isQuranMode by remember { mutableStateOf(defaultToQuran) }
    var selectedPara by remember { mutableIntStateOf(1) }
    var selectedSubjectId by remember(subjects) {
        mutableStateOf(subjects.firstOrNull()?.id ?: "w1_hedayatun_nahu")
    }
    var selectedCategory by remember {
        mutableStateOf(if (defaultToQuran) ErrorCategory.MUTASHABIHAT else ErrorCategory.QAIDA_TARKIB)
    }
    var topicText by remember { mutableStateOf("") }
    var showDetailField by remember { mutableStateOf(false) }
    var detailText by remember { mutableStateOf("") }

    val chevronRot by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = AppMotion.snappySpring(),
        label = "quick_note_chevron"
    )

    val selectedSubject = remember(subjects, selectedSubjectId) {
        subjects.firstOrNull { it.id == selectedSubjectId } ?: subjects.firstOrNull()
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (expanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.36f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = AppMotion.snappySpring())
            .testTag("${tagPrefix}_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header bar (tap to expand/collapse unless initiallyExpanded in dedicated tab)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .bouncyClickable(pressedScale = 0.98f) { expanded = !expanded }
                    .padding(vertical = 2.dp)
                    .testTag("${tagPrefix}_header_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(semantic.goldBg)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BookmarkAdd,
                            contentDescription = "দ্রুত নোট",
                            tint = semantic.goldText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "কঠিন টপিক দ্রুত নোট",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isQuranMode) "দোরের আয়াত বা মুতাশাবিহাত লিখে রাখো"
                            else "পড়ার মাঝের কঠিন বিষয় ১ ট্যাপে সেভ করো",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "সংকুচিত করো" else "খুলো",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(22.dp)
                        .graphicsLayer { rotationZ = chevronRot }
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(AppMotion.effectsSpring()) + expandVertically(AppMotion.snappySpring()),
                exit = fadeOut(AppMotion.effectsSpring()) + shrinkVertically(AppMotion.snappySpring())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    // 1. Source Switch: Quran Daur vs Study Kitab
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = isQuranMode,
                            onClick = {
                                isQuranMode = true
                                selectedCategory = ErrorCategory.MUTASHABIHAT
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Mosque, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("কুরআন দোর") },
                            modifier = Modifier.testTag("${tagPrefix}_mode_quran")
                        )
                        FilterChip(
                            selected = !isQuranMode,
                            onClick = {
                                isQuranMode = false
                                if (selectedCategory == ErrorCategory.MUTASHABIHAT) {
                                    selectedCategory = ErrorCategory.QAIDA_TARKIB
                                }
                            },
                            leadingIcon = {
                                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text("কিতাব / পড়াশোনা") },
                            modifier = Modifier.testTag("${tagPrefix}_mode_kitab")
                        )
                    }

                    // 2. Quick Target Selector (Para stepper or Subject row)
                    if (isQuranMode) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoStories,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = "পারা ${selectedPara.toBengali()}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { selectedPara = (selectedPara - 1).coerceAtLeast(1) },
                                        enabled = selectedPara > 1,
                                        modifier = Modifier.testTag("${tagPrefix}_para_minus")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "আগের পারা")
                                    }
                                    IconButton(
                                        onClick = { selectedPara = (selectedPara + 1).coerceAtMost(30) },
                                        enabled = selectedPara < 30,
                                        modifier = Modifier.testTag("${tagPrefix}_para_plus")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "পরের পারা")
                                    }
                                }
                            }
                        }
                    } else if (subjects.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(subjects, key = { it.id }) { subject ->
                                FilterChip(
                                    selected = selectedSubject?.id == subject.id,
                                    onClick = { selectedSubjectId = subject.id },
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

                    // 3. Quick Category Pills
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(ErrorCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                leadingIcon = {
                                    Icon(
                                        imageVector = StudyIconMapper.errorCategoryIcon(cat),
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                label = { Text(cat.labelBn, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }

                    // 4. Instant Jot Input + Save CTA
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = topicText,
                            onValueChange = { topicText = it },
                            placeholder = {
                                Text(
                                    if (isQuranMode) "আয়াত / মুতাশাবিহাত লিখো..."
                                    else "কঠিন টপিক বা মাসআলা লিখো..."
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(13.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("${tagPrefix}_input")
                        )

                        Button(
                            onClick = {
                                val trimmed = topicText.trim()
                                if (trimmed.isNotEmpty()) {
                                    val targetType = if (isQuranMode) "QURAN_PARA" else "SUBJECT"
                                    val targetKey = if (isQuranMode) selectedPara.toString()
                                    else selectedSubject?.id ?: "w1_hedayatun_nahu"
                                    val targetLabel = if (isQuranMode) "পারা ${selectedPara.toBengali()}"
                                    else selectedSubject?.nameBn ?: "কিতাব"
                                    onSaveNote(
                                        targetType,
                                        targetKey,
                                        targetLabel,
                                        selectedCategory,
                                        trimmed,
                                        detailText.trim()
                                    )
                                    topicText = ""
                                    detailText = ""
                                    showDetailField = false
                                }
                            },
                            enabled = topicText.isNotBlank(),
                            shape = RoundedCornerShape(13.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("${tagPrefix}_save_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "নোট সেভ", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("সেভ")
                        }
                    }

                    // Optional detail toggle + open full notes shortcut
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showDetailField = !showDetailField },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (showDetailField) "বিস্তারিত লুকাও" else "+ সমাধান / ব্যাখ্যা যোগ",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        if (onOpenAllNotes != null && recentNotes.isNotEmpty()) {
                            TextButton(
                                onClick = onOpenAllNotes,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                modifier = Modifier.testTag("${tagPrefix}_view_all")
                            ) {
                                Text(
                                    text = "সব নোট (${recentNotes.size.toBengali()})",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = showDetailField) {
                        OutlinedTextField(
                            value = detailText,
                            onValueChange = { detailText = it },
                            placeholder = { Text("সঠিক উত্তর বা মনে রাখার ক্লু (ঐচ্ছিক)") },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("${tagPrefix}_detail_input")
                        )
                    }

                    // Compact recent quick notes preview when embedded outside ErrorNotebookModule
                    if (onOpenAllNotes != null && recentNotes.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            recentNotes.take(2).forEach { note ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .bouncyClickable(pressedScale = 0.98f, onClick = onOpenAllNotes)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        InfoPill(text = note.targetLabelBn)
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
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
}
