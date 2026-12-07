package ru.taskflow.app.tests

import androidx.annotation.StringRes
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import ru.taskflow.app.AuthService
import ru.taskflow.app.LoginActivity
import ru.taskflow.app.R
import ru.taskflow.app.screens.LoginScreen

/** Валидация формы входа: один сценарий - много наборов данных. */
@RunWith(Parameterized::class)
class LoginValidationTest(
    private val case: Case,
) : BaseUiTest<LoginActivity>(LoginActivity::class.java) {

    enum class Field { EMAIL, PASSWORD }

    data class Case(
        val title: String,
        val email: String,
        val password: String,
        val field: Field,
        @StringRes val error: Int,
    ) {
        override fun toString() = title
    }

    @Test
    fun invalidInputShowsFieldError() {
        val screen = LoginScreen()
            .verifyOpened()
            .typeEmail(case.email)
            .typePassword(case.password)
            .tapLogin()

        when (case.field) {
            Field.EMAIL -> screen.assertEmailError(case.error)
            Field.PASSWORD -> screen.assertPasswordError(case.error)
        }
        screen.verifyOpened().screenshot(case.title)
    }

    companion object {

        private const val VALID_EMAIL = AuthService.DEMO_EMAIL
        private const val VALID_PASSWORD = AuthService.DEMO_PASSWORD

        @JvmStatic
        @Parameterized.Parameters(name = "{0}")
        fun cases(): List<Case> = listOf(
            Case("empty_email", "", VALID_PASSWORD, Field.EMAIL, R.string.error_email_empty),
            Case("blank_email", "   ", VALID_PASSWORD, Field.EMAIL, R.string.error_email_empty),
            Case("email_without_at", "student.taskflow.ru", VALID_PASSWORD, Field.EMAIL, R.string.error_email_invalid),
            Case("email_without_domain", "student@", VALID_PASSWORD, Field.EMAIL, R.string.error_email_invalid),
            Case("email_without_name", "@taskflow.ru", VALID_PASSWORD, Field.EMAIL, R.string.error_email_invalid),
            Case("empty_password", VALID_EMAIL, "", Field.PASSWORD, R.string.error_password_short),
            Case("short_password", VALID_EMAIL, "12345", Field.PASSWORD, R.string.error_password_short),
        )
    }
}
