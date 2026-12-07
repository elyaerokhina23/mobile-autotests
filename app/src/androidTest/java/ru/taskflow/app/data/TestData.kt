package ru.taskflow.app.data

import ru.taskflow.app.AuthService
import ru.taskflow.app.TasksViewModel

data class TestUser(val email: String, val password: String) {
    override fun toString() = email.ifEmpty { "<empty>" }
}

object TestData {

    val validUser = TestUser(AuthService.DEMO_EMAIL, AuthService.DEMO_PASSWORD)
    val userWithWrongPassword = TestUser(AuthService.DEMO_EMAIL, "wrong-password")
    val unknownUser = TestUser("nobody@taskflow.ru", AuthService.DEMO_PASSWORD)

    object Tasks {
        const val BUY_MILK = "Купить молоко"
        const val WRITE_REPORT = "Написать отчёт"
        const val CALL_MOM = "Позвонить маме"

        val tooLongTitle = "Задача".repeat(10).take(TasksViewModel.MAX_TITLE_LENGTH + 1)
        val maxLengthTitle = "З".repeat(TasksViewModel.MAX_TITLE_LENGTH)
    }
}
