@file:OptIn(ExperimentalMaterial3Api::class)

package com.ikiloh.app.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ikiloh.app.R
import com.ikiloh.app.data.model.Category
import com.ikiloh.app.data.model.Menu
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*
import com.ikiloh.app.ui.util.toRupiah

/** Foto menu dari URL; jika kosong atau gagal tampil logo Ikiloh!. */
@Composable
fun MenuImage(url: String?, modifier: Modifier = Modifier) {
    val fallback = painterResource(R.drawable.logo_ikiloh)
    AsyncImage(
        model = url,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Crop,
        placeholder = fallback,
        error = fallback,
        fallback = fallback,
    )
}

/** Kolom pencarian berbentuk pill dengan tombol hapus. */
@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Cari es teler, jus...",
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        singleLine = true,
        shape = PillShape,
        placeholder = { Text(placeholder, color = InkMuted) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = InkMuted) },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian", tint = InkMuted)
                }
            }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ActionBlue,
            unfocusedBorderColor = Outline,
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            focusedTextColor = Ink,
            unfocusedTextColor = Ink,
        ),
    )
}

/** Baris chip kategori: Semua + kategori dari server. selectedId null = Semua. */
@Composable
fun CategoryChipRow(
    categories: List<Category>,
    selectedId: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IkilohChip("Semua", selectedId == null) { onSelect(null) }
        categories.forEach { c ->
            IkilohChip(c.name, selectedId == c.id) { onSelect(c.id) }
        }
    }
}

/** Kartu menu: foto, nama, deskripsi, harga, dan tombol +. */
@Composable
fun MenuGridCard(
    menu: Menu,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IkilohCard(
        modifier.fillMaxWidth().alpha(if (menu.isAvailable) 1f else 0.65f),
        onClick = onClick,
    ) {
        Box {
            MenuImage(
                menu.imageUrl,
                Modifier.fillMaxWidth().height(110.dp).clip(InputShape).background(SkyContainer),
            )
            if (!menu.isAvailable) {
                Surface(
                    shape = PillShape,
                    color = ErrorRed,
                    modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
                ) {
                    Text(
                        "Habis",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnErrorInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Spacer(Modifier.size(8.dp))
        Text(menu.name, style = MaterialTheme.typography.titleMedium, color = Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            menu.description.orEmpty(),
            style = MaterialTheme.typography.labelSmall,
            color = InkMuted,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.size(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(menu.price.toRupiah(), style = MaterialTheme.typography.titleMedium, color = Navy)
            CircleActionButton(
                icon = Icons.Filled.Add,
                description = if (menu.isAvailable) "Pilih ${menu.name}" else "${menu.name} habis",
                onClick = onAdd,
                enabled = menu.isAvailable,
            )
        }
    }
}

/** Tombol keranjang melayang dengan lencana jumlah item. */
@Composable
fun CartFab(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        containerColor = ActionBlue,
        contentColor = Ink,
    ) {
        BadgedBox(
            badge = {
                if (count > 0) {
                    Badge(containerColor = ErrorRed, contentColor = Color.White) { Text("$count") }
                }
            },
        ) {
            Icon(Icons.Filled.ShoppingBag, contentDescription = "Keranjang belanja, $count item")
        }
    }
}