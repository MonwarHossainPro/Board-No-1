package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SubjectEntity
import com.example.data.model.RoadmapPhase
import com.example.data.model.SubjectTag
import com.example.data.seed.InitialDataSeeder
import com.example.domain.toBengali
import com.example.ui.components.InfoPill
import com.example.ui.components.SubjectTagBadge
import com.example.ui.motion.AnimatedCheckCircle
import com.example.ui.motion.AnimatedCounterText
import com.example.ui.motion.AppMotion
import com.example.ui.motion.SmoothProgressBar
import com.example.ui.motion.StaggeredEntrance
import com.example.ui.motion.StudyIconMapper
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.viewmodel.TrackerUiState
import kotlin.math.roundToInt

@Composable
fun RoadmapSubjectsModule(
    uiState: TrackerUiState,
    onUpdateProgress: (SubjectEntity, Int) -> Unit,
    onUpdateTag: (SubjectEntity, SubjectTag) -> Unit,
    onUpdateMantiqPages: (SubjectEntity, Int) -> Unit,
    onAddChapter: (SubjectEntity, String, SubjectTag) -> Unit,
    onToggleChapterDone: (SubjectEntity, String) -> Unit,
    onCycleChapterTag: (SubjectEntity, String) -> Unit,
    onDeleteChapter: (SubjectEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var roadmapExpanded by remember { mutableStateOf(false) }
    val mantiqSubject = uiState.subjects.firstOrNull { it.id == InitialDataSeeder.MANTIQ_SUBJECT_ID }
    val avgProgress = if (uiState.subjects.isEmpty()) 0
    else uiState.subjects.sumOf { it.progressPercent } / uiState.subjects.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Illustrated Overall Syllabus Progress Card
        item(key = "syllabus_overview") {
            StaggeredEntrance(index = 0) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(106.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_study_dawn_1796706398711),
                                contentDescription = "পড়াশোনার টেবিল",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xCC112A22)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "মোট সিলেবাস (৮ কিতাব)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                AnimatedCounterText(
                                    text = "${avgProgress.toBengali()}%",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF86EFAC)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SmoothProgressBar(progress = avgProgress / 100f, height = 9.dp)
                        }
                    }
                }
            }
        }

        // 2. Fluid Spring-Animated Roadmap Accordion
        item(key = "roadmap_section") {
            StaggeredEntrance(index = 1) {
                val chevronRotation by animateFloatAsState(
                    targetValue = if (roadmapExpanded) 180f else 0f,
                    animationSpec = AppMotion.snappySpring(),
                    label = "roadmap_chevron"
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = AppMotion.snappySpring())
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .bouncyClickable(pressedScale = 0.98f) { roadmapExpanded = !roadmapExpanded }
                                .padding(vertical = 3.dp)
                                .testTag("toggle_roadmap_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Map,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "৪৩ দিনের রোডম্যাপ",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ExpandMore,
                                contentDescription = "রোডম্যাপ",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.graphicsLayer { rotationZ = chevronRotation }
                            )
                        }

                        AnimatedVisibility(
                            visible = roadmapExpanded,
                            enter = fadeIn(AppMotion.effectsSpring()) + expandVertically(AppMotion.snappySpring()),
                            exit = fadeOut(AppMotion.effectsSpring()) + shrinkVertically(AppMotion.snappySpring())
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                InitialDataSeeder.roadmapPhases.forEach { phase ->
                                    CleanPhaseCard(
                                        phase = phase,
                                        isCurrent = phase.id == uiState.activePhaseId
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Animated 50-Page Mantiq Counter
        if (mantiqSubject != null) {
            item(key = "mantiq_50_page_counter") {
                StaggeredEntrance(index = 2) {
                    MotionMantiqCounter(
                        subject = mantiqSubject,
                        onUpdatePages = { pages -> onUpdateMantiqPages(mantiqSubject, pages) }
                    )
                }
            }
        }

        // 4. All 8 Subject Cards
        items(uiState.subjects, key = { it.id }) { subject ->
            MotionSubjectCard(
                subject = subject,
                onUpdateProgress = { onUpdateProgress(subject, it) },
                onUpdateTag = { onUpdateTag(subject, it) },
                onAddChapter = { title, tag -> onAddChapter(subject, title, tag) },
                onToggleChapterDone = { chId -> onToggleChapterDone(subject, chId) },
                onCycleChapterTag = { chId -> onCycleChapterTag(subject, chId) },
                onDeleteChapter = { chId -> onDeleteChapter(subject, chId) }
            )
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun CleanPhaseCard(phase: RoadmapPhase, isCurrent: Boolean) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = phase.badgeBn,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = phase.dateRangeBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            phase.bulletsBn.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MotionMantiqCounter(
    subject: SubjectEntity,
    onUpdatePages: (Int) -> Unit
) {
    val pages = subject.mantiqPagesRead.coerceIn(0, 50)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mantiq_page_counter_card")
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "মানতিক + উসুল (৫০ পৃ.)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    AnimatedCounterText(
                        text = "${pages.toBengali()} / ৫০",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            SmoothProgressBar(progress = pages / 50f, height = 8.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { onUpdatePages(pages - 1) },
                    enabled = pages > 0,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("mantiq_minus_1")
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "কমাও", modifier = Modifier.size(16.dp))
                    Text("১")
                }
                FilledTonalButton(
                    onClick = { onUpdatePages(pages + 1) },
                    enabled = pages < 50,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("mantiq_plus_1")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "বাড়াও", modifier = Modifier.size(16.dp))
                    Text("১")
                }
                Button(
                    onClick = { onUpdatePages(pages + 3) },
                    enabled = pages < 50,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("mantiq_plus_3")
                ) {
                    Text("+৩")
                }
                Button(
                    onClick = { onUpdatePages(pages + 4) },
                    enabled = pages < 50,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .testTag("mantiq_plus_4")
                ) {
                    Text("+৪")
                }
            }
        }
    }
}

@Composable
private fun MotionSubjectCard(
    subject: SubjectEntity,
    onUpdateProgress: (Int) -> Unit,
    onUpdateTag: (SubjectTag) -> Unit,
    onAddChapter: (String, SubjectTag) -> Unit,
    onToggleChapterDone: (String) -> Unit,
    onCycleChapterTag: (String) -> Unit,
    onDeleteChapter: (String) -> Unit
) {
    val semantic = LocalSemanticColors.current
    val currentTag = SubjectTag.fromCode(subject.statusTag)
    val chapters = remember(subject.chaptersJson) {
        InitialDataSeeder.decodeChapters(subject.chaptersJson)
    }
    var expanded by remember { mutableStateOf(false) }
    var newChapterTitle by remember { mutableStateOf("") }
    var newChapterTag by remember { mutableStateOf(SubjectTag.RED) }
    var sliderVal by remember(subject.progressPercent) { mutableStateOf(subject.progressPercent.toFloat()) }

    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = AppMotion.snappySpring(),
        label = "subj_chevron"
    )

    val priorityColors = when (subject.priorityGroup) {
        "WEAK" -> semantic.redBg to semantic.redText
        "SHORT" -> semantic.yellowBg to semantic.yellowText
        else -> semantic.greenBg to semantic.greenText
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = AppMotion.snappySpring())
            .testTag("subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(priorityColors.first)
                    ) {
                        Icon(
                            imageVector = StudyIconMapper.subjectIcon(subject.id),
                            contentDescription = subject.nameBn,
                            tint = priorityColors.second,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.nameBn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(3.dp))
                        InfoPill(
                            text = subject.categoryBadgeBn,
                            containerColor = priorityColors.first,
                            contentColor = priorityColors.second
                        )
                    }
                }
                AnimatedCounterText(
                    text = "${sliderVal.roundToInt().toBengali()}%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Slider(
                value = sliderVal,
                onValueChange = { sliderVal = it },
                onValueChangeFinished = { onUpdateProgress(sliderVal.roundToInt()) },
                valueRange = 0f..100f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subject_slider_${subject.id}")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SubjectTag.entries.forEach { tag ->
                        SubjectTagBadge(
                            tag = tag,
                            selected = tag == currentTag,
                            onClick = { onUpdateTag(tag) }
                        )
                    }
                }

                val doneCh = chapters.count { it.isDone }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .bouncyClickable(pressedScale = 0.94f) { expanded = !expanded }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("chapters_toggle_${subject.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "অধ্যায় (${doneCh.toBengali()}/${chapters.size.toBengali()})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "অধ্যায়",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(AppMotion.effectsSpring()) + expandVertically(AppMotion.snappySpring()),
                exit = fadeOut(AppMotion.effectsSpring()) + shrinkVertically(AppMotion.snappySpring())
            ) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = subject.strategyBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(10.dp)
                    )

                    chapters.forEach { ch ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedCheckCircle(
                                checked = ch.isDone,
                                onToggle = { onToggleChapterDone(ch.id) },
                                size = 22.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = ch.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (ch.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )
                            SubjectTagBadge(
                                tag = ch.tag,
                                selected = true,
                                onClick = { onCycleChapterTag(ch.id) }
                            )
                            IconButton(
                                onClick = { onDeleteChapter(ch.id) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "মুছো",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newChapterTitle,
                            onValueChange = { newChapterTitle = it },
                            placeholder = { Text("নতুন অধ্যায়...") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                if (newChapterTitle.isNotBlank()) {
                                    onAddChapter(newChapterTitle, newChapterTag)
                                    newChapterTitle = ""
                                }
                            },
                            enabled = newChapterTitle.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "যোগ", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
