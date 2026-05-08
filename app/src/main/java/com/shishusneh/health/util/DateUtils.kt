package com.shishusneh.health.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

fun formatDate(millis: Long): String = dateFormat.format(Date(millis))

fun monthsBetween(start: Long, end: Long): Int {
    val diff = max(0, end - start)
    return (diff / (1000L * 60 * 60 * 24 * 30)).toInt()
}
