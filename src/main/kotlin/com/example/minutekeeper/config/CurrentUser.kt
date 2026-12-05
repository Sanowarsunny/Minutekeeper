package com.example.minutekeeper.config

import org.springframework.security.authentication.AnonymousAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder

/** Small helper: "who is logged in right now?" */
object CurrentUser {

    fun authentication(): Authentication? {
        val auth = SecurityContextHolder.getContext().authentication
        return if (auth != null && auth.isAuthenticated && auth !is AnonymousAuthenticationToken) auth else null
    }

    fun name(): String? = authentication()?.name

    fun isAdmin(): Boolean = authentication()?.authorities?.any { it.authority == "ROLE_ADMIN" } ?: false
}
