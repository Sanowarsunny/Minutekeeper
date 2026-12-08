package com.example.minutekeeper.controller.api

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.ActionItemForm
import com.example.minutekeeper.dto.MeetingDto
import com.example.minutekeeper.dto.MeetingForm
import com.example.minutekeeper.dto.TaskDto
import com.example.minutekeeper.dto.toDto
import com.example.minutekeeper.service.ActionItemService
import com.example.minutekeeper.service.MeetingService
import com.example.minutekeeper.service.PdfService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URI

/**
 * REST API for meetings. Same rules as the web pages:
 * you only get the meetings you may see (e-mail listed, "all", creator) - an admin gets everything.
 */
@RestController
@RequestMapping("/api/meetings")
class MeetingApiController(
    private val meetings: MeetingService,
    private val tasks: ActionItemService,
    private val pdfService: PdfService
) {
    // GET /api/meetings
    @GetMapping
    fun list(): List<MeetingDto> = meetings.findVisible().map { it.toDto() }

    // GET /api/meetings/5
    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): MeetingDto = meetings.getVisible(id).toDto()

    // GET /api/meetings/5/pdf   -> the minutes as a PDF file
    @GetMapping("/{id}/pdf")
    fun pdf(@PathVariable id: Long): ResponseEntity<ByteArray> {
        val meeting = meetings.getVisible(id)
        return pdfService.download(pdfService.minutes(meeting, tasks.findByMeeting(id)),
            pdfService.fileName("minutes", meeting.id, meeting.title))
    }

    // POST /api/meetings   (JSON body)  ->  201 Created
    @PostMapping
    fun create(@Valid @RequestBody form: MeetingForm): ResponseEntity<MeetingDto> {
        val saved = meetings.create(form, CurrentUser.name() ?: "unknown")
        return ResponseEntity.created(URI.create("/api/meetings/${saved.id}")).body(saved.toDto())
    }

    // PUT /api/meetings/5   (only creator or admin)
    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody form: MeetingForm): MeetingDto {
        meetings.getEditable(id)
        return meetings.update(id, form).toDto()
    }

    // DELETE /api/meetings/5   (admin only - rule is in SecurityConfig)
    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        meetings.delete(id)
        return ResponseEntity.noContent().build()
    }

    // GET /api/meetings/5/tasks
    @GetMapping("/{id}/tasks")
    fun tasksOf(@PathVariable id: Long): List<TaskDto> {
        meetings.getVisible(id)
        return tasks.findByMeeting(id).map { it.toDto() }
    }

    // POST /api/meetings/5/tasks   (JSON body)  ->  201 Created
    @PostMapping("/{id}/tasks")
    fun addTask(@PathVariable id: Long, @Valid @RequestBody form: ActionItemForm): ResponseEntity<TaskDto> {
        val saved = tasks.add(id, form)
        return ResponseEntity.created(URI.create("/api/tasks/${saved.id}")).body(saved.toDto())
    }
}
