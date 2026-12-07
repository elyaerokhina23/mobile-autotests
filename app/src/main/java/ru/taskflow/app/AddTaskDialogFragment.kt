package ru.taskflow.app

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.taskflow.app.databinding.DialogAddTaskBinding

class AddTaskDialogFragment : DialogFragment() {

    private val viewModel: TasksViewModel by activityViewModels()
    private var binding: DialogAddTaskBinding? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogAddTaskBinding.inflate(layoutInflater).also { binding = it }
        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_add_title)
            .setView(binding.root)
            .setPositiveButton(R.string.dialog_save, null)
            .setNegativeButton(R.string.dialog_cancel, null)
            .create()
    }

    override fun onStart() {
        super.onStart()
        // Переопределяем кнопку, чтобы диалог не закрывался при ошибке валидации
        (dialog as? AlertDialog)
            ?.getButton(DialogInterface.BUTTON_POSITIVE)
            ?.setOnClickListener { trySave() }
    }

    private fun trySave() {
        val binding = binding ?: return
        val title = binding.taskTitleInput.text?.toString().orEmpty()
        binding.taskTitleLayout.error = when (viewModel.addTask(title)) {
            TasksViewModel.AddResult.Added -> {
                dismiss()
                null
            }
            TasksViewModel.AddResult.Empty -> getString(R.string.error_task_empty)
            TasksViewModel.AddResult.TooLong ->
                getString(R.string.error_task_too_long, TasksViewModel.MAX_TITLE_LENGTH)
            TasksViewModel.AddResult.Duplicate -> getString(R.string.error_task_duplicate)
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }

    companion object {
        const val TAG = "AddTaskDialog"
    }
}
