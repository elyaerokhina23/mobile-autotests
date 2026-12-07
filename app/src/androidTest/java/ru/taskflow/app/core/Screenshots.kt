package ru.taskflow.app.core

import android.graphics.Bitmap
import java.io.ByteArrayOutputStream

object Screenshots {

    /** Снимок всего экрана устройства (включая диалоги и системные окна). */
    fun take(name: String) {
        val fileName = "%02d_%s.png".format(TestContext.nextScreenshotIndex(), name)
        val bitmap: Bitmap? = runCatching { Device.instrumentation.uiAutomation.takeScreenshot() }
            .onFailure { TestLogger.error("screenshot '$name' failed", it) }
            .getOrNull()
        if (bitmap == null) {
            TestLogger.error("screenshot '$name' is null")
            return
        }
        val bytes = ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.toByteArray()
        }
        bitmap.recycle()
        Artifacts.save("screenshots/$fileName", bytes)
        TestLogger.info("screenshot: $fileName")
    }

    /** XML-дамп иерархии окон - помогает разобрать падение без перезапуска. */
    fun dumpHierarchy(name: String) {
        runCatching {
            ByteArrayOutputStream().use { stream ->
                Device.uiDevice.dumpWindowHierarchy(stream)
                Artifacts.save("$name.xml", stream.toByteArray())
            }
        }.onFailure { TestLogger.error("hierarchy dump failed", it) }
    }
}
