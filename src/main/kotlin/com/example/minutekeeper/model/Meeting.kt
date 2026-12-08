package com.example.minutekeeper.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate

/**
 * MODEL (the "M" in MVC): one row in the table "meetings".
 * Every property has a default value -> Kotlin makes an empty constructor, which JPA needs.
 */
@Entity
@Table(name = "meetings")
class Meeting(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false)
    var title: String = "",

    @Column(nullable = false)
    var meetingDate: LocalDate = LocalDate.now(),

    @Column(length = 1000)
    var attendeeEmails: String = "",

    @Column(length = 4000)
    var notes: String = "",

    @Column(length = 4000)
    var decisions: String = "",

    // Day 3: username of the creator (null for meetings made before Day 3)
    @Column(length = 50)
    var createdBy: String? = null
) {
    /** "a@x.com, b@y.com"  ->  ["a@x.com", "b@y.com"]  (used by the page to show badges) */
    fun attendeeList(): List<String> =
        attendeeEmails.split(",", ";").map { it.trim() }.filter { it.isNotEmpty() }

    /** The word "all" in the attendee box means: every logged-in user may see this meeting. */
    fun isPublic(): Boolean = attendeeList().any { it.equals("all", ignoreCase = true) }

    /**
     * VISIBILITY RULE - who may see this meeting?
     *   1. an admin
     *   2. the person who created it
     *   3. everybody, if the attendee box contains "all"
     *   4. a user whose account e-mail is in the attendee box
     */
    fun isVisibleTo(username: String?, email: String?, admin: Boolean): Boolean {
        if (admin) return true
        if (username != null && createdBy.equals(username, ignoreCase = true)) return true
        if (isPublic()) return true
        return email != null && attendeeList().any { it.equals(email, ignoreCase = true) }
    }
}
