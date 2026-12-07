package ru.taskflow.app.screens.elements

import android.view.View
import androidx.annotation.StringRes
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Root
import androidx.test.espresso.ViewAction
import androidx.test.espresso.ViewInteraction
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.espresso.matcher.ViewMatchers.Visibility
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import ru.taskflow.app.core.TestLogger

/**
 * Обёртка над Espresso ViewInteraction. Тесты и экраны не обращаются к onView напрямую:
 * все действия и проверки идут через элемент, который логирует их человекочитаемым именем.
 *
 * @param matcher как найти View
 * @param name    имя элемента для логов и отчётов
 * @param root    в каком окне искать (например, isDialog()); null - окно по умолчанию
 */
open class UiElement(
    protected val matcher: Matcher<View>,
    val name: String,
    private val root: Matcher<Root>? = null,
) {

    /** Каждый раз новый ViewInteraction - чтобы не держать ссылки между пересозданиями активити. */
    protected val interaction: ViewInteraction
        get() = onView(matcher).let { if (root != null) it.inRoot(root) else it }

    fun click() = perform("нажать на «$name»", ViewActions.click())

    fun scrollToAndClick() = perform("прокрутить к «$name» и нажать", ViewActions.scrollTo(), ViewActions.click())

    fun replaceText(text: String) =
        perform("ввести в «$name» текст \"$text\"", ViewActions.replaceText(text), ViewActions.closeSoftKeyboard())

    fun clearText() = perform("очистить «$name»", ViewActions.clearText(), ViewActions.closeSoftKeyboard())

    fun assertDisplayed() = check("«$name» отображается", isDisplayed())

    fun assertGone() = check("«$name» скрыт", withEffectiveVisibility(Visibility.GONE))

    fun assertEnabled() = check("«$name» доступен", isEnabled())

    fun assertText(expected: String) = check("«$name» содержит текст \"$expected\"", withText(expected))

    fun assertText(@StringRes expected: Int) = check("«$name» содержит текст из ресурса #$expected", withText(expected))

    /** Элемента нет в иерархии (ищем без root, чтобы не ждать несуществующее окно). */
    fun assertDoesNotExist(): UiElement = apply {
        TestLogger.debug("check: «$name» отсутствует")
        onView(matcher).check(doesNotExist())
    }

    fun assertMatches(description: String, vararg matchers: Matcher<View>) =
        check(description, allOf(*matchers))

    protected fun perform(description: String, vararg actions: ViewAction): UiElement = apply {
        TestLogger.debug("action: $description")
        interaction.perform(*actions)
    }

    protected fun check(description: String, viewMatcher: Matcher<View>): UiElement = apply {
        TestLogger.debug("check: $description")
        interaction.check(matches(viewMatcher))
    }
}
