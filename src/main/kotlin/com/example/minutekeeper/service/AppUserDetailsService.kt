package com.example.minutekeeper.service

import com.example.minutekeeper.repository.AppUserRepository
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

/**
 * Spring Security calls this when someone logs in:
 * "give me the user with this name" -> we look in OUR database and return name + hash + role.
 * Spring then compares the typed password with the hash (BCrypt) by itself.
 */
@Service
class AppUserDetailsService(private val users: AppUserRepository) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val user = users.findByUsernameIgnoreCase(username.trim())
            ?: throw UsernameNotFoundException("User not found")
        return User.withUsername(user.username)
            .password(user.password)
            .roles(user.role.name)          // ADMIN -> ROLE_ADMIN
            .build()
    }
}
