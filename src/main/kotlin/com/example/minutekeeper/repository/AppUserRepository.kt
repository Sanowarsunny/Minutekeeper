package com.example.minutekeeper.repository

import com.example.minutekeeper.model.AppUser
import com.example.minutekeeper.model.Role
import org.springframework.data.jpa.repository.JpaRepository

interface AppUserRepository : JpaRepository<AppUser, Long> {
    fun findByUsernameIgnoreCase(username: String): AppUser?
    fun findByEmailIgnoreCase(email: String): AppUser?
    fun existsByUsernameIgnoreCase(username: String): Boolean
    fun existsByEmailIgnoreCase(email: String): Boolean
    fun countByRole(role: Role): Long
}
