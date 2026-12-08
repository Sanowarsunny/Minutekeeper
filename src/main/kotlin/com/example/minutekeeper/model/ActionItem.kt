package com.example.minutekeeper.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDate

/** A task that comes out of a meeting. Many tasks belong to ONE meeting (@ManyToOne). */
@Entity
@Table(name = "action_items")
class ActionItem(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 300)
    var description: String = "",

    @Column(nullable = false, length = 100)
    var assignee: String = "",

    @Column(nullable = false)
    var deadline: LocalDate = LocalDate.now().plusDays(7),

    @Enumerated(EnumType.STRING)          // saved as text: "TODO", "DONE" ...
    @Column(nullable = false)
    var status: Status = Status.TODO,

    @ManyToOne(optional = false)
    @JoinColumn(name = "meeting_id")
    var meeting: Meeting? = null
) {
    /** Not done AND the deadline is already in the past. */
    fun isOverdue(): Boolean = status != Status.DONE && deadline.isBefore(LocalDate.now())
}
