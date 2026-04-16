package com.sach.app.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sach.app.ui.components.BottomTab
import com.sach.app.ui.components.SachBottomNavBar
import com.sach.app.ui.screens.auth.*
import com.sach.app.ui.screens.cases.*
import com.sach.app.ui.screens.documents.DocumentVaultScreen
import com.sach.app.ui.screens.documents.DocumentViewerScreen
import com.sach.app.ui.screens.documents.EvidenceInputScreen
import com.sach.app.ui.screens.home.AccountHealthScreen
import com.sach.app.ui.screens.home.DashboardScreen
import com.sach.app.ui.screens.home.EarningsHubScreen
import com.sach.app.ui.screens.home.SignalDetailScreen
import com.sach.app.ui.screens.settings.HelpSupportScreen
import com.sach.app.ui.screens.settings.PrivacyDataScreen
import com.sach.app.ui.screens.settings.ProfileSettingsScreen
import com.sach.app.viewmodel.AuthViewModel

// ============================================================================
// Route Definitions
// ============================================================================

object SachRoutes {
    // Auth
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val FORGOT_PASSWORD = "forgot_password"
    const val PROFILE_SETUP = "profile_setup"
    const val LANGUAGE_SELECTION = "language_selection"

    // Main (with BottomNav)
    const val MAIN = "main"

    // Detail screens (pushed on top of Main)
    const val EARNINGS_HUB = "earnings_hub"
    const val APPEAL_GENERATOR = "appeal_generator"
    const val APPEAL_EVIDENCE = "appeal_evidence"
    const val AI_PROCESSING = "ai_processing"
    const val APPEAL_REVIEW = "appeal_review"
    const val ACCOUNT_HEALTH = "account_health"
    const val AI_ANALYSIS = "ai_analysis"
    const val EVIDENCE_INPUT = "evidence_input"
    const val EVIDENCE_INPUT_WITH_CASE = "evidence_input/{caseId}"
    const val EDIT_PROFILE = "edit_profile"

    fun evidenceInput(caseId: String? = null) = caseId?.let { "evidence_input/$it" } ?: EVIDENCE_INPUT
    const val LANGUAGE_SETTINGS = "language_settings"
    const val CASE_DETAIL = "case_detail/{caseId}"
    const val SIGNAL_DETAIL = "signal_detail/{signalId}"
    const val DOCUMENT_VIEWER = "document_viewer/{documentId}"
    const val HELP_SUPPORT = "help_support"
    const val PRIVACY = "privacy"

    fun caseDetail(caseId: String) = "case_detail/$caseId"
    fun signalDetail(signalId: String) = "signal_detail/$signalId"
    fun documentViewer(documentId: String) = "document_viewer/$documentId"
}

// ============================================================================
// Root NavGraph
// ============================================================================

@Composable
fun SachNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val isOnboarded by authViewModel.isOnboarded.collectAsState()

    val startDestination = when {
        isLoggedIn && isOnboarded -> SachRoutes.MAIN
        isLoggedIn -> SachRoutes.PROFILE_SETUP
        else -> SachRoutes.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(300)) },
        exitTransition = { fadeOut(animationSpec = tween(200)) },
    ) {
        // ── Auth Flow ──
        composable(SachRoutes.LOGIN) {
            LoginScreen(
                onNavigateToSignup = { navController.navigate(SachRoutes.SIGNUP) },
                onNavigateToForgotPassword = { navController.navigate(SachRoutes.FORGOT_PASSWORD) },
                onLoginSuccess = {
                    navController.navigate(SachRoutes.MAIN) {
                        popUpTo(SachRoutes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(SachRoutes.SIGNUP) {
            SignupScreen(
                onNavigateToLogin = { navController.popBackStack() },
                onSignupSuccess = {
                    navController.navigate(SachRoutes.PROFILE_SETUP) {
                        popUpTo(SachRoutes.LOGIN) { inclusive = true }
                    }
                },
            )
        }

        composable(SachRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(SachRoutes.PROFILE_SETUP) {
            ProfileSetupScreen(
                onProfileSaved = {
                    navController.navigate(SachRoutes.LANGUAGE_SELECTION) {
                        popUpTo(SachRoutes.PROFILE_SETUP) { inclusive = true }
                    }
                },
            )
        }

        composable(SachRoutes.LANGUAGE_SELECTION) {
            LanguageSelectionScreen(
                onLanguageSelected = {
                    navController.navigate(SachRoutes.MAIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        // ── Main (with Bottom Nav) ──
        composable(SachRoutes.MAIN) {
            MainScreen(rootNavController = navController)
        }

        // ── Detail Screens (pushed over Main) ──
        composable(
            SachRoutes.EARNINGS_HUB,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            EarningsHubScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            SachRoutes.APPEAL_GENERATOR,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            AppealGeneratorScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateNext = { navController.navigate(SachRoutes.APPEAL_EVIDENCE) }
            )
        }

        composable(
            SachRoutes.APPEAL_EVIDENCE,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            AppealEvidenceScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateNext = { navController.navigate(SachRoutes.AI_PROCESSING) }
            )
        }

        composable(
            SachRoutes.AI_PROCESSING,
            enterTransition = { fadeIn(tween(400)) },
            exitTransition = { fadeOut(tween(400)) },
        ) {
            AiProcessingScreen(
                onAnalysisComplete = {
                    navController.navigate(SachRoutes.APPEAL_REVIEW) {
                        popUpTo(SachRoutes.APPEAL_EVIDENCE) { inclusive = true }
                    }
                }
            )
        }

        composable(
            SachRoutes.APPEAL_REVIEW,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            val context = LocalContext.current
            AppealReviewScreen(
                onNavigateBack = { navController.popBackStack() },
                onEdit = {
                    if (!navController.popBackStack(SachRoutes.APPEAL_GENERATOR, false)) {
                        navController.navigate(SachRoutes.APPEAL_GENERATOR)
                    }
                },
                onDownload = {
                    downloadAppealDraft(context)
                },
                onShare = {
                    shareAppealDraft(context)
                },
            )
        }

        composable(
            SachRoutes.ACCOUNT_HEALTH,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            AccountHealthScreen(
                onNavigateBack = { navController.popBackStack() },
                onStartAppeal = { navController.navigate(SachRoutes.APPEAL_GENERATOR) },
            )
        }

        composable(
            SachRoutes.AI_ANALYSIS,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            AiAnalysisScreen(
                onNavigateBack = { navController.popBackStack() },
                onGenerateAppeal = { navController.navigate(SachRoutes.APPEAL_GENERATOR) },
            )
        }

        composable(
            SachRoutes.EVIDENCE_INPUT,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(300))
            },
        ) {
            EvidenceInputScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            SachRoutes.EVIDENCE_INPUT_WITH_CASE,
            arguments = listOf(navArgument("caseId") { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(300))
            },
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getString("caseId")
            EvidenceInputScreen(
                onNavigateBack = { navController.popBackStack() },
                prefilledCaseId = caseId,
            )
        }

        composable(
            SachRoutes.CASE_DETAIL,
            arguments = listOf(navArgument("caseId") { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) { backStackEntry ->
            val caseId = backStackEntry.arguments?.getString("caseId") ?: ""
            CaseDetailScreen(
                caseId = caseId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEvidenceInput = { targetCaseId -> navController.navigate(SachRoutes.evidenceInput(targetCaseId)) },
            )
        }

        composable(
            SachRoutes.SIGNAL_DETAIL,
            arguments = listOf(navArgument("signalId") { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) { backStackEntry ->
            val signalId = backStackEntry.arguments?.getString("signalId") ?: ""
            SignalDetailScreen(
                signalId = signalId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAppealFlow = { navController.navigate(SachRoutes.APPEAL_GENERATOR) }
            )
        }

        composable(
            SachRoutes.DOCUMENT_VIEWER,
            arguments = listOf(navArgument("documentId") { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Up, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Down, tween(300))
            },
        ) { backStackEntry ->
            val documentId = backStackEntry.arguments?.getString("documentId") ?: ""
            DocumentViewerScreen(
                documentId = documentId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            SachRoutes.EDIT_PROFILE,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            ProfileSetupScreen(
                onProfileSaved = { navController.popBackStack() },
            )
        }

        composable(
            SachRoutes.LANGUAGE_SETTINGS,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            LanguageSelectionScreen(
                onLanguageSelected = { navController.popBackStack() },
            )
        }

        composable(
            SachRoutes.HELP_SUPPORT,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            HelpSupportScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(
            SachRoutes.PRIVACY,
            enterTransition = {
                slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300))
            },
            exitTransition = {
                slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300))
            },
        ) {
            PrivacyDataScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}

// ============================================================================
// Main Screen with Bottom Nav
// ============================================================================

@Composable
fun MainScreen(rootNavController: NavHostController) {
    val tabNavController = rememberNavController()
    var activeTab by remember { mutableStateOf(BottomTab.Home) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            SachBottomNavBar(
                activeTab = activeTab,
                onTabSelected = { tab ->
                    activeTab = tab
                    val route = when (tab) {
                        BottomTab.Home -> "tab_home"
                        BottomTab.Cases -> "tab_cases"
                        BottomTab.Documents -> "tab_documents"
                        BottomTab.Support -> "tab_support"
                        BottomTab.Profile -> "tab_profile"
                    }
                    tabNavController.navigate(route) {
                        popUpTo("tab_home") { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NavHost(
                navController = tabNavController,
                startDestination = "tab_home",
            ) {
                composable("tab_home") {
                    DashboardScreen(
                        onNavigateToEarnings = { rootNavController.navigate(SachRoutes.EARNINGS_HUB) },
                        onNavigateToHealthCheck = { rootNavController.navigate(SachRoutes.ACCOUNT_HEALTH) },
                        onNavigateToDocumentVault = { rootNavController.navigate(SachRoutes.EVIDENCE_INPUT) },
                        onNavigateToAppealGenerator = { rootNavController.navigate(SachRoutes.APPEAL_GENERATOR) },
                    )
                }

                composable("tab_cases") {
                    CasesHomeScreen(
                        onNavigateToCaseDetail = { caseId ->
                            rootNavController.navigate(SachRoutes.caseDetail(caseId))
                        },
                        onNavigateToAppealGenerator = {
                            rootNavController.navigate(SachRoutes.APPEAL_GENERATOR)
                        },
                    )
                }

                composable("tab_documents") {
                    DocumentVaultScreen(
                        onNavigateToEvidenceInput = { rootNavController.navigate(SachRoutes.EVIDENCE_INPUT) },
                    )
                }

                composable("tab_support") {
                    HelpSupportScreen(onNavigateBack = { activeTab = BottomTab.Home; tabNavController.popBackStack() })
                }

                composable("tab_profile") {
                    ProfileSettingsScreen(
                        onNavigateToHelpSupport = { rootNavController.navigate(SachRoutes.HELP_SUPPORT) },
                        onNavigateToPrivacy = { rootNavController.navigate(SachRoutes.PRIVACY) },
                        onNavigateToEditProfile = { rootNavController.navigate(SachRoutes.EDIT_PROFILE) },
                        onNavigateToLanguage = { rootNavController.navigate(SachRoutes.LANGUAGE_SETTINGS) },
                        onLogout = {
                            rootNavController.navigate(SachRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                    )
                }
            }
        }
    }
}
