package com.example.heartratebridge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels

class MainActivity : ComponentActivity() {
    private val viewModel: HeartRateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            HeartRateScreen(
                state = viewModel.uiState,
                onStart = { viewModel.startMeasurement() },
                onStop = { viewModel.stopMeasurement() },
                onSwitchTransport = { useWebSocket -> viewModel.useWebSocket(useWebSocket) },
                onSwitchDemo = { enabled -> viewModel.useDemoMode(enabled) }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.startMeasurement()
    }

    override fun onStop() {
        viewModel.stopMeasurement()
        super.onStop()
    }
}
