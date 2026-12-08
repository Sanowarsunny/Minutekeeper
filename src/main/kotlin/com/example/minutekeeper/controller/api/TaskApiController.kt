package com.example.minutekeeper.controller.api

import com.example.minutekeeper.dto.StatusRequest
import com.example.minutekeeper.dto.TaskDto
import com.example.minutekeeper.dto.toDto
import com.example.minutekeeper.service.ActionItemService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/tasks")
class TaskApiController(private val tasks: ActionItemService) {

    // GET /api/tasks            -> tasks of the meetings you may see
    // GET /api/tasks?mine=true  -> only the tasks given to YOU
    @GetMapping
    fun list(@RequestParam(defaultValue = "false") mine: Boolean): List<TaskDto> =
        (if (mine) tasks.findMine() else tasks.findAll()).map { it.toDto() }

    // PATCH /api/tasks/7/status   body: {"status":"DONE"}
    @PatchMapping("/{id}/status")
    fun changeStatus(@PathVariable id: Long, @RequestBody body: StatusRequest): TaskDto {
        val status = body.status
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "status is required: TODO, IN_PROGRESS or DONE")
        return tasks.changeStatus(id, status).toDto()
    }
}
