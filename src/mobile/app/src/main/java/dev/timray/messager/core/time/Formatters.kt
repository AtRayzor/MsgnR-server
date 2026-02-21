package dev.timray.messager.core.time

import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char

val dateFormatter = LocalDate.Format {
    monthNumber(padding = Padding.ZERO)
    char('/')
    day(padding = Padding.ZERO)
    char('/')
    year()
}
