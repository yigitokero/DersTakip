package com.yigitokero.derstakip.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val turkish = Locale.forLanguageTag("tr-TR")
private val fullDateFormatter = DateTimeFormatter.ofPattern("d MMMM EEEE", turkish)
private val monthDayFormatter = DateTimeFormatter.ofPattern("d MMMM", turkish)
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", turkish)
private val weekdayFormatter = DateTimeFormatter.ofPattern("EEE", turkish)

fun LocalDate.fullDateText(): String = format(fullDateFormatter)

fun LocalDate.monthDayText(): String = format(monthDayFormatter)

fun LocalDate.shortDateText(): String = format(shortDateFormatter)

fun LocalDate.weekdayText(): String = format(weekdayFormatter)

fun LocalDate.dueText(today: LocalDate): String {
    val days = ChronoUnit.DAYS.between(today, this)
    return when {
        days < 0 -> "${-days} gün gecikti"
        days == 0L -> "Bugün"
        days == 1L -> "Yarın"
        else -> "$days gün kaldı"
    }
}

fun LocalDate.isOverdue(today: LocalDate): Boolean = isBefore(today)

fun Int.durationText(): String {
    if (this < 60) return "$this dk"
    val hours = this / 60
    val minutes = this % 60
    return if (minutes == 0) "$hours sa" else "$hours sa $minutes dk"
}

fun greetingText(time: LocalTime = LocalTime.now()): String = when (time.hour) {
    in 5..11 -> "Günaydın"
    in 12..17 -> "İyi günler"
    else -> "İyi akşamlar"
}

fun timeText(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)

fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
