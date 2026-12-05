package com.example.minutekeeper.dto

import com.example.minutekeeper.model.ActionItem
import com.example.minutekeeper.model.Meeting

/**
 * Everything the dashboard page needs.
 * ADMIN  : numbers about ALL meetings, ALL tasks and ALL users.
 * MEMBER : only the meetings they may see and only THEIR OWN tasks.
 */
data class DashboardData(
    val admin: Boolean,
    val username: String,
    val meetingCount: Int,
    val upcoming: List<Meeting>,
    val recent: List<Meeting>,
    val stats: TaskStats,
    val attention: List<ActionItem>,   // admin: overdue tasks of everybody; member: my open tasks
    val users: UserCounts?             // only for admin
)
