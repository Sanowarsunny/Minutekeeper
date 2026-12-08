package com.example.minutekeeper.service

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.dto.MeetingForm
import com.example.minutekeeper.model.Meeting
import com.example.minutekeeper.repository.ActionItemRepository
import com.example.minutekeeper.repository.AppUserRepository
import com.example.minutekeeper.repository.MeetingRepository
import org.springframework.http.HttpStatus
import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate

/** The "business logic" lives here. Controller -> Service -> Repository. */
@Service
class MeetingService(
    private val repository: MeetingRepository,
    private val actionItems: ActionItemRepository,
    private val users: AppUserRepository
) {

    fun findAll(): List<Meeting> = repository.findAllByOrderByMeetingDateDesc()

    /** Can the person who is logged in see this meeting? (rule is in Meeting.isVisibleTo) */
    fun canView(meeting: Meeting): Boolean {
        val username = CurrentUser.name()
        val email = username?.let { users.findByUsernameIgnoreCase(it)?.email }
        return meeting.isVisibleTo(username, email, CurrentUser.isAdmin())
    }

    /** Only the meetings the logged-in person may see (used by the list page). */
    fun findVisible(): List<Meeting> = findAll().filter { canView(it) }

    /** Like get(), but answers 404 if the person may not see it (so they cannot even tell it exists). */
    fun getVisible(id: Long): Meeting {
        val meeting = get(id)
        if (!canView(meeting)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Meeting $id not found")
        }
        return meeting
    }

    fun get(id: Long): Meeting =
        repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Meeting $id not found")
        }

    /** Visible AND editable: only the creator or an admin. Invisible -> 404, visible but not yours -> 403. */
    fun getEditable(id: Long): Meeting {
        val meeting = getVisible(id)
        if (!CurrentUser.isAdmin() && !meeting.createdBy.equals(CurrentUser.name(), ignoreCase = true)) {
            throw AccessDeniedException("Only the creator or an admin can edit this meeting.")
        }
        return meeting
    }

    fun create(form: MeetingForm, createdBy: String): Meeting {
        val meeting = Meeting()
        meeting.createdBy = createdBy
        copy(form, meeting)
        return repository.save(meeting)
    }

    fun update(id: Long, form: MeetingForm): Meeting {
        val meeting = get(id)
        copy(form, meeting)
        return repository.save(meeting)
    }

    @Transactional
    fun delete(id: Long) {
        get(id)                     // gives 404 if it does not exist
        actionItems.deleteByMeetingId(id)   // tasks first, then the meeting
        repository.deleteById(id)
    }

    fun toForm(m: Meeting) = MeetingForm(m.title, m.meetingDate, m.attendeeEmails, m.notes, m.decisions)

    private fun copy(form: MeetingForm, meeting: Meeting) {
        meeting.title = form.title.trim()
        meeting.meetingDate = form.meetingDate ?: LocalDate.now()
        meeting.attendeeEmails = form.attendeeEmails.trim()
        meeting.notes = form.notes
        meeting.decisions = form.decisions
    }
}
