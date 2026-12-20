package com.customcursor.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.customcursor.app.model.*

@Composable
fun CursorPreviewCanvas(config: CursorConfig, modifier: Modifier = Modifier) {
    val density = LocalDensity.current.density
    val art = remember(config, density) { CursorArt(config, density) }
    val icon = remember(art) {
        PointerIcon(android.view.PointerIcon.create(art.bitmap, art.hotX, art.hotY))
    }
    Surface(modifier.height(150.dp).pointerHoverIcon(icon), color = MaterialTheme.colorScheme.surfaceVariant) {
        Box(contentAlignment = Alignment.Center) {
            Image(art.bitmap.asImageBitmap(), config.shape.label)
        }
    }
}
