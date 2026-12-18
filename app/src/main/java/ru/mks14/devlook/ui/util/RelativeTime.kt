package ru.mks14.devlook.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import ru.mks14.devlook.R
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private const val MINUTES_IN_DAY = 60L * 24

@OptIn(ExperimentalTime::class)
@Composable
fun relativeTime(
    instant: Instant,
    now: Instant = Clock.System.now()
): String {
    val minutes = (now - instant).inWholeMinutes
    return when {
        minutes < 1L -> stringResource(R.string.relative_just_now)
        minutes < 60L -> pluralStringResource(
            R.plurals.relative_minutes,
            minutes.toInt(),
            minutes
        )

        minutes < MINUTES_IN_DAY -> {
            val hours = minutes / 60
            pluralStringResource(R.plurals.relative_hours, hours.toInt(), hours)
        }

        minutes < MINUTES_IN_DAY * 30 -> {
            val days = minutes / MINUTES_IN_DAY
            pluralStringResource(R.plurals.relative_days, days.toInt(), days)
        }

        minutes < MINUTES_IN_DAY * 365 -> {
            val months = minutes / (MINUTES_IN_DAY * 30)
            pluralStringResource(R.plurals.relative_months, months.toInt(), months)
        }

        else -> {
            val years = minutes / (MINUTES_IN_DAY * 365)
            pluralStringResource(R.plurals.relative_years, years.toInt(), years)
        }
    }
}