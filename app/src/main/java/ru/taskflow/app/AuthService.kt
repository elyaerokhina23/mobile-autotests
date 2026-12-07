package ru.taskflow.app

import android.util.Patterns

/**
 * Упрощённая авторизация: учётные данные зашиты в приложение,
 * сети нет, поэтому поведение полностью детерминировано для тестов.
 */
object AuthService {

    const val DEMO_EMAIL = "student@taskflow.ru"
    const val DEMO_PASSWORD = "qwerty123"
    const val MIN_PASSWORD_LENGTH = 6

    sealed interface Result {
        data object Success : Result
        data object EmptyEmail : Result
        data object InvalidEmail : Result
        data object ShortPassword : Result
        data object WrongCredentials : Result
    }

    fun login(email: String, password: String): Result = when {
        email.isBlank() -> Result.EmptyEmail
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> Result.InvalidEmail
        password.length < MIN_PASSWORD_LENGTH -> Result.ShortPassword
        email.trim() != DEMO_EMAIL || password != DEMO_PASSWORD -> Result.WrongCredentials
        else -> Result.Success
    }
}
