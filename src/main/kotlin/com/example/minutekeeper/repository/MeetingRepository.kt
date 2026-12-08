package com.example.minutekeeper.repository

import com.example.minutekeeper.model.Meeting
import org.springframework.data.jpa.repository.JpaRepository

/**
 * Spring writes the SQL for us! save(), findById(), findAll(), deleteById() ... are already there.
 * The method name below is turned into: SELECT * FROM meetings ORDER BY meeting_date DESC
 */
interface MeetingRepository : JpaRepository<Meeting, Long> {
    fun findAllByOrderByMeetingDateDesc(): List<Meeting>
}
