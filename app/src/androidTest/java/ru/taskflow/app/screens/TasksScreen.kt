package ru.taskflow.app.screens

import androidx.test.espresso.matcher.ViewMatchers.withId
import ru.taskflow.app.R
import ru.taskflow.app.actions.CustomViewActions.clickChildWithId
import ru.taskflow.app.core.Device
import ru.taskflow.app.core.step
import ru.taskflow.app.matchers.TaskMatchers.activeTask
import ru.taskflow.app.matchers.TaskMatchers.completedTask
import ru.taskflow.app.matchers.TaskMatchers.taskWithTitle
import ru.taskflow.app.screens.elements.ListElement
import ru.taskflow.app.screens.elements.UiElement

class TasksScreen : BaseScreen<TasksScreen>() {

    override val screenName = "tasks"

    private val greeting = UiElement(withId(R.id.greeting), "Приветствие")
    private val counter = UiElement(withId(R.id.tasksCounter), "Счётчик задач")
    private val emptyState = UiElement(withId(R.id.emptyState), "Заглушка пустого списка")
    private val tasksList = ListElement(withId(R.id.tasksList), "Список задач")
    private val addButton = UiElement(withId(R.id.addTaskButton), "Добавить задачу")

    override val marker = addButton

    fun openAddTaskDialog(): AddTaskDialog = step("Открыть диалог новой задачи") {
        addButton.click()
        AddTaskDialog().verifyOpened()
    }

    fun addTask(title: String): TasksScreen = step("Добавить задачу \"$title\"") {
        openAddTaskDialog().typeTitle(title).save()
        assertTaskPresent(title)
    }

    fun addTasks(vararg titles: String): TasksScreen {
        titles.forEach { addTask(it) }
        return this
    }

    fun toggleTask(title: String) = action("Переключить отметку у \"$title\"") {
        tasksList.actOnItem(taskWithTitle(title), "отметить задачу", clickChildWithId(R.id.taskCheckbox))
    }

    fun deleteTask(title: String) = action("Удалить задачу \"$title\"") {
        tasksList.actOnItem(taskWithTitle(title), "удалить задачу", clickChildWithId(R.id.deleteTaskButton))
    }

    fun assertGreeting(email: String) = action("Приветствие для $email") {
        greeting.assertText(Device.string(R.string.tasks_greeting, email))
    }

    fun assertCounter(done: Int, total: Int) = action("Счётчик: $done из $total") {
        counter.assertText(Device.string(R.string.tasks_counter, done, total))
    }

    fun assertEmpty() = action("Список пуст") {
        emptyState.assertDisplayed().assertText(R.string.tasks_empty)
        tasksList.assertSize(0)
        assertCounter(0, 0)
    }

    fun assertTaskCount(expected: Int) = action("В списке $expected задач") {
        tasksList.assertSize(expected)
        emptyState.assertGone()
    }

    fun assertTaskPresent(title: String) = action("Задача \"$title\" в списке") {
        tasksList.assertHasItem(taskWithTitle(title))
    }

    fun assertTaskAbsent(title: String) = action("Задачи \"$title\" нет в списке") {
        tasksList.assertHasNoItem(taskWithTitle(title))
    }

    fun assertTaskAt(position: Int, title: String) = action("На позиции $position задача \"$title\"") {
        tasksList.assertItemAt(position, taskWithTitle(title))
    }

    fun assertCompleted(title: String) = action("Задача \"$title\" выполнена") {
        tasksList.assertHasItem(completedTask(title))
    }

    fun assertActive(title: String) = action("Задача \"$title\" не выполнена") {
        tasksList.assertHasItem(activeTask(title))
    }

    fun assertTasksInOrder(vararg titles: String) = action("Порядок задач: ${titles.joinToString()}") {
        tasksList.assertSize(titles.size)
        titles.forEachIndexed { index, title -> tasksList.assertItemAt(index, taskWithTitle(title)) }
    }
}
