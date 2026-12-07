package ru.taskflow.app.interruptions

import android.app.Activity
import android.content.res.Configuration
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import ru.taskflow.app.core.Device
import ru.taskflow.app.core.Screenshots
import ru.taskflow.app.core.TestLogger
import ru.taskflow.app.core.Wait
import ru.taskflow.app.core.step

/**
 * Эмуляция прерываний пользовательского сценария. После каждого прерывания
 * метод дожидается, что приложение снова на переднем плане, - тест продолжает
 * работу с экраном без дополнительных ожиданий.
 */
object Interruptions {

    private const val ROTATION_TIMEOUT_MS = 10_000L
    private const val SCREEN_TIMEOUT_MS = 10_000L

    fun rotateToLandscape() = step("Прерывание: поворот в landscape") {
        Device.uiDevice.setOrientationLeft()
        Wait.forAppInForeground(ROTATION_TIMEOUT_MS) { it.isOrientation(Configuration.ORIENTATION_LANDSCAPE) }
        afterInterruption()
    }

    fun rotateToPortrait() = step("Прерывание: поворот в portrait") {
        Device.uiDevice.setOrientationNatural()
        Wait.forAppInForeground(ROTATION_TIMEOUT_MS) { it.isOrientation(Configuration.ORIENTATION_PORTRAIT) }
        afterInterruption()
    }

    /** Уход в фон и возврат (как при переключении на другое приложение). */
    fun <A : Activity> sendToBackgroundAndReturn(scenario: ActivityScenario<A>) =
        step("Прерывание: приложение уходит в фон и возвращается") {
            scenario.moveToState(Lifecycle.State.CREATED)
            TestLogger.info("activity state: CREATED (в фоне)")
            scenario.moveToState(Lifecycle.State.RESUMED)
            Wait.forAppInForeground()
            afterInterruption()
        }

    /** Пересоздание активити (смена конфигурации / восстановление после нехватки памяти). */
    fun <A : Activity> recreateActivity(scenario: ActivityScenario<A>) =
        step("Прерывание: пересоздание активити") {
            scenario.recreate()
            Wait.forAppInForeground()
            afterInterruption()
        }

    /** Блокировка экрана кнопкой питания и разблокировка. */
    fun lockAndUnlockScreen() = step("Прерывание: блокировка и разблокировка экрана") {
        val device = Device.uiDevice
        device.sleep()
        Wait.until("экран выключился", SCREEN_TIMEOUT_MS) { !device.isScreenOn }
        device.wakeUp()
        Wait.until("экран включился", SCREEN_TIMEOUT_MS) { device.isScreenOn }
        // локскрин может появиться не сразу - снимаем его, пока приложение не окажется сверху
        Wait.until("локскрин снят", SCREEN_TIMEOUT_MS) {
            SystemDialogs.dismissKeyguard()
            Wait.tryUntil("приложение сверху", 1_000) {
                Device.uiDevice.currentPackageName == Device.targetContext.packageName
            }
        }
        Wait.forAppInForeground(SCREEN_TIMEOUT_MS)
        afterInterruption()
    }

    /** Пользователь открыл шторку уведомлений поверх приложения и закрыл её. */
    fun openAndCloseNotificationShade() = step("Прерывание: шторка уведомлений") {
        val device = Device.uiDevice
        device.openNotification()
        Wait.tryUntil("шторка открыта") { device.currentPackageName != Device.targetContext.packageName }
        Screenshots.take("notification_shade_opened")
        SystemDialogs.closeSystemPanels()
        Wait.forAppInForeground()
        afterInterruption()
    }

    private fun afterInterruption() {
        SystemDialogs.closeAnrDialogIfShown()
        Device.instrumentation.waitForIdleSync()
    }

    private fun Activity.isOrientation(expected: Int) = resources.configuration.orientation == expected
}
