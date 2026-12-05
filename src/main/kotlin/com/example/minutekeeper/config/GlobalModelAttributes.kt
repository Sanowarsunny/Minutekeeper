package com.example.minutekeeper.config

import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ModelAttribute

/**
 * Adds 2 values to EVERY page, so every template can write
 * ${currentUsername} and ${isAdmin} (navbar, hide/show buttons ...).
 */
@ControllerAdvice
class GlobalModelAttributes {

    @ModelAttribute("currentUsername")
    fun currentUsername(): String? = CurrentUser.name()

    @ModelAttribute("isAdmin")
    fun isAdmin(): Boolean = CurrentUser.isAdmin()
}
