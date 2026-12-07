package ru.taskflow.app.screens

import ru.taskflow.app.core.Screenshots
import ru.taskflow.app.core.step
import ru.taskflow.app.screens.elements.UiElement

/**
 * Базовый Page Object. Self-type [S] позволяет строить цепочки вызовов
 * без приведения типов: loginScreen.typeEmail(...).typePassword(...).
 */
abstract class BaseScreen<S : BaseScreen<S>> {

    /** Имя экрана для логов и имён скриншотов. */
    protected abstract val screenName: String

    /** Элемент, по которому понятно, что экран открыт. */
    protected abstract val marker: UiElement

    @Suppress("UNCHECKED_CAST")
    protected fun self(): S = this as S

    fun verifyOpened(): S = step("Открыт экран «$screenName»") {
        marker.assertDisplayed()
        self()
    }

    fun screenshot(name: String): S {
        Screenshots.take("${screenName}_$name")
        return self()
    }

    /** Шаг экрана: логируется и возвращает экран для продолжения цепочки. */
    protected fun action(name: String, block: () -> Unit): S = step(name) {
        block()
        self()
    }
}
