package com.example.ternakku.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.ui.screens.auth.LoginScreen
import com.example.ternakku.ui.screens.auth.RegisterScreen
import com.example.ternakku.ui.screens.dashboard.DashboardScreen
import com.example.ternakku.ui.screens.hewan.HewanDetailScreen
import com.example.ternakku.ui.screens.hewan.HewanFormScreen
import com.example.ternakku.ui.screens.hewan.HewanListScreen
import com.example.ternakku.ui.screens.profile.ProfileScreen
import com.example.ternakku.ui.screens.splash.SplashScreen
import com.example.ternakku.ui.viewmodel.DashboardViewModel
import com.example.ternakku.ui.viewmodel.HewanDetailViewModel
import com.example.ternakku.ui.viewmodel.HewanFormViewModel
import com.example.ternakku.ui.viewmodel.HewanListViewModel
import com.example.ternakku.ui.viewmodel.LoginViewModel
import com.example.ternakku.ui.viewmodel.ProfileViewModel
import com.example.ternakku.ui.viewmodel.RegisterViewModel

@Composable
fun TernakKuNavHost(
    navController: NavHostController = rememberNavController()
) {
    fun goToLogin() {
        ServiceLocator.authRepository.logout()
        navController.navigate(Routes.LOGIN) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(
                onFinished = { isLoggedIn ->
                    navController.navigate(if (isLoggedIn) Routes.DASHBOARD else Routes.LOGIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel()
            val state by loginViewModel.uiState.collectAsStateWithLifecycle()
            val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle

            LaunchedEffect(Unit) {
                savedStateHandle?.get<String>("registered_email")?.let { email ->
                    loginViewModel.onEmailChange(email)
                    savedStateHandle.remove<String>("registered_email")
                }
            }

            LoginScreen(
                state = state,
                onEmailChange = loginViewModel::onEmailChange,
                onPasswordChange = loginViewModel::onPasswordChange,
                onSubmit = loginViewModel::submit,
                onNavigateRegister = { navController.navigate(Routes.REGISTER) },
                onLoggedIn = {
                    loginViewModel.onLoginHandled()
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            val registerViewModel: RegisterViewModel = viewModel()
            val state by registerViewModel.uiState.collectAsStateWithLifecycle()

            RegisterScreen(
                state = state,
                onUsernameChange = registerViewModel::onUsernameChange,
                onEmailChange = registerViewModel::onEmailChange,
                onPasswordChange = registerViewModel::onPasswordChange,
                onConfirmPasswordChange = registerViewModel::onConfirmPasswordChange,
                onSubmit = registerViewModel::submit,
                onBack = { navController.popBackStack() },
                onRegistered = { email ->
                    registerViewModel.onSuccessHandled()
                    navController.previousBackStackEntry?.savedStateHandle?.set("registered_email", email)
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.DASHBOARD) {
            val dashboardViewModel: DashboardViewModel = viewModel()
            val state by dashboardViewModel.uiState.collectAsStateWithLifecycle()

            DashboardScreen(
                username = ServiceLocator.authRepository.username,
                state = state,
                onRefresh = dashboardViewModel::load,
                onOpenList = { navigateTab(Routes.HEWAN_LIST) },
                onOpenDetail = { id -> navController.navigate(Routes.hewanDetail(id)) },
                onAddHewan = { navController.navigate(Routes.hewanForm()) },
                onNavigate = ::navigateTab,
                onSessionExpired = ::goToLogin
            )
        }

        composable(Routes.HEWAN_LIST) {
            val listViewModel: HewanListViewModel = viewModel()
            val state by listViewModel.uiState.collectAsStateWithLifecycle()

            HewanListScreen(
                state = state,
                onQueryChange = listViewModel::onQueryChange,
                onFilterChange = listViewModel::onFilterChange,
                onRefresh = { listViewModel.load(isRefresh = true) },
                onOpenDetail = { id -> navController.navigate(Routes.hewanDetail(id)) },
                onAddHewan = { navController.navigate(Routes.hewanForm()) },
                onNavigate = ::navigateTab,
                onSessionExpired = ::goToLogin
            )
        }

        composable(
            route = Routes.HEWAN_DETAIL,
            arguments = listOf(navArgument(Routes.ARG_HEWAN_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: Routes.NO_ID
            val detailViewModel: HewanDetailViewModel = viewModel()
            val state by detailViewModel.uiState.collectAsStateWithLifecycle()

            HewanDetailScreen(
                hewanId = hewanId,
                state = state,
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.hewanForm(id)) },
                onDelete = detailViewModel::delete,
                onDeleted = {
                    navController.navigate(Routes.HEWAN_LIST) {
                        popUpTo(Routes.HEWAN_LIST) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onReload = { detailViewModel.load(hewanId, force = true) },
                onSessionExpired = ::goToLogin
            )
        }

        composable(
            route = Routes.HEWAN_FORM,
            arguments = listOf(
                navArgument(Routes.ARG_HEWAN_ID) {
                    type = NavType.IntType
                    defaultValue = Routes.NO_ID
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt(Routes.ARG_HEWAN_ID) ?: Routes.NO_ID
            val hewanId = if (rawId == Routes.NO_ID) null else rawId
            val formViewModel: HewanFormViewModel = viewModel()
            val state by formViewModel.uiState.collectAsStateWithLifecycle()

            HewanFormScreen(
                hewanId = hewanId,
                state = state,
                onPrepare = formViewModel::prepare,
                onNamaChange = formViewModel::onNamaChange,
                onJenisChange = formViewModel::onJenisChange,
                onTanggalChange = formViewModel::onTanggalChange,
                onHargaChange = formViewModel::onHargaChange,
                onStatusChange = formViewModel::onStatusChange,
                onSave = formViewModel::save,
                onBack = { navController.popBackStack() },
                onSaved = {
                    navController.navigate(Routes.HEWAN_LIST) {
                        popUpTo(Routes.HEWAN_LIST) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.PROFILE) {
            val profileViewModel: ProfileViewModel = viewModel()

            ProfileScreen(
                username = profileViewModel.username,
                userId = profileViewModel.userId,
                onLogout = profileViewModel::logout,
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigate = ::navigateTab
            )
        }
    }
}
