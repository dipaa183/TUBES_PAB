package com.ikiloh.app.ui.admin

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.ikiloh.app.ui.components.*
import com.ikiloh.app.ui.theme.*

@Composable
fun AdminMenuFormScreen(
    menuId: Int?,
    onBack: () -> Unit,
    viewModel: AdminMenuFormViewModel = viewModel(),
) {
    val state = viewModel.state
    val context = LocalContext.current
    val id = menuId?.takeIf { it > 0 }          // -1 / null = menu baru

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { viewModel.onImagePicked(it) }
    LaunchedEffect(id) { viewModel.load(id) }

    Column(Modifier.fillMaxSize()) {
        IkilohTopBar(if (state.isEdit) "Edit Menu" else "Tambah Menu", onBack)

        when {
            state.loading -> LoadingBox()
            state.loadError != null -> ErrorState(state.loadError, onRetry = viewModel::retry)
            else -> {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    IkilohCard(Modifier.fillMaxWidth()) {
                        // ---- Foto ----
                        Text("Foto Menu", style = MaterialTheme.typography.labelMedium, color = Ink)
                        Spacer(Modifier.size(8.dp))
                        val preview: Any? = state.imageUri ?: state.existingImageUrl
                        Surface(
                            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            shape = RoundedCornerShape(16.dp),
                            color = SkyContainer,
                            border = BorderStroke(1.dp, ActionBlue),
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                        ) {
                            if (preview != null) {
                                Box {
                                    AsyncImage(
                                        model = preview, contentDescription = "Foto menu",
                                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
                                    )
                                    Surface(
                                        shape = PillShape, color = CardWhite,
                                        modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp),
                                    ) {
                                        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.PhotoCamera, null, tint = Navy, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Ganti Foto Menu", style = MaterialTheme.typography.labelMedium, color = Navy)
                                        }
                                    }
                                }
                            } else {
                                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Icon(Icons.Filled.AddAPhoto, null, tint = Navy, modifier = Modifier.size(36.dp))
                                    Text("Unggah Foto Menu", style = MaterialTheme.typography.titleMedium, color = Navy)
                                    Text("JPG atau PNG, maks. 2 MB", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                }
                            }
                        }
                        Spacer(Modifier.size(16.dp))

                        // ---- Isian ----
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            IkilohTextField(
                                label = "Nama Menu", value = state.name, onValueChange = viewModel::onName,
                                placeholder = "Contoh: Es Teler Kuah Original", error = state.nameError,
                            )

                            Column {
                                Text("Kategori", style = MaterialTheme.typography.labelMedium, color = Ink)
                                Spacer(Modifier.size(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    state.categories.forEach { c ->
                                        IkilohChip(c.name, state.categoryId == c.id) { viewModel.onCategory(c.id) }
                                    }
                                }
                                state.categoryError?.let {
                                    Text(it, style = MaterialTheme.typography.labelSmall, color = ErrorRed, modifier = Modifier.padding(top = 4.dp))
                                }
                            }

                            IkilohTextField(
                                label = "Harga (Rp)", value = state.price, onValueChange = viewModel::onPrice,
                                placeholder = "10000", keyboardType = KeyboardType.Number, error = state.priceError,
                            )
                            IkilohTextField(
                                label = "Deskripsi", value = state.description, onValueChange = viewModel::onDescription,
                                placeholder = "Tulis deskripsi singkat menu...", singleLine = false,
                            )

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Tersedia", style = MaterialTheme.typography.titleMedium, color = Ink)
                                    Text("Tampilkan menu di aplikasi pelanggan", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                                }
                                AvailabilitySwitch(state.available, viewModel::onAvailable)
                            }
                        }
                    }
                    state.error?.let { ErrorBanner(it) }
                    Spacer(Modifier.size(8.dp))
                }

                Surface(color = CardWhite, shadowElevation = 8.dp) {
                    PrimaryButton(
                        text = "Simpan",
                        loading = state.saving,
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        onClick = {
                            viewModel.save {
                                Toast.makeText(context, if (state.isEdit) "Menu diperbarui" else "Menu ditambahkan", Toast.LENGTH_SHORT).show()
                                onBack()
                            }
                        },
                    )
                }
            }
        }
    }
}