package com.example.minutekeeper.service

import com.example.minutekeeper.dto.ProfileForm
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

    fun findByUsername(username: String): AppUser? = users.findByUsernameIgnoreCase(username)

    /** True if ANOTHER account already uses this e-mail (the own e-mail is fine). */
    fun emailTakenByOther(email: String, id: Long?): Boolean {
        val found = users.findByEmailIgnoreCase(email.trim())
        return found != null && found.id != id
    }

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

    fun get(id: Long): AppUser =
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

    // ------------------------------------------------------------ Day 5: profile
    /** Changes name, e-mail and phone. The role is NEVER changed here. */
    @Transactional
    fun updateProfile(id: Long, form: ProfileForm): AppUser {
        val user = get(id)
        user.fullName = form.fullName.trim().ifEmpty { null }
        user.email = form.email.trim().lowercase()
        user.phone = form.phone.trim().ifEmpty { null }
        return users.save(user)
    }

    @Transactional
    fun changePassword(id: Long, currentPassword: String, newPassword: String) {
        val user = get(id)
        if (!passwordEncoder.matches(currentPassword, user.password)) {
            throw BusinessRuleException("The current password is wrong.")
        }
        user.password = passwordEncoder.encode(newPassword)!!
        users.save(user)
    }

    /** Admin edits any user: profile data + role (with the safety rules) + optional new password. */
    @Transactional
    fun adminUpdate(id: Long, form: ProfileForm, actingUsername: String) {
        updateProfile(id, form)
        val newRole = form.role
        if (newRole != null && newRole != get(id).role) {
            changeRole(id, newRole, actingUsername)          // keeps "no self change" and "last admin" rules
        }
        if (form.newPassword.isNotBlank()) {
            val user = get(id)
            user.password = passwordEncoder.encode(form.newPassword)!!
            users.save(user)
        }
    }
}
