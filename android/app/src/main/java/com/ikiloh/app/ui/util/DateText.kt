package com.ikiloh.app.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Mengubah teks tanggal dari server menjadi "9 Des 2026" atau "9 Des 2026, 09:42" (WIB). */
object DateText {
    private val wib = TimeZone.getTimeZone("Asia/Jakarta")
    private val id = Locale("id", "ID")

    private fun parse(raw: String?): Date? {
        if (raw.isNullOrBlank()) return null
        return try {
            val clean = raw.trim()
            val isUtc = clean.endsWith("Z")
            var base = clean.removeSuffix("Z").replace(' ', 'T').substringBefore('.')
            if (base.length == 10) base += "T00:00:00"          // tanggal tanpa jam
            val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            f.timeZone = if (isUtc) TimeZone.getTimeZone("UTC") else wib
            f.parse(base)
        } catch (e: Exception) {
            null
        }
    }

    private fun fmt(raw: String?, pattern: String): String {
        val d = parse(raw) ?: return raw.orEmpty()
        return SimpleDateFormat(pattern, id).apply { timeZone = wib }.format(d)
    }

    fun date(raw: String?) = fmt(raw, "d MMM yyyy")
    fun dateTime(raw: String?) = fmt(raw, "d MMM yyyy, HH:mm")
    fun time(raw: String?) = fmt(raw, "HH:mm")

    /** "Sen", "Sel", "Rab", ... */
    fun dayShort(raw: String?) = fmt(raw, "EEE")
    /** "9 Des" */
    fun dayMonth(raw: String?) = fmt(raw, "d MMM")

    /** "Sabtu, 12 Desember 2026" */
    fun todayLong(): String =
        SimpleDateFormat("EEEE, d MMMM yyyy", id).apply { timeZone = wib }.format(Date())
}