package ru.taskflow.app.actions

import android.view.View
import androidx.annotation.IdRes
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf

object CustomViewActions {

    /**
     * Клик по дочерней View элемента списка. Делегирует стандартному click(),
     * так что координаты, проверка видимости и синхронизация остаются Espresso-шными.
     */
    fun clickChildWithId(@IdRes childId: Int): ViewAction = object : ViewAction {

        override fun getConstraints(): Matcher<View> = allOf(isDisplayed(), hasDescendant(withId(childId)))

        override fun getDescription(): String = "click on child view with id #$childId"

        override fun perform(uiController: UiController, view: View) {
            val child = view.findViewById<View>(childId)
                ?: throw IllegalStateException("Child view #$childId not found in $view")
            ViewActions.click().perform(uiController, child)
        }
    }
}
