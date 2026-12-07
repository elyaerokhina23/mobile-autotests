package ru.taskflow.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import ru.taskflow.app.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginButton.setOnClickListener { submit() }
    }

    private fun submit() = with(binding) {
        emailLayout.error = null
        passwordLayout.error = null
        loginError.visibility = View.GONE

        val email = emailInput.text?.toString().orEmpty()
        val password = passwordInput.text?.toString().orEmpty()

        when (AuthService.login(email, password)) {
            AuthService.Result.EmptyEmail -> emailLayout.error = getString(R.string.error_email_empty)
            AuthService.Result.InvalidEmail -> emailLayout.error = getString(R.string.error_email_invalid)
            AuthService.Result.ShortPassword -> passwordLayout.error = getString(R.string.error_password_short)
            AuthService.Result.WrongCredentials -> loginError.visibility = View.VISIBLE
            AuthService.Result.Success -> openTasks(email.trim())
        }
    }

    private fun openTasks(email: String) {
        startActivity(
            Intent(this, TasksActivity::class.java)
                .putExtra(TasksActivity.EXTRA_USER_EMAIL, email)
        )
        finish()
    }
}
