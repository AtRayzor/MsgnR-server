package dev.timray.messager.utils

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

val dateFormatter = LocalDate.Format {
    monthNumber(padding = Padding.ZERO)
    char('/')
    day(padding = Padding.ZERO)
    char('/')
    year()
}

val shortDateFormater = LocalDate.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(padding = Padding.NONE)
}


val longDateFormater = LocalDate.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(padding = Padding.NONE)
    char(',')
    char(' ')
    year()
}

val displayDayMonthFormatter = LocalDate.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(padding = Padding.NONE)
}

val displayTimeFormater = LocalDateTime.Format {
    amPmHour(padding = Padding.NONE)
    char(':')
    minute()
    char(' ')
    amPmMarker(am = "AM", pm = "PM")
}