package com.example.heartratebridge

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class BridgeApiClient(
    private val baseHttpUrl: String,
    private val baseWsUrl: String
) {
    private val client = OkHttpClient.Builder()
        .readTimeout(5, TimeUnit.SECONDS)
        .connectTimeout(5, TimeUnit.SECONDS)
        .build()

    private var ws: WebSocket? = null

    fun connectWebSocket() {
        if (ws != null) return
        val request = Request.Builder().url(baseWsUrl).build()
        ws = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Unit
            }
        })
    }

    fun closeWebSocket() {
        ws?.close(1000, "stop")
        ws = null
    }

    fun sendWebSocket(bpm: Float, source: String): Boolean {
        val payload = JSONObject()
            .put("bpm", bpm)
            .put("source", source)
            .put("ts", System.currentTimeMillis() / 1000.0)
            .toString()
        return ws?.send(payload) == true
    }

    fun sendHttp(bpm: Float, source: String): Boolean {
        val payload = JSONObject()
            .put("bpm", bpm)
            .put("source", source)
            .put("ts", System.currentTimeMillis() / 1000.0)
            .toString()

        val request = Request.Builder()
            .url("$baseHttpUrl/ingest")
            .post(payload.toRequestBody("application/json".toMediaType()))
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (_: Exception) {
            false
        }
    }
}
