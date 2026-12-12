package com.freekiosk.gecko

import android.net.Uri
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import com.facebook.react.ReactPackage
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.NativeModule
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.UiThreadUtil
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReadableArray
import com.facebook.react.bridge.WritableMap
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.UIManagerHelper
import com.facebook.react.uimanager.ViewManager
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.uimanager.events.Event
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView
import org.mozilla.geckoview.MediaSession
import org.mozilla.geckoview.ScreenLength
import org.mozilla.geckoview.StorageController
import org.mozilla.geckoview.WebRequestError
import kotlin.math.abs

class GeckoBrowserPackage : ReactPackage {
    override fun createNativeModules(context: ReactApplicationContext): List<NativeModule> =
        listOf(GeckoStorageModule(context))
    override fun createViewManagers(context: ReactApplicationContext): List<ViewManager<*, *>> =
        listOf(GeckoBrowserManager())
}

class GeckoStorageModule(context: ReactApplicationContext) : ReactContextBaseJavaModule(context) {
    override fun getName() = "GeckoStorage"

    @ReactMethod
    fun clearSession(promise: Promise) {
        UiThreadUtil.runOnUiThread {
            val result = GeckoBrowserView.clearSession()
            if (result == null) promise.resolve(null)
            else result.accept({ promise.resolve(null) }, { error ->
                promise.reject("E_GECKO_STORAGE", "Could not clear the Gecko profile.", error)
            })
        }
    }
}

class GeckoBrowserManager : SimpleViewManager<GeckoBrowserView>() {
    override fun getName() = "FKGeckoBrowser"
    override fun createViewInstance(context: ThemedReactContext) = GeckoBrowserView(context)

    @ReactProp(name = "sourceUrl")
    fun setSourceUrl(view: GeckoBrowserView, url: String?) = view.open(url)

    override fun getExportedCustomDirectEventTypeConstants(): MutableMap<String, Any> =
        mutableMapOf("topGeckoEvent" to mapOf("registrationName" to "onGeckoEvent"))

    override fun receiveCommand(view: GeckoBrowserView, commandId: String, args: ReadableArray?) =
        view.command(commandId)

    override fun onDropViewInstance(view: GeckoBrowserView) {
        view.dispose()
        super.onDropViewInstance(view)
    }
}

private class GeckoBrowserEvent(surface: Int, tag: Int, private val payload: WritableMap) :
    Event<GeckoBrowserEvent>(surface, tag) {
    override fun getEventName() = "topGeckoEvent"
    override fun canCoalesce() = false
    override fun getEventData() = payload
}

class GeckoBrowserView(private val reactContext: ThemedReactContext) : FrameLayout(reactContext) {
    companion object {
        private var sharedRuntime: GeckoRuntime? = null

        fun clearSession(): GeckoResult<Void>? = sharedRuntime?.storageController?.clearData(
            StorageController.ClearFlags.ALL,
        )

        private fun usableWebUrl(url: String): Boolean {
            val parsed = Uri.parse(url)
            return (parsed.scheme.equals("http", true) || parsed.scheme.equals("https", true)) &&
                !parsed.host.isNullOrBlank()
        }
    }

    private val browser = GeckoView(reactContext)
    private var session: GeckoSession? = null
    private var runtime: GeckoRuntime? = null
    private var requestedUrl: String? = null
    private var currentUrl: String? = null
    private var title = ""
    private var canGoBack = false
    private var canGoForward = false
    private var downX = 0f
    private var downY = 0f
    private var possibleTap = false
    private var disposed = false
    private var failed = false
    private var mediaSession: MediaSession? = null
    private var mediaPlaying = false
    private var mediaBlocked = false
    private var resumeOnUnblock = false
    private val touchSlop = ViewConfiguration.get(reactContext).scaledTouchSlop

    init {
        addView(browser, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
    }

    private fun emit(type: String, extra: WritableMap.() -> Unit = {}) {
        if (disposed || id == NO_ID) return
        val payload = Arguments.createMap().apply {
            putString("kind", type)
            extra()
        }
        UIManagerHelper.getEventDispatcherForReactTag(reactContext, id)
            ?.dispatchEvent(GeckoBrowserEvent(UIManagerHelper.getSurfaceId(reactContext), id, payload))
    }

    private fun navigationChanged() {
        emit("navigation") {
            putString("url", currentUrl)
            putString("title", title)
            putBoolean("canGoBack", canGoBack)
            putBoolean("canGoForward", canGoForward)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (session == null) requestedUrl?.let(::start)
    }

    fun open(url: String?) {
        if (url == requestedUrl) return
        requestedUrl = url
        if (isAttachedToWindow && url != null) start(url)
    }

    private fun start(url: String) {
        if (disposed) return
        if (!usableWebUrl(url)) {
            emit("error") { putString("description", "GeckoView requires an HTTP or HTTPS address.") }
            return
        }

        try {
            val active = session ?: createSession()
            active.loadUri(url)
        } catch (_: RuntimeException) {
            emit("error") { putString("description", "GeckoView could not start.") }
        }
    }

    private fun createSession(): GeckoSession {
        val engine = sharedRuntime ?: GeckoRuntime.create(reactContext.applicationContext)
            .also { sharedRuntime = it }
        runtime = engine
        val active = GeckoSession()
        active.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                session: GeckoSession, url: String?,
                perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>, hasUserGesture: Boolean,
            ) {
                if (url != null && usableWebUrl(url)) {
                    currentUrl = url
                    navigationChanged()
                }
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                this@GeckoBrowserView.canGoBack = canGoBack
                navigationChanged()
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                this@GeckoBrowserView.canGoForward = canGoForward
                navigationChanged()
            }

            override fun onLoadRequest(
                session: GeckoSession, request: GeckoSession.NavigationDelegate.LoadRequest,
            ): GeckoResult<AllowOrDeny> {
                if (!usableWebUrl(request.uri)) return GeckoResult.deny()
                if (request.target == GeckoSession.NavigationDelegate.TARGET_WINDOW_NEW) {
                    // Kiosk mode has one surface; open user-requested links in that surface.
                    if (request.hasUserGesture) post {
                        if (this@GeckoBrowserView.session === session && !disposed) session.loadUri(request.uri)
                    }
                    return GeckoResult.deny()
                }
                return GeckoResult.allow()
            }

            override fun onLoadError(
                session: GeckoSession, uri: String?, error: WebRequestError,
            ): GeckoResult<String>? {
                failed = true
                emit("error") { putString("description", "GeckoView error (${error.code}).") }
                return null
            }
        }
        active.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                this@GeckoBrowserView.title = title.orEmpty()
                navigationChanged()
            }

            override fun onCrash(session: GeckoSession) = emit("crash")
            override fun onKill(session: GeckoSession) = emit("crash")
        }
        active.mediaSessionDelegate = object : MediaSession.Delegate {
            override fun onActivated(session: GeckoSession, mediaSession: MediaSession) {
                this@GeckoBrowserView.mediaSession = mediaSession
            }

            override fun onDeactivated(session: GeckoSession, mediaSession: MediaSession) {
                this@GeckoBrowserView.mediaSession = null
                mediaPlaying = false
                resumeOnUnblock = false
            }

            override fun onPlay(session: GeckoSession, mediaSession: MediaSession) {
                this@GeckoBrowserView.mediaSession = mediaSession
                mediaPlaying = true
                if (mediaBlocked) {
                    resumeOnUnblock = true
                    mediaSession.pause()
                }
            }

            override fun onPause(session: GeckoSession, mediaSession: MediaSession) {
                mediaPlaying = false
            }

            override fun onStop(session: GeckoSession, mediaSession: MediaSession) {
                mediaPlaying = false
                resumeOnUnblock = false
            }
        }
        active.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                failed = false
                emit("loading")
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                if (success && !failed) emit("loaded")
                else if (!failed) emit("error") { putString("description", "The page did not load.") }
            }
        }
        active.open(engine)
        browser.setSession(active)
        session = active
        return active
    }

    fun command(name: String) {
        when (name) {
            "pauseMedia" -> {
                if (!mediaBlocked && mediaPlaying) {
                    resumeOnUnblock = true
                    mediaSession?.pause()
                }
                mediaBlocked = true
                return
            }
            "resumeMedia" -> {
                mediaBlocked = false
                if (resumeOnUnblock) mediaSession?.play()
                resumeOnUnblock = false
                return
            }
        }
        val active = session
        if (active == null || !active.isOpen) {
            if (name == "reload") {
                browser.releaseSession()
                session = null
                requestedUrl?.let(::start)
            }
            return
        }
        when (name) {
            "reload" -> active.reload()
            "back" -> if (canGoBack) active.goBack() else Unit
            "forward" -> if (canGoForward) active.goForward() else Unit
            "scrollTop" -> active.panZoomController.scrollTo(ScreenLength.zero(), ScreenLength.zero())
            "clearCache" -> runtime?.storageController?.clearData(
                StorageController.ClearFlags.NETWORK_CACHE or StorageController.ClearFlags.IMAGE_CACHE,
            )
        }
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                possibleTap = true
                emit("interaction") { putBoolean("isTap", false) }
            }
            MotionEvent.ACTION_MOVE ->
                if (abs(event.x - downX) > touchSlop || abs(event.y - downY) > touchSlop) possibleTap = false
            MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> possibleTap = false
            MotionEvent.ACTION_UP -> {
                val duration = event.eventTime - event.downTime
                if (possibleTap && duration < ViewConfiguration.getLongPressTimeout() &&
                    abs(event.x - downX) <= touchSlop && abs(event.y - downY) <= touchSlop
                ) {
                    val density = resources.displayMetrics.density
                    emit("interaction") {
                        putBoolean("isTap", true)
                        putDouble("x", (event.x / density).toDouble())
                        putDouble("y", (event.y / density).toDouble())
                    }
                }
                possibleTap = false
            }
        }
        return super.dispatchTouchEvent(event)
    }

    fun dispose() {
        if (disposed) return
        disposed = true
        browser.releaseSession()
        session?.let { if (it.isOpen) it.close() }
        session = null
    }
}
