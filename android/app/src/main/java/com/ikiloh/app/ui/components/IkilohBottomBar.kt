package com.ikiloh.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.ikiloh.app.ui.theme.*

data class NavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun IkilohBottomBar(tabs: List<NavTab>, currentRoute: String?, onSelect: (String) -> Unit) {
    Column {
        HorizontalDivider(color = OutlineSoft)
        NavigationBar(containerColor = CardWhite, tonalElevation = 0.dp) {
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = currentRoute == tab.route,
                    onClick = { onSelect(tab.route) },
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Navy,
                        selectedTextColor = Navy,
                        indicatorColor = SkyContainer,
                        unselectedIconColor = InkMuted,
                        unselectedTextColor = InkMuted,
                    ),
                )
            }
        }
    }
}