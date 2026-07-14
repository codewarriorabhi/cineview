package com.example.cineview.ui.screens.settings

import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineview.data.local.datastore.SettingsManager
import com.example.cineview.data.local.datastore.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsManager: SettingsManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _settings = MutableStateFlow<UserSettings?>(null)
    val settings: StateFlow<UserSettings?> = _settings.asStateFlow()

    private val _storageInfo = MutableStateFlow("")
    val storageInfo: StateFlow<String> = _storageInfo.asStateFlow()

    init {
        viewModelScope.launch {
            settingsManager.settingsFlow.collect {
                _settings.value = it
            }
        }
        calculateStorage()
    }

    fun updateThemeMode(mode: Int) = viewModelScope.launch {
        settingsManager.updateThemeMode(mode)
    }

    fun updateAutoPlay(enabled: Boolean) = viewModelScope.launch {
        settingsManager.updateAutoPlay(enabled)
    }

    fun updateBackgroundPlay(enabled: Boolean) = viewModelScope.launch {
        settingsManager.updateBackgroundPlay(enabled)
    }

    private fun calculateStorage() {
        val path = Environment.getDataDirectory()
        val stat = StatFs(path.path)
        val blockSize = stat.blockSizeLong
        val availableBlocks = stat.availableBlocksLong
        val totalBlocks = stat.blockCountLong
        
        val available = availableBlocks * blockSize / (1024 * 1024 * 1024)
        val total = totalBlocks * blockSize / (1024 * 1024 * 1024)
        _storageInfo.value = "$available GB free of $total GB"
    }
}
