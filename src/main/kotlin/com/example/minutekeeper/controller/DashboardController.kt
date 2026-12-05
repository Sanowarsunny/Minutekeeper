package com.example.minutekeeper.controller

import com.example.minutekeeper.service.DashboardService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping

@Controller
class DashboardController(private val dashboardService: DashboardService) {

    // GET /dashboard  (the page you see right after login)
    @GetMapping("/dashboard")
    fun dashboard(model: Model): String {
        model.addAttribute("d", dashboardService.build())
        return "dashboard"
    }
}
