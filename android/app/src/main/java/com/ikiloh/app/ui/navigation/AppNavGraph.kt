package com.ikiloh.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ikiloh.app.ui.admin.AdminShell
import com.ikiloh.app.ui.auth.LoginScreen
import com.ikiloh.app.ui.auth.RegisterScreen
import com.ikiloh.app.ui.auth.SplashScreen
import com.ikiloh.app.ui.customer.CustomerShell

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val CUSTOMER = "customer"   // nanti diganti kerangka pelanggan (Anggota B/C)
    const val ADMIN = "admin"         // nanti diganti kerangka admin (Anggota D)
}

@Composable
fun AppNavGraph(navController: NavHostController = rememberNavController()) {

    // Pindah ke beranda sesuai peran, dan hapus riwayat layar sebelumnya
    val goHome: (String) -> Unit = { role ->
        val tujuan = if (role == "admin") Routes.ADMIN else Routes.CUSTOMER
        navController.navigate(tujuan) { popUpTo(0) { inclusive = true } }
    }
    val goLogin: () -> Unit = {
        navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
    }

    NavHost(navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onResult = { role -> if (role == null) goLogin() else goHome(role) })
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoggedIn = goHome,
                onGoRegister = { navController.navigate(Routes.REGISTER) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegistered = goHome,
                onBackToLogin = { navController.popBackStack() },
            )
        }

        // ---- SEMENTARA: diganti saat layar pelanggan dan admin selesai ----
        composable(Routes.CUSTOMER) { CustomerShell(onLoggedOut = goLogin) }
        composable(Routes.ADMIN) { AdminShell(onLoggedOut = goLogin) }
    }
}