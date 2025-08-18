package com.example.upscmate.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.upscmate.ui.screens.admin.AdminToolsScreen
import com.example.upscmate.ui.screens.ai.AISearchScreen
import com.example.upscmate.ui.screens.auth.AuthScreen
import com.example.upscmate.ui.screens.debug.FirebaseDebugScreenFactory
import com.example.upscmate.ui.screens.practice.PracticeScreen
import com.example.upscmate.ui.screens.practice.custom.CustomPracticeScreen
import com.example.upscmate.ui.screens.practice.daily.DailyChallengeScreen
import com.example.upscmate.ui.screens.practice.mock.MockTestScreen
import com.example.upscmate.ui.screens.practice.questions.AddQuestionScreen
import com.example.upscmate.ui.screens.profile.AboutDeveloperScreen
import com.example.upscmate.ui.screens.profile.AboutScreen
import com.example.upscmate.ui.screens.profile.AnalyticsScreen
import com.example.upscmate.ui.screens.profile.AppVersionScreen
import com.example.upscmate.ui.screens.profile.ContactScreen
import com.example.upscmate.ui.screens.profile.EditProfileScreen
import com.example.upscmate.ui.screens.profile.MyPreferencesScreen
import com.example.upscmate.ui.screens.profile.NotificationsScreen
import com.example.upscmate.ui.screens.profile.PrivacyScreen
import com.example.upscmate.ui.screens.profile.ProfileOnboardingScreen
import com.example.upscmate.ui.screens.profile.ProfileScreen
import com.example.upscmate.ui.screens.profile.StatsScreen
import com.example.upscmate.ui.screens.profile.security.ActivityStatusScreen
import com.example.upscmate.ui.screens.profile.security.ChangePasswordScreen
import com.example.upscmate.ui.screens.profile.security.DataCollectionScreen
import com.example.upscmate.ui.screens.profile.security.DeleteAccountScreen
import com.example.upscmate.ui.screens.profile.security.ExportDataScreen
import com.example.upscmate.ui.screens.profile.security.LoginHistoryScreen
import com.example.upscmate.ui.screens.profile.security.ProfilePrivacyScreen
import com.example.upscmate.ui.screens.profile.security.StudyPrivacyScreen
import com.example.upscmate.ui.screens.profile.security.TwoFactorAuthScreen
import com.example.upscmate.ui.screens.study.StudyScreen
import com.example.upscmate.ui.screens.study.SummarizerScreen
import com.example.upscmate.ui.screens.study.flashcards.AIFlashcardGeneratorScreen
import com.example.upscmate.ui.screens.study.flashcards.FlashcardsScreen
import com.example.upscmate.ui.screens.study.flashcards.LeaderboardScreen
import com.example.upscmate.ui.screens.study.focus.FocusTimerScreen
import com.example.upscmate.ui.screens.study.mindmap.MindMapScreen
import com.example.upscmate.ui.screens.study.notes.NotesScreen
import com.example.upscmate.ui.screens.study.pyq.PYQScreen
import com.example.upscmate.ui.screens.study.recall.ActiveRecallScreen
import com.example.upscmate.ui.screens.study.resources.ResourceBankScreen
import com.example.upscmate.ui.screens.study.resources.ResourceDetailScreen
import com.example.upscmate.ui.screens.study.revision.RevisionTrackerScreen
import com.example.upscmate.ui.screens.syllabus.SyllabusScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsScreen
import com.example.upscmate.ui.screens.syllabus.mains.MainsSubjectScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalScreen
import com.example.upscmate.ui.screens.syllabus.optional.OptionalSubjectScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PreliminaryScreen
import com.example.upscmate.ui.screens.syllabus.preliminary.PreliminarySubjectScreen
import com.example.upscmate.ui.screens.syllabus.progress.SyllabusProgressScreen
import com.example.upscmate.ui.screens.syllabus.topic.TopicDetailScreen
import com.example.upscmate.ui.viewmodel.auth.AuthUiState
import com.example.upscmate.ui.viewmodel.auth.AuthViewModel
import com.example.upscmate.ui.viewmodel.profile.OnboardingState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import timber.log.Timber

// Content from Screen.kt
sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    // Main Navigation
    object Study : Screen("study", "Study", Icons.Default.School)
    object Practice : Screen("practice", "Practice", Icons.Default.Edit)
    object Syllabus : Screen("syllabus", "Syllabus", Icons.AutoMirrored.Filled.MenuBook)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    
    // Study Features
    object Notes : Screen("notes", "Notes", Icons.Default.Book)
    object StudyTimer : Screen("study_timer", "Study Timer", Icons.Default.Timer)
    object StudyPlanner : Screen("study_planner", "Study Planner", Icons.Default.Schedule)
    object ActiveRecall : Screen("active_recall", "Active Recall", Icons.Default.Refresh)
    object PYQ : Screen("pyq", "Previous Year Papers", Icons.Default.Assessment)
    object MindMap : Screen("mind_map", "Mind Map", Icons.Default.AccountTree)
    object Flashcards : Screen("flashcards", "Flashcards", Icons.Default.Style)
    object AISearch : Screen("ai_search", "AI Search Assistant", Icons.Default.Search)
    object FocusTimer : Screen("focus_timer", "Focus Timer", Icons.Default.FormatListNumbered)

    object DailyChallenge : Screen("daily_challenge", "Daily Challenge", Icons.Default.EmojiEvents)
    object CustomPractice : Screen("custom_practice", "Custom Practice", Icons.Default.Create)
    object MockTest : Screen("mock_test", "Mock Test", Icons.AutoMirrored.Filled.Assignment)
    object AddQuestion : Screen("add_question", "Add Question", Icons.Default.Create)
    object _PerformanceReview : Screen("performance_review", "Performance Review", Icons.Default.Analytics)
    object Quiz : Screen("quiz", "Quiz", Icons.Default.Quiz)
    object SpacedRepetition : Screen("spaced_repetition", "Spaced Repetition", Icons.Default.Timer)
    object Summarizer : Screen("summarizer", "AI Summarizer", Icons.Default.Summarize)
    
    // Study Tools
    object ResourceBank : Screen("resource_bank", "Resource Bank", Icons.Default.BookmarkBorder)
    object RevisionTracker : Screen("revision_tracker", "Revision Tracker", Icons.Default.Timeline)
    
    // Resource Detail
    object ResourceDetail : Screen("resource_detail", "Resource Detail", Icons.Default.Book) {
        fun createRoute(resourceId: String): String {
            return "resource_detail/$resourceId"
        }
    }
    
    // Syllabus Screens
    object Preliminary : Screen("syllabus/preliminary", "Preliminary", Icons.Default.Book)
    object Mains : Screen("syllabus/mains", "Mains", Icons.AutoMirrored.Filled.Assignment)
    object Optional : Screen("syllabus/optional", "Optional", Icons.AutoMirrored.Filled.MenuBook)
    
    // Preliminary Subjects
    object History : Screen("syllabus/preliminary/history", "History", Icons.Default.Book)
    object Geography : Screen("syllabus/preliminary/geography", "Geography", Icons.Default.Book)
    object Economy : Screen("syllabus/preliminary/economy", "Economy", Icons.Default.Book)
    object Polity : Screen("syllabus/preliminary/polity", "Polity", Icons.Default.Book)
    object ScienceTech : Screen("syllabus/preliminary/science_tech", "Science & Tech", Icons.Default.Book)
    object Environment : Screen("syllabus/preliminary/environment", "Environment", Icons.Default.Book)
    object CurrentAffairs : Screen("syllabus/preliminary/current_affairs", "Current Affairs", Icons.Default.Book)
    object CSAT : Screen("syllabus/preliminary/csat", "CSAT", Icons.Default.Book)
    
    // Mains Papers
    object MainsGSI : Screen("syllabus/mains/gs1", "General Studies I", Icons.Default.Book)
    object MainsGSII : Screen("syllabus/mains/gs2", "General Studies II", Icons.Default.Book)
    object MainsGSIII : Screen("syllabus/mains/gs3", "General Studies III", Icons.Default.Book)
    object MainsGSIV : Screen("syllabus/mains/gs4", "General Studies IV", Icons.Default.Book)
    object MainsEssay : Screen("syllabus/mains/essay", "Essay", Icons.Default.Create)
    
    // Optional Papers
    object OptionalPaperI : Screen("syllabus/optional/paper1", "Optional Paper I", Icons.Default.Book)
    object OptionalPaperII : Screen("syllabus/optional/paper2", "Optional Paper II", Icons.Default.Book)
    
    // Profile Features
    object EditProfile : Screen("edit_profile", "Edit Profile", Icons.Default.Edit)
    object Analytics : Screen("analytics", "Performance Analytics", Icons.Default.Analytics)
    object Notifications : Screen("notifications", "Notifications", Icons.Default.NotificationsActive)
    object Privacy : Screen("privacy", "Privacy & Security", Icons.Default.Security)
    object About : Screen("about", "About", Icons.Default.Info)
    object Stats : Screen("stats", "Statistics", Icons.Default.Analytics)
    object _SyllabusTracker : Screen("syllabus_tracker", "Syllabus Tracker", Icons.Default.Timeline)
    object MyPreferences : Screen("my_preferences", "My Preferences", Icons.Default.Settings)
    object AppVersion : Screen("app_version", "App Version", Icons.Default.Info)
    object AboutDeveloper : Screen("about_developer", "About Developer", Icons.Default.Person)
    object Contact : Screen("contact", "Contact", Icons.Default.Email)
    object AdminTools : Screen("admin_tools", "Admin Tools", Icons.Default.Settings)

    // Privacy & Security sub-screens
    object ChangePassword : Screen("privacy/change_password", "Change Password", Icons.Default.Lock)
    object TwoFactorAuth : Screen("privacy/two_factor_auth", "Two-Factor Authentication", Icons.Default.Verified)
    object LoginHistory : Screen("privacy/login_history", "Login History", Icons.Default.History)
    object DataCollection : Screen("privacy/data_collection", "Data Collection Settings", Icons.Default.Settings)
    object DeleteAccount : Screen("privacy/delete_account", "Delete Account Data", Icons.Default.Delete)
    object ExportData : Screen("privacy/export_data", "Export Your Data", Icons.Default.Download)
    object ProfilePrivacy : Screen("privacy/profile_privacy", "Profile Privacy", Icons.Default.Person)
    object StudyPrivacy : Screen("privacy/study_privacy", "Study Progress Visibility", Icons.Default.Visibility)
    object ActivityStatus : Screen("privacy/activity_status", "Activity Status", Icons.Default.Schedule)

    // Authentication
    object Login : Screen("login", "Login", Icons.Default.Person)
    object Register : Screen("register", "Register", Icons.Default.Person)
    object ForgotPassword : Screen("forgot_password", "Forgot Password", Icons.Default.Email)

    companion object {
        val bottomNavItems = listOf(Study, Practice, Syllabus, Profile)

        val preliminarySubjects = listOf(
            History, Geography, Economy, Polity,
            ScienceTech, Environment, CurrentAffairs, CSAT
        )

        val mainsPapers = listOf(
            MainsGSI, MainsGSII, MainsGSIII, MainsGSIV, MainsEssay
        )

        val optionalPapers = listOf(
            OptionalPaperI, OptionalPaperII
        )

        val _studyFeatures = listOf(
            Notes, StudyTimer, StudyPlanner, ActiveRecall,
            PYQ, MindMap, Flashcards, AISearch,
            FocusTimer
        )

        val _practiceFeatures = listOf(
            DailyChallenge, CustomPractice, MockTest,
            Quiz, SpacedRepetition, AddQuestion
        )

        val _profileFeatures = listOf(
            EditProfile, Analytics, Notifications,
            Privacy, About, MyPreferences
        )
    }
}

// Content from Navigator.kt
sealed class NavigationCommand {
   data class NavigateTo(
       val route: String,
       val popUpTo: String? = null,
       val inclusive: Boolean = false,
       val singleTop: Boolean = true,
       val builder: (NavOptionsBuilder.() -> Unit)? = null
   ) : NavigationCommand()
   
   object NavigateBack : NavigationCommand()
   data class NavigateUp(val route: String? = null) : NavigationCommand()
}

class Navigator {
    private val navigationCommands = Channel<NavigationCommand>()
    val commands = navigationCommands.receiveAsFlow()

    suspend fun navigateTo(
        route: String,
        builder: NavOptionsBuilder.() -> Unit = {},
        popUpToRoute: String? = null,
        inclusive: Boolean = false,
        singleTop: Boolean = true
    ) {
        navigationCommands.send(
            NavigationCommand.NavigateTo(
                route = route,
                popUpTo = popUpToRoute,
                inclusive = inclusive,
                singleTop = singleTop,
                builder = builder
            )
        )
    }

    suspend fun navigateBack() {
        navigationCommands.send(NavigationCommand.NavigateBack)
    }

    suspend fun navigateUp(route: String? = null) {
        navigationCommands.send(NavigationCommand.NavigateUp(route))
    }

    suspend fun navigateToRoot() {
        navigationCommands.send(
            NavigationCommand.NavigateTo(
                route = Screen.Study.route,
                popUpTo = Screen.Study.route,
                inclusive = true,
                singleTop = true
            )
        )
    }
    
    suspend fun clearBackStackAndNavigateTo(route: String) {
        navigationCommands.send(
            NavigationCommand.NavigateTo(
                route = route,
                popUpTo = Screen.Study.route,
                inclusive = true,
                singleTop = true
            )
        )
    }
}

object NavigationProvider {
    private var navController: NavController? = null
    private var currentRoute: String? = null

    fun getNavController(): NavController? = navController

    fun setNavController(controller: NavController) {
        navController = controller
    }

    fun getCurrentRoute(): String? = currentRoute

    fun setCurrentRoute(route: String) {
        currentRoute = route
    }

    fun canNavigateBack(): Boolean {
        return navController?.previousBackStackEntry != null
    }

    fun clearNavController() {
        navController = null
        currentRoute = null
    }
}

// Content from NavigationManager.kt
/**
 * Manages navigation actions and state for the app
 */
class NavigationManager(private val navController: NavHostController) {

    fun navigateToResource(resourceId: String) {
        navController.navigate("${Screen.ResourceBank.route}/$resourceId")
    }

    fun navigateToCategory(category: String) {
        navController.navigate("${Screen.ResourceBank.route}/category/$category")
    }

    fun navigateToSearch(query: String? = null) {
        val route = Screen.ResourceBank.route + if (query != null) "?query=$query" else ""
        navController.navigate(route)
    }

    fun navigateUp() {
        navController.navigateUp()
    }

    fun popBackStack() {
        navController.popBackStack()
    }

    fun navigateToResourceList(
        category: String? = null,
        subject: String? = null,
        type: String? = null
    ) {
        val baseRoute = Screen.ResourceBank.route
        val params = mutableListOf<String>()
        
        category?.let { params.add("category=$it") }
        subject?.let { params.add("subject=$it") }
        type?.let { params.add("type=$it") }
        
        val route = if (params.isEmpty()) {
            baseRoute
        } else {
            "$baseRoute?${params.joinToString("&")}"
        }
        
        navController.navigate(route)
    }
}

@Composable
fun rememberNavigationManager(navController: NavHostController): NavigationManager {
    return remember(navController) {
        NavigationManager(navController)
    }
}

// Original content from AppNavigation.kt
@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState = authViewModel.uiState.collectAsState().value
    val isAuthenticated = authState is AuthUiState.Success

    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.Success -> Timber.d("Auth state: Success - User: ${authState.user.displayName}") // Changed to displayName
            is AuthUiState.Loading -> Timber.d("Auth state: Loading")
            is AuthUiState.Error -> Timber.d("Auth state: Error - ${authState.message}")
            is AuthUiState.Initial -> Timber.d("Auth state: Initial")
        }
    }

    NavHost(
        navController = navController,
        startDestination = "auth_graph",
        modifier = modifier.fillMaxSize()
    ) {
        authScreens(navController)

        composable(Screen.Study.route) {
            if (isAuthenticated) {
                StudyScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
        composable(Screen.Practice.route) {
            if (isAuthenticated) {
                PracticeScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
        composable(Screen.Syllabus.route) {
            if (isAuthenticated) {
                SyllabusScreen(navController = navController)
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }
        composable(Screen.Profile.route) {
            Timber.d("Profile route composable called - isAuthenticated: $isAuthenticated")
            if (isAuthenticated) {
                Timber.d("Navigating to Profile Screen")
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val onboardingState = profileViewModel.onboardingState.collectAsState().value

                LaunchedEffect(onboardingState) {
                    if (onboardingState == OnboardingState.Required) {
                        val currentRoute = navController.currentBackStackEntry?.destination?.route
                        if (currentRoute != "profile/onboarding") {
                            Timber.d("Onboarding required, redirecting to onboarding screen")
                            if (profileViewModel.onboardingState.value == OnboardingState.Required) {
                                navController.navigate("profile/onboarding") {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                }

                ProfileScreen(
                    navController = navController,
                    viewModel = profileViewModel
                )
            } else {
                Timber.d("User not authenticated, redirecting from Profile to auth_graph")
                LaunchedEffect(Unit) {
                    navController.navigate("auth_graph") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }
        }

        if (isAuthenticated) {
            practiceScreens(navController)
            studyScreens(navController)
            profileScreens(navController)
            syllabusScreens(navController)
            composable("debug/firebase") {
                FirebaseDebugScreenFactory()
            }
        }
    }
}

private fun NavGraphBuilder.authScreens(
    navController: NavHostController
) {
    composable("auth_graph") {
        AuthScreen(
            onSignedIn = {
                navController.navigate(Screen.Study.route) {
                    popUpTo("auth_graph") { inclusive = true }
                }
            }
        )
    }
}

private fun NavGraphBuilder.studyScreens(
    navController: NavHostController
) {
    composable(Screen.Notes.route) {
        NotesScreen(navController = navController)
    }
    composable(
        route = "${Screen.ResourceBank.route}?category={category}&subject={subject}&type={type}",
        arguments = listOf(
            navArgument("category") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("subject") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            },
            navArgument("type") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { entry ->
        ResourceBankScreen(
            navController = navController,
            category = entry.arguments?.getString("category"),
            subject = entry.arguments?.getString("subject"),
            type = entry.arguments?.getString("type")
        )
    }
    composable(
        route = "resource_detail/{resourceId}",
        arguments = listOf(
            navArgument("resourceId") {
                type = NavType.StringType
            }
        )
    ) {
        ResourceDetailScreen(
            navController = navController
        )
    }
    composable(Screen.ActiveRecall.route) {
        ActiveRecallScreen(navController = navController)
    }
    composable(Screen.Flashcards.route) {
        FlashcardsScreen(navController = navController)
    }
    composable(
        route = "flashcards/ai-generator",
        arguments = listOf()
    ) {
        AIFlashcardGeneratorScreen(
            navController = navController
        )
    }
    composable(
        route = "flashcards/ai-generator?sourceText={sourceText}",
        arguments = listOf(
            navArgument("sourceText") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { entry ->
        val sourceText = entry.arguments?.getString("sourceText")
        AIFlashcardGeneratorScreen(
            navController = navController,
            initialText = sourceText
        )
    }
    composable(
        route = "flashcards/ai-generator/{deckId}",
        arguments = listOf(
            navArgument("deckId") {
                type = NavType.LongType
                defaultValue = 0L
            }
        )
    ) { entry ->
        AIFlashcardGeneratorScreen(
            navController = navController
        )
    }
    composable("flashcards/leaderboard") {
        LeaderboardScreen(
            navController = navController
        )
    }
    composable(Screen.PYQ.route) {
        PYQScreen(navController = navController)
    }
    composable(Screen.MindMap.route) {
        MindMapScreen(navController = navController)
    }
    composable(Screen.RevisionTracker.route) {
        RevisionTrackerScreen(navController = navController)
    }
    composable(Screen.Summarizer.route) {
        SummarizerScreen(navController = navController)
    }
    composable(Screen.FocusTimer.route) {
        FocusTimerScreen(onDismiss = { navController.navigateUp() })
    }
    composable(Screen.OptionalPaperII.route) {
        OptionalSubjectScreen(navController = navController, subjectId = 22L) 
    }
    composable(Screen.CSAT.route) {
        PreliminarySubjectScreen(subjectId = 8L, navController = navController)
    }
    composable(Screen.AISearch.route) {
        AISearchScreen(
            navigateBack = { navController.navigateUp() }
        )
    }
    composable(
        route = "mindmap/generate?sourceText={sourceText}",
        arguments = listOf(
            navArgument("sourceText") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { entry ->
        val sourceText = entry.arguments?.getString("sourceText")
        MindMapScreen(
            navController = navController,
            initialText = sourceText
        )
    }
}

private fun NavGraphBuilder.practiceScreens(
    navController: NavHostController
) {
    composable(Screen.DailyChallenge.route) {
        DailyChallengeScreen(navController = navController)
    }
    composable(Screen.CustomPractice.route) {
        CustomPracticeScreen(navController = navController)
    }
    composable(
        route = "${Screen.MockTest.route}/{difficulty}",
        arguments = listOf(
            navArgument("difficulty") {
                type = NavType.StringType
                defaultValue = "medium"
            }
        )
    ) { entry ->
        MockTestScreen(
            navController = navController,
            difficulty = entry.arguments?.getString("difficulty") ?: "medium"
        )
    }
    composable(Screen.AddQuestion.route) {
        AddQuestionScreen(navController = navController)
    }
    
}

private fun NavGraphBuilder.profileScreens(
    navController: NavHostController
) {
    Timber.d("profileScreens function called")
    composable(Screen.EditProfile.route) {
        EditProfileScreen(navController = navController)
    }
    composable("profile/onboarding") {
        ProfileOnboardingScreen(navController = navController)
    }
    composable(Screen.Analytics.route) {
        AnalyticsScreen(navController = navController)
    }
    composable(Screen.Stats.route) {
        StatsScreen(navController = navController)
    }
    composable(Screen.Notifications.route) {
        NotificationsScreen(navController = navController)
    }
    composable(Screen.Privacy.route) {
        PrivacyScreen(navController = navController)
    }
    composable(Screen.About.route) {
        AboutScreen(navController = navController)
    }
    composable(Screen.AppVersion.route) {
        AppVersionScreen(navController = navController)
    }
    composable(Screen.AboutDeveloper.route) {
        AboutDeveloperScreen(navController = navController)
    }
    composable(Screen.Contact.route) {
        ContactScreen(navController = navController)
    }
    composable(Screen.MyPreferences.route) {
        MyPreferencesScreen(navController = navController)
    }
    composable(Screen.AdminTools.route) {
       AdminToolsScreen(navController = navController)
   }
   composable(Screen.ChangePassword.route) {
       ChangePasswordScreen(navController = navController)
   }
   composable(Screen.TwoFactorAuth.route) {
       TwoFactorAuthScreen(navController = navController)
   }
   composable(Screen.LoginHistory.route) {
       LoginHistoryScreen(navController = navController)
   }
   composable(Screen.DataCollection.route) {
       DataCollectionScreen(navController = navController)
   }
   composable(Screen.DeleteAccount.route) {
       DeleteAccountScreen(navController = navController)
   }
   composable(Screen.ExportData.route) {
       ExportDataScreen(navController = navController)
   }
   composable(Screen.ProfilePrivacy.route) {
       ProfilePrivacyScreen(navController = navController)
   }
   composable(Screen.StudyPrivacy.route) {
       StudyPrivacyScreen(navController = navController)
   }
   composable(Screen.ActivityStatus.route) {
       ActivityStatusScreen(navController = navController)
   }
}

private fun NavGraphBuilder.syllabusScreens(
    navController: NavHostController
) {
    composable("syllabus_progress") {
        SyllabusProgressScreen(navController = navController)
    }
    composable(
        route = "topic_detail/{topicId}",
        arguments = listOf(
            navArgument("topicId") {
                type = NavType.LongType
            }
        )
    ) { entry ->
        val topicId = entry.arguments?.getLong("topicId") ?: return@composable
        TopicDetailScreen(
            topicId = topicId,
            onBackClick = { navController.navigateUp() }
        )
    }
    composable(
        route = "subject_detail/{subjectId}",
        arguments = listOf(
            navArgument("subjectId") {
                type = NavType.LongType
                defaultValue = 1L
            }
        )
    ) { entry ->
        val subjectId = entry.arguments?.getLong("subjectId") ?: 1L

        when (subjectId) {
            in 1L..10L -> {
                PreliminarySubjectScreen(
                    subjectId = subjectId,
                    navController = navController,
                )
            }
            in 11L..20L -> {
                MainsSubjectScreen(
                    subjectId = subjectId,
                    navController = navController
                )
            }
            else -> {
                OptionalSubjectScreen(
                    subjectId = subjectId,
                    navController = navController
                )
            }
        }
    }
    composable(Screen.Preliminary.route) {
        PreliminaryScreen(navController = navController)
    }
    Screen.preliminarySubjects.forEach { screen ->
        composable(screen.route) {
            val subjectId = when (screen) {
                Screen.History -> 1L
                Screen.Geography -> 2L
                Screen.Economy -> 4L
                Screen.Polity -> 3L
                Screen.ScienceTech -> 6L
                Screen.Environment -> 5L
                Screen.CurrentAffairs -> 7L
                Screen.CSAT -> 8L
                else -> 1L
            }
            PreliminarySubjectScreen(subjectId = subjectId, navController = navController)
        }
    }
    composable(Screen.Mains.route) {
        MainsScreen(navController = navController)
    }
    Screen.mainsPapers.forEach { screen ->
        composable(screen.route) {
            val subjectId = when (screen) {
                Screen.MainsGSI -> 11L
                Screen.MainsGSII -> 12L
                Screen.MainsGSIII -> 13L
                Screen.MainsGSIV -> 14L
                Screen.MainsEssay -> 15L
                else -> 11L
            }
            MainsSubjectScreen(subjectId = subjectId, navController = navController)
        }
    }
    composable(Screen.Optional.route) {
        OptionalScreen(navController = navController)
    }
    Screen.optionalPapers.forEach { screen ->
        composable(screen.route) {
            val subjectId = when (screen) {
                Screen.OptionalPaperI -> 21L
                Screen.OptionalPaperII -> 22L
                else -> 21L
            }
            OptionalSubjectScreen(subjectId = subjectId, navController = navController)
        }
    }
}
