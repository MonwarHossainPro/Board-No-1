package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.toBengali
import com.example.notifications.SrsNotificationEngine
import com.example.ui.motion.AppMotion
import com.example.ui.theme.LocalSemanticColors

private enum class PendingNotifAction { ENABLE, SEND_NOW }

private data class ReminderTimePreset(val labelBn: String, val hour: Int, val minute: Int)

private val REMINDER_TIME_PRESETS = listOf(
    ReminderTimePreset("ফজর ৬:০০", 6, 0),
    ReminderTimePreset("আসর ৪:৩০", 16, 30),
    ReminderTimePreset("রাত ৮:৩০", 20, 30)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SrsNotificationControlCard(
    enabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    upcomingDatesCount: Int,
    nextDueDateBn: String?,
    todayDueCount: Int,
    onSetEnabled: (Boolean) -> Unit,
    onSelectTime: (Int, Int) -> Unit,
    onTriggerNow: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    var pendingAction by remember { mutableStateOf<PendingNotifAction?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val action = pendingAction
        pendingAction = null
        if (granted) {
            when (action) {
                PendingNotifAction.ENABLE -> onSetEnabled(true)
                PendingNotifAction.SEND_NOW -> onTriggerNow()
                null -> Unit
            }
        } else {
            onNotify("নোটিফিকেশন চালু করতে অনুমতি প্রয়োজন।")
        }
    }

    fun runWithNotificationPermission(action: PendingNotifAction, block: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !SrsNotificationEngine.hasNotificationPermission(context)
        ) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            block()
        }
    }

    val containerBg by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = AppMotion.effectsSpring(),
        label = "srs_notif_card_bg"
    )
    val badgeBg by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = AppMotion.effectsSpring(),
        label = "srs_notif_badge_bg"
    )
    val badgeFg by animateColorAsState(
        targetValue = if (enabled) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = AppMotion.effectsSpring(),
        label = "srs_notif_badge_fg"
    )

    val statusText = remember(enabled, upcomingDatesCount, nextDueDateBn) {
        if (enabled) {
            val base = "চালু • ${upcomingDatesCount.toBengali()} দিন শিডিউল"
            if (nextDueDateBn != null) "$base • পরবর্তী: $nextDueDateBn" else base
        } else {
            "বন্ধ • +১, +৩, +৭, +২১ দিনে অ্যালার্ট"
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = AppMotion.snappySpring())
            .testTag("srs_notification_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(badgeBg)
                ) {
                    Icon(
                        imageVector = if (enabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = "১-৩-৭-২১ নোটিফিকেশন",
                        tint = badgeFg,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "১-৩-৭-২১ রিমাইন্ডার",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (todayDueCount > 0) {
                            InfoPill(
                                text = "আজ ${todayDueCount.toBengali()}টি",
                                containerColor = semantic.yellowBg,
                                contentColor = semantic.yellowText
                            )
                        }
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Switch(
                    checked = enabled,
                    onCheckedChange = { turnOn ->
                        if (turnOn) {
                            runWithNotificationPermission(PendingNotifAction.ENABLE) {
                                onSetEnabled(true)
                            }
                        } else {
                            onSetEnabled(false)
                        }
                    },
                    modifier = Modifier.testTag("srs_notification_toggle")
                )
            }

            AnimatedVisibility(
                visible = enabled,
                enter = fadeIn(AppMotion.effectsSpring()) + expandVertically(AppMotion.snappySpring()),
                exit = fadeOut(AppMotion.effectsSpring()) + shrinkVertically(AppMotion.snappySpring())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        REMINDER_TIME_PRESETS.forEach { preset ->
                            val selected = reminderHour == preset.hour && reminderMinute == preset.minute
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTime(preset.hour, preset.minute) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
                                label = { Text(preset.labelBn, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("srs_time_chip_${preset.hour}_${preset.minute}")
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            runWithNotificationPermission(PendingNotifAction.SEND_NOW) {
                                onTriggerNow()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("srs_trigger_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (todayDueCount > 0) {
                                "এখনই ${todayDueCount.toBengali()}টি রিভিশন অ্যালার্ট পাঠাও"
                            } else {
                                "এখনই টেস্ট নোটিফিকেশন পাঠাও"
                            }
                        )
                    }
                }
            }
        }
    }
}
