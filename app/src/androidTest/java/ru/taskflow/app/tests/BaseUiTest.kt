package ru.taskflow.app.tests

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.rules.ActivityScenarioRule
import org.junit.Rule
import ru.taskflow.app.core.Device
import ru.taskflow.app.rules.DeviceReadyRule
import ru.taskflow.app.rules.ScreenshotOnFailureRule
import ru.taskflow.app.rules.TestContextRule

/**
 * Базовый класс UI-теста. Порядок правил (меньше - внешнее):
 * 0 контекст и лог -> 1 подготовка устройства -> [2 свободно для IntentsRule и т.п.]
 * -> 3 запуск активити -> 4 скриншот при падении (до закрытия активити).
 */
abstract class BaseUiTest<A : Activity>(
    activityClass: Class<A>,
    extras: Bundle = Bundle(),
) {

    @get:Rule(order = 0)
    val testContextRule = TestContextRule()

    @get:Rule(order = 1)
    val deviceReadyRule = DeviceReadyRule()

    @get:Rule(order = 3)
    val activityRule = ActivityScenarioRule<A>(
        Intent(Device.targetContext, activityClass).putExtras(extras)
    )

    @get:Rule(order = 4)
    val screenshotOnFailureRule = ScreenshotOnFailureRule()

    protected val scenario: ActivityScenario<A>
        get() = activityRule.scenario
}
