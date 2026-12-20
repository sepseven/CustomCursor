package com.customcursor.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.customcursor.app.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.IOException

class CursorViewModel(application: Application) : AndroidViewModel(application) {
    private val draft = MutableStateFlow(CursorConfig())
    val config = draft.asStateFlow()
    private val saved = MutableStateFlow<CursorConfig?>(null)
    val persisted = saved.asStateFlow()
    private val failure = MutableStateFlow(false)
    val saveFailed = failure.asStateFlow()

    init {
        viewModelScope.launch {
            val original = draft.value
            try {
                val loaded = application.savedCursor.first()
                draft.compareAndSet(original, loaded)
                saved.value = loaded
            } catch (_: IOException) {
                failure.value = true
            }
        }
    }

    fun selectPreset(set: CursorSet) = draft.update { it.styled(set, it.shape) }
    fun updateShape(s: CursorShape) = draft.update { it.styled(it.preset, s) }
    fun updateSize(s: Float) = draft.update { it.copy(sizeDp = s) }
    fun updateFillColor(c: Int) = draft.update { it.copy(fillColorArgb = c) }
    fun updateBorderColor(c: Int) = draft.update { it.copy(borderColorArgb = c) }
    fun updateBorderThickness(d: Float) = draft.update { it.copy(borderThicknessDp = d) }
    fun updateOpacity(o: Float) = draft.update { it.copy(opacity = o) }

    fun applyAndPersist() {
        val chosen = draft.value
        viewModelScope.launch {
            try {
                getApplication<Application>().saveCursor(chosen)
                saved.value = chosen
                failure.value = false
            } catch (_: IOException) {
                failure.value = true
            }
        }
    }
}
