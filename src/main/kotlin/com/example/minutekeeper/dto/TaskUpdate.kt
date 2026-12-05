package com.example.minutekeeper.dto

/** JSON that the server sends back to the browser after a status change (used by JavaScript). */
data class TaskUpdate(
    val id: Long,
    val status: String,      // "DONE"
    val label: String,       // "Done"
    val badge: String,       // "success"
    val overdue: Boolean
)

/** Numbers for the cards on the "Action items" page. */
data class TaskStats(
    val total: Int,
    val todo: Int,
    val inProgress: Int,
    val done: Int,
    val overdue: Int
)
