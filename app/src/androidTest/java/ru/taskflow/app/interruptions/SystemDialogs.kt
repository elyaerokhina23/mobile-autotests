package ru.taskflow.app.interruptions

import androidx.test.uiautomator.By
import ru.taskflow.app.core.Device
import ru.taskflow.app.core.Screenshots
import ru.taskflow.app.core.TestLogger

/**
 * Системные окна, которые могут перекрыть приложение во время прогона на эмуляторе:
 * локскрин, диалог «Приложение не отвечает» (частая история на медленных CI-эмуляторах),
 * открытые системные панели.
 */
object SystemDialogs {

    private const val ANDROID = "android"

    fun dismissKeyguard() {
        Device.shell("wm dismiss-keyguard")
    }

    fun closeSystemPanels() {
        Device.shell("cmd statusbar collapse")
    }

    /** Закрывает ANR-диалог чужого приложения, если он есть. Возвращает true, если что-то закрыли. */
    fun closeAnrDialogIfShown(): Boolean {
        val device = Device.uiDevice
        val button = device.findObject(By.res(ANDROID, "aerr_wait"))
            ?: device.findObject(By.res(ANDROID, "aerr_close"))
            ?: return false
        TestLogger.info("Обнаружен системный диалог «не отвечает» - закрываем")
        Screenshots.take("system_anr_dialog")
        button.click()
        device.waitForIdle()
        return true
    }

    /** Полная подготовка: экран включён, локскрин снят, лишних системных окон нет. */
    fun ensureDeviceReady() {
        val device = Device.uiDevice
        if (!device.isScreenOn) device.wakeUp()
        dismissKeyguard()
        closeSystemPanels()
        closeAnrDialogIfShown()
    }
}
