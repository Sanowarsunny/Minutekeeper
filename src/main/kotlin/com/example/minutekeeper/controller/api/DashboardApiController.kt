package com.example.minutekeeper.controller.api

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.DashboardDto
import com.example.minutekeeper.dto.MeDto
import com.example.minutekeeper.dto.toDto
import com.example.minutekeeper.service.CurrentUserService
import com.example.minutekeeper.service.DashboardService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api")
class DashboardApiController(
    private val dashboard: DashboardService,
    private val currentUser: CurrentUserService
) {
    // GET /api/me   -> who am I?
    @GetMapping("/me")
    fun me() = MeDto(
        username = CurrentUser.name() ?: "",
        email = currentUser.email(),
        role = if (CurrentUser.isAdmin()) "ADMIN" else "MEMBER"
    )

    // GET /api/dashboard  -> admin: numbers of everything | member: only my part
    @GetMapping("/dashboard")
    fun dashboard(): DashboardDto {
        val d = dashboard.build()
        return DashboardDto(
            role = if (d.admin) "ADMIN" else "MEMBER",
            visibleMeetings = d.meetingCount,
            upcomingMeetings = d.upcoming.map { it.toDto() },
            tasks = d.stats,
            openTasks = d.attention.map { it.toDto() },
            users = d.users
        )
    }
}
