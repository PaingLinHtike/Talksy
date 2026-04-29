package com.plh.englishspeakingpractice.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.plh.englishspeakingpractice.BuildConfig
import com.plh.englishspeakingpractice.data.AppContainer
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.SessionState
import com.plh.englishspeakingpractice.ui.screen.AuthScreen
import com.plh.englishspeakingpractice.ui.screen.HistoryScreen
import com.plh.englishspeakingpractice.ui.screen.HomeScreen
import com.plh.englishspeakingpractice.ui.screen.LevelSelectionScreen
import com.plh.englishspeakingpractice.ui.screen.ParticipantSelectionScreen
import com.plh.englishspeakingpractice.ui.screen.PracticeFormatScreen
import com.plh.englishspeakingpractice.ui.screen.ProfileScreen
import com.plh.englishspeakingpractice.ui.screen.SpeakingScreen
import com.plh.englishspeakingpractice.ui.screen.TopicSelectionScreen
import com.plh.englishspeakingpractice.ui.viewmodel.AuthViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.HistoryViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.HomeViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.PracticeViewModel
import com.plh.englishspeakingpractice.ui.viewmodel.ProfileViewModel

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private object Routes {
    const val AuthGraph = "auth"
    const val MainGraph = "main"
    const val PracticeGraph = "practice"

    const val Login = "auth/login"
    const val Signup = "auth/signup"
    const val Home = "main/home"
    const val History = "main/history"
    const val Profile = "main/profile"
    const val PracticeParticipants = "practice/participants"
    const val PracticeLevel = "practice/level"
    const val Topics = "practice/topics"
    const val Format = "practice/format"
    const val Speaking = "practice/speaking"
}

@Composable
fun EnglishSpeakingPracticeApp(container: AppContainer) {
    val factory = remember(container) { AppViewModelFactory(container) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val practiceViewModel: PracticeViewModel = viewModel(factory = factory)
    val historyViewModel: HistoryViewModel = viewModel(factory = factory)
    val profileViewModel: ProfileViewModel = viewModel(factory = factory)

    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val practiceState by practiceViewModel.uiState.collectAsStateWithLifecycle()
    val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    fun resolveGoogleWebClientId(): String {
        val resourceId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (resourceId != 0) context.getString(resourceId) else BuildConfig.GOOGLE_WEB_CLIENT_ID
    }

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken.isNullOrBlank()) {
                authViewModel.showMessage("Google sign-in returned no ID token.")
            } else {
                authViewModel.loginWithGoogle(idToken)
            }
        } catch (_: ApiException) {
            authViewModel.showMessage("Google sign-in was cancelled or failed.")
        }
    }

    LaunchedEffect(authState.message, homeState.message, practiceState.message, historyState.message, profileState.message) {
        val nextMessage = listOf(
            authState.message,
            homeState.message,
            practiceState.message,
            historyState.message,
            profileState.message
        ).firstOrNull { !it.isNullOrBlank() }
        if (!nextMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(nextMessage)
            authViewModel.clearMessage()
            homeViewModel.clearMessage()
            practiceViewModel.clearMessage()
            historyViewModel.clearMessage()
            profileViewModel.clearMessage()
        }
    }

    LaunchedEffect(authState.sessionState) {
        when (authState.sessionState) {
            SessionState.Loading -> Unit
            SessionState.SignedOut -> {
                navController.navigate(Routes.Login) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                }
            }
            is SessionState.SignedIn -> {
                homeViewModel.loadProfile()
                profileViewModel.loadProfile()
                historyViewModel.loadForCurrentUser()
                historyViewModel.refresh()
                navController.navigate(Routes.Home) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                }
            }
        }
    }

    val bottomDestinations = listOf(
        BottomDestination(Routes.Home, "Home", Icons.Outlined.Home),
        BottomDestination(Routes.History, "History", Icons.Outlined.History),
        BottomDestination(Routes.Profile, "Profile", Icons.Outlined.Person)
    )

    val showBottomBar = currentDestination?.hierarchy?.any {
        it.route == Routes.MainGraph
    } == true && authState.sessionState is SessionState.SignedIn

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomDestinations.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(Routes.Home) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.AuthGraph,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            navigation(startDestination = Routes.Login, route = Routes.AuthGraph) {
                composable(Routes.Login) {
                    AuthScreen(
                        isLogin = true,
                        uiState = authState,
                        onLogin = authViewModel::login,
                        onToggleMode = { navController.navigate(Routes.Signup) },
                        onGoogleSignIn = {
                            val webClientId = resolveGoogleWebClientId()
                            if (webClientId.isBlank()) {
                                authViewModel.showMessage("Google sign-in is missing a valid web client ID from Firebase.")
                            } else {
                                val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                    .requestIdToken(webClientId)
                                    .requestEmail()
                                    .build()
                                val client = GoogleSignIn.getClient(context, options)
                                googleLauncher.launch(client.signInIntent)
                            }
                        }
                    )
                }
                composable(Routes.Signup) {
                    AuthScreen(
                        isLogin = false,
                        uiState = authState,
                        onSignup = authViewModel::signUp,
                        onToggleMode = { navController.navigate(Routes.Login) },
                        onGoogleSignIn = {
                            val webClientId = resolveGoogleWebClientId()
                            if (webClientId.isBlank()) {
                                authViewModel.showMessage("Google sign-in is missing a valid web client ID from Firebase.")
                            } else {
                                val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                    .requestIdToken(webClientId)
                                    .requestEmail()
                                    .build()
                                googleLauncher.launch(GoogleSignIn.getClient(context, options).signInIntent)
                            }
                        }
                    )
                }
            }

            navigation(startDestination = Routes.Home, route = Routes.MainGraph) {
                composable(Routes.Home) {
                    HomeScreen(
                        state = homeState,
                        recentSessions = historyState.sessions,
                        onStartPractice = {
                            practiceViewModel.reset()
                            navController.navigate(Routes.PracticeParticipants)
                        }
                    )
                }
                composable(Routes.History) {
                    HistoryScreen(
                        state = historyState,
                        onRefresh = historyViewModel::refresh,
                        onExportPdf = { historyViewModel.exportPdf(context) },
                        onToggleSelection = historyViewModel::toggleSelection
                    )
                }
                composable(Routes.Profile) {
                    ProfileScreen(
                        state = profileState,
                        onNameChange = profileViewModel::updateDraftName,
                        onLevelChange = profileViewModel::updateDraftLevel,
                        onSave = profileViewModel::saveProfile,
                        onSignOut = {
                            authViewModel.signOut()
                            navController.navigate(Routes.Login) {
                                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                            }
                        }
                    )
                }
            }

            navigation(startDestination = Routes.PracticeParticipants, route = Routes.PracticeGraph) {
                composable(Routes.PracticeParticipants) {
                    ParticipantSelectionScreen(
                        state = practiceState,
                        onParticipantCountChange = practiceViewModel::updateParticipantCount,
                        onContinue = {
                            navController.navigate(Routes.PracticeLevel)
                        }
                    )
                }
                composable(Routes.PracticeLevel) {
                    LevelSelectionScreen(
                        state = practiceState,
                        onLevelChange = practiceViewModel::updateLevel,
                        onDontKnowLevel = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://learnenglish.britishcouncil.org/english-levels/online-english-level-test")
                            )
                            context.startActivity(intent)
                        },
                        onContinue = {
                            practiceViewModel.generateTopics()
                            navController.navigate(Routes.Topics)
                        }
                    )
                }
                composable(Routes.Topics) {
                    TopicSelectionScreen(
                        state = practiceState,
                        onSelectTopic = {
                            practiceViewModel.selectTopic(it)
                            navController.navigate(Routes.Format)
                        },
                        onRegenerate = practiceViewModel::generateTopics,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.Format) {
                    PracticeFormatScreen(
                        state = practiceState,
                        onSelectFormat = { format: PracticeFormat ->
                            practiceViewModel.selectFormat(format)
                            practiceViewModel.generatePrompt()
                            navController.navigate(Routes.Speaking)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.Speaking) {
                    SpeakingScreen(
                        state = practiceState,
                        onSave = {
                            practiceViewModel.saveSession()
                            historyViewModel.refresh()
                            navController.navigate(Routes.History) {
                                popUpTo(Routes.Home)
                            }
                        },
                        onStartOver = {
                            practiceViewModel.reset()
                            navController.navigate(Routes.PracticeParticipants) {
                                popUpTo(Routes.PracticeParticipants) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
