package com.ikiloh.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ikiloh.app.ui.theme.*

@Composable
fun ScreenPlaceholder(
    title: String,
    owner: String,
    actions: List<Pair<String, () -> Unit>> = emptyList(),
) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Navy, textAlign = TextAlign.Center)
        Text("Dikerjakan oleh $owner", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        actions.forEach { (label, action) -> PrimaryButton(label, onClick = action) }
    }
}