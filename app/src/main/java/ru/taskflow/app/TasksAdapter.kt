package ru.taskflow.app

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.taskflow.app.databinding.ItemTaskBinding

class TasksAdapter(
    private val onToggle: (Task, Boolean) -> Unit,
    private val onDelete: (Task) -> Unit,
) : ListAdapter<Task, TasksAdapter.TaskViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder =
        TaskViewHolder(ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) = holder.bind(getItem(position))

    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) = with(binding) {
            taskTitle.text = task.title
            taskTitle.paintFlags = if (task.isDone) {
                taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            taskCheckbox.setOnCheckedChangeListener(null)
            taskCheckbox.isChecked = task.isDone
            taskCheckbox.setOnCheckedChangeListener { _, checked -> onToggle(task, checked) }
            deleteTaskButton.setOnClickListener { onDelete(task) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
        }
    }
}
