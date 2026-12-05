package com.example.minutekeeper.controller

import com.example.minutekeeper.dto.TaskUpdate
import com.example.minutekeeper.model.Status
import com.example.minutekeeper.service.ActionItemService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * AJAX endpoints: JavaScript calls these WITHOUT reloading the page.
 * @RestController = we return data (JSON), not an HTML page.
 */
@RestController
@RequestMapping("/actions")
class ActionAjaxController(private val service: ActionItemService) {

    // POST /actions/7/status?status=DONE
    @PostMapping("/{id}/status")
    fun changeStatus(@PathVariable id: Long, @RequestParam status: Status): TaskUpdate {
        val item = service.changeStatus(id, status)
        return TaskUpdate(item.id!!, item.status.name, item.status.label, item.status.badge, item.isOverdue())
    }

    // POST /actions/7/delete
    @PostMapping("/{id}/delete")
    fun delete(@PathVariable id: Long): ResponseEntity<Void> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }
}
