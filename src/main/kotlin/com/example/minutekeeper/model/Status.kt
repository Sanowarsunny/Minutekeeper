package com.example.minutekeeper.model

/** The 3 states of a task. "badge" is the Bootstrap colour name (text-bg-secondary, ...). */
enum class Status(val label: String, val badge: String) {
    TODO("To do", "secondary"),
    IN_PROGRESS("In progress", "warning"),
    DONE("Done", "success")
}
