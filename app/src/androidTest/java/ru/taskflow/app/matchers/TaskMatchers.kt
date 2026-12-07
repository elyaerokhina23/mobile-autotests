package ru.taskflow.app.matchers

import android.view.View
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isChecked
import androidx.test.espresso.matcher.ViewMatchers.isNotChecked
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import ru.taskflow.app.R
import ru.taskflow.app.matchers.TextViewMatchers.hasRegularText
import ru.taskflow.app.matchers.TextViewMatchers.hasStrikeThroughText

/** Доменные матчеры элемента списка задач (применяются к itemView). */
object TaskMatchers {

    fun taskWithTitle(title: String): Matcher<View> = allOf(
        withId(R.id.taskItem),
        hasDescendant(allOf(withId(R.id.taskTitle), withText(title))),
    )

    fun completedTask(title: String): Matcher<View> = allOf(
        taskWithTitle(title),
        hasDescendant(allOf(withId(R.id.taskCheckbox), isChecked())),
        hasDescendant(allOf(withId(R.id.taskTitle), hasStrikeThroughText())),
    )

    fun activeTask(title: String): Matcher<View> = allOf(
        taskWithTitle(title),
        hasDescendant(allOf(withId(R.id.taskCheckbox), isNotChecked())),
        hasDescendant(allOf(withId(R.id.taskTitle), hasRegularText())),
    )
}
