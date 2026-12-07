package ru.taskflow.app.tests

import androidx.core.os.bundleOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import ru.taskflow.app.R
import ru.taskflow.app.TasksActivity
import ru.taskflow.app.TasksViewModel
import ru.taskflow.app.data.TestData
import ru.taskflow.app.data.TestData.Tasks.BUY_MILK
import ru.taskflow.app.data.TestData.Tasks.CALL_MOM
import ru.taskflow.app.data.TestData.Tasks.WRITE_REPORT
import ru.taskflow.app.screens.TasksScreen

@RunWith(AndroidJUnit4::class)
class TasksTest : BaseUiTest<TasksActivity>(
    TasksActivity::class.java,
    bundleOf(TasksActivity.EXTRA_USER_EMAIL to TestData.validUser.email),
) {

    private val tasksScreen = TasksScreen()

    @Test
    fun emptyStateIsShownForNewUser() {
        tasksScreen
            .verifyOpened()
            .assertGreeting(TestData.validUser.email)
            .assertEmpty()
            .screenshot("empty")
    }

    @Test
    fun addedTaskAppearsInList() {
        tasksScreen
            .verifyOpened()
            .addTask(BUY_MILK)
            .assertTaskCount(1)
            .assertActive(BUY_MILK)
            .assertCounter(done = 0, total = 1)
            .screenshot("one_task")
    }

    @Test
    fun tasksAreShownInOrderOfCreation() {
        tasksScreen
            .verifyOpened()
            .addTasks(BUY_MILK, WRITE_REPORT, CALL_MOM)
            .assertTasksInOrder(BUY_MILK, WRITE_REPORT, CALL_MOM)
            .assertCounter(done = 0, total = 3)
    }

    @Test
    fun completingTaskStrikesItThroughAndUpdatesCounter() {
        tasksScreen
            .verifyOpened()
            .addTasks(BUY_MILK, WRITE_REPORT)
            .toggleTask(WRITE_REPORT)
            .assertCompleted(WRITE_REPORT)
            .assertActive(BUY_MILK)
            .assertCounter(done = 1, total = 2)
            .screenshot("completed")
    }

    @Test
    fun completedTaskCanBeReopened() {
        tasksScreen
            .verifyOpened()
            .addTask(BUY_MILK)
            .toggleTask(BUY_MILK)
            .assertCompleted(BUY_MILK)
            .toggleTask(BUY_MILK)
            .assertActive(BUY_MILK)
            .assertCounter(done = 0, total = 1)
    }

    @Test
    fun deletingTaskRemovesItFromList() {
        tasksScreen
            .verifyOpened()
            .addTasks(BUY_MILK, CALL_MOM)
            .deleteTask(BUY_MILK)
            .assertTaskAbsent(BUY_MILK)
            .assertTaskCount(1)
            .assertTaskAt(0, CALL_MOM)
            .deleteTask(CALL_MOM)
            .assertEmpty()
    }

    @Test
    fun emptyTitleIsRejected() {
        tasksScreen
            .verifyOpened()
            .openAddTaskDialog()
            .typeTitle("   ")
            .saveExpectingError()
            .assertError(R.string.error_task_empty)
            .screenshot("empty_title_error")
            .cancel()
            .assertEmpty()
    }

    @Test
    fun tooLongTitleIsRejected() {
        tasksScreen
            .verifyOpened()
            .openAddTaskDialog()
            .typeTitle(TestData.Tasks.tooLongTitle)
            .saveExpectingError()
            .assertError(R.string.error_task_too_long, TasksViewModel.MAX_TITLE_LENGTH)
            .cancel()
            .assertEmpty()
    }

    @Test
    fun titleOfMaxLengthIsAccepted() {
        tasksScreen
            .verifyOpened()
            .addTask(TestData.Tasks.maxLengthTitle)
            .assertTaskCount(1)
    }

    @Test
    fun duplicateTitleIsRejectedIgnoringCase() {
        tasksScreen
            .verifyOpened()
            .addTask(BUY_MILK)
            .openAddTaskDialog()
            .typeTitle(BUY_MILK.uppercase())
            .saveExpectingError()
            .assertError(R.string.error_task_duplicate)
            .cancel()
            .assertTaskCount(1)
    }

    @Test
    fun cancelledDialogDoesNotCreateTask() {
        tasksScreen
            .verifyOpened()
            .openAddTaskDialog()
            .typeTitle(CALL_MOM)
            .cancel()
            .assertEmpty()
    }
}
