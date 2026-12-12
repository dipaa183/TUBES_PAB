package com.ikiloh.app.ui.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.Menu
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.customer.CategoryChipRow
import com.ikiloh.app.ui.customer.MenuImage
import com.ikiloh.app.ui.customer.SearchField
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun AdminMenuScreen(
    onAddMenu: () -> Unit,
    onEditMenu: (Int) -> Unit,
    onOpenToppings: () -> Unit,
    viewModel: AdminMenuViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current
    var deleteTarget by remember { mutableStateOf<Menu?>(null) }

    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.messageShown()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Column(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Kelola Menu", style = MaterialTheme.typography.headlineMedium, color = Navy)
                    Surface(onClick = onOpenToppings, shape = PillShape, color = SkyContainer) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Icecream, null, tint = Navy, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Topping", style = MaterialTheme.typography.labelMedium, color = Navy)
                        }
                    }
                }
                SearchField(state.query, viewModel::onQueryChange)
                CategoryChipRow(state.categories, state.categoryId, viewModel::onCategorySelect)
            }
            Spacer(Modifier.size(8.dp))

            when {
                state.loading && state.menus.isEmpty() -> LoadingBox()
                state.error != null && state.menus.isEmpty() -> ErrorState(state.error, onRetry = viewModel::refresh)
                state.menus.isEmpty() -> EmptyState(
                    icon = Icons.Filled.RestaurantMenu,
                    title = "Belum ada menu",
                    message = "Menu yang kamu cari tidak ditemukan atau belum ditambahkan.",
                    actionText = "Tambah Menu",
                    onAction = onAddMenu,
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.menus, key = { it.id }) { menu ->
                        MenuRow(
                            menu = menu,
                            onToggle = { viewModel.toggleAvailable(menu) },
                            onEdit = { onEditMenu(menu.id) },
                            onDelete = { deleteTarget = menu },
                        )
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onAddMenu,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = ActionBlue,
            contentColor = Ink,
            icon = { Icon(Icons.Filled.Add, null) },
            text = { Text("Tambah Menu") },
        )
    }

    deleteTarget?.let { menu ->
        ConfirmDeleteDialog(
            title = "Hapus menu ini?",
            message = "Menu yang dihapus tidak bisa dikembalikan.",
            onConfirm = { viewModel.delete(menu); deleteTarget = null },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun MenuRow(menu: Menu, onToggle: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    IkilohCard(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            MenuImage(menu.imageUrl, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)).background(SkyContainer))
            Column(Modifier.weight(1f)) {
                Text(menu.categoryName ?: "", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Text(menu.name, style = MaterialTheme.typography.titleMedium, color = Ink)
                Text(menu.price.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Navy)
            }
        }
        Spacer(Modifier.size(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvailabilitySwitch(menu.isAvailable, { onToggle() })
                Spacer(Modifier.width(8.dp))
                Text(
                    if (menu.isAvailable) "Tersedia" else "Habis",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (menu.isAvailable) Navy else ErrorRed,
                )
            }
            Row {
                IconButton(onClick = onEdit) { Icon(Icons.Filled.EditNote, "Edit ${menu.name}", tint = Navy) }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.DeleteOutline, "Hapus ${menu.name}", tint = ErrorRed) }
            }
        }
    }
}