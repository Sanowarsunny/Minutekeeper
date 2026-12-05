package com.example.minutekeeper.service

import com.example.minutekeeper.dto.RegisterForm
import com.example.minutekeeper.model.AppUser
import com.example.minutekeeper.model.Role
import com.example.minutekeeper.repository.AppUserRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException

@Service
class UserService(
    private val users: AppUserRepository,
    private val passwordEncoder: PasswordEncoder
) {
    fun findAll(): List<AppUser> = users.findAll().sortedBy { it.username.lowercase() }

    fun count(): Long = users.count()

    fun usernameTaken(username: String) = users.existsByUsernameIgnoreCase(username.trim())

    fun emailTaken(email: String) = users.existsByEmailIgnoreCase(email.trim())

    fun register(form: RegisterForm, role: Role = Role.MEMBER): AppUser =
        users.save(
            AppUser(
                username = form.username.trim(),
                email = form.email.trim().lowercase(),
                password = passwordEncoder.encode(form.password)!!,   // hash, not the real password
                role = role
            )
        )

    private fun get(id: Long): AppUser =
        users.findById(id).orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found") }

    @Transactional
    fun changeRole(id: Long, newRole: Role, actingUsername: String) {
        val target = get(id)
        if (target.username.equals(actingUsername, ignoreCase = true)) {
            throw BusinessRuleException("You cannot change your own role.")
        }
        if (target.role == Role.ADMIN && newRole != Role.ADMIN && users.countByRole(Role.ADMIN) <= 1) {
            throw BusinessRuleException("There must be at least one admin.")
        }
        target.role = newRole
        users.save(target)
    }

    @Transactional
    fun delete(id: Long, actingUsername: String) {
        val target = get(id)
        if (target.username.equals(actingUsername, ignoreCase = true)) {
            throw BusinessRuleException("You cannot delete yourself.")
        }
        if (target.role == Role.ADMIN && users.countByRole(Role.ADMIN) <= 1) {
            throw BusinessRuleException("There must be at least one admin.")
        }
        users.deleteById(id)
    }
}
