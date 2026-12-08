package com.example.minutekeeper.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.springframework.format.annotation.DateTimeFormat
import java.time.LocalDate

/** Data from the "Add task" pop-up form. */
class ActionItemForm(
    @field:NotBlank(message = "Please describe the task")
    @field:Size(max = 300, message = "Task description: maximum 300 characters")
    var description: String = "",

    @field:NotBlank(message = "Please say who must do it")
    @field:Size(max = 100, message = "Person: maximum 100 characters")
    var assignee: String = "",

    @field:NotNull(message = "Please choose a deadline")
    @field:DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    var deadline: LocalDate? = null
)
