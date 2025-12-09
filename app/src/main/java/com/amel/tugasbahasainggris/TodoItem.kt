package com.amel.tugasbahasainggris

data class TodoItem(
    val title: String,
    val description: String = "",
    val date: String = "",
    val time: String = "",
    val priority: String = "Sedang",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)