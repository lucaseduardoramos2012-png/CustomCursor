package com.customcursor.app.viewmodel
import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.customcursor.app.model.CursorConfig
import com.customcursor.app.model.CursorConfigStore
import com.customcursor.app.model.CursorShape
import com.customcursor.app.service.CursorOverlayService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CursorViewModel(application: Application) : AndroidViewModel(application) {
    private val _config = MutableStateFlow(CursorConfig())
    val config: StateFlow<CursorConfig> = _config.asStateFlow()

    init { viewModelScope.launch { loadConfig() } }

    private suspend fun loadConfig() {
        _config.value = CursorConfigStore.read(getApplication())
    }

    fun updateShape(s: CursorShape)    = _config.update { it.copy(shape=s) }
    fun updateSize(s: Float)           = _config.update { it.copy(sizeDp=s) }
    fun updateFillColor(c: Int)        = _config.update { it.copy(fillColorArgb=c) }
    fun updateBorderColor(c: Int)      = _config.update { it.copy(borderColorArgb=c) }
    fun updateBorderThickness(d: Float)= _config.update { it.copy(borderThicknessDp=d) }
    fun updateOpacity(o: Float)        = _config.update { it.copy(opacity=o) }

    fun applyAndPersist() {
        viewModelScope.launch {
            val cfg = _config.value.copy(isEnabled = true)
            CursorConfigStore.save(getApplication(), cfg)
            _config.value = cfg

            val ctx = getApplication<Application>()
            ctx.sendBroadcast(Intent(CursorOverlayService.ACTION_UPDATE_CONFIG).apply {
                putExtra(CursorOverlayService.EXTRA_CONFIG_SHAPE, cfg.shape.name)
                putExtra(CursorOverlayService.EXTRA_CONFIG_SIZE, cfg.sizeDp)
                putExtra(CursorOverlayService.EXTRA_FILL_COLOR, cfg.fillColorArgb)
                putExtra(CursorOverlayService.EXTRA_BORDER_COLOR, cfg.borderColorArgb)
                putExtra(CursorOverlayService.EXTRA_BORDER_THICK, cfg.borderThicknessDp)
                putExtra(CursorOverlayService.EXTRA_OPACITY, cfg.opacity)
                setPackage(ctx.packageName)
            })
        }
    }
}
