package com.ikiloh.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ikiloh.app.ui.auth.LoginScreen
import com.ikiloh.app.ui.auth.RegisterScreen
import com.ikiloh.app.ui.auth.SessionViewModel
import com.ikiloh.app.ui.auth.SplashScreen
import com.ikiloh.app.ui.components.DangerOutlinedButton
import com.ikiloh.app.ui.theme.*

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
        composable(Routes.CUSTOMER) { HomePlaceholder("Beranda Pelanggan", goLogin) }
        composable(Routes.ADMIN) { HomePlaceholder("Dashboard Admin", goLogin) }
    }
}

@Composable
private fun HomePlaceholder(title: String, onLoggedOut: () -> Unit, session: SessionViewModel = viewModel()) {
    Column(
        Modifier.fillMaxSize().systemBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Navy)
        Text("(layar ini akan diganti)", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        Column(Modifier.padding(top = 24.dp)) {
            DangerOutlinedButton("Keluar", onClick = { session.logout(onLoggedOut) })
        }
    }
}