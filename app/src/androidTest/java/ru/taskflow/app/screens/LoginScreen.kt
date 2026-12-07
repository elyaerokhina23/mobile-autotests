package ru.taskflow.app.screens

import androidx.annotation.StringRes
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import org.hamcrest.Matchers.allOf
import ru.taskflow.app.R
import ru.taskflow.app.core.step
import ru.taskflow.app.data.TestUser
import ru.taskflow.app.matchers.TextInputLayoutMatchers.hasErrorText
import ru.taskflow.app.matchers.TextInputLayoutMatchers.hasNoError
import ru.taskflow.app.screens.elements.UiElement

class LoginScreen : BaseScreen<LoginScreen>() {

    override val screenName = "login"

    private val title = UiElement(withId(R.id.loginTitle), "Заголовок экрана входа")
    private val emailLayout = UiElement(withId(R.id.emailLayout), "Блок Email")
    private val emailInput = UiElement(withId(R.id.emailInput), "Поле Email")
    private val passwordLayout = UiElement(withId(R.id.passwordLayout), "Блок Пароль")
    private val passwordInput = UiElement(withId(R.id.passwordInput), "Поле Пароль")
    private val commonError = UiElement(withId(R.id.loginError), "Ошибка авторизации")
    private val loginButton = UiElement(allOf(withId(R.id.loginButton), withText(R.string.login_button)), "Войти")

    override val marker = title

    fun typeEmail(email: String) = action("Ввести email \"$email\"") { emailInput.replaceText(email) }

    fun typePassword(password: String) = action("Ввести пароль") { passwordInput.replaceText(password) }

    fun fillForm(user: TestUser) = typeEmail(user.email).typePassword(user.password)

    fun tapLogin() = action("Нажать «Войти»") { loginButton.scrollToAndClick() }

    /** Успешный вход: возвращает уже открытый экран задач. */
    fun loginAs(user: TestUser): TasksScreen = step("Войти как ${user.email}") {
        fillForm(user).tapLogin()
        TasksScreen().verifyOpened()
    }

    fun assertEmailError(@StringRes error: Int) = action("Проверить ошибку email") {
        emailLayout.assertMatches("ошибка у поля Email", hasErrorText(error))
        passwordLayout.assertMatches("нет ошибки у поля Пароль", hasNoError())
    }

    fun assertPasswordError(@StringRes error: Int) = action("Проверить ошибку пароля") {
        passwordLayout.assertMatches("ошибка у поля Пароль", hasErrorText(error))
        emailLayout.assertMatches("нет ошибки у поля Email", hasNoError())
    }

    fun assertWrongCredentialsError() = action("Проверить ошибку «Неверный email или пароль»") {
        commonError.assertDisplayed().assertText(R.string.error_wrong_credentials)
        emailLayout.assertMatches("нет ошибки у поля Email", hasNoError())
        passwordLayout.assertMatches("нет ошибки у поля Пароль", hasNoError())
    }

    fun assertNoErrors() = action("Ошибок на форме нет") {
        commonError.assertGone()
        emailLayout.assertMatches("нет ошибки у поля Email", hasNoError())
        passwordLayout.assertMatches("нет ошибки у поля Пароль", hasNoError())
    }

    fun assertEmail(expected: String) = action("В поле Email \"$expected\"") { emailInput.assertText(expected) }

    fun assertPassword(expected: String) = action("Пароль сохранён в поле") { passwordInput.assertText(expected) }
}
