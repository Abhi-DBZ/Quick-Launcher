package com.quicklauncher.app.widget

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.FrameLayout
import kotlin.math.hypot

class AppWidgetHelper(private val context: Context) {
    val manager: AppWidgetManager = AppWidgetManager.getInstance(context)
    val host: AppWidgetHost = AppWidgetHost(context.applicationContext, HOST_ID)

    fun startListening() {
        runCatching { host.startListening() }
    }

    fun stopListening() {
        runCatching { host.stopListening() }
    }

    fun allocateWidgetId(): Int = host.allocateAppWidgetId()

    fun deleteWidgetId(appWidgetId: Int) {
        runCatching { host.deleteAppWidgetId(appWidgetId) }
    }

    fun getInstalledProviders(): List<AppWidgetProviderInfo> {
        val list = runCatching {
            manager.getInstalledProvidersForProfile(Process.myUserHandle())
        }.getOrNull().takeIf { !it.isNullOrEmpty() }
            ?: runCatching { manager.installedProviders }.getOrDefault(emptyList())
        return list.sortedWith(
            compareBy(
                { it.provider?.packageName ?: "" },
                { it.loadLabel(context.packageManager).lowercase() }
            )
        )
    }

    fun estimateDefaultHeightDp(info: AppWidgetProviderInfo?): Int {
        if (info == null) return 180
        val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
        val cellHeightDp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && info.targetCellHeight > 0) {
            info.targetCellHeight * 82
        } else {
            (info.minHeight / density).toInt()
        }
        return cellHeightDp.coerceIn(100, 280)
    }

    fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? =
        runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull()

    fun createBindIntentIfNeeded(appWidgetId: Int, info: AppWidgetProviderInfo): Intent? {
        val bound = runCatching {
            manager.bindAppWidgetIdIfAllowed(appWidgetId, info.profile, info.provider, null)
        }.getOrDefault(false)
        if (bound) return null
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.profile)
        }
    }

    fun startConfigureIfNeeded(activity: Activity, appWidgetId: Int, info: AppWidgetProviderInfo, requestCode: Int): Boolean {
        if (info.configure == null) return false
        return runCatching {
            host.startAppWidgetConfigureActivityForResult(activity, appWidgetId, 0, requestCode, null)
            true
        }.getOrDefault(false)
    }

    fun createView(appWidgetId: Int): AppWidgetHostView? {
        val info = getAppWidgetInfo(appWidgetId) ?: return null
        return runCatching {
            host.createView(context, appWidgetId, info).apply {
                setAppWidget(appWidgetId, info)
            }
        }.getOrNull()
    }

    fun createInteractiveContainer(appWidgetId: Int, onLongPress: () -> Unit): FrameLayout {
        val hostView = createView(appWidgetId)
        val container = LongPressInterceptFrame(context, onLongPress)
        if (hostView != null) {
            container.addView(
                hostView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
        }
        return container
    }

    fun findHostView(container: FrameLayout): AppWidgetHostView? =
        (0 until container.childCount).firstNotNullOfOrNull { idx ->
            container.getChildAt(idx) as? AppWidgetHostView
        }

    fun updateWidgetSize(view: AppWidgetHostView, widthDp: Int, heightDp: Int) {
        val opts = Bundle().apply {
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, widthDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, heightDp)
            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, heightDp)
        }
        runCatching { view.updateAppWidgetOptions(opts) }
    }

    companion object {
        private const val HOST_ID = 1024
    }
}

private class LongPressInterceptFrame(
    context: Context,
    private var onLongPress: () -> Unit
) : FrameLayout(context) {
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong().coerceAtLeast(380L)
    private var downX = 0f
    private var downY = 0f
    private var triggered = false

    private val longPressRunnable = Runnable {
        triggered = true
        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        onLongPress()
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x
                downY = ev.y
                triggered = false
                removeCallbacks(longPressRunnable)
                postDelayed(longPressRunnable, longPressTimeout)
            }
            MotionEvent.ACTION_MOVE -> {
                if (hypot((ev.x - downX).toDouble(), (ev.y - downY).toDouble()) > touchSlop) {
                    removeCallbacks(longPressRunnable)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(longPressRunnable)
            }
        }
        return triggered
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
            removeCallbacks(longPressRunnable)
            triggered = false
        }
        return triggered || super.onTouchEvent(event)
    }
}
