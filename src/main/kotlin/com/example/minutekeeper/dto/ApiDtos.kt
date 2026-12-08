package com.example.minutekeeper.dto

import com.example.minutekeeper.model.ActionItem
import com.example.minutekeeper.model.Meeting
import com.example.minutekeeper.model.Status
import java.time.Instant
import java.time.LocalDate

/** What the API SENDS for a meeting (JSON). We never send the database entity directly. */
data class MeetingDto(
    val id: Long?,
    val title: String,
    val meetingDate: LocalDate,
    val attendees: List<String>,
    val visibleToAll: Boolean,
    val notes: String,
    val decisions: String,
    val createdBy: String?
)

/** What the API SENDS for a task (JSON). */
data class TaskDto(
    val id: Long?,
    val meetingId: Long?,
    val meetingTitle: String?,
    val description: String,
    val assignee: String,
    val deadline: LocalDate,
    val status: String,
    val overdue: Boolean
)

/** What the API RECEIVES for PATCH /api/tasks/{id}/status  ->  {"status":"DONE"} */
class StatusRequest(var status: Status? = null)

data class UserCounts(val total: Long, val admins: Long, val members: Long)

data class MeDto(val username: String, val email: String?, val role: String)

/** The same error shape for EVERY API error (400, 401, 403, 404, 500 ...). */
data class ApiError(
    val timestamp: String = Instant.now().toString(),
    val status: Int,
    val error: String,
    val message: String,
    val path: String,
    val fieldErrors: Map<String, String>? = null
)

data class DashboardDto(
    val role: String,
    val visibleMeetings: Int,
    val upcomingMeetings: List<MeetingDto>,
    val tasks: TaskStats,
    val openTasks: List<TaskDto>,
    val users: UserCounts?
)

fun Meeting.toDto() = MeetingDto(
    id, title, meetingDate, attendeeList(), isPublic(), notes, decisions, createdBy
)

fun ActionItem.toDto() = TaskDto(
    id, meeting?.id, meeting?.title, description, assignee, deadline, status.name, isOverdue()
)
