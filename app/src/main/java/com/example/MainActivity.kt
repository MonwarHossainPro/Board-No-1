package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppTab
import com.example.domain.toBengaliDigits
import com.example.notifications.SrsNotificationEngine
import com.example.ui.motion.AppMotion
import com.example.ui.motion.bouncyClickable
import com.example.ui.screens.DashboardModule
import com.example.ui.screens.ErrorNotebookModule
import com.example.ui.screens.QuranSrsModule
import com.example.ui.screens.RoadmapSubjectsModule
import com.example.ui.screens.TimerModule
import com.example.ui.screens.TipsBackupModule
import com.example.ui.theme.BoardQuranTrackerTheme
import com.example.ui.viewmodel.TimerUiState
import com.example.ui.viewmodel.TrackerUiState
import com.example.ui.viewmodel.TrackerViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: TrackerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val timerState by viewModel.timerState.collectAsStateWithLifecycle()
            val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.isDarkTheme) {
                if (uiState.isDarkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    )
                }
            }

            BoardQuranTrackerTheme(darkTheme = uiState.isDarkTheme) {
                MasterTrackerRoot(
                    viewModel = viewModel,
                    uiState = uiState,
                    timerState = timerState,
                    activeTab = activeTab
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.getStringExtra(SrsNotificationEngine.EXTRA_OPEN_TAB) == "quran_srs") {
            viewModel.selectTab(AppTab.QURAN_SRS)
            intent.removeExtra(SrsNotificationEngine.EXTRA_OPEN_TAB)
        }
    }
}

@Composable
private fun MasterTrackerRoot(
    viewModel: TrackerViewModel,
    uiState: TrackerUiState,
    timerState: TimerUiState,
    activeTab: AppTab
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = activeTab != AppTab.TODAY) {
        viewModel.selectTab(AppTab.TODAY)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useSideRail = maxWidth >= 720.dp

        if (useSideRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Spacer(Modifier.height(12.dp))
                    AppTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { Icon(tabIcon(tab, selected), contentDescription = tab.labelBn) },
                            label = { Text(tab.labelBn, maxLines = 1) },
                            modifier = Modifier.testTag("nav_tab_${tab.route}")
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        TrackerTopBar(
                            activeTab = activeTab,
                            isDarkTheme = uiState.isDarkTheme,
                            timerState = timerState,
                            onToggleTheme = { viewModel.toggleDarkTheme(!uiState.isDarkTheme) },
                            onOpenTimer = { viewModel.selectTab(AppTab.TIMER) }
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedTabHost(
                            activeTab = activeTab,
                            uiState = uiState,
                            timerState = timerState,
                            viewModel = viewModel,
                            modifier = Modifier.widthIn(max = 880.dp)
                        )
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TrackerTopBar(
                        activeTab = activeTab,
                        isDarkTheme = uiState.isDarkTheme,
                        timerState = timerState,
                        onToggleTheme = { viewModel.toggleDarkTheme(!uiState.isDarkTheme) },
                        onOpenTimer = { viewModel.selectTab(AppTab.TIMER) }
                    )
                },
                bottomBar = {
                    FloatingGlassDockBar(
                        activeTab = activeTab,
                        dueAlertCount = uiState.dueSrsAlerts.size,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                },
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                AnimatedTabHost(
                    activeTab = activeTab,
                    uiState = uiState,
                    timerState = timerState,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun TrackerTopBar(
    activeTab: AppTab,
    isDarkTheme: Boolean,
    timerState: TimerUiState,
    onToggleTheme: () -> Unit,
    onOpenTimer: () -> Unit
) {
    val headerTitle = when (activeTab) {
        AppTab.TODAY -> "আজ"
        AppTab.SUBJECTS -> "কিতাব ও রোডম্যাপ"
        AppTab.QURAN_SRS -> "কুরআন ও ১-৩-৭-২১"
        AppTab.TIMER -> "টাইমার"
        AppTab.ERROR_VAULT -> "Error খাতা"
        AppTab.TIPS_BACKUP -> "টিপস ও ব্যাকআপ"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedContent(
                targetState = headerTitle,
                transitionSpec = {
                    fadeIn(AppMotion.effectsSpring()) togetherWith fadeOut(AppMotion.effectsSpring())
                },
                label = "topbar_title",
                modifier = Modifier.weight(1f)
            ) { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (timerState.isRunning && activeTab != AppTab.TIMER) {
                    val m = (timerState.remainingSeconds / 60).toString().padStart(2, '0')
                    val s = (timerState.remainingSeconds % 60).toString().padStart(2, '0')
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .bouncyClickable(pressedScale = 0.93f, onClick = onOpenTimer)
                            .testTag("running_timer_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "চলমান টাইমার",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "$m:$s".toBengaliDigits(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("top_theme_toggle")
                    ) {
                        AnimatedContent(
                            targetState = isDarkTheme,
                            transitionSpec = {
                                (scaleIn(AppMotion.spatialSpring()) + fadeIn())
                                    .togetherWith(scaleOut() + fadeOut())
                            },
                            label = "theme_icon_morph"
                        ) { dark ->
                            Icon(
                                imageVector = if (dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (dark) "লাইট মোড" else "ডার্ক মোড",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassDockBar(
    activeTab: AppTab,
    dueAlertCount: Int,
    onSelectTab: (AppTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val tint by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = AppMotion.effectsSpring(),
                        label = "nav_tint_${tab.route}"
                    )
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else androidx.compose.ui.graphics.Color.Transparent,
                        animationSpec = AppMotion.effectsSpring(),
                        label = "nav_pill_${tab.route}"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = AppMotion.spatialSpring(),
                        label = "nav_scale_${tab.route}"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .bouncyClickable(pressedScale = 0.92f) { onSelectTab(tab) }
                            .padding(vertical = 3.dp)
                            .testTag("nav_tab_${tab.route}")
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(pillBg)
                                    .padding(horizontal = 11.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = tabIcon(tab, selected),
                                    contentDescription = tab.labelBn,
                                    tint = tint,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                            }
                            if (tab == AppTab.TODAY && dueAlertCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.labelBn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedTabHost(
    activeTab: AppTab,
    uiState: TrackerUiState,
    timerState: TimerUiState,
    viewModel: TrackerViewModel,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = activeTab,
        transitionSpec = {
            val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
            (slideInHorizontally(AppMotion.snappySpring()) { dir * it / 7 } + fadeIn(AppMotion.effectsSpring()))
                .togetherWith(
                    slideOutHorizontally(AppMotion.snappySpring()) { -dir * it / 7 } + fadeOut(AppMotion.effectsSpring())
                )
        },
        label = "main_tab_motion",
        modifier = modifier
    ) { tab ->
        when (tab) {
            AppTab.TODAY -> DashboardModule(
                uiState = uiState,
                onSelectDate = viewModel::selectDate,
                onSelectDayMode = viewModel::setDayMode,
                onToggleRoutineBlock = viewModel::toggleRoutineBlock,
                onCompleteDueAlert = viewModel::completeDueAlert,
                onLaunchTenMinRestart = viewModel::launchTenMinuteRestart,
                onLaunchGamingTimer = viewModel::launchGamingTimer,
                onAddQuickNote = viewModel::addErrorNote,
                onNavigateTab = viewModel::selectTab
            )

            AppTab.SUBJECTS -> RoadmapSubjectsModule(
                uiState = uiState,
                onUpdateProgress = viewModel::updateSubjectProgress,
                onUpdateTag = viewModel::updateSubjectTag,
                onUpdateMantiqPages = viewModel::updateMantiqPages,
                onAddChapter = viewModel::addChapter,
                onToggleChapterDone = viewModel::toggleChapterDone,
                onCycleChapterTag = viewModel::cycleChapterTag,
                onDeleteChapter = viewModel::deleteChapter
            )

            AppTab.QURAN_SRS -> QuranSrsModule(
                uiState = uiState,
                onAutoSchedule30Paras = viewModel::autoSchedule30Paras,
                onToggleParaInitial = viewModel::toggleParaInitial,
                onToggleParaSrs = viewModel::toggleParaSrs,
                onToggleWeakPara = viewModel::toggleWeakPara,
                onUpdateParaNote = viewModel::updateParaNote,
                onAddKitabSrs = viewModel::addKitabSrsItem,
                onToggleKitabSrs = viewModel::toggleKitabSrs,
                onDeleteKitabSrs = viewModel::deleteKitabSrs,
                onSetSrsNotificationsEnabled = viewModel::setSrsNotificationsEnabled,
                onSetSrsReminderTime = viewModel::setSrsReminderTime,
                onTriggerNotificationNow = viewModel::triggerDueSrsNotificationNow,
                onAddQuickNote = viewModel::addErrorNote,
                onNavigateToNotes = { viewModel.selectTab(AppTab.ERROR_VAULT) },
                onNotify = viewModel::notifyMessage
            )

            AppTab.TIMER -> TimerModule(
                timerState = timerState,
                sessions = uiState.timerSessions,
                subjects = uiState.subjects,
                recentNotes = uiState.errorNotes,
                onSelectPreset = { viewModel.selectTimerPreset(it, autoStart = false) },
                onStart = viewModel::startTimer,
                onPause = viewModel::pauseTimer,
                onReset = viewModel::resetTimer,
                onNextMicroGoal = viewModel::nextMicroGoal,
                onAddQuickNote = viewModel::addErrorNote,
                onOpenNotesTab = { viewModel.selectTab(AppTab.ERROR_VAULT) }
            )

            AppTab.ERROR_VAULT -> ErrorNotebookModule(
                uiState = uiState,
                onAddErrorNote = viewModel::addErrorNote,
                onToggleMastered = viewModel::toggleErrorMastered,
                onDeleteNote = viewModel::deleteErrorNote
            )

            AppTab.TIPS_BACKUP -> TipsBackupModule(
                isDarkTheme = uiState.isDarkTheme,
                onToggleDarkTheme = viewModel::toggleDarkTheme,
                onExportJson = viewModel::exportBackupJson,
                onImportJson = viewModel::importBackupJson,
                onResetAll = viewModel::resetAllData,
                onNotify = viewModel::notifyMessage
            )
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.TODAY -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AppTab.SUBJECTS -> if (selected) Icons.Filled.Book else Icons.Outlined.Book
    AppTab.QURAN_SRS -> if (selected) Icons.Filled.AutoStories else Icons.Outlined.AutoStories
    AppTab.TIMER -> if (selected) Icons.Filled.Timer else Icons.Outlined.Timer
    AppTab.ERROR_VAULT -> if (selected) Icons.Filled.EditNote else Icons.Outlined.EditNote
    AppTab.TIPS_BACKUP -> if (selected) Icons.Filled.Psychology else Icons.Outlined.Psychology
}
