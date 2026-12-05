package com.example.minutekeeper.controller

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.RegisterForm
import com.example.minutekeeper.service.UserService
import jakarta.validation.Valid
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping

/**
 * Login page + Register page.
 * The login itself (POST /login) and logout (POST /logout) are done by Spring Security.
 */
@Controller
class AuthController(private val userService: UserService) {

    @GetMapping("/login")
    fun login(): String =
        if (CurrentUser.name() != null) "redirect:/dashboard" else "auth/login"

    @GetMapping("/register")
    fun registerForm(model: Model): String {
        model.addAttribute("form", RegisterForm())
        return "auth/register"
    }

    @PostMapping("/register")
    fun register(@Valid @ModelAttribute("form") form: RegisterForm, result: BindingResult): String {
        if (form.password != form.confirmPassword) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match")
        }
        if (!result.hasFieldErrors("username") && userService.usernameTaken(form.username)) {
            result.rejectValue("username", "taken", "This username is already taken")
        }
        if (!result.hasFieldErrors("email") && userService.emailTaken(form.email)) {
            result.rejectValue("email", "taken", "This e-mail is already registered")
        }
        if (result.hasErrors()) return "auth/register"

        userService.register(form)          // new accounts are always MEMBER
        return "redirect:/login?registered"
    }
}
