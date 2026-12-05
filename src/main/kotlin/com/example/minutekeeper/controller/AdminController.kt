package com.example.minutekeeper.controller

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.model.Role
import com.example.minutekeeper.service.BusinessRuleException
import com.example.minutekeeper.service.UserService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.servlet.mvc.support.RedirectAttributes

/** Only ADMIN can open the /admin pages (rule is in SecurityConfig). */
@Controller
@RequestMapping("/admin/users")
class AdminController(private val userService: UserService) {

    @GetMapping
    fun list(model: Model): String {
        model.addAttribute("users", userService.findAll())
        return "admin/users"
    }

    @PostMapping("/{id}/role")
    fun changeRole(@PathVariable id: Long, @RequestParam role: Role, redirect: RedirectAttributes): String {
        try {
            userService.changeRole(id, role, CurrentUser.name() ?: "")
            redirect.addFlashAttribute("success", "Role changed.")
        } catch (e: BusinessRuleException) {
            redirect.addFlashAttribute("error", e.message)
        }
        return "redirect:/admin/users"
    }

    @PostMapping("/{id}/delete")
    fun delete(@PathVariable id: Long, redirect: RedirectAttributes): String {
        try {
            userService.delete(id, CurrentUser.name() ?: "")
            redirect.addFlashAttribute("success", "User deleted.")
        } catch (e: BusinessRuleException) {
            redirect.addFlashAttribute("error", e.message)
        }
        return "redirect:/admin/users"
    }
}
