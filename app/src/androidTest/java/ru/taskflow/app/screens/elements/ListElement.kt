package ru.taskflow.app.screens.elements

import android.view.View
import androidx.test.espresso.ViewAction
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.recyclerview.widget.RecyclerView
import org.hamcrest.Matcher
import ru.taskflow.app.core.TestLogger
import ru.taskflow.app.matchers.RecyclerViewMatchers.atPosition
import ru.taskflow.app.matchers.RecyclerViewMatchers.hasItem
import ru.taskflow.app.matchers.RecyclerViewMatchers.hasItemCount
import ru.taskflow.app.matchers.RecyclerViewMatchers.hasNoItem

/** Элемент-список (RecyclerView) с типовыми действиями и проверками над его элементами. */
class ListElement(matcher: Matcher<View>, name: String) : UiElement(matcher, name) {

    fun assertSize(expected: Int) = check("в «$name» $expected элементов", hasItemCount(expected))

    fun assertHasItem(itemMatcher: Matcher<View>) = check("в «$name» есть элемент", hasItem(itemMatcher))

    fun assertHasNoItem(itemMatcher: Matcher<View>) = check("в «$name» нет элемента", hasNoItem(itemMatcher))

    fun assertItemAt(position: Int, itemMatcher: Matcher<View>) =
        check("элемент «$name» на позиции $position", atPosition(position, itemMatcher))

    fun scrollTo(itemMatcher: Matcher<View>): ListElement = apply {
        TestLogger.debug("action: прокрутить «$name» к элементу")
        interaction.perform(RecyclerViewActions.scrollTo<RecyclerView.ViewHolder>(itemMatcher))
    }

    /** Выполнить [action] над элементом списка, найденным по [itemMatcher] (со скроллом к нему). */
    fun actOnItem(itemMatcher: Matcher<View>, actionName: String, action: ViewAction): ListElement = apply {
        TestLogger.debug("action: $actionName в «$name»")
        interaction.perform(RecyclerViewActions.actionOnItem<RecyclerView.ViewHolder>(itemMatcher, action))
    }
}
