package com.example.heartratebridge

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HeartRateUiState(
    val bpm: Int = 0,
    val isMeasuring: Boolean = false,
    val transport: String = "HTTP",
    val sourceMode: String = "DEMO",
    val status: String = "Idle",
    val recent: List<Int> = emptyList()
)

class HeartRateViewModel(app: Application) : AndroidViewModel(app) {
    private val manager = HealthServicesManager(app.applicationContext)

    private val bridge = BridgeApiClient(
        baseHttpUrl = "http://10.0.2.2:8000",
        baseWsUrl = "ws://10.0.2.2:8000/ws/hr"
    )

    private val _uiState = MutableStateFlow(HeartRateUiState())
    val uiState: StateFlow<HeartRateUiState> = _uiState.asStateFlow()

    private var collectorJob: Job? = null
    private var useWebSocket: Boolean = false
    private var useDemoMode: Boolean = true

    fun useWebSocket(enabled: Boolean) {
        useWebSocket = enabled
        _uiState.update { it.copy(transport = if (enabled) "WebSocket" else "HTTP") }
    }

    fun useDemoMode(enabled: Boolean) {
        useDemoMode = enabled
        _uiState.update { it.copy(sourceMode = if (enabled) "DEMO" else "MEASURE") }
        restartMeasurement()
    }

    fun startMeasurement() {
        if (collectorJob != null) return

        collectorJob = viewModelScope.launch {
            _uiState.update { it.copy(isMeasuring = true, status = "Measuring...") }

            if (useWebSocket) {
                bridge.connectWebSocket()
            }

            val stream = if (useDemoMode) manager.demoHeartRateFlow() else manager.heartRateFlow()

            stream.collect { bpm ->
                val history = (_uiState.value.recent + bpm).takeLast(30)
                _uiState.update { it.copy(bpm = bpm, recent = history) }

                val sent = if (useWebSocket) {
                    bridge.sendWebSocket(bpm.toFloat(), sourceTag())
                } else {
                    bridge.sendHttp(bpm.toFloat(), sourceTag())
                }

                _uiState.update {
                    it.copy(status = if (sent) "Sent ${it.transport}" else "Send failed")
                }
            }
        }
    }

    private fun sourceTag(): String {
        return if (useDemoMode) "wear-demo" else "wear-measure-client"
    }

    fun stopMeasurement() {
        collectorJob?.cancel()
        collectorJob = null
        bridge.closeWebSocket()
        _uiState.update { it.copy(isMeasuring = false, status = "Stopped") }
    }

    private fun restartMeasurement() {
        if (_uiState.value.isMeasuring) {
            stopMeasurement()
            startMeasurement()
        }
    }

    override fun onCleared() {
        stopMeasurement()
        super.onCleared()
    }
}
