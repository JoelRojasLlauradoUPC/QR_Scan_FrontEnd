package com.example.android_proyecto.qr.viewmodel

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_proyecto.qr.api.RetrofitClient
import com.example.android_proyecto.qr.model.TicketResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Idle : UiState()
    object Loading : UiState()
    data class Success(val ticket: TicketResponse) : UiState()
    data class VerifySuccess(val ticket: TicketResponse) : UiState() // Éxito en verificación
    data class AlreadyUsed(val ticket: TicketResponse) : UiState()
    data class Error(val message: String) : UiState()
    object ConfigMissing : UiState()
}

class EventViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("qr_prefs", Context.MODE_PRIVATE)
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState

    init {
        val savedUrl = prefs.getString("api_url", null)
        if (savedUrl != null) {
            RetrofitClient.updateBaseUrl(savedUrl)
            _uiState.value = UiState.Idle
        } else {
            _uiState.value = UiState.ConfigMissing
        }
    }

    fun getCurrentUrl(): String {
        return prefs.getString("api_url", "http://") ?: "http://"
    }

    private fun playSound(path: String) {
        try {
            val assetFileDescriptor = getApplication<Application>().assets.openFd(path)
            val mediaPlayer = MediaPlayer()
            mediaPlayer.setDataSource(
                assetFileDescriptor.fileDescriptor,
                assetFileDescriptor.startOffset,
                assetFileDescriptor.length
            )
            mediaPlayer.prepare()
            mediaPlayer.start()
            mediaPlayer.setOnCompletionListener { it.release() }
        } catch (e: Exception) {
            e.printStackTrace()
            // Back-up beep
            val toneG = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
            toneG.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
        }
    }

    fun setApiUrl(url: String) {
        try {
            RetrofitClient.updateBaseUrl(url)
            prefs.edit().putString("api_url", url).apply()
            _uiState.value = UiState.Idle
        } catch (e: Exception) {
            _uiState.value = UiState.Error("URL no válida: ${e.message}")
        }
    }

    fun openSettings() {
        _uiState.value = UiState.ConfigMissing
    }

    fun processQrCode(hash: String, isVerifyOnly: Boolean) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val response = if (isVerifyOnly) {
                    RetrofitClient.eventApi.verifyTicket(hash)
                } else {
                    RetrofitClient.eventApi.enterEvent(hash)
                }

                if (response.isSuccessful) {
                    response.body()?.let {
                        if (isVerifyOnly) {
                            playSound("sounds/query/query.mp3")
                            _uiState.value = UiState.VerifySuccess(it)
                        } else {
                            playSound("sounds/accept/accept.mp3")
                            _uiState.value = UiState.Success(it)
                        }
                    } ?: run {
                        _uiState.value = UiState.Error("Respuesta vacía del servidor")
                    }
                } else if (response.code() == 409) {
                    // Pitido de error siempre para duplicados
                    val toneG = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                    toneG.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 500)
                    
                    val verifyResponse = RetrofitClient.eventApi.verifyTicket(hash)
                    if (verifyResponse.isSuccessful) {
                        verifyResponse.body()?.let {
                            _uiState.value = UiState.AlreadyUsed(it)
                        }
                    } else {
                        _uiState.value = UiState.Error("Entrada ya utilizada")
                    }
                } else {
                    _uiState.value = UiState.Error("Error: ${response.code()}")
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error de conexión")
            }
        }
    }

    fun resetState() {
        _uiState.value = UiState.Idle
    }
}
