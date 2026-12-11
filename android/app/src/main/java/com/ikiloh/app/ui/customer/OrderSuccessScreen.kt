package com.ikiloh.app.ui.customer

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.ui.components.IkilohCard
import com.ikiloh.app.ui.components.PrimaryButton
import com.ikiloh.app.ui.theme.*

@Composable
fun OrderSuccessScreen(
    orderId: Int,
    onViewOrder: () -> Unit,
    onHome: () -> Unit,
    viewModel: OrderDetailViewModel = viewModel(),
) {
    LaunchedEffect(orderId) { viewModel.load(orderId) }

    // Animasi centang membesar
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.3f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "check",
    )

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(104.dp).scale(scale).background(Avocado, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Ink, modifier = Modifier.size(56.dp))
        }
        Spacer(Modifier.size(24.dp))
        Text("Pesanan Berhasil Dibuat!", style = MaterialTheme.typography.headlineMedium, color = Navy, textAlign = TextAlign.Center)
        Spacer(Modifier.size(8.dp))
        Text(
            "Pembayaranmu sedang dicek. Pesananmu akan segera kami siapkan.",
            style = MaterialTheme.typography.bodyMedium, color = InkMuted, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.size(24.dp))
        IkilohCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Nomor Pesanan", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Text(
                    viewModel.state.order?.orderCode?.let { "#$it" } ?: "…",
                    style = MaterialTheme.typography.headlineMedium, color = Navy,
                )
            }
        }
        Spacer(Modifier.size(32.dp))
        PrimaryButton(text = "Lihat Pesanan", onClick = onViewOrder, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.size(8.dp))
        TextButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
            Text("Kembali ke Beranda", color = Navy, style = MaterialTheme.typography.labelLarge)
        }
    }
}