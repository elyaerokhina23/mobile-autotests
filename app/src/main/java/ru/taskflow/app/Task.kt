package ru.taskflow.app

data class Task(
    val id: Long,
    val title: String,
    val isDone: Boolean = false,
)
