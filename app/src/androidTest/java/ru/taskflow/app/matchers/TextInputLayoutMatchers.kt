package ru.taskflow.app.matchers

import android.view.View
import androidx.annotation.StringRes
import androidx.test.espresso.matcher.BoundedDiagnosingMatcher
import com.google.android.material.textfield.TextInputLayout
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers.equalTo

object TextInputLayoutMatchers {

    fun hasErrorText(expected: String): Matcher<View> = hasErrorText(equalTo(expected))

    fun hasErrorText(errorMatcher: Matcher<String>): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, TextInputLayout>(TextInputLayout::class.java) {

            override fun describeMoreTo(description: Description) {
                description.appendText("error text ").appendDescriptionOf(errorMatcher)
            }

            override fun matchesSafely(item: TextInputLayout, mismatchDescription: Description): Boolean {
                val error = item.error?.toString()
                if (error != null && errorMatcher.matches(error)) return true
                mismatchDescription.appendText("error text was ").appendValue(error)
                return false
            }
        }

    /**
     * Ошибка по id строкового ресурса. Строка резолвится из контекста самой View,
     * поэтому проверка не зависит от локали устройства.
     */
    fun hasErrorText(@StringRes errorRes: Int, vararg formatArgs: Any): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, TextInputLayout>(TextInputLayout::class.java) {

            private var expected: String? = null

            override fun describeMoreTo(description: Description) {
                description.appendText("error text from resource #$errorRes")
                expected?.let { description.appendText(" ").appendValue(it) }
            }

            override fun matchesSafely(item: TextInputLayout, mismatchDescription: Description): Boolean {
                val text = item.context.getString(errorRes, *formatArgs).also { expected = it }
                val error = item.error?.toString()
                if (error == text) return true
                mismatchDescription.appendText("error text was ").appendValue(error)
                return false
            }
        }

    fun hasNoError(): Matcher<View> =
        object : BoundedDiagnosingMatcher<View, TextInputLayout>(TextInputLayout::class.java) {

            override fun describeMoreTo(description: Description) {
                description.appendText("no error")
            }

            override fun matchesSafely(item: TextInputLayout, mismatchDescription: Description): Boolean {
                if (item.error.isNullOrEmpty()) return true
                mismatchDescription.appendText("error text was ").appendValue(item.error.toString())
                return false
            }
        }
}
