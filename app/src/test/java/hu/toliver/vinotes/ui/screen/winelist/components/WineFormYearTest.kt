package hu.toliver.vinotes.ui.screen.winelist.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WineFormYearTest {

    @Test
    fun filterWineYearInput_stripsNonDigits() {
        assertEquals("2020", filterWineYearInput("2020"))
        assertEquals("1", filterWineYearInput("-1"))
        assertEquals("1800", filterWineYearInput("18ab00"))
        assertEquals("", filterWineYearInput("abc"))
    }

    @Test
    fun isWineFormYearInRange_acceptsValidVintage() {
        assertTrue(isWineFormYearInRange("2020"))
    }

    @Test
    fun isWineFormYearInRange_rejectsOutOfRange() {
        assertFalse(isWineFormYearInRange("1800"))
        assertFalse(isWineFormYearInRange("1"))
    }

    @Test
    fun isWineFormYearInRange_rejectsNonNumeric() {
        assertFalse(isWineFormYearInRange(""))
        assertFalse(isWineFormYearInRange("abc"))
    }
}