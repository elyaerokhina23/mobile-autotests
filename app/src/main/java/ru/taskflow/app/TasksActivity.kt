package ru.taskflow.app

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ru.taskflow.app.databinding.ActivityTasksBinding

class TasksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTasksBinding
    private val viewModel: TasksViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTasksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val email = intent.getStringExtra(EXTRA_USER_EMAIL) ?: AuthService.DEMO_EMAIL
        binding.greeting.text = getString(R.string.tasks_greeting, email)

        val adapter = TasksAdapter(
            onToggle = { task, done -> viewModel.setDone(task.id, done) },
            onDelete = { task -> viewModel.delete(task.id) },
        )
        binding.tasksList.layoutManager = LinearLayoutManager(this)
        binding.tasksList.adapter = adapter

        viewModel.tasks.observe(this) { tasks ->
            adapter.submitList(tasks)
            binding.emptyState.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            binding.tasksCounter.text = getString(
                R.string.tasks_counter,
                tasks.count { it.isDone },
                tasks.size,
            )
        }

        binding.addTaskButton.setOnClickListener {
            if (supportFragmentManager.findFragmentByTag(AddTaskDialogFragment.TAG) == null) {
                AddTaskDialogFragment().show(supportFragmentManager, AddTaskDialogFragment.TAG)
            }
        }
    }

    companion object {
        const val EXTRA_USER_EMAIL = "extra_user_email"
    }
}
