package com.example.minutekeeper.service

import com.example.minutekeeper.dto.ActionItemForm
import com.example.minutekeeper.dto.TaskStats
import com.example.minutekeeper.model.ActionItem
import com.example.minutekeeper.model.Status
import com.example.minutekeeper.repository.ActionItemRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate

@Service
class ActionItemService(
    private val repository: ActionItemRepository,
    private val meetingService: MeetingService,
    private val currentUser: CurrentUserService
) {
    /** Only tasks of meetings the logged-in person may see. */
    fun findAll(): List<ActionItem> =
        repository.findAllByOrderByDeadlineAsc().filter { canView(it) }

    /** Only MY tasks: the Who box contains my username or my e-mail. */
    fun findMine(): List<ActionItem> {
        val me = currentUser.identities()
        return findAll().filter { it.assignee.trim().lowercase() in me }
    }

    private fun canView(item: ActionItem): Boolean =
        item.meeting?.let { meetingService.canView(it) } ?: false

    fun findByMeeting(meetingId: Long): List<ActionItem> =
        repository.findByMeetingIdOrderByDeadlineAsc(meetingId)

    fun get(id: Long): ActionItem {
        val item = repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Task $id not found")
        }
        if (!canView(item)) throw ResponseStatusException(HttpStatus.NOT_FOUND, "Task $id not found")
        return item
    }

    fun add(meetingId: Long, form: ActionItemForm): ActionItem {
        val meeting = meetingService.getVisible(meetingId)     // 404 if it does not exist or is not yours
        val item = ActionItem(
            description = form.description.trim(),
            assignee = form.assignee.trim(),
            deadline = form.deadline ?: LocalDate.now().plusDays(7),
            status = Status.TODO,
            meeting = meeting
        )
        return repository.save(item)
    }

    fun changeStatus(id: Long, status: Status): ActionItem {
        val item = get(id)
        item.status = status
        return repository.save(item)
    }

    fun delete(id: Long) {
        get(id)
        repository.deleteById(id)
    }

    fun stats(): TaskStats = statsOf(findAll())

    fun statsOf(all: List<ActionItem>): TaskStats = TaskStats(
        total = all.size,
        todo = all.count { it.status == Status.TODO },
        inProgress = all.count { it.status == Status.IN_PROGRESS },
        done = all.count { it.status == Status.DONE },
        overdue = all.count { it.isOverdue() }
    )
}
