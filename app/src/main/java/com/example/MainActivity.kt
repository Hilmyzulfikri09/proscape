package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.PrioSpaceRepository
import com.example.model.FocusMode
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CounselingScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.HabitAssessmentSheet
import com.example.ui.screens.MatrixScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileGoalDialog
import com.example.ui.screens.ReflectionScreen
import com.example.ui.theme.PrioSpaceTheme
import com.example.viewmodel.PrioSpaceViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_MATRIX = "matrix"
const val ROUTE_FOCUS = "focus"
const val ROUTE_REFLECTION = "reflection"
const val ROUTE_COUNSELING = "counseling"

private data class PrioDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    PrioDestination(
        route = ROUTE_DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_dashboard"
    ),
    PrioDestination(
        route = ROUTE_MATRIX,
        labelRes = R.string.nav_matrix,
        selectedIcon = Icons.Rounded.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        testTag = "nav_matrix"
    ),
    PrioDestination(
        route = ROUTE_FOCUS,
        labelRes = R.string.nav_focus,
        selectedIcon = Icons.Rounded.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_focus"
    ),
    PrioDestination(
        route = ROUTE_REFLECTION,
        labelRes = R.string.nav_reflection,
        selectedIcon = Icons.Rounded.SelfImprovement,
        unselectedIcon = Icons.Outlined.SelfImprovement,
        testTag = "nav_reflection"
    ),
    PrioDestination(
        route = ROUTE_COUNSELING,
        labelRes = R.string.nav_counseling,
        selectedIcon = Icons.Rounded.SupportAgent,
        unselectedIcon = Icons.Outlined.SupportAgent,
        testTag = "nav_counseling"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrioSpaceTheme {
                PrioSpaceApp()
            }
        }
    }
}

@Composable
fun PrioSpaceApp(auth: FirebaseAuth = Firebase.auth) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            MainFeatureShell(
                currentUserId = user.uid,
                initialDisplayName = user.displayName ?: "Pelajar",
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

@Composable
private fun MainFeatureShell(
    currentUserId: String,
    initialDisplayName: String,
    onSignOut: () -> Unit
) {
    val viewModel: PrioSpaceViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                PrioSpaceViewModel(
                    repository = PrioSpaceRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val assessmentsState by viewModel.assessmentsState.collectAsStateWithLifecycle()
    val sessionsState by viewModel.focusSessionsState.collectAsStateWithLifecycle()
    val reflectionsState by viewModel.reflectionsState.collectAsStateWithLifecycle()
    val counselingState by viewModel.counselingState.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_DASHBOARD
    val snackbarHostState = remember { SnackbarHostState() }

    var showProfileDialog by remember { mutableStateOf(false) }
    var showAssessmentSheet by remember { mutableStateOf(false) }
    var manualOnboardingOpen by remember { mutableStateOf(false) }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val shouldShowInitialOnboarding = profile != null && !profile.onboardingDone

    if (shouldShowInitialOnboarding || manualOnboardingOpen) {
        OnboardingScreen(
            initialFocusGoalMinutes = (profile?.dailyFocusGoalMinutes ?: 60L).toInt(),
            initialTaskGoal = (profile?.dailyTaskGoal ?: 4L).toInt(),
            canDismiss = manualOnboardingOpen && !shouldShowInitialOnboarding,
            onDismiss = { manualOnboardingOpen = false },
            onComplete = { focusMin, taskGoal ->
                viewModel.completeOnboarding(focusMin, taskGoal)
                manualOnboardingOpen = false
            }
        )
        return
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_DASHBOARD,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize()
                    ) {
                        composable(ROUTE_DASHBOARD) {
                            DashboardScreen(
                                profileState = profileState,
                                tasksState = tasksState,
                                assessmentsState = assessmentsState,
                                sessionsState = sessionsState,
                                reflectionsState = reflectionsState,
                                todayDateKey = viewModel.todayDateKey,
                                onOpenProfileDialog = { showProfileDialog = true },
                                onOpenAssessmentSheet = { showAssessmentSheet = true },
                                onOpenMatrixTab = { navigateToTab(ROUTE_MATRIX) },
                                onStartFocusForTask = { task, mode ->
                                    viewModel.prepareFocusForTask(task, mode)
                                    navigateToTab(ROUTE_FOCUS)
                                },
                                onOpenReflectionTab = { navigateToTab(ROUTE_REFLECTION) }
                            )
                        }
                        composable(ROUTE_MATRIX) {
                            MatrixScreen(
                                tasksState = tasksState,
                                onAddTask = viewModel::addTask,
                                onUpdateTask = viewModel::updateTask,
                                onToggleDone = viewModel::toggleTaskDone,
                                onMoveQuadrant = viewModel::moveTaskQuadrant,
                                onDeleteTask = viewModel::deleteTask,
                                onFocusTask = { task ->
                                    viewModel.prepareFocusForTask(task, FocusMode.KLASIK_25)
                                    navigateToTab(ROUTE_FOCUS)
                                }
                            )
                        }
                        composable(ROUTE_FOCUS) {
                            FocusScreen(
                                timerState = timerState,
                                tasksState = tasksState,
                                sessionsState = sessionsState,
                                todayDateKey = viewModel.todayDateKey,
                                onSelectMode = viewModel::selectFocusMode,
                                onSelectTask = viewModel::selectFocusTask,
                                onToggleRunning = viewModel::toggleTimerRunning,
                                onReset = viewModel::resetTimer,
                                onFinishEarly = viewModel::finishAndLogCurrentSession,
                                onDismissCompleteBanner = viewModel::clearTimerCompletionMessage
                            )
                        }
                        composable(ROUTE_REFLECTION) {
                            ReflectionScreen(
                                reflectionsState = reflectionsState,
                                onSaveReflection = viewModel::addReflection,
                                onDeleteReflection = viewModel::deleteReflection
                            )
                        }
                        composable(ROUTE_COUNSELING) {
                            CounselingScreen(
                                counselingState = counselingState,
                                assessmentsState = assessmentsState,
                                onSubmitRequest = viewModel::submitCounselingRequest,
                                onUpdateStatus = viewModel::updateCounselingRequest,
                                onDeleteRequest = viewModel::deleteCounselingRequest
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAssessmentSheet) {
        HabitAssessmentSheet(
            onDismiss = { showAssessmentSheet = false },
            onSubmit = { start, focus, priority, rhythm, distraction ->
                viewModel.submitHabitAssessment(start, focus, priority, rhythm, distraction)
                showAssessmentSheet = false
            }
        )
    }

    if (showProfileDialog) {
        ProfileGoalDialog(
            profile = profile,
            onDismiss = { showProfileDialog = false },
            onSave = { name, focusMin, taskGoal, remEnabled, remHour, remMin ->
                viewModel.updateProfileSettings(name, focusMin, taskGoal, remEnabled, remHour, remMin)
                showProfileDialog = false
            },
            onReopenOnboarding = {
                showProfileDialog = false
                manualOnboardingOpen = true
            },
            onSignOut = {
                showProfileDialog = false
                onSignOut()
            }
        )
    }
}
