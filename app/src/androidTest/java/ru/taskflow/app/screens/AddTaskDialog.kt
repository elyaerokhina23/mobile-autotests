package ru.taskflow.app.screens

import androidx.annotation.StringRes
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import ru.taskflow.app.R
import ru.taskflow.app.core.step
import ru.taskflow.app.matchers.TextInputLayoutMatchers.hasErrorText
import ru.taskflow.app.screens.elements.UiElement

/** Диалог создания задачи. Все элементы ищутся в окне диалога (RootMatchers.isDialog). */
class AddTaskDialog : BaseScreen<AddTaskDialog>() {

    override val screenName = "add_task_dialog"

    private val title = UiElement(withText(R.string.dialog_add_title), "Заголовок диалога", isDialog())
    private val titleLayout = UiElement(withId(R.id.taskTitleLayout), "Блок названия задачи", isDialog())
    private val titleInput = UiElement(withId(R.id.taskTitleInput), "Поле названия задачи", isDialog())
    private val saveButton = UiElement(withId(android.R.id.button1), "Сохранить", isDialog())
    private val cancelButton = UiElement(withId(android.R.id.button2), "Отмена", isDialog())

    override val marker = title

    fun typeTitle(text: String) = action("Ввести название \"$text\"") { titleInput.replaceText(text) }

    /** Сохранение, после которого диалог должен закрыться. */
    fun save(): TasksScreen = step("Сохранить задачу") {
        saveButton.assertText(R.string.dialog_save).click()
        title.assertDoesNotExist()
        TasksScreen()
    }

    /** Сохранение с ожидаемой ошибкой: диалог остаётся открытым. */
    fun saveExpectingError() = action("Сохранить с ошибкой валидации") {
        saveButton.click()
        title.assertDisplayed()
    }

    fun cancel(): TasksScreen = step("Отменить создание задачи") {
        cancelButton.assertText(R.string.dialog_cancel).click()
        title.assertDoesNotExist()
        TasksScreen()
    }

    fun assertError(@StringRes error: Int, vararg args: Any) = action("Проверить ошибку в диалоге") {
        titleLayout.assertMatches("ошибка в поле названия", hasErrorText(error, *args))
    }

    fun assertTitle(expected: String) = action("В поле названия \"$expected\"") {
        titleInput.assertText(expected)
    }
}
