package com.example.heartratebridge

import android.content.Context
import androidx.health.services.client.HealthServices
import androidx.health.services.client.MeasureCallback
import androidx.health.services.client.data.Availability
import androidx.health.services.client.data.DataPointContainer
import androidx.health.services.client.data.DataType
import androidx.health.services.client.data.DeltaDataType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class HealthServicesManager(context: Context) {
    private val measureClient = HealthServices.getClient(context).measureClient

    fun heartRateFlow(): Flow<Int> = callbackFlow {
        val callback = object : MeasureCallback {
            override fun onAvailabilityChanged(
                dataType: DeltaDataType<*, *>,
                availability: Availability
            ) {
                Unit
            }

            override fun onDataReceived(data: DataPointContainer) {
                val hrData = data.getData(DataType.HEART_RATE_BPM)
                val latest = hrData.lastOrNull()?.value?.toInt() ?: return
                trySend(latest)
            }
        }

        try {
            measureClient.registerMeasureCallback(DataType.HEART_RATE_BPM, callback).await()
        } catch (e: Exception) {
            close(e)
            return@callbackFlow
        }

        awaitClose {
            measureClient.unregisterMeasureCallbackAsync(DataType.HEART_RATE_BPM, callback)
        }
    }

    fun demoHeartRateFlow(): Flow<Int> = flow {
        var current = 88
        while (true) {
            val delta = Random.nextInt(-4, 5)
            current = (current + delta).coerceIn(70, 145)
            emit(current)
            delay(1000)
        }
    }
}
