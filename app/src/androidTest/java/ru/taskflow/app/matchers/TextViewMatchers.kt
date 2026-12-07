package ru.taskflow.app.matchers

import android.graphics.Paint
import android.view.View
import android.widget.TextView
import androidx.test.espresso.matcher.BoundedDiagnosingMatcher
import org.hamcrest.Description
import org.hamcrest.Matcher

object TextViewMatchers {

    /** Текст перечёркнут (Paint.STRIKE_THRU_TEXT_FLAG). */
    fun hasStrikeThroughText(): Matcher<View> = strikeThrough(expected = true)

    /** Текст не перечёркнут. Отдельный матчер вместо not(...) - понятнее сообщение об ошибке. */
    fun hasRegularText(): Matcher<View> = strikeThrough(expected = false)

    private fun strikeThrough(expected: Boolean): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, TextView>(TextView::class.java) {

            override fun describeMoreTo(description: Description) {
                description.appendText(if (expected) "strike-through text" else "text without strike-through")
            }

            override fun matchesSafely(item: TextView, mismatchDescription: Description): Boolean {
                val actual = (item.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG) != 0
                if (actual == expected) return true
                mismatchDescription.appendText("text ").appendValue(item.text.toString())
                    .appendText(if (actual) " was struck through" else " was not struck through")
                return false
            }
        }
}
