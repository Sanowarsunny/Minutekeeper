package com.example.minutekeeper.controller

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.PasswordForm
import com.example.minutekeeper.dto.ProfileForm
import com.example.minutekeeper.model.AppUser
import com.example.minutekeeper.service.BusinessRuleException
import com.example.minutekeeper.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.mvc.support.RedirectAttributes

/** "My profile": every logged-in user can see and edit his OWN data (and change the password). */
@Controller
@RequestMapping("/profile")
class ProfileController(private val userService: UserService) {

    private fun me(): AppUser =
        CurrentUser.name()?.let { userService.findByUsername(it) }
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")

    private fun toForm(u: AppUser) = ProfileForm(u.fullName ?: "", u.email, u.phone ?: "")

    @GetMapping
    fun view(model: Model): String {
        val user = me()
        model.addAttribute("user", user)
        model.addAttribute("form", toForm(user))
        model.addAttribute("passwordForm", PasswordForm())
        return "profile"
    }

    // POST /profile -> save name, e-mail, phone (role and password are NOT touched here)
    @PostMapping
    fun update(
        @Valid @ModelAttribute("form") form: ProfileForm,
        result: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val user = me()
        if (userService.emailTakenByOther(form.email, user.id)) {
            result.rejectValue("email", "taken", "This e-mail is already used by another account")
        }
        if (result.hasErrors()) {
            model.addAttribute("user", user)
            model.addAttribute("passwordForm", PasswordForm())
            return "profile"
        }
        userService.updateProfile(user.id!!, form)
        redirect.addFlashAttribute("success", "Profile saved.")
        return "redirect:/profile"
    }

    // POST /profile/password -> change my password
    @PostMapping("/password")
    fun changePassword(
        @Valid @ModelAttribute("passwordForm") pf: PasswordForm,
        result: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        val user = me()
        if (pf.newPassword != pf.confirmPassword) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match")
        }
        if (!result.hasErrors()) {
            try {
                userService.changePassword(user.id!!, pf.currentPassword, pf.newPassword)
                redirect.addFlashAttribute("success", "Password changed.")
                return "redirect:/profile"
            } catch (e: BusinessRuleException) {
                result.rejectValue("currentPassword", "wrong", e.message ?: "Wrong password")
            }
        }
        model.addAttribute("user", user)
        model.addAttribute("form", toForm(user))
        return "profile"
    }
}
