package com.example.minutekeeper.pdf

import java.io.ByteArrayOutputStream
import java.util.Locale

/**
 * A tiny PDF writer with NO library (no extra dependency in pom.xml).
 * It can draw: coloured bars, headings, wrapped text and tables, on as many A4 pages as needed.
 * Fonts: Helvetica and Helvetica-Bold (built into every PDF reader).
 * Limit: only Latin letters (A-Z, accents). Other scripts (for example Bangla) are shown as "?".
 */
class SimplePdf(private val docTitle: String) {

    companion object {
        const val PAGE_W = 595.0
        const val PAGE_H = 842.0
        const val MARGIN = 50.0
        private const val CONTENT_W = PAGE_W - 2 * MARGIN
        private const val BOTTOM = 60.0            // space kept free for the footer

        // Width of the characters 32..126 in Helvetica (1000 units = 1 times the font size)
        private val WIDTHS = intArrayOf(
            278, 278, 355, 556, 556, 889, 667, 191, 333, 333, 389, 584, 278, 333, 278, 278,
            556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556,
            1015, 667, 667, 722, 722, 667, 611, 778, 722, 278, 500, 667, 556, 833, 722, 778,
            667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278, 278, 278, 469, 556,
            333, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556,
            556, 556, 333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584
        )

        private val NAVY = Triple(0.12, 0.23, 0.37)
        private val BLACK = Triple(0.1, 0.1, 0.1)
        private val GREY = Triple(0.42, 0.45, 0.5)
        private val RED = Triple(0.78, 0.13, 0.13)

        /** Makes every character safe for the PDF font (WinAnsi). Unknown characters become '?'. */
        fun clean(s: String): String {
            val sb = StringBuilder()
            for (c in s) {
                sb.append(
                    when {
                        c == '\t' -> ' '
                        c == '\n' || c == '\r' -> c         // line breaks are handled by wrap()
                        c.code in 32..126 -> c
                        c.code in 160..255 -> c
                        // already converted characters (cleaning twice must give the same result)
                        c.code in intArrayOf(0x80, 0x91, 0x92, 0x93, 0x94, 0x95, 0x96, 0x97) -> c
                        c == '\u2022' -> '\u0095'     // bullet
                        c == '\u2013' -> '\u0096'     // en dash
                        c == '\u2014' -> '\u0097'     // em dash
                        c == '\u2018' -> '\u0091'
                        c == '\u2019' -> '\u0092'
                        c == '\u201C' -> '\u0093'
                        c == '\u201D' -> '\u0094'
                        c == '\u20AC' -> '\u0080'     // euro
                        else -> '?'
                    }
                )
            }
            return sb.toString()
        }

        fun textWidth(s: String, size: Double, bold: Boolean = false): Double {
            var units = 0
            for (c in s) units += if (c.code in 32..126) WIDTHS[c.code - 32] else 556
            return units * size / 1000.0 * (if (bold) 1.06 else 1.0)
        }
    }

    private val pages = mutableListOf<StringBuilder>()
    private var out = StringBuilder()
    private var y = 0.0

    init { newPage() }

    // ------------------------------------------------------------------ low level drawing
    private fun newPage() {
        out = StringBuilder()
        pages.add(out)
        y = PAGE_H - MARGIN
    }

    private fun esc(s: String) = s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")

    private fun f(v: Double) = String.format(Locale.US, "%.2f", v)

    private fun color(c: Triple<Double, Double, Double>) = "${f(c.first)} ${f(c.second)} ${f(c.third)}"

    private fun drawText(x: Double, baseline: Double, s: String, size: Double, bold: Boolean = false,
                         c: Triple<Double, Double, Double> = BLACK) {
        out.append("BT /").append(if (bold) "F2" else "F1").append(' ').append(f(size)).append(" Tf ")
            .append(color(c)).append(" rg ").append(f(x)).append(' ').append(f(baseline)).append(" Td (")
            .append(esc(clean(s))).append(") Tj ET\n")
    }

    private fun fillRect(x: Double, yBottom: Double, w: Double, h: Double, c: Triple<Double, Double, Double>) {
        out.append(color(c)).append(" rg ").append(f(x)).append(' ').append(f(yBottom)).append(' ')
            .append(f(w)).append(' ').append(f(h)).append(" re f\n")
    }

    private fun hLine(x1: Double, x2: Double, yy: Double, c: Triple<Double, Double, Double> = Triple(0.8, 0.82, 0.86)) {
        out.append(color(c)).append(" RG 0.6 w ").append(f(x1)).append(' ').append(f(yy)).append(" m ")
            .append(f(x2)).append(' ').append(f(yy)).append(" l S\n")
    }

    private fun ensure(space: Double) {
        if (y - space < BOTTOM) newPage()
    }

    /** Cuts a text into lines that fit into maxWidth. A new line in the text is kept. */
    private fun wrap(text: String, size: Double, maxWidth: Double): List<String> {
        val lines = mutableListOf<String>()
        for (paragraph in clean(text).replace("\r", "").split("\n")) {
            if (paragraph.isBlank()) { lines.add(""); continue }
            var line = ""
            for (word in paragraph.split(" ")) {
                var w = word
                // a single word longer than the line is cut into pieces
                while (textWidth(w, size) > maxWidth) {
                    var cut = w.length
                    while (cut > 1 && textWidth(w.substring(0, cut), size) > maxWidth) cut--
                    if (line.isNotEmpty()) { lines.add(line); line = "" }
                    lines.add(w.substring(0, cut))
                    w = w.substring(cut)
                }
                val candidate = if (line.isEmpty()) w else "$line $w"
                if (textWidth(candidate, size) <= maxWidth) {
                    line = candidate
                } else {
                    lines.add(line)
                    line = w
                }
            }
            lines.add(line)
        }
        return lines
    }

    // ------------------------------------------------------------------ building blocks
    /** Blue bar at the top of the first page. */
    fun banner(left: String, right: String) {
        fillRect(0.0, PAGE_H - 62, PAGE_W, 62.0, NAVY)
        drawText(MARGIN, PAGE_H - 37, left, 20.0, bold = true, c = Triple(1.0, 1.0, 1.0))
        val w = textWidth(right, 11.0)
        drawText(PAGE_W - MARGIN - w, PAGE_H - 36, right, 11.0, c = Triple(1.0, 1.0, 1.0))
        y = PAGE_H - 62 - 30
    }

    fun bigTitle(text: String) {
        for (line in wrap(text, 18.0, CONTENT_W)) {
            ensure(26.0)
            drawText(MARGIN, y, line, 18.0, bold = true, c = NAVY)
            y -= 24
        }
        y -= 2
    }

    fun keyValue(label: String, value: String) {
        val lines = wrap(value, 10.5, CONTENT_W - 90)
        ensure(15.0 * lines.size)
        drawText(MARGIN, y, label, 10.5, bold = true, c = GREY)
        for (line in lines) {
            drawText(MARGIN + 90, y, line, 10.5)
            y -= 15
        }
    }

    fun heading(text: String) {
        ensure(48.0)
        y -= 12
        drawText(MARGIN, y, text, 12.5, bold = true, c = NAVY)
        y -= 5
        hLine(MARGIN, PAGE_W - MARGIN, y)
        y -= 16
    }

    fun paragraph(text: String, size: Double = 10.5) {
        val leading = size * 1.45
        for (line in wrap(text, size, CONTENT_W)) {
            ensure(leading)
            if (line.isNotEmpty()) drawText(MARGIN, y, line, size)
            y -= leading
        }
    }

    /**
     * A table. columns = (title, width). The widths should add up to about 495.
     * redRows = row numbers whose LAST column is written in red (used for "overdue").
     */
    fun table(columns: List<Pair<String, Double>>, rows: List<List<String>>, redRows: Set<Int> = emptySet()) {
        val size = 9.5
        val leading = 12.5

        fun header() {
            ensure(24.0)
            fillRect(MARGIN, y - 18, CONTENT_W, 22.0, Triple(0.9, 0.93, 0.97))
            var x = MARGIN
            for ((title, width) in columns) {
                drawText(x + 5, y - 11, title, 9.5, bold = true, c = NAVY)
                x += width
            }
            y -= 24
        }

        header()
        for ((index, row) in rows.withIndex()) {
            val cells = row.mapIndexed { i, text -> wrap(text, size, columns[i].second - 10) }
            val lineCount = cells.maxOf { it.size }.coerceAtLeast(1)
            val height = lineCount * leading + 8
            if (y - height < BOTTOM) {
                newPage()
                header()
            }
            var x = MARGIN
            for ((i, lines) in cells.withIndex()) {
                val red = index in redRows && i == columns.size - 1
                for ((li, line) in lines.withIndex()) {
                    drawText(x + 5, y - 11 - li * leading, line, size, bold = red, c = if (red) RED else BLACK)
                }
                x += columns[i].second
            }
            y -= height
            hLine(MARGIN, PAGE_W - MARGIN, y + 2)
        }
        y -= 6
    }

    // ------------------------------------------------------------------ build the file
    fun finish(footerText: String): ByteArray {
        val total = pages.size
        for ((i, page) in pages.withIndex()) {
            out = page
            hLine(MARGIN, PAGE_W - MARGIN, 44.0)
            drawText(MARGIN, 30.0, footerText, 8.5, c = GREY)
            val label = "Page ${i + 1} of $total"
            drawText(PAGE_W - MARGIN - textWidth(label, 8.5), 30.0, label, 8.5, c = GREY)
        }

        val bytes = ByteArrayOutputStream()
        val offsets = mutableListOf<Int>()
        fun write(s: String) = bytes.write(s.toByteArray(Charsets.ISO_8859_1))
        fun obj(id: Int, body: String) {
            while (offsets.size < id) offsets.add(0)
            offsets[id - 1] = bytes.size()
            write("$id 0 obj\n$body\nendobj\n")
        }

        write("%PDF-1.4\n")
        val firstPageId = 6
        val kids = pages.indices.joinToString(" ") { "${firstPageId + it * 2} 0 R" }
        obj(1, "<< /Type /Catalog /Pages 2 0 R >>")
        obj(2, "<< /Type /Pages /Kids [$kids] /Count $total >>")
        obj(3, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>")
        obj(4, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>")
        val asciiTitle = docTitle.map { if (it.code in 32..126) it else ' ' }.joinToString("")
        obj(5, "<< /Title (${esc(asciiTitle)}) /Producer (MinuteKeeper) >>")
        for ((i, page) in pages.withIndex()) {
            val pageId = firstPageId + i * 2
            val contentId = pageId + 1
            obj(pageId, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] " +
                    "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents $contentId 0 R >>")
            val content = page.toString()
            obj(contentId, "<< /Length ${content.length} >>\nstream\n$content\nendstream")
        }

        val xrefAt = bytes.size()
        val count = offsets.size + 1
        write("xref\n0 $count\n0000000000 65535 f \n")
        for (offset in offsets) write(String.format("%010d 00000 n \n", offset))
        write("trailer\n<< /Size $count /Root 1 0 R /Info 5 0 R >>\nstartxref\n$xrefAt\n%%EOF\n")
        return bytes.toByteArray()
    }
}
