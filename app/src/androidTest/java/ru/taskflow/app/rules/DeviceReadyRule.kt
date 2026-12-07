package ru.taskflow.app.rules

import org.junit.rules.ExternalResource
import ru.taskflow.app.core.Device
import ru.taskflow.app.core.TestLogger
import ru.taskflow.app.interruptions.SystemDialogs

/** Приводит устройство в известное состояние до теста и возвращает поворот экрана после. */
class DeviceReadyRule : ExternalResource() {

    override fun before() {
        TestLogger.info("Подготовка устройства")
        SystemDialogs.ensureDeviceReady()
        Device.uiDevice.setOrientationNatural()
    }

    override fun after() {
        runCatching {
            Device.uiDevice.setOrientationNatural()
            Device.uiDevice.unfreezeRotation()
        }.onFailure { TestLogger.error("Не удалось вернуть ориентацию", it) }
    }
}
