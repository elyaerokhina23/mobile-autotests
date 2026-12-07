package ru.taskflow.app.core

import android.content.Context
import androidx.annotation.StringRes
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice

/** Единая точка доступа к инструментации, контексту приложения и UiDevice. */
object Device {

    val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    val targetContext: Context get() = instrumentation.targetContext

    val uiDevice: UiDevice get() = UiDevice.getInstance(instrumentation)

    fun string(@StringRes id: Int, vararg args: Any): String = targetContext.getString(id, *args)

    fun shell(command: String): String = uiDevice.executeShellCommand(command).also {
        TestLogger.debug("shell: $command -> ${it.trim()}")
    }
}
