package com.ikiloh.app.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.R
import com.ikiloh.app.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onResult: (role: String?) -> Unit,
    viewModel: SplashViewModel = viewModel(),
) {
    LaunchedEffect(Unit) {
        val start = System.currentTimeMillis()
        val role = viewModel.resolveStartRole()
        val sisa = 1400 - (System.currentTimeMillis() - start)   // minimal tampil 1,4 detik
        if (sisa > 0) delay(sisa)
        onResult(role)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CardWhite, SkyContainer))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painterResource(R.drawable.logo_ikiloh),
                contentDescription = "Logo Ikiloh! Es Teler",
                modifier = Modifier.size(180.dp).clip(CircleShape),
            )
            Spacer(Modifier.size(16.dp))
            Text("IKILOH!", style = MaterialTheme.typography.displayLarge, color = Navy)
            Text("Segernya Bikin Nagih", style = MaterialTheme.typography.bodyLarge, color = InkMuted)
        }
        Row(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator(Modifier.size(16.dp), color = ActionBlue, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Menyiapkan kesegaran...", style = MaterialTheme.typography.labelSmall, color = InkMuted)
        }
    }
}