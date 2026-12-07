package ru.taskflow.app.rules

import androidx.test.espresso.Espresso
import androidx.test.espresso.base.DefaultFailureHandler
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import ru.taskflow.app.core.Artifacts
import ru.taskflow.app.core.Device
import ru.taskflow.app.core.TestContext
import ru.taskflow.app.core.TestLogger

/**
 * Самое внешнее правило: открывает контекст теста, подключает FailureHandler
 * и в конце сохраняет лог теста в файл <Class>/<method>/test.log.
 */
class TestContextRule : TestWatcher() {

    override fun starting(description: Description) {
        TestContext.start(description)
        TestLogger.reset()
        Espresso.setFailureHandler(ArtifactsFailureHandler(DefaultFailureHandler(Device.targetContext)))
        TestLogger.info("=== START ${TestContext.testName} ===")
    }

    override fun succeeded(description: Description) {
        TestLogger.info("=== PASSED ${TestContext.testName} ===")
    }

    override fun failed(e: Throwable, description: Description) {
        TestLogger.error("=== FAILED ${TestContext.testName} ===", e)
    }

    override fun finished(description: Description) {
        Artifacts.saveText("test.log", TestLogger.content())
    }
}
