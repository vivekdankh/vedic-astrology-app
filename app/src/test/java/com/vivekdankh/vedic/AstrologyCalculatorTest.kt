package com.vivekdankh.vedic

import com.vivekdankh.vedic.data.BirthDetails
import com.vivekdankh.vedic.domain.AstrologyCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AstrologyCalculatorTest {
    @Test
    fun kundliProducesAllTwelveHouses() {
        val result = AstrologyCalculator.calculateKundli(
            BirthDetails(date = "1995-08-15", time = "10:30")
        )

        assertEquals(12, result.houses.size)
        assertTrue(result.lagna.isNotBlank())
        assertTrue(result.nakshatra.isNotBlank())
    }

    @Test
    fun milanDoesNotExceedThirtySixPoints() {
        val result = AstrologyCalculator.calculateMilan("Priya", "Aarav")

        assertTrue(result.total in 0..36)
        assertEquals(8, result.koots.size)
    }

    @Test
    fun panchangProducesReadableValues() {
        val result = AstrologyCalculator.calculatePanchang(LocalDate.of(2026, 1, 26), 28.6139, 77.2090)

        assertTrue(result.tithi.isNotBlank())
        assertTrue(result.nakshatra.isNotBlank())
        assertTrue(result.sunrise.matches(Regex("\\d{2}:\\d{2}")))
        assertTrue(result.sunset.matches(Regex("\\d{2}:\\d{2}")))
    }
}
