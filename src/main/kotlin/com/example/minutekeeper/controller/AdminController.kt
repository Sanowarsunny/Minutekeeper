package com.example.minutekeeper.controller

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.ProfileForm
import com.example.minutekeeper.model.Role
import com.example.minutekeeper.service.BusinessRuleException
import com.example.minutekeeper.service.UserService
import org.springframework.stereotype.Controller
import jakarta.validation.Valid
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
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

    // GET /admin/users/5/edit -> form with the data of that user
    @GetMapping("/{id}/edit")
    fun editForm(@PathVariable id: Long, model: Model): String {
        val user = userService.get(id)
        model.addAttribute("target", user)
        model.addAttribute("form", ProfileForm(user.fullName ?: "", user.email, user.phone ?: "", user.role))
        return "admin/user-edit"
    }

    // POST /admin/users/5/edit -> save name, e-mail, phone, role, optional new password
    @PostMapping("/{id}/edit")
    fun edit(
        @PathVariable id: Long,
        @Valid @ModelAttribute("form") form: ProfileForm,
        result: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val user = userService.get(id)
        if (userService.emailTakenByOther(form.email, id)) {
            result.rejectValue("email", "taken", "This e-mail is already used by another account")
        }
        if (result.hasErrors()) {
            model.addAttribute("target", user)
            return "admin/user-edit"
        }
        try {
            userService.adminUpdate(id, form, CurrentUser.name() ?: "")
            redirect.addFlashAttribute("success", "User " + user.username + " saved.")
        } catch (e: BusinessRuleException) {
            redirect.addFlashAttribute("error", e.message)
        }
        return "redirect:/admin/users"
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
