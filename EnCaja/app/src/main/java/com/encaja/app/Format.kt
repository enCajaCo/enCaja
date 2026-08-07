package com.encaja.app

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val AR: Locale = Locale.forLanguageTag("es-AR")

fun money(value: Double): String =
    NumberFormat.getCurrencyInstance(AR).format(value)

fun moneySigned(value: Double): String =
    (if (value > 0) "+" else "") + money(value)

fun dateTime(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", AR).format(Date(millis))

fun time(millis: Long): String =
    SimpleDateFormat("HH:mm", AR).format(Date(millis))

fun day(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", AR).format(Date(millis))

fun startOfToday(): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun daysAgo(days: Int): Long = startOfToday() - days * 24L * 60L * 60L * 1000L
