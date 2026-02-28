package dev.timray.messager.utils

import kotlinx.datetime.LocalDate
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

val displayDateFormater = LocalDate.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(padding = Padding.NONE)
    char(',')
    char(' ')
    year()
}