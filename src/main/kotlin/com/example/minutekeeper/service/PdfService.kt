package com.example.minutekeeper.service

import com.example.minutekeeper.config.CurrentUser
import com.example.minutekeeper.model.ActionItem
import com.example.minutekeeper.model.Meeting
import com.example.minutekeeper.pdf.MinutesData
import com.example.minutekeeper.pdf.PdfReports
import com.example.minutekeeper.pdf.TaskReportData
import com.example.minutekeeper.pdf.TaskRow
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Turns database objects into PDF files (the drawing itself is in the pdf package). */
@Service
class PdfService {

    private val dateFormat = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

    private fun generatedText() = "Generated " + LocalDate.now().format(dateFormat) + " by " + (CurrentUser.name() ?: "-")

    private fun row(a: ActionItem) = TaskRow(
        description = a.description,
        meeting = a.meeting?.title ?: "-",
        assignee = a.assignee,
        deadline = a.deadline.toString(),
        status = a.status.label,
        overdue = a.isOverdue()
    )

    fun minutes(meeting: Meeting, tasks: List<ActionItem>): ByteArray =
        PdfReports.minutes(
            MinutesData(
                title = meeting.title,
                date = meeting.meetingDate.format(dateFormat),
                createdBy = meeting.createdBy,
                attendees = meeting.attendeeList(),
                visibleToAll = meeting.isPublic(),
                notes = meeting.notes,
                decisions = meeting.decisions,
                tasks = tasks.map { row(it) },
                generated = generatedText()
            )
        )

    fun taskReport(tasks: List<ActionItem>): ByteArray =
        PdfReports.taskReport(
            TaskReportData(
                forUser = CurrentUser.name() ?: "-",
                admin = CurrentUser.isAdmin(),
                tasks = tasks.map { row(it) },
                generated = generatedText()
            )
        )

    /** "minutes-5-weekly-team-sync.pdf" */
    fun fileName(prefix: String, id: Long?, title: String): String {
        val slug = title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(40)
        return listOfNotNull(prefix, id?.toString(), slug.ifEmpty { null }).joinToString("-") + ".pdf"
    }

    /** The answer that makes the browser DOWNLOAD the file. */
    fun download(bytes: ByteArray, fileName: String): ResponseEntity<ByteArray> =
        ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
            .contentType(MediaType.APPLICATION_PDF)
            .body(bytes)
}
