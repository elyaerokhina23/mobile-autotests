package ru.taskflow.app.core

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Логгер тестов: пишет одновременно в Logcat (тег [TAG]) и в буфер,
 * который после теста сохраняется в отдельный файл через [Artifacts].
 */
object TestLogger {

    const val TAG = "UITest"

    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    private val buffer = StringBuilder()
    private var stepDepth = 0

    @Synchronized
    fun reset() {
        buffer.clear()
        stepDepth = 0
    }

    fun debug(message: String) = write(Log.DEBUG, message)

    fun info(message: String) = write(Log.INFO, message)

    fun error(message: String, throwable: Throwable? = null) {
        write(Log.ERROR, message)
        throwable?.let { write(Log.ERROR, Log.getStackTraceString(it)) }
    }

    @Synchronized
    fun content(): String = buffer.toString()

    /** Именованный шаг теста: в логе видно начало, успешное завершение или падение шага. */
    fun <T> step(name: String, block: () -> T): T {
        info("▶ $name")
        stepDepth++
        return try {
            block().also {
                stepDepth--
                info("✔ $name")
            }
        } catch (t: Throwable) {
            stepDepth--
            error("✘ $name: ${t.javaClass.simpleName}: ${t.message?.lineSequence()?.firstOrNull()}")
            throw t
        }
    }

    @Synchronized
    private fun write(priority: Int, message: String) {
        Log.println(priority, TAG, message)
        val level = when (priority) {
            Log.ERROR -> "E"
            Log.INFO -> "I"
            else -> "D"
        }
        buffer.append(timeFormat.format(Date()))
            .append(' ').append(level).append(' ')
            .append("  ".repeat(stepDepth))
            .append(message)
            .append('\n')
    }
}

/** Короткая запись для шагов в тестах и экранах. */
fun <T> step(name: String, block: () -> T): T = TestLogger.step(name, block)
