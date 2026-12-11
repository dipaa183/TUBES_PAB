package com.ikiloh.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ikiloh.app.R
import com.ikiloh.app.ui.theme.SkyContainer

/** Foto profil bulat. Jika belum ada foto atau gagal dimuat, tampil logo Ikiloh!. */
@Composable
fun ProfileAvatar(
    photoUrl: String?,
    size: Dp,
    uploading: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val fallback = painterResource(R.drawable.logo_ikiloh)
    Box(
        modifier
            .size(size)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(SkyContainer),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = photoUrl,
            contentDescription = "Foto profil",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            placeholder = fallback,
            error = fallback,
            fallback = fallback,
        )
        if (uploading) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(Modifier.size(28.dp), color = Color.White, strokeWidth = 3.dp)
            }
        }
    }
}