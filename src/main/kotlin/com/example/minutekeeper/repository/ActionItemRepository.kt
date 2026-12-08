package com.example.minutekeeper.repository

import com.example.minutekeeper.model.ActionItem
import org.springframework.data.jpa.repository.JpaRepository

interface ActionItemRepository : JpaRepository<ActionItem, Long> {
    fun findAllByOrderByDeadlineAsc(): List<ActionItem>

    // "MeetingId" -> looks at ActionItem.meeting.id
    fun findByMeetingIdOrderByDeadlineAsc(meetingId: Long): List<ActionItem>

    fun deleteByMeetingId(meetingId: Long)
}
