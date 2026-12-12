@file:OptIn(ExperimentalMaterial3Api::class)

package com.ikiloh.app.ui.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.Topping
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun AdminToppingScreen(
    onBack: () -> Unit,
    viewModel: AdminToppingViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current
    var deleteTarget by remember { mutableStateOf<Topping?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }
    LaunchedEffect(state.message) {
        state.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.messageShown()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            IkilohTopBar("Kelola Topping", onBack)
            when {
                state.loading && state.toppings.isEmpty() -> LoadingBox()
                state.error != null && state.toppings.isEmpty() -> ErrorState(state.error, onRetry = viewModel::load)
                state.toppings.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Icecream,
                    title = "Belum ada topping",
                    message = "Tambahkan topping agar pelanggan bisa memilihnya.",
                    actionText = "Tambah Topping",
                    onAction = viewModel::openAdd,
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.toppings, key = { it.id }) { t ->
                        IkilohCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(t.name, style = MaterialTheme.typography.titleMedium, color = if (t.isAvailable) Ink else InkMuted)
                                    Text("+${t.price.toRupiah()}", style = MaterialTheme.typography.labelMedium, color = ActionBlueHover)
                                }
                                AvailabilitySwitch(t.isAvailable, { viewModel.toggleAvailable(t) })
                                IconButton(onClick = { viewModel.openEdit(t) }) { Icon(Icons.Filled.EditNote, "Edit ${t.name}", tint = Navy) }
                                IconButton(onClick = { deleteTarget = t }) { Icon(Icons.Filled.DeleteOutline, "Hapus ${t.name}", tint = ErrorRed) }
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = viewModel::openAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = ActionBlue,
            contentColor = Ink,
            icon = { Icon(Icons.Filled.Add, null) },
            text = { Text("Tambah Topping") },
        )
    }

    // ---- Bottom sheet tambah / edit ----
    state.form?.let { form ->
        ModalBottomSheet(
            onDismissRequest = viewModel::closeForm,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CardWhite,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp).imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(if (form.id == null) "Tambah Topping" else "Edit Topping", style = MaterialTheme.typography.headlineSmall, color = Navy)
                IkilohTextField(
                    label = "Nama Topping", value = form.name, onValueChange = viewModel::onName,
                    placeholder = "Contoh: Es Krim Vanila", error = form.nameError,
                )
                IkilohTextField(
                    label = "Harga (Rp)", value = form.price, onValueChange = viewModel::onPrice,
                    placeholder = "3000", keyboardType = KeyboardType.Number, error = form.priceError,
                )
                PrimaryButton(text = "Simpan", loading = form.saving, onClick = viewModel::save, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    deleteTarget?.let { t ->
        ConfirmDeleteDialog(
            title = "Hapus topping ini?",
            message = "Topping \"${t.name}\" akan dihapus dan tidak bisa dikembalikan.",
            onConfirm = { viewModel.delete(t); deleteTarget = null },
            onDismiss = { deleteTarget = null },
        )
    }
}