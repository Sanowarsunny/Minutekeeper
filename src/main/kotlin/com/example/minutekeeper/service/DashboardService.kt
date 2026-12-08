package com.example.minutekeeper.service

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.DashboardData
import com.example.minutekeeper.dto.UserCounts
import com.example.minutekeeper.model.Role
import com.example.minutekeeper.model.Status
import com.example.minutekeeper.repository.AppUserRepository
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class DashboardService(
    private val meetingService: MeetingService,
    private val actionService: ActionItemService,
    private val users: AppUserRepository
) {
    fun build(): DashboardData {
        val admin = CurrentUser.isAdmin()
        val today = LocalDate.now()

        // meetings: findVisible() already applies the rule (admin = all)
        val visible = meetingService.findVisible()
        val upcoming = visible.filter { !it.meetingDate.isBefore(today) }.sortedBy { it.meetingDate }.take(5)
        val recent = visible.filter { it.meetingDate.isBefore(today) }.sortedByDescending { it.meetingDate }.take(5)

        // tasks: admin = everybody's, member = only my own
        val tasks = if (admin) actionService.findAll() else actionService.findMine()
        val attention = if (admin) tasks.filter { it.isOverdue() } else tasks.filter { it.status != Status.DONE }

        val userCounts = if (admin) UserCounts(
            total = users.count(),
            admins = users.countByRole(Role.ADMIN),
            members = users.countByRole(Role.MEMBER)
        ) else null

        return DashboardData(
            admin = admin,
            username = CurrentUser.name() ?: "",
            meetingCount = visible.size,
            upcoming = upcoming,
            recent = recent,
            stats = actionService.statsOf(tasks),
            attention = attention.take(8),
            users = userCounts
        )
    }
}
