package com.example.minutekeeper.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/** Data from the "Register" page. */
class RegisterForm(
    @field:NotBlank(message = "Please choose a username")
    @field:Size(min = 3, max = 30, message = "Username: 3 to 30 characters")
    @field:Pattern(regexp = "[A-Za-z0-9_.-]*", message = "Only letters, numbers, dot, dash and underscore")
    var username: String = "",

    @field:NotBlank(message = "Please type your e-mail")
    @field:Email(message = "Please type a valid e-mail")
    @field:Size(max = 150, message = "Maximum 150 characters")
    var email: String = "",

    @field:NotBlank(message = "Please choose a password")
    @field:Size(min = 6, max = 72, message = "Password: 6 to 72 characters")
    var password: String = "",

    @field:NotBlank(message = "Please repeat the password")
    var confirmPassword: String = ""
)
