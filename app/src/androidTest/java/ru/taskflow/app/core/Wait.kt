package ru.taskflow.app.core

import android.app.Activity
import android.os.SystemClock
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage

object Wait {

    private const val DEFAULT_TIMEOUT_MS = 5_000L
    private const val POLL_INTERVAL_MS = 100L

    fun until(
        description: String,
        timeoutMs: Long = DEFAULT_TIMEOUT_MS,
        condition: () -> Boolean,
    ) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            if (runCatching(condition).getOrDefault(false)) return
            SystemClock.sleep(POLL_INTERVAL_MS)
        }
        throw AssertionError("Условие не выполнено за $timeoutMs мс: $description")
    }

    /** Как [until], но без исключения: возвращает, дождались ли условия. */
    fun tryUntil(
        description: String,
        timeoutMs: Long = DEFAULT_TIMEOUT_MS,
        condition: () -> Boolean,
    ): Boolean = runCatching { until(description, timeoutMs, condition) }
        .onFailure { TestLogger.info("не дождались: $description") }
        .isSuccess

    /** Текущая активити в состоянии RESUMED (или null). Читается на главном потоке. */
    fun resumedActivity(): Activity? {
        var activity: Activity? = null
        Device.instrumentation.runOnMainSync {
            activity = ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(Stage.RESUMED)
                .firstOrNull()
        }
        return activity
    }

    /**
     * Ждём, пока приложение снова на переднем плане: активити в RESUMED,
     * а активное окно принадлежит нашему пакету (а не шторке, локскрину и т.п.).
     */
    fun forAppInForeground(timeoutMs: Long = DEFAULT_TIMEOUT_MS, extra: (Activity) -> Boolean = { true }) {
        val packageName = Device.targetContext.packageName
        until("приложение на переднем плане", timeoutMs) {
            val activity = resumedActivity() ?: return@until false
            Device.uiDevice.currentPackageName == packageName && extra(activity)
        }
        Device.uiDevice.waitForIdle()
    }
}
