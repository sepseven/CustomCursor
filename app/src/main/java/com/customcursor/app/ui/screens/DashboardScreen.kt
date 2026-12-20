package com.customcursor.app.ui.screens

import android.content.ComponentName
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.customcursor.app.model.CursorShape
import com.customcursor.app.model.CursorSet
import com.customcursor.app.accessibility.CursorAccessibilityService
import com.customcursor.app.accessibility.OverlayState
import com.customcursor.app.ui.components.ColorPickerDialog
import com.customcursor.app.ui.components.CursorPreviewCanvas
import com.customcursor.app.ui.theme.NeonCyan
import com.customcursor.app.viewmodel.CursorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(vm: CursorViewModel) {
    val config by vm.config.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    var showFill by remember { mutableStateOf(false) }
    var showBorder by remember { mutableStateOf(false) }
    val status by CursorAccessibilityService.status.collectAsStateWithLifecycle()
    val configured = serviceEnabled()
    val saved by vm.persisted.collectAsStateWithLifecycle()
    val saveFailed by vm.saveFailed.collectAsStateWithLifecycle()
    val serviceOn = status != OverlayState.DISCONNECTED
    val tracking = status == OverlayState.TRACKING || status == OverlayState.WAITING
    val banner = when (status) {
        OverlayState.DISCONNECTED -> if (configured) "Service enabled • Waiting for connection"
            else "Service off • Tap to enable"
        OverlayState.READY -> "Service connected • Tracking off"
        OverlayState.WAITING -> "Overlay attached • Move your mouse"
        OverlayState.TRACKING -> "Overlay active • Mouse detected"
        OverlayState.ERROR -> "Service connected • Overlay failed"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Custom Cursor",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = NeonCyan
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    IconButton(onClick = { ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }) {
                        Icon(Icons.Outlined.Tune, contentDescription = null, tint = NeonCyan)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val statusBrush = if (serviceOn && status != OverlayState.ERROR)
                Brush.horizontalGradient(listOf(Color(0xFF1B5E20), Color(0xFF2E7D32)))
            else
                Brush.horizontalGradient(listOf(Color(0xFF4A148C), Color(0xFF6A1B9A)))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(statusBrush)
                    .clickable(enabled = !serviceOn) { ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (serviceOn) Icons.Filled.CheckCircle else Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = banner,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (serviceOn && Build.VERSION.SDK_INT >= 34) {
                SectionCard("System-wide tracking") {
                    Text("Tracking intercepts mouse clicks and scrolling in every app. " +
                        "Use your touchscreen to return here and stop tracking. " +
                        "The Android pointer may remain visible.")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { CursorAccessibilityService.requestTracking(!tracking && status != OverlayState.ERROR) }) {
                        Text(when {
                            tracking -> "Stop tracking"
                            status == OverlayState.ERROR -> "Dismiss error"
                            else -> "Start tracking with saved cursor"
                        })
                    }
                }
            } else if (Build.VERSION.SDK_INT < 34) {
                Text("System-wide tracking requires Android 14 or newer.")
            }

            SectionCard("Live Preview") {
                CursorPreviewCanvas(config = config, modifier = Modifier.fillMaxWidth())
            }

            SectionCard("Cursor set") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (set in CursorSet.entries) {
                        FilterChip(
                            selected = set == config.preset,
                            onClick = { vm.selectPreset(set) },
                            label = { Text(set.label) }
                        )
                    }
                }
                Text("Choose a shape manually, then tap Set Now to save it for tracking.",
                    style = MaterialTheme.typography.bodySmall)
            }

            SectionCard("Shape") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CursorShape.entries) { shape ->
                        val isSelected = shape == config.shape
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) NeonCyan else MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .clickable { vm.updateShape(shape) }
                                .border(
                                    width = if (isSelected) 0.dp else 1.dp,
                                    color = MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Text(
                                text = shape.label,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            SectionCard("Size  ${config.sizeDp.toInt()} dp") {
                Slider(
                    value = config.sizeDp,
                    onValueChange = vm::updateSize,
                    valueRange = 16f..80f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = NeonCyan.copy(alpha = 0.2f)
                    )
                )
            }

            SectionCard("Colors") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val colorItems = listOf(
                        "Fill" to Color(config.fillColorArgb),
                        "Border" to Color(config.borderColorArgb)
                    )
                    for ((index, item) in colorItems.withIndex()) {
                        val (label, color) = item
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                                .clickable { if (index == 0) showFill = true else showBorder = true }
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    Modifier.size(36.dp)
                                        .background(color, RoundedCornerShape(8.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                                )
                                Column {
                                    Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                                    Text("Tap to change", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(0.4f))
                                }
                            }
                        }
                    }
                }
            }

            SectionCard("Border Thickness  ${"%.1f".format(config.borderThicknessDp)} dp") {
                Slider(
                    value = config.borderThicknessDp,
                    onValueChange = vm::updateBorderThickness,
                    valueRange = 0f..8f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = NeonCyan.copy(alpha = 0.2f)
                    )
                )
            }

            SectionCard("Opacity  ${(config.opacity * 100).toInt()}%") {
                Slider(
                    value = config.opacity,
                    onValueChange = vm::updateOpacity,
                    valueRange = 0.2f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = NeonCyan.copy(alpha = 0.2f)
                    )
                )
            }

            Button(
                onClick = vm::applyAndPersist,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
            ) {
                Text(if (saved == config && !saveFailed) "Saved" else "Set Now", color = Color.Black)
            }
            if (saveFailed) Text("Could not access cursor settings. Tap Set Now to retry.")

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showFill) {
        ColorPickerDialog(
            title = "Fill Color",
            currentColor = Color(config.fillColorArgb),
            onColorSelected = vm::updateFillColor,
            onDismiss = { showFill = false }
        )
    }
    if (showBorder) {
        ColorPickerDialog(
            title = "Border Color",
            currentColor = Color(config.borderColorArgb),
            onColorSelected = vm::updateBorderColor,
            onDismiss = { showBorder = false }
        )
    }
}

@Composable
fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 4.dp
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun serviceEnabled(): Boolean {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val resolver = context.contentResolver
    val key = Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    val component = remember(context) { ComponentName(context, CursorAccessibilityService::class.java) }
    fun readEnabled() = Settings.Secure.getString(resolver, key).orEmpty()
        .split(':').any { ComponentName.unflattenFromString(it) == component }
    var enabled by remember(context) { mutableStateOf(readEnabled()) }
    DisposableEffect(lifecycle, resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { enabled = readEnabled() }
        }
        val resume = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) enabled = readEnabled()
        }
        resolver.registerContentObserver(Settings.Secure.getUriFor(key), false, observer)
        lifecycle.addObserver(resume)
        onDispose {
            lifecycle.removeObserver(resume)
            resolver.unregisterContentObserver(observer)
        }
    }
    return enabled
}
