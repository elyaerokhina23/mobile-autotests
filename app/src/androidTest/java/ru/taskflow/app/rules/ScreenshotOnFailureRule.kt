package ru.taskflow.app.rules

import org.junit.rules.TestWatcher
import org.junit.runner.Description
import ru.taskflow.app.core.Screenshots

/**
 * Внутреннее правило (ближе всего к телу теста): срабатывает до закрытия активити,
 * поэтому на скриншоте виден экран в момент падения - в том числе для не-Espresso ошибок.
 */
class ScreenshotOnFailureRule : TestWatcher() {

    override fun failed(e: Throwable, description: Description) {
        Screenshots.take("test_failed")
        Screenshots.dumpHierarchy("test_failed_hierarchy")
    }
}
