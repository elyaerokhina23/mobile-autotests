package ru.taskflow.app.tests

import androidx.core.os.bundleOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import ru.taskflow.app.TasksActivity
import ru.taskflow.app.data.TestData
import ru.taskflow.app.data.TestData.Tasks.BUY_MILK
import ru.taskflow.app.data.TestData.Tasks.CALL_MOM
import ru.taskflow.app.data.TestData.Tasks.WRITE_REPORT
import ru.taskflow.app.interruptions.Interruptions
import ru.taskflow.app.screens.TasksScreen

/** Сценарии с прерываниями: состояние экрана не должно теряться. */
@RunWith(AndroidJUnit4::class)
class InterruptionsTest : BaseUiTest<TasksActivity>(
    TasksActivity::class.java,
    bundleOf(TasksActivity.EXTRA_USER_EMAIL to TestData.validUser.email),
) {

    private val tasksScreen = TasksScreen()

    private fun prepareTasks(): TasksScreen = tasksScreen
        .verifyOpened()
        .addTasks(BUY_MILK, WRITE_REPORT)
        .toggleTask(BUY_MILK)

    private fun TasksScreen.assertPreparedState(): TasksScreen = this
        .assertTasksInOrder(BUY_MILK, WRITE_REPORT)
        .assertCompleted(BUY_MILK)
        .assertActive(WRITE_REPORT)
        .assertCounter(done = 1, total = 2)

    @Test
    fun tasksSurviveScreenRotation() {
        prepareTasks()

        Interruptions.rotateToLandscape()
        tasksScreen.verifyOpened().screenshot("landscape").assertPreparedState()

        Interruptions.rotateToPortrait()
        tasksScreen.verifyOpened().assertPreparedState()
    }

    @Test
    fun dialogInputSurvivesRotation() {
        val dialog = tasksScreen
            .verifyOpened()
            .openAddTaskDialog()
            .typeTitle(CALL_MOM)

        Interruptions.rotateToLandscape()

        dialog
            .verifyOpened()
            .assertTitle(CALL_MOM)
            .screenshot("dialog_landscape")
            .save()
            .assertTaskPresent(CALL_MOM)
            .assertTaskCount(1)
    }

    @Test
    fun tasksSurviveGoingToBackground() {
        prepareTasks()

        Interruptions.sendToBackgroundAndReturn(scenario)

        tasksScreen.verifyOpened().assertPreparedState()
    }

    @Test
    fun tasksSurviveActivityRecreation() {
        prepareTasks()

        Interruptions.recreateActivity(scenario)

        tasksScreen.verifyOpened().assertPreparedState().screenshot("after_recreate")
    }

    @Test
    fun tasksSurviveScreenLock() {
        prepareTasks()

        Interruptions.lockAndUnlockScreen()

        tasksScreen.verifyOpened().assertPreparedState()
    }

    @Test
    fun notificationShadeDoesNotBreakTaskCreation() {
        val dialog = tasksScreen
            .verifyOpened()
            .openAddTaskDialog()
            .typeTitle(WRITE_REPORT)

        Interruptions.openAndCloseNotificationShade()

        dialog
            .verifyOpened()
            .assertTitle(WRITE_REPORT)
            .save()
            .assertTaskPresent(WRITE_REPORT)
    }

    @Test
    fun interruptionsInARowKeepState() {
        prepareTasks()

        Interruptions.sendToBackgroundAndReturn(scenario)
        Interruptions.rotateToLandscape()
        Interruptions.openAndCloseNotificationShade()
        Interruptions.rotateToPortrait()

        tasksScreen
            .verifyOpened()
            .assertPreparedState()
            .addTask(CALL_MOM)
            .assertCounter(done = 1, total = 3)
    }
}
