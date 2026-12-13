package com.freekiosk

import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.EnumMap
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

internal enum class VolumeKeyDirection(val wireValue: String) {
    UP("up"), DOWN("down");

    companion object {
        fun fromWire(value: String) = entries.firstOrNull { it.wireValue == value }
    }
}

/** Tracks handled physical presses so the page/OS never receives their repeats or release. */
internal class VolumeKeyPresses(private val repeatIntervalMs: Long = 300L) {
    private data class Held(val target: URL, var lastSentAt: Long, val shortcut: Boolean)
    private val held = EnumMap<VolumeKeyDirection, Held>(VolumeKeyDirection::class.java)

    fun down(
        direction: VolumeKeyDirection,
        repeat: Boolean,
        active: Boolean,
        nowMs: Long,
        getTarget: () -> URL?,
        consumeSettingsShortcut: () -> Boolean,
        send: (URL, VolumeKeyDirection) -> Unit,
    ): Boolean {
        if (repeat) {
            val current = held[direction] ?: return false
            if (active && !current.shortcut && nowMs - current.lastSentAt >= repeatIntervalMs) {
                current.lastSentAt = nowMs
                send(current.target, direction)
            }
            return true
        }
        held.remove(direction)
        if (!active) return false
        val target = getTarget() ?: return false
        val shortcut = consumeSettingsShortcut()
        held[direction] = Held(target, nowMs, shortcut)
        if (!shortcut) send(target, direction)
        return true
    }

    fun up(direction: VolumeKeyDirection): Boolean = held.remove(direction) != null

    fun clear() = held.clear()
}

internal object VolumeKeyWebhooks {
    const val MODE = "webhook"
    const val URL_KEY = "@kiosk_volume_key_webhook_url"
    private const val REQUEST_TIMEOUT_MS = 1500
    private val queue = ThreadPoolExecutor(
        1, 1, 0L, TimeUnit.MILLISECONDS, ArrayBlockingQueue(4),
    ) { task -> Thread(task, "volume-key-webhooks").apply { isDaemon = true } }

    fun parseUrl(text: String): URL? {
        val value = text.trim()
        if (value.isEmpty() || value.length > 2048) return null
        return runCatching {
            val uri = URI(value)
            if (!uri.scheme.equals("https", true) && !uri.scheme.equals("http", true)) return null
            if (uri.host.isNullOrEmpty() || uri.rawUserInfo != null || uri.rawFragment != null ||
                (uri.port != -1 && uri.port !in 1..65535)) return null
            uri.toURL()
        }.getOrNull()
    }

    /** Short bounded FIFO. A disconnected endpoint must not replay old volume changes later. */
    fun enqueue(target: URL, direction: VolumeKeyDirection, onResult: ((Int) -> Unit)? = null) {
        val created = System.nanoTime()
        try {
            queue.execute {
                val age = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - created)
                val result = if (onResult == null && age > 1000) 0 else post(target, direction)
                onResult?.invoke(result)
            }
        } catch (_: RejectedExecutionException) {
            onResult?.invoke(0)
        }
    }

    /** HTTP status, or zero when no HTTP response arrived. Never retry a volume change. */
    fun post(target: URL, direction: VolumeKeyDirection): Int {
        var connection: HttpURLConnection? = null
        return try {
            connection = target.openConnection() as HttpURLConnection
            val body = """{"direction":"${direction.wireValue}"}""".toByteArray(Charsets.UTF_8)
            connection.requestMethod = "POST"
            connection.instanceFollowRedirects = false
            connection.connectTimeout = REQUEST_TIMEOUT_MS
            connection.readTimeout = REQUEST_TIMEOUT_MS
            connection.useCaches = false
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setFixedLengthStreamingMode(body.size)
            connection.outputStream.use { it.write(body) }
            connection.responseCode
        } catch (_: Exception) {
            // The webhook URL itself grants access. Never put it in logs or surfaced errors.
            0
        } finally {
            connection?.disconnect()
        }
    }
}
