package com.example.minutekeeper.service

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.repository.AppUserRepository
import org.springframework.stereotype.Service

/** "Who am I?" with the e-mail from the database. */
@Service
class CurrentUserService(private val users: AppUserRepository) {

    fun email(): String? = CurrentUser.name()?.let { users.findByUsernameIgnoreCase(it)?.email }

    /** Names that count as "me" in the Who box of a task: my username and my e-mail (lower case). */
    fun identities(): Set<String> =
        listOfNotNull(CurrentUser.name(), email()).map { it.trim().lowercase() }.toSet()
}
