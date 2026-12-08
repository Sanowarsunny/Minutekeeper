package com.example.minutekeeper.controller

import com.example.minutekeeper.dto.ActionItemForm
import com.example.minutekeeper.service.ActionItemService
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes

/** Normal pages for action items (full page load). */
@Controller
class ActionController(
    private val service: ActionItemService,
    private val pdfService: PdfService
) {

    // GET /actions -> all tasks of all meetings
    @GetMapping("/actions")
    fun list(model: Model): String {
        model.addAttribute("tasks", service.findAll())
        model.addAttribute("stats", service.stats())
        return "actions/list"
    }

    // GET /actions/pdf -> downloads the task list as PDF
    @GetMapping("/actions/pdf")
    fun pdf(): ResponseEntity<ByteArray> =
        pdfService.download(pdfService.taskReport(service.findAll()), "action-items.pdf")

    // POST /meetings/5/actions -> "Add task" form on the meeting page
    @PostMapping("/meetings/{meetingId}/actions")
    fun add(
        @PathVariable meetingId: Long,
        @Valid @ModelAttribute("taskForm") form: ActionItemForm,
        result: BindingResult,
        redirect: RedirectAttributes
    ): String {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", result.allErrors.first().defaultMessage ?: "Please check the task form.")
        } else {
            service.add(meetingId, form)
            redirect.addFlashAttribute("success", "Task added.")
        }
        return "redirect:/meetings/$meetingId"
    }
}
