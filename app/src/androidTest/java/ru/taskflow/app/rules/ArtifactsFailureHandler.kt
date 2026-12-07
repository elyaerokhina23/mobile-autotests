package ru.taskflow.app.rules

import android.view.View
import androidx.test.espresso.FailureHandler
import org.hamcrest.Matcher
import ru.taskflow.app.core.Screenshots
import ru.taskflow.app.core.TestLogger

/**
 * FailureHandler Espresso: в момент падения проверки (пока активити ещё жива)
 * снимает скриншот и дамп иерархии, затем передаёт управление стандартному обработчику.
 */
class ArtifactsFailureHandler(private val delegate: FailureHandler) : FailureHandler {

    override fun handle(error: Throwable, viewMatcher: Matcher<View>) {
        TestLogger.error("Espresso failure for matcher: $viewMatcher", error)
        Screenshots.take("espresso_failure")
        Screenshots.dumpHierarchy("espresso_failure_hierarchy")
        delegate.handle(error, viewMatcher)
    }
}
