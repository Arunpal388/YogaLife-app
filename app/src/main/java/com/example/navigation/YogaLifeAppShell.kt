package com.example.navigation

import android.net.Uri
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SelfImprovement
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.YogaCatalogSeed
import com.example.domain.models.UiState
import com.example.localization.LocalAppStrings
import com.example.presentation.YogaLifeViewModel
import com.example.presentation.asanas.AsanaDetailScreen
import com.example.presentation.asanas.AsanasListScreen
import com.example.presentation.auth.ExperienceSetupScreen
import com.example.presentation.auth.signOutWithCleanup
import com.example.presentation.challenges.PlanDetailScreen
import com.example.presentation.challenges.PracticeHubScreen
import com.example.presentation.challenges.YogaTimerScreen
import com.example.presentation.home.HomeDashboardScreen
import com.example.presentation.meditation.MeditationScreen
import com.example.presentation.nutrition.NutritionWellnessScreen
import com.example.presentation.pranayama.PranayamaScreen
import com.example.presentation.profile.AdminContentScreen
import com.example.presentation.profile.ProfileSettingsScreen
import com.example.presentation.profile.RemindersScreen
import com.example.presentation.progress.PersonalizedPlanScreen
import com.example.presentation.progress.ProgressScreen
import com.example.presentation.yoga.YogaLibraryScreen
import com.example.presentation.yoga.YogaSessionDetailScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

object YogaRoutes {
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val PRACTICE = "practice"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val SESSION_DETAIL = "session_detail/{sessionId}"
    const val ASANAS = "asanas"
    const val ASANA_DETAIL = "asana_detail/{asanaId}"
    const val MEDITATION = "meditation?sleep={sleep}"
    const val PRANAYAMA = "pranayama"
    const val PLAN_DETAIL = "plan_detail/{planId}"
    const val TIMER = "timer?title={title}&minutes={minutes}&itemId={itemId}"
    const val NUTRITION = "nutrition"
    const val PERSONALIZED = "personalized"
    const val REMINDERS = "reminders"
    const val ADMIN = "admin"

    fun sessionDetail(id: String) = "session_detail/${Uri.encode(id)}"
    fun asanaDetail(id: String) = "asana_detail/${Uri.encode(id)}"
    fun meditation(sleep: Boolean = false) = "meditation?sleep=$sleep"
    fun planDetail(id: String) = "plan_detail/${Uri.encode(id)}"
    fun timer(title: String = "Mindful Yoga Practice", minutes: Int = 15, itemId: String = "custom_timer") =
        "timer?title=${Uri.encode(title)}&minutes=$minutes&itemId=${Uri.encode(itemId)}"
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun YogaLifeAppShell(
    viewModel: YogaLifeViewModel
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressLogsState.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val challengeProgressState by viewModel.challengeProgressState.collectAsStateWithLifecycle()
    val remindersState by viewModel.remindersState.collectAsStateWithLifecycle()
    val adminContentState by viewModel.adminContentState.collectAsStateWithLifecycle()
    val localPrefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val sessions by viewModel.allYogaSessions.collectAsStateWithLifecycle()
    val categories by viewModel.allCategories.collectAsStateWithLifecycle()
    val asanas by viewModel.allAsanas.collectAsStateWithLifecycle()
    val meditations by viewModel.allMeditations.collectAsStateWithLifecycle()
    val plans by viewModel.allPlans.collectAsStateWithLifecycle()
    val articles by viewModel.allArticles.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val recommendedSessions by viewModel.personalizedRecommendations.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val progressLogs = (progressState as? UiState.Success)?.data ?: emptyList()
    val favorites = (favoritesState as? UiState.Success)?.data ?: emptyList()
    val challengeProgress = (challengeProgressState as? UiState.Success)?.data ?: emptyList()
    val reminders = (remindersState as? UiState.Success)?.data ?: emptyList()
    val adminItems = (adminContentState as? UiState.Success)?.data ?: emptyList()

    // First-time authenticated onboarding setup
    if (profile != null && !profile.onboardingCompleted) {
        ExperienceSetupScreen(
            initialName = profile.displayName.ifBlank { Firebase.auth.currentUser?.displayName ?: "Friend" },
            onComplete = { level, mins, time, goals ->
                viewModel.updateProfilePreferences(
                    experienceLevel = level,
                    dailyMinutesGoal = mins,
                    preferredTime = time,
                    wellnessGoals = goals,
                    onboardingCompleted = true
                )
            }
        )
        return
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val navItems = listOf(
        TopNavItem(YogaRoutes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        TopNavItem(YogaRoutes.EXPLORE, strings.navExplore, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_explore"),
        TopNavItem(YogaRoutes.PRACTICE, strings.navPractice, Icons.Filled.SelfImprovement, Icons.Outlined.SelfImprovement, "nav_practice"),
        TopNavItem(YogaRoutes.PROGRESS, strings.navProgress, Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_progress"),
        TopNavItem(YogaRoutes.PROFILE, strings.navProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )

    val topLevelRoutes = remember { navItems.map { it.route }.toSet() }
    val showTopLevelNav = currentRoute in topLevelRoutes

    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag(item.testTag)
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
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = YogaRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(YogaRoutes.HOME) {
                        HomeDashboardScreen(
                            userName = profile?.displayName ?: Firebase.auth.currentUser?.displayName ?: "Practitioner",
                            analytics = analytics,
                            recommendedSessions = recommendedSessions,
                            popularSessions = sessions.filter { it.popular }.ifEmpty { sessions.take(5) },
                            meditations = meditations,
                            asanas = asanas,
                            isAdmin = viewModel.isAdmin,
                            onOpenSession = { navController.navigate(YogaRoutes.sessionDetail(it)) },
                            onOpenAsana = { navController.navigate(YogaRoutes.asanaDetail(it)) },
                            onOpenYogaLibrary = { navigateTab(YogaRoutes.EXPLORE) },
                            onOpenAsanasList = { navController.navigate(YogaRoutes.ASANAS) },
                            onOpenMeditation = { navController.navigate(YogaRoutes.meditation(false)) },
                            onOpenPranayama = { navController.navigate(YogaRoutes.PRANAYAMA) },
                            onOpenPlans = { navigateTab(YogaRoutes.PRACTICE) },
                            onOpenTimer = { navController.navigate(YogaRoutes.timer()) },
                            onOpenNutrition = { navController.navigate(YogaRoutes.NUTRITION) },
                            onOpenSleep = { navController.navigate(YogaRoutes.meditation(true)) },
                            onOpenPersonalized = { navController.navigate(YogaRoutes.PERSONALIZED) },
                            onOpenReminders = { navController.navigate(YogaRoutes.REMINDERS) },
                            onOpenAdmin = { navController.navigate(YogaRoutes.ADMIN) }
                        )
                    }

                    composable(YogaRoutes.EXPLORE) {
                        YogaLibraryScreen(
                            sessions = sessions,
                            categories = categories,
                            favorites = favorites,
                            onOpenSession = { navController.navigate(YogaRoutes.sessionDetail(it)) },
                            onToggleFavorite = { s -> viewModel.toggleFavorite(s.id, "YOGA", s.title) },
                            onOpenAsanas = { navController.navigate(YogaRoutes.ASANAS) },
                            onOpenNutrition = { navController.navigate(YogaRoutes.NUTRITION) },
                            onOpenSleep = { navController.navigate(YogaRoutes.meditation(true)) }
                        )
                    }

                    composable(YogaRoutes.PRACTICE) {
                        PracticeHubScreen(
                            plans = plans,
                            challengeProgress = challengeProgress,
                            onOpenTimer = { navController.navigate(YogaRoutes.timer()) },
                            onOpenMeditation = { navController.navigate(YogaRoutes.meditation(false)) },
                            onOpenPranayama = { navController.navigate(YogaRoutes.PRANAYAMA) },
                            onOpenPlanDetail = { navController.navigate(YogaRoutes.planDetail(it)) }
                        )
                    }

                    composable(YogaRoutes.PROGRESS) {
                        ProgressScreen(
                            analytics = analytics,
                            logs = progressLogs,
                            onOpenPersonalized = { navController.navigate(YogaRoutes.PERSONALIZED) },
                            onOpenTimer = { navController.navigate(YogaRoutes.timer()) }
                        )
                    }

                    composable(YogaRoutes.PROFILE) {
                        ProfileSettingsScreen(
                            profile = profile,
                            localPrefs = localPrefs,
                            isAdmin = viewModel.isAdmin,
                            onUpdateLevel = { lvl -> viewModel.updateProfilePreferences(experienceLevel = lvl) },
                            onToggleDarkMode = { viewModel.setDarkMode(it) },
                            onToggleSound = { viewModel.setSoundEnabled(it) },
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onOpenReminders = { navController.navigate(YogaRoutes.REMINDERS) },
                            onOpenPersonalized = { navController.navigate(YogaRoutes.PERSONALIZED) },
                            onOpenAdmin = { navController.navigate(YogaRoutes.ADMIN) },
                            onSignOut = {
                                signOutWithCleanup(credentialManager, scope)
                            },
                            onDeleteAccount = {
                                viewModel.deleteAccountData {
                                    signOutWithCleanup(credentialManager, scope)
                                }
                            }
                        )
                    }

                    composable(
                        route = YogaRoutes.SESSION_DETAIL,
                        arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
                    ) { entry ->
                        val id = entry.arguments?.getString("sessionId") ?: ""
                        val session = sessions.firstOrNull { it.id == id } ?: sessions.first()
                        val isFav = favorites.any { it.itemId == session.id && it.itemType == "YOGA" }
                        YogaSessionDetailScreen(
                            session = session,
                            isFavorite = isFav,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = { viewModel.toggleFavorite(session.id, "YOGA", session.title) },
                            onStartTimer = { t, mins, itemId ->
                                navController.navigate(YogaRoutes.timer(t, mins, itemId))
                            }
                        )
                    }

                    composable(YogaRoutes.ASANAS) {
                        AsanasListScreen(
                            asanas = asanas,
                            favorites = favorites,
                            onBack = { navController.popBackStack() },
                            onOpenAsana = { navController.navigate(YogaRoutes.asanaDetail(it)) },
                            onToggleFavorite = { a -> viewModel.toggleFavorite(a.id, "ASANA", a.sanskritName) }
                        )
                    }

                    composable(
                        route = YogaRoutes.ASANA_DETAIL,
                        arguments = listOf(navArgument("asanaId") { type = NavType.StringType })
                    ) { entry ->
                        val id = entry.arguments?.getString("asanaId") ?: ""
                        val asana = asanas.firstOrNull { it.id == id } ?: asanas.first()
                        val isFav = favorites.any { it.itemId == asana.id && it.itemType == "ASANA" }
                        AsanaDetailScreen(
                            asana = asana,
                            isFavorite = isFav,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = { viewModel.toggleFavorite(asana.id, "ASANA", asana.sanskritName) },
                            onPracticePose = { t, mins, itemId ->
                                navController.navigate(YogaRoutes.timer(t, mins, itemId))
                            }
                        )
                    }

                    composable(
                        route = YogaRoutes.MEDITATION,
                        arguments = listOf(navArgument("sleep") { type = NavType.BoolType; defaultValue = false })
                    ) { entry ->
                        val sleepOnly = entry.arguments?.getBoolean("sleep") ?: false
                        MeditationScreen(
                            sessions = meditations,
                            favorites = favorites,
                            historyLogs = progressLogs,
                            soundEnabled = localPrefs.soundEnabled,
                            initialSleepFilter = sleepOnly,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = { m -> viewModel.toggleFavorite(m.id, "MEDITATION", m.title) },
                            onLogCompleted = { m, mins ->
                                viewModel.logPractice(m.id, m.title, "MEDITATION", mins)
                            }
                        )
                    }

                    composable(YogaRoutes.PRANAYAMA) {
                        PranayamaScreen(
                            exercises = YogaCatalogSeed.pranayamaExercises,
                            soundEnabled = localPrefs.soundEnabled,
                            onBack = { navController.popBackStack() },
                            onLogPractice = { ex, mins ->
                                viewModel.logPractice(ex.id, ex.name, "PRANAYAMA", mins)
                            }
                        )
                    }

                    composable(
                        route = YogaRoutes.PLAN_DETAIL,
                        arguments = listOf(navArgument("planId") { type = NavType.StringType })
                    ) { entry ->
                        val id = entry.arguments?.getString("planId") ?: ""
                        val plan = plans.firstOrNull { it.id == id } ?: plans.first()
                        val prog = challengeProgress.firstOrNull { it.challengeId == plan.id }
                        PlanDetailScreen(
                            plan = plan,
                            progress = prog,
                            onBack = { navController.popBackStack() },
                            onMarkDayComplete = { p, d -> viewModel.completePlanDay(p, d) },
                            onStartDayTimer = { t, mins, itemId ->
                                navController.navigate(YogaRoutes.timer(t, mins, itemId))
                            }
                        )
                    }

                    composable(
                        route = YogaRoutes.TIMER,
                        arguments = listOf(
                            navArgument("title") { type = NavType.StringType; defaultValue = "Mindful Yoga Practice" },
                            navArgument("minutes") { type = NavType.IntType; defaultValue = 15 },
                            navArgument("itemId") { type = NavType.StringType; defaultValue = "custom_timer" }
                        )
                    ) { entry ->
                        val title = entry.arguments?.getString("title") ?: "Mindful Yoga Practice"
                        val mins = entry.arguments?.getInt("minutes") ?: 15
                        val itemId = entry.arguments?.getString("itemId") ?: "custom_timer"
                        YogaTimerScreen(
                            initialTitle = title,
                            initialDurationMinutes = mins,
                            initialItemId = itemId,
                            soundEnabled = localPrefs.soundEnabled,
                            onBack = { navController.popBackStack() },
                            onLogCompleted = { id, t, m ->
                                viewModel.logPractice(id, t, "YOGA", m)
                            }
                        )
                    }

                    composable(YogaRoutes.NUTRITION) {
                        NutritionWellnessScreen(
                            articles = articles,
                            favorites = favorites,
                            hydrationCups = localPrefs.hydrationCups,
                            onUpdateHydration = { viewModel.updateHydration(it) },
                            onToggleFavorite = { a -> viewModel.toggleFavorite(a.id, "ARTICLE", a.title) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(YogaRoutes.PERSONALIZED) {
                        PersonalizedPlanScreen(
                            profile = profile,
                            recommendedSessions = recommendedSessions,
                            onBack = { navController.popBackStack() },
                            onSavePreferences = { lvl, mins, time, goals ->
                                viewModel.updateProfilePreferences(
                                    experienceLevel = lvl,
                                    dailyMinutesGoal = mins,
                                    preferredTime = time,
                                    wellnessGoals = goals,
                                    onboardingCompleted = true
                                )
                            },
                            onOpenSession = { navController.navigate(YogaRoutes.sessionDetail(it)) }
                        )
                    }

                    composable(YogaRoutes.REMINDERS) {
                        RemindersScreen(
                            reminders = reminders,
                            onBack = { navController.popBackStack() },
                            onCreateReminder = { t, type, h, m -> viewModel.createReminder(t, type, h, m) },
                            onToggleReminder = { rem, enabled -> viewModel.toggleReminder(rem.id, enabled) },
                            onDeleteReminder = { rem -> viewModel.deleteReminder(rem.id) }
                        )
                    }

                    composable(YogaRoutes.ADMIN) {
                        AdminContentScreen(
                            isAdmin = viewModel.isAdmin,
                            managedItems = adminItems,
                            onBack = { navController.popBackStack() },
                            onCreateContent = { type, t, sub, cat, diff, dur, desc, steps, ben, prec, img, vid, pub ->
                                viewModel.createManagedContent(
                                    type, t, sub, cat, diff, dur, desc, steps, ben, prec, img, vid, pub
                                )
                            },
                            onTogglePublish = { id, pub -> viewModel.toggleManagedContentPublished(id, pub) },
                            onDelete = { id -> viewModel.deleteManagedContent(id) }
                        )
                    }
                }
            }
        }
    }
}
