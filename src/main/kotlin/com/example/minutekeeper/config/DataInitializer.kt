package com.example.minutekeeper.config

import com.example.minutekeeper.dto.RegisterForm
import com.example.minutekeeper.model.Role
import com.example.minutekeeper.service.UserService
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

/** Runs once at start-up. If there are no users yet, it creates the first admin. */
@Component
class DataInitializer(private val userService: UserService) : ApplicationRunner {

    private val log = LoggerFactory.getLogger(DataInitializer::class.java)

    override fun run(args: ApplicationArguments) {
        if (userService.count() == 0L) {
            userService.register(
                RegisterForm(username = "admin", email = "admin@example.com", password = "admin123", confirmPassword = "admin123"),
                Role.ADMIN
            )
            log.warn("First start: admin account created  ->  username: admin  password: admin123  (change it!)")
        }
    }
}
