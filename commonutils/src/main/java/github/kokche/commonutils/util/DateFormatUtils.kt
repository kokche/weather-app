package github.kokche.commonutils.util

import android.text.format.DateFormat
import android.text.format.DateUtils
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.time.Clock
import kotlin.time.Instant

const val MMMM_DD_PATTERN = "MMMM dd"
const val HH_MM_A_PATTERN = "hh:mm a"
const val MMMM_DD_YYYY_PATTERN = "MMMM dd, yyyy"

fun LocalDate.getRelativeDateFromNow(
    locale: Locale = Locale.getDefault(),
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): String {
    val currentDate = Clock.System.now().toLocalDateTime(timeZone)

    val localInstant = atStartOfDayIn(timeZone)
    val relativeTimeString = DateUtils.getRelativeTimeSpanString(
        localInstant.toEpochMilliseconds(),
        System.currentTimeMillis(),
        DateUtils.DAY_IN_MILLIS,
        DateUtils.FORMAT_ABBREV_ALL
    ).toString()
    return when {
        currentDate.date.minus(1, DateTimeUnit.DAY) <= this -> relativeTimeString
        currentDate.date.year == this.year ->
            absoluteFormatDate(
                DateFormat.getBestDateTimePattern(locale, MMMM_DD_PATTERN),
            )

        else -> absoluteFormatDate(
            DateFormat.getBestDateTimePattern(locale, MMMM_DD_YYYY_PATTERN),
        )
    }
}

fun LocalDate.absoluteFormatDate(
    pattern: String,
    locale: Locale = Locale.getDefault(),
): String = atStartOfDayIn(TimeZone.currentSystemDefault()).absoluteFormatDate(pattern, locale)

fun Instant.absoluteFormatDate(
    pattern: String,
    locale: Locale = Locale.getDefault(),
): String = SimpleDateFormat(pattern, locale).format(toEpochMilliseconds())
