package com.example.minutekeeper.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.format.annotation.DateTimeFormat
import java.time.LocalDate

/**
 * The data typed into the HTML form. We validate it here, BEFORE it reaches the database.
 * "@field:" tells Kotlin to put the annotation on the field (needed for validation).
 */
class MeetingForm(
    @field:NotBlank(message = "Please type a title")
    @field:Size(max = 200, message = "Maximum 200 characters")
    var title: String = "",

    @field:NotNull(message = "Please choose a date")
    @field:DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    var meetingDate: LocalDate? = LocalDate.now(),

    @field:Size(max = 1000, message = "Maximum 1000 characters")
    var attendeeEmails: String = "",

    @field:Size(max = 4000, message = "Maximum 4000 characters")
    var notes: String = "",

    @field:Size(max = 4000, message = "Maximum 4000 characters")
    var decisions: String = ""
)
