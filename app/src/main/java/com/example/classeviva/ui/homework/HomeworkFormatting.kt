package com.example.classeviva.ui.homework

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.classeviva.data.Homework
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

data class SubjectTone(
    val container: Color,
    val content: Color
)

private val shortDateFormatter = DateTimeFormatter.ofPattern("EEE d MMM · HH:mm", Locale.ITALIAN)
private val todayFormatter = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.ITALIAN)
private val dayFormatter = DateTimeFormatter.ofPattern("d", Locale.ITALIAN)
private val monthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.ITALIAN)

fun Homework.zonedBegin(): ZonedDateTime? = runCatching {
    OffsetDateTime.parse(evtDatetimeBegin).atZoneSameInstant(ZoneId.systemDefault())
}.getOrNull()

fun formatHomeworkDate(iso: String): String {
    val parsed = runCatching {
        OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault())
    }.getOrNull() ?: return iso

    return parsed.format(shortDateFormatter)
        .replaceFirstChar { it.uppercase(Locale.ITALIAN) }
}

fun formatTodayHeader(now: LocalDate = LocalDate.now()): String =
    now.format(todayFormatter).replaceFirstChar { it.uppercase(Locale.ITALIAN) }

fun formatDayNumber(iso: String): String = runCatching {
    OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).format(dayFormatter)
}.getOrDefault("–")

fun formatShortMonth(iso: String): String = runCatching {
    OffsetDateTime.parse(iso)
        .atZoneSameInstant(ZoneId.systemDefault())
        .format(monthFormatter)
        .uppercase(Locale.ITALIAN)
}.getOrDefault("")

/**
 * Returns a human friendly status for a homework deadline, or null when it is
 * far enough away that a chip would only add noise.
 */
fun homeworkStatus(iso: String, now: LocalDate = LocalDate.now()): String? {
    val date = runCatching {
        OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
    }.getOrNull() ?: return null

    val days = ChronoUnit.DAYS.between(now, date)
    return when {
        days < 0 -> "Scaduto"
        days == 0L -> "Oggi"
        days == 1L -> "Domani"
        days in 2..7 -> "Tra $days giorni"
        else -> null
    }
}

fun nextHomeworkDate(tasks: List<Homework>, now: LocalDate = LocalDate.now()): LocalDate? =
    tasks.mapNotNull { it.zonedBegin()?.toLocalDate() }
        .filter { !it.isBefore(now) }
        .minOrNull()

@Composable
fun subjectTone(subject: String?): SubjectTone {
    val scheme = MaterialTheme.colorScheme
    val tones = listOf(
        SubjectTone(scheme.primaryContainer, scheme.onPrimaryContainer),
        SubjectTone(scheme.secondaryContainer, scheme.onSecondaryContainer),
        SubjectTone(scheme.tertiaryContainer, scheme.onTertiaryContainer),
        SubjectTone(scheme.surfaceContainerHighest, scheme.onSurface)
    )

    val index = Math.floorMod(subject?.hashCode() ?: 0, tones.size)
    return tones[index]
}
