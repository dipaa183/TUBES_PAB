@file:OptIn(ExperimentalMaterial3Api::class)

package com.ikiloh.app.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikiloh.app.data.model.Menu
import com.ikiloh.app.data.model.Topping
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.ErrorBanner
import com.ikiloh.app.ui.components.ErrorState
import com.ikiloh.app.ui.components.LoadingBox
import com.ikiloh.app.ui.profile.ProfileAvatar
import com.ikiloh.app.ui.theme.ActionBlue
import com.ikiloh.app.ui.theme.ActionBlueHover
import com.ikiloh.app.ui.theme.CardShape
import com.ikiloh.app.ui.theme.CardWhite
import com.ikiloh.app.ui.theme.Ink
import com.ikiloh.app.ui.theme.InkMuted
import com.ikiloh.app.ui.theme.Jackfruit
import com.ikiloh.app.ui.theme.Navy
import com.ikiloh.app.ui.theme.Outline
import com.ikiloh.app.ui.theme.PillShape
import com.ikiloh.app.ui.theme.SkyContainer
import com.ikiloh.app.ui.util.toRupiah

@Composable
fun HomeScreen(
    cartVm: CartViewModel,
    onOpenMenu: (Int) -> Unit,
    onOpenMenuTab: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenProfile: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
) {
    val state = viewModel.state

    Box(Modifier.fillMaxSize()) {
        when {
            state.loading && state.menus.isEmpty() -> LoadingBox()
            state.error != null && state.menus.isEmpty() -> ErrorState(state.error, onRetry = viewModel::load)

            else -> Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // ---- Sapaan dan foto profil ----
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        val nama = state.userName.substringBefore(" ").ifBlank { "Sobat" }
                        Text("Halo, $nama! 👋", style = MaterialTheme.typography.headlineMedium, color = Navy)
                        Text("Mau yang seger apa hari ini?", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                    }
                    ProfileAvatar(state.photoUrl, 48.dp, modifier = Modifier.clickable(onClick = onOpenProfile))
                }

                // ---- Kotak cari: mengetuknya membuka tab Menu ----
                Surface(
                    onClick = onOpenMenuTab,
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().heightIn(min = 52.dp),
                    shape = PillShape,
                    color = CardWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Outline),
                ) {
                    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Search, null, tint = InkMuted)
                        Spacer(Modifier.width(12.dp))
                        Text("Cari es teler, jus...", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                    }
                }

                if (state.error != null) ErrorBanner(state.error, Modifier.padding(horizontal = 16.dp))

                // ---- Banner promo ----
                state.featured?.let { HeroBanner(it, onOrder = { onOpenMenu(it.id) }) }

                // ---- Kategori ----
                CategoryChipRow(
                    state.categories, state.selectedCategoryId, viewModel::selectCategory,
                    Modifier.padding(horizontal = 16.dp),
                )

                // ---- Menu favorit ----
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Menu Favorit", style = MaterialTheme.typography.headlineSmall, color = Navy)
                        Text(
                            "Lihat Semua",
                            style = MaterialTheme.typography.labelMedium,
                            color = ActionBlue,
                            modifier = Modifier.clickable(onClick = onOpenMenuTab).padding(8.dp),
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.visibleMenus, key = { it.id }) { menu ->
                            MenuGridCard(
                                menu = menu,
                                modifier = Modifier.width(168.dp),
                                onClick = { onOpenMenu(menu.id) },
                                onAdd = { onOpenMenu(menu.id) },
                            )
                        }
                    }
                }

                // ---- Topping ----
                if (state.toppings.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Topping Favorit",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Navy,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            state.toppings.forEach { ToppingChip(it) }
                        }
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

@Composable
private fun HeroBanner(menu: Menu, onOrder: () -> Unit) {
    Box(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(CardShape)
            .background(Brush.linearGradient(listOf(Navy, ActionBlueHover)))
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = PillShape, color = Jackfruit) {
                    Text(
                        "Menu Spesial",
                        style = MaterialTheme.typography.labelSmall,
                        color = Ink,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
                Text(menu.name, style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(menu.price.toRupiah(), style = MaterialTheme.typography.titleMedium, color = SkyContainer)
                Surface(onClick = onOrder, shape = PillShape, color = CardWhite) {
                    Text(
                        "Pesan Sekarang",
                        style = MaterialTheme.typography.labelMedium,
                        color = Navy,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                }
            }
            MenuImage(
                menu.imageUrl,
                Modifier.size(width = 112.dp, height = 128.dp).clip(CardShape).background(CardWhite),
            )
        }
    }
}

@Composable
private fun ToppingChip(topping: Topping) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(88.dp)) {
        Box(
            Modifier.size(56.dp).background(SkyContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Icecream, null, tint = Navy, modifier = Modifier.size(28.dp)) }
        Spacer(Modifier.size(6.dp))
        Text(
            topping.name,
            style = MaterialTheme.typography.labelMedium,
            color = Ink,
            maxLines = 2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Text("+${topping.price.toRupiah()}", style = MaterialTheme.typography.labelSmall, color = ActionBlue)
    }
}