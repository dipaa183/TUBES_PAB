package com.ikiloh.app.ui.customer

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.EmptyState
import com.ikiloh.app.ui.components.ErrorState
import com.ikiloh.app.ui.theme.ActionBlue
import com.ikiloh.app.ui.theme.CardShape
import com.ikiloh.app.ui.theme.Navy
import com.ikiloh.app.ui.theme.PillShape
import com.ikiloh.app.ui.theme.SkyContainer
import com.ikiloh.app.ui.theme.SkyContainerHigh

@Composable
fun MenuScreen(
    cartVm: CartViewModel,
    onOpenMenu: (Int) -> Unit,
    onOpenCart: () -> Unit,
    viewModel: MenuViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {

            // ---- Header: judul, jumlah menu, pencarian, kategori ----
            Column(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daftar Menu", style = MaterialTheme.typography.headlineMedium, color = Navy)
                    if (!state.loading || state.menus.isNotEmpty()) {
                        Surface(shape = PillShape, color = SkyContainer) {
                            Text(
                                "${state.menus.size} Menu",
                                style = MaterialTheme.typography.labelSmall,
                                color = Navy,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                SearchField(state.query, viewModel::onQueryChange)
                CategoryChipRow(state.categories, state.categoryId, viewModel::onCategorySelect)
            }

            Spacer(Modifier.size(8.dp))
            if (state.loading && state.menus.isNotEmpty()) {
                LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 16.dp), color = ActionBlue, trackColor = SkyContainer)
            }

            // ---- Isi: skeleton / error / kosong / grid ----
            when {
                state.loading && state.menus.isEmpty() -> SkeletonGrid()

                state.error != null && state.menus.isEmpty() ->
                    ErrorState(state.error, onRetry = viewModel::retry)

                state.menus.isEmpty() -> EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "Menu tidak ditemukan",
                    message = "Coba kata kunci lain atau lihat semua menu segar kami.",
                    actionText = "Lihat Semua Menu",
                    onAction = viewModel::clearFilters,
                )

                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.menus, key = { it.id }) { menu ->
                        MenuGridCard(
                            menu = menu,
                            onClick = { onOpenMenu(menu.id) },
                            onAdd = { onOpenMenu(menu.id) },   // tombol + juga membuka detail
                        )
                    }
                }
            }
        }

        CartFab(
            count = cartVm.totalQty,
            onClick = onOpenCart,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }
}

/** Kotak abu-abu berkedip saat data dimuat (sesuai desain "memuat"). */
@Composable
private fun SkeletonGrid() {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "alpha",
    )
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        userScrollEnabled = false,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(6) {
            Box(
                Modifier.fillMaxWidth().height(220.dp).clip(CardShape).background(SkyContainerHigh.copy(alpha = alpha)),
            )
        }
    }
}