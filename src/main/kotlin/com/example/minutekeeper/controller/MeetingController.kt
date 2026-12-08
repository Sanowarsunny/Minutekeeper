package com.example.minutekeeper.controller

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.MeetingForm
import com.example.minutekeeper.model.Meeting
import com.example.minutekeeper.service.ActionItemService
import com.example.minutekeeper.service.MeetingService
import com.example.minutekeeper.service.PdfService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.validation.BindingResult
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.servlet.mvc.support.RedirectAttributes
import java.time.LocalDate

/**
 * CONTROLLER (the "C" in MVC): receives the browser request,
 * asks the Service for data, puts it in the Model and returns the name of the View (HTML template).
 */
@Controller
@RequestMapping("/meetings")
class MeetingController(
    private val service: MeetingService,
    private val actionService: ActionItemService,
    private val pdfService: PdfService
) {

    // GET /meetings  -> list page
    @GetMapping
    fun list(model: Model): String {
        model.addAttribute("meetings", service.findVisible())
        return "meetings/list"
    }

    // GET /meetings/new  -> empty form
    @GetMapping("/new")
    fun newForm(model: Model): String {
        model.addAttribute("form", MeetingForm())
        return "meetings/form"
    }

    // POST /meetings  -> save a new meeting
    @PostMapping
    fun create(
        @Valid @ModelAttribute("form") form: MeetingForm,
        result: BindingResult,
        redirect: RedirectAttributes
    ): String {
        if (result.hasErrors()) return "meetings/form"      // show the form again with red messages
        val saved = service.create(form, CurrentUser.name() ?: "unknown")
        redirect.addFlashAttribute("success", "Meeting created.")
        return "redirect:/meetings/${saved.id}"
    }

    // GET /meetings/5  -> detail page
    @GetMapping("/{id}")
    fun detail(@PathVariable id: Long, model: Model): String {
        model.addAttribute("meeting", service.getVisible(id))
        model.addAttribute("tasks", actionService.findByMeeting(id))
        model.addAttribute("defaultDeadline", LocalDate.now().plusDays(7))
        return "meetings/detail"
    }

    // GET /meetings/5/pdf  -> downloads the minutes as PDF
    @GetMapping("/{id}/pdf")
    fun pdf(@PathVariable id: Long): ResponseEntity<ByteArray> {
        val meeting = service.getVisible(id)                  // 404 if you may not see it
        val bytes = pdfService.minutes(meeting, actionService.findByMeeting(id))
        return pdfService.download(bytes, pdfService.fileName("minutes", meeting.id, meeting.title))
    }

    // GET /meetings/5/edit  -> form filled with old data
    @GetMapping("/{id}/edit")
    fun editForm(@PathVariable id: Long, model: Model): String {
        model.addAttribute("form", service.toForm(requireCanEdit(id)))
        model.addAttribute("meetingId", id)
        return "meetings/form"
    }

    // POST /meetings/5  -> save changes
    @PostMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @ModelAttribute("form") form: MeetingForm,
        result: BindingResult,
        model: Model,
        redirect: RedirectAttributes
    ): String {
        requireCanEdit(id)
        if (result.hasErrors()) {
            model.addAttribute("meetingId", id)
            return "meetings/form"
        }
        service.update(id, form)
        redirect.addFlashAttribute("success", "Meeting saved.")
        return "redirect:/meetings/$id"
    }

    // POST /meetings/5/delete
    @PostMapping("/{id}/delete")
    fun delete(@PathVariable id: Long, redirect: RedirectAttributes): String {
        service.delete(id)
        redirect.addFlashAttribute("success", "Meeting deleted.")
        return "redirect:/meetings"
    }

    /** Only the creator or an ADMIN may edit. Otherwise -> 403 page (handled by CustomAccessDeniedHandler). */
    private fun requireCanEdit(id: Long): Meeting = service.getEditable(id)
}
