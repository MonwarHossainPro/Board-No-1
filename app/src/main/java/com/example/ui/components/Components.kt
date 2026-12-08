package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.SubjectTag
import com.example.domain.SimpleDate
import com.example.domain.SprintCalendarEngine
import com.example.domain.toBengali
import com.example.ui.motion.AppMotion
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors

/**
 * Subtle animated gradient shimmer border for unlocked rewards & active focus frames.
 */
fun Modifier.animatedAccentBorder(
    enabled: Boolean = true,
    borderWidth: Dp = 1.6.dp,
    shape: Shape = RoundedCornerShape(18.dp)
): Modifier = composed {
    if (!enabled) return@composed this
    val semantic = LocalSemanticColors.current
    val transition = rememberInfiniteTransition(label = "accent_border")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_shift"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            semantic.borderAccentA,
            semantic.borderAccentB,
            semantic.borderAccentC,
            semantic.borderAccentB
        ),
        start = Offset(shift, 0f),
        end = Offset(shift + 360f, 220f)
    )
    this.border(width = borderWidth, brush = brush, shape = shape)
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (icon != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun SubjectTagBadge(
    tag: SubjectTag,
    selected: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val (fg, bg) = when (tag) {
        SubjectTag.RED -> semantic.redText to semantic.redBg
        SubjectTag.YELLOW -> semantic.yellowText to semantic.yellowBg
        SubjectTag.GREEN -> semantic.greenText to semantic.greenBg
    }
    val container by animateColorAsState(
        targetValue = if (selected) bg else Color.Transparent,
        animationSpec = AppMotion.effectsSpring(),
        label = "tag_bg"
    )
    val content by animateColorAsState(
        targetValue = if (selected) fg else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = AppMotion.effectsSpring(),
        label = "tag_fg"
    )
    val border = if (selected) BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)

    Surface(
        shape = RoundedCornerShape(50),
        color = container,
        border = border,
        modifier = modifier
            .then(
                if (onClick != null) Modifier
                    .clip(RoundedCornerShape(50))
                    .bouncyClickable(pressedScale = 0.93f, onClick = onClick)
                    .heightIn(min = 32.dp)
                else Modifier
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(fg)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = tag.labelBn,
                style = MaterialTheme.typography.labelMedium,
                color = content,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun InfoPill(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SprintDatePickerDialog(
    selectedDate: SimpleDate,
    onSelectDate: (SimpleDate) -> Unit,
    onDismiss: () -> Unit
) {
    val dates = SprintCalendarEngine.allSprintDates
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "তারিখ নির্বাচন (৮ ডিসে. – ১৯ জানু.)",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
            ) {
                items(dates, key = { it.toIsoString() }) { date ->
                    val isSelected = date == selectedDate
                    val dayNum = SprintCalendarEngine.sprintDayNumber(date)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClickable(pressedScale = 0.92f) {
                                onSelectDate(date)
                                onDismiss()
                            }
                            .semantics(mergeDescendants = true) {}
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "দিন ${dayNum.toBengali()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = date.formatBengaliShort(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("বন্ধ") }
        }
    )
}
