package com.example.minutekeeper.dto

import com.example.minutekeeper.model.Role
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/**
 * Profile data. Used on "My profile" (user edits himself) and on the admin edit page.
 * "role" and "newPassword" are used ONLY on the admin page (the profile page ignores them).
 */
class ProfileForm(
    @field:Size(max = 100, message = "Name: maximum 100 characters")
    var fullName: String = "",

    @field:NotBlank(message = "Please type an e-mail")
    @field:Email(message = "Please type a valid e-mail")
    @field:Size(max = 150, message = "Maximum 150 characters")
    var email: String = "",

    @field:Size(max = 30, message = "Phone: maximum 30 characters")
    @field:Pattern(regexp = "[0-9+() -]*", message = "Phone: only digits, +, -, ( ) and spaces")
    var phone: String = "",

    var role: Role? = null,

    // empty = keep the old password, otherwise 6 to 72 characters
    @field:Pattern(regexp = "|.{6,72}", message = "Password: 6 to 72 characters (or leave empty)")
    var newPassword: String = ""
)

/** "Change password" on the profile page. */
class PasswordForm(
    @field:NotBlank(message = "Please type your current password")
    var currentPassword: String = "",

    @field:NotBlank(message = "Please type a new password")
    @field:Size(min = 6, max = 72, message = "Password: 6 to 72 characters")
    var newPassword: String = "",

    @field:NotBlank(message = "Please repeat the new password")
    var confirmPassword: String = ""
)
