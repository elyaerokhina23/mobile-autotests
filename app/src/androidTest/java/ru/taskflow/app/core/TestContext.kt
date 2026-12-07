package ru.taskflow.app.core

import org.junit.runner.Description

/** Информация о текущем тесте: из неё строятся пути к артефактам. */
object TestContext {

    private var description: Description? = null
    private var screenshotCounter = 0

    fun start(description: Description) {
        this.description = description
        screenshotCounter = 0
    }

    val testDirectory: String
        get() {
            val d = description ?: return "unknown"
            val clazz = d.testClass?.simpleName ?: d.className.substringAfterLast('.')
            return "${clazz.sanitize()}/${(d.methodName ?: "unknown").sanitize()}"
        }

    val testName: String
        get() = description?.let { "${it.className.substringAfterLast('.')}.${it.methodName}" } ?: "unknown"

    fun nextScreenshotIndex(): Int = ++screenshotCounter

    private fun String.sanitize() = replace(Regex("[^A-Za-z0-9._-]"), "_")
}
