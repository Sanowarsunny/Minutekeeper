package com.example.minutekeeper.pdf

/** Plain data for the PDF (no database classes here, so it is easy to test). */
data class TaskRow(
    val description: String,
    val meeting: String,
    val assignee: String,
    val deadline: String,
    val status: String,
    val overdue: Boolean
)

data class MinutesData(
    val title: String,
    val date: String,
    val createdBy: String?,
    val attendees: List<String>,
    val visibleToAll: Boolean,
    val notes: String,
    val decisions: String,
    val tasks: List<TaskRow>,
    val generated: String
)

data class TaskReportData(
    val forUser: String,
    val admin: Boolean,
    val tasks: List<TaskRow>,
    val generated: String
)

/** The two PDF documents of the application. */
object PdfReports {

    /** PDF 1: the minutes of ONE meeting. */
    fun minutes(d: MinutesData): ByteArray {
        val pdf = SimplePdf("Minutes - ${d.title}")
        pdf.banner("MinuteKeeper", "Meeting minutes")
        pdf.bigTitle(d.title)
        pdf.keyValue("Date", d.date)
        pdf.keyValue("Created by", d.createdBy ?: "-")
        pdf.keyValue("Visible to", if (d.visibleToAll) "Everybody" else "Attendees, the creator and admins")

        pdf.heading("Attendees")
        val people = d.attendees.filter { !it.equals("all", ignoreCase = true) }
        pdf.paragraph(
            when {
                d.visibleToAll && people.isEmpty() -> "Everybody"
                people.isEmpty() -> "-"
                else -> people.joinToString(", ")
            }
        )

        pdf.heading("Notes")
        pdf.paragraph(d.notes.ifBlank { "-" })

        pdf.heading("Decisions")
        pdf.paragraph(d.decisions.ifBlank { "-" })

        pdf.heading("Action items")
        if (d.tasks.isEmpty()) {
            pdf.paragraph("No action items.")
        } else {
            pdf.table(
                listOf("Task" to 215.0, "Who" to 120.0, "Deadline" to 85.0, "Status" to 75.0),
                d.tasks.map { listOf(it.description, it.assignee, it.deadline, if (it.overdue) "OVERDUE" else it.status) },
                redRows = d.tasks.indices.filter { d.tasks[it].overdue }.toSet()
            )
        }
        return pdf.finish(d.generated)
    }

    /** PDF 2: list of action items (admin: everything, member: tasks of the meetings they may see). */
    fun taskReport(d: TaskReportData): ByteArray {
        val pdf = SimplePdf("Action items report")
        pdf.banner("MinuteKeeper", "Action items report")
        pdf.bigTitle("Action items")
        pdf.keyValue("For", d.forUser + if (d.admin) " (admin: all tasks)" else "")
        pdf.keyValue("Tasks", d.tasks.size.toString() + "   (overdue: " + d.tasks.count { it.overdue } + ")")

        pdf.heading("Tasks")
        if (d.tasks.isEmpty()) {
            pdf.paragraph("No tasks.")
        } else {
            pdf.table(
                listOf("Task" to 165.0, "Meeting" to 115.0, "Who" to 95.0, "Deadline" to 62.0, "Status" to 58.0),
                d.tasks.map { listOf(it.description, it.meeting, it.assignee, it.deadline, if (it.overdue) "OVERDUE" else it.status) },
                redRows = d.tasks.indices.filter { d.tasks[it].overdue }.toSet()
            )
        }
        return pdf.finish(d.generated)
    }
}
