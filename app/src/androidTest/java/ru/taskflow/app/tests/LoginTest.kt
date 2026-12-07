package ru.taskflow.app.tests

import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.intent.matcher.IntentMatchers.hasExtra
import androidx.test.espresso.intent.rule.IntentsRule
import androidx.test.espresso.intent.VerificationModes.times
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matchers.allOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import ru.taskflow.app.LoginActivity
import ru.taskflow.app.TasksActivity
import ru.taskflow.app.data.TestData
import ru.taskflow.app.interruptions.Interruptions
import ru.taskflow.app.screens.LoginScreen

@RunWith(AndroidJUnit4::class)
class LoginTest : BaseUiTest<LoginActivity>(LoginActivity::class.java) {

    @get:Rule(order = 2)
    val intentsRule = IntentsRule()

    private val loginScreen = LoginScreen()

    @Test
    fun successfulLoginOpensTasksWithGreeting() {
        loginScreen
            .verifyOpened()
            .fillForm(TestData.validUser)
            .screenshot("filled")

        loginScreen.loginAs(TestData.validUser)
            .assertGreeting(TestData.validUser.email)
            .assertEmpty()
            .screenshot("after_login")

        intended(
            allOf(
                hasComponent(TasksActivity::class.java.name),
                hasExtra(TasksActivity.EXTRA_USER_EMAIL, TestData.validUser.email),
            )
        )
    }

    @Test
    fun wrongPasswordShowsCommonErrorAndStaysOnLogin() {
        loginScreen
            .verifyOpened()
            .fillForm(TestData.userWithWrongPassword)
            .tapLogin()
            .assertWrongCredentialsError()
            .screenshot("wrong_password")

        intended(hasComponent(TasksActivity::class.java.name), times(0))
    }

    @Test
    fun unknownUserShowsCommonError() {
        loginScreen
            .verifyOpened()
            .fillForm(TestData.unknownUser)
            .tapLogin()
            .assertWrongCredentialsError()
    }

    @Test
    fun canLoginAfterFixingWrongPassword() {
        loginScreen
            .verifyOpened()
            .fillForm(TestData.userWithWrongPassword)
            .tapLogin()
            .assertWrongCredentialsError()
            .typePassword(TestData.validUser.password)
            .tapLogin()

        intended(hasComponent(TasksActivity::class.java.name))
    }

    @Test
    fun enteredCredentialsSurviveRotation() {
        loginScreen
            .verifyOpened()
            .fillForm(TestData.validUser)

        Interruptions.rotateToLandscape()

        loginScreen
            .screenshot("landscape")
            .assertEmail(TestData.validUser.email)
            .assertPassword(TestData.validUser.password)
            .loginAs(TestData.validUser)
            .assertGreeting(TestData.validUser.email)
    }
}
