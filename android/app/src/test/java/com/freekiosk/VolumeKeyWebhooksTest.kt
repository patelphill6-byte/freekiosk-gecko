package com.freekiosk

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.URL
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.*
import org.junit.Test

class VolumeKeyWebhooksTest {
    private val url = URL("http://homeassistant.local:8123/api/webhook/test")
    private val up = VolumeKeyDirection.UP
    private val down = VolumeKeyDirection.DOWN

    @Test
    fun acceptsOrdinaryHttpUrlsWithoutUserInfoOrFragment() {
        assertNotNull(VolumeKeyWebhooks.parseUrl(" https://ha.internal/api/webhook/test "))
        assertNotNull(VolumeKeyWebhooks.parseUrl("http://192.168.1.1:8123/api/webhook/test"))
        for (invalid in listOf(
            "", "file:///etc/hosts", "ftp://ha.local/api", "https:///api", "http://ha.test:0/",
            "http://ha.test:65536/", "https://user:password@ha.test/path", "http://ha.test/a#fragment",
        )) assertNull(invalid, VolumeKeyWebhooks.parseUrl(invalid))
    }

    @Test
    fun capturesOnlyConfiguredForegroundPresses() {
        val keys = VolumeKeyPresses()
        val sent = mutableListOf<VolumeKeyDirection>()
        val send = { _: URL, direction: VolumeKeyDirection -> sent.add(direction); Unit }
        assertFalse(keys.down(up, false, false, 0, { error("must not read") }, { false }, send))
        assertFalse(keys.down(up, false, true, 0, { null }, { false }, send))
        assertTrue(keys.down(up, false, true, 10, { url }, { false }, send))
        assertTrue(keys.down(down, false, true, 11, { url }, { false }, send))
        assertTrue(keys.up(up))
        assertTrue(keys.up(down))
        assertFalse(keys.up(down))
        assertEquals(listOf(up, down), sent)
    }

    @Test
    fun throttlesHeldKeysAndDoesNotRepeatWhenKioskLosesFocus() {
        val keys = VolumeKeyPresses()
        val sent = mutableListOf<VolumeKeyDirection>()
        val send = { _: URL, direction: VolumeKeyDirection -> sent.add(direction); Unit }
        assertTrue(keys.down(down, false, true, 0, { url }, { false }, send))
        assertTrue(keys.down(down, true, true, 299, { error("already latched") }, { false }, send))
        assertTrue(keys.down(down, true, true, 300, { error("already latched") }, { false }, send))
        assertTrue(keys.down(down, true, false, 640, { error("already latched") }, { false }, send))
        assertTrue(keys.up(down))
        assertFalse(keys.down(down, true, true, 800, { url }, { false }, send))
        assertEquals(listOf(down, down), sent)
    }

    @Test
    fun settingsShortcutConsumesTheWholePressWithoutAPost() {
        val keys = VolumeKeyPresses()
        val never = { _: URL, _: VolumeKeyDirection -> fail("Shortcut must not send a volume change") }
        assertTrue(keys.down(up, false, true, 0, { url }, { true }, never))
        assertTrue(keys.down(up, true, true, 600, { url }, { false }, never))
        assertTrue(keys.up(up))
    }

    @Test
    fun postsJsonAndDoesNotFollowRedirects() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val captured = AtomicReference<List<String>>()
        val redirected = AtomicInteger()
        server.createContext("/webhook") { request ->
            request.use {
                captured.set(listOf(it.requestMethod, it.requestHeaders.getFirst("Content-Type"),
                    it.requestBody.bufferedReader().use { body -> body.readText() }))
                it.sendResponseHeaders(204, -1)
            }
        }
        server.createContext("/redirect") { request ->
            request.use {
                it.responseHeaders.add("Location", "/unexpected")
                it.sendResponseHeaders(302, -1)
            }
        }
        server.createContext("/unexpected") { request ->
            request.use {
                redirected.incrementAndGet()
                it.sendResponseHeaders(204, -1)
            }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            assertEquals(204, VolumeKeyWebhooks.post(URL("$base/webhook"), down))
            assertEquals(listOf("POST", "application/json", """{"direction":"down"}"""), captured.get())
            assertEquals(302, VolumeKeyWebhooks.post(URL("$base/redirect"), up))
            assertEquals(0, redirected.get())
        } finally {
            server.stop(0)
        }
    }
}
