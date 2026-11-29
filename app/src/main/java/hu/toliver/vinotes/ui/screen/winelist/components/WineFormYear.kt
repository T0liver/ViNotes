package hu.toliver.vinotes.ui.screen.winelist.components

import hu.toliver.vinotes.domain.WineYears

fun filterWineYearInput(input: String): String = input.filter(Char::isDigit)

fun isWineFormYearInRange(yearText: String): Boolean {
    val year = yearText.toIntOrNull() ?: return false
    return WineYears.isValid(year)
}