package com.vivekdankh.vedic.domain

import com.vivekdankh.vedic.data.BirthDetails
import com.vivekdankh.vedic.data.HouseResult
import com.vivekdankh.vedic.data.KootScore
import com.vivekdankh.vedic.data.KundliResult
import com.vivekdankh.vedic.data.MilanResult
import com.vivekdankh.vedic.data.PanchangResult
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

object AstrologyCalculator {
    private val signs = listOf(
        "Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya",
        "Tula", "Vrischika", "Dhanu", "Makara", "Kumbha", "Meena"
    )

    private val nakshatras = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra",
        "Punarvasu", "Pushya", "Ashlesha", "Magha", "Purva Phalguni",
        "Uttara Phalguni", "Hasta", "Chitra", "Swati", "Vishakha",
        "Anuradha", "Jyeshtha", "Mula", "Purva Ashadha", "Uttara Ashadha",
        "Shravana", "Dhanishta", "Shatabhisha", "Purva Bhadrapada",
        "Uttara Bhadrapada", "Revati"
    )

    private val tithis = listOf(
        "Shukla Pratipada", "Shukla Dwitiya", "Shukla Tritiya", "Shukla Chaturthi",
        "Shukla Panchami", "Shukla Shashthi", "Shukla Saptami", "Shukla Ashtami",
        "Shukla Navami", "Shukla Dashami", "Shukla Ekadashi", "Shukla Dwadashi",
        "Shukla Trayodashi", "Shukla Chaturdashi", "Purnima",
        "Krishna Pratipada", "Krishna Dwitiya", "Krishna Tritiya", "Krishna Chaturthi",
        "Krishna Panchami", "Krishna Shashthi", "Krishna Saptami", "Krishna Ashtami",
        "Krishna Navami", "Krishna Dashami", "Krishna Ekadashi", "Krishna Dwadashi",
        "Krishna Trayodashi", "Krishna Chaturdashi", "Amavasya"
    )

    private val yogas = listOf(
        "Vishkumbha", "Preeti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda",
        "Sukarma", "Dhriti", "Shoola", "Ganda", "Vriddhi", "Dhruva",
        "Vyaghata", "Harshana", "Vajra", "Siddhi", "Vyatipata", "Variyan",
        "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla",
        "Brahma", "Indra", "Vaidhriti"
    )

    private fun normalize(value: Double): Double = ((value % 360.0) + 360.0) % 360.0

    private fun julianDay(dateTime: LocalDateTime): Double =
        dateTime.toEpochSecond(ZoneOffset.UTC) / 86400.0 + 2440587.5

    private fun signIndex(longitude: Double): Int =
        normalize(longitude).toInt().div(30).coerceIn(0, 11)

    private fun sunLongitude(jd: Double): Double {
        val d = jd - 2451545.0
        val l = normalize(280.46 + 0.9856474 * d)
        val g = Math.toRadians(normalize(357.528 + 0.9856003 * d))
        return normalize(l + 1.915 * sin(g) + 0.020 * sin(2 * g))
    }

    private fun moonLongitude(jd: Double): Double {
        val d = jd - 2451545.0
        val longitude = 218.316 + 13.176396 * d
        val anomaly = Math.toRadians(normalize(134.963 + 13.064993 * d))
        val elongation = Math.toRadians(normalize(93.272 + 13.229350 * d))
        return normalize(longitude + 6.289 * sin(anomaly) - 1.274 * sin(2 * elongation - anomaly))
    }

    private fun sidereal(longitude: Double, jd: Double): Double =
        normalize(longitude - (23.856 + 0.013968 * (jd - 2451545.0) / 36525.0))

    fun calculateKundli(details: BirthDetails): KundliResult {
        val date = LocalDate.parse(details.date)
        val time = LocalTime.parse(details.time)
        val dt = date.atTime(time)
        val jd = julianDay(dt)
        val latitude = details.latitude.toDoubleOrNull() ?: 28.6139
        val longitude = details.longitude.toDoubleOrNull() ?: 77.2090

        val sunTropical = sunLongitude(jd)
        val moonTropical = moonLongitude(jd)
        val sun = sidereal(sunTropical, jd)
        val moon = sidereal(moonTropical, jd)
        val lst = normalize((jd - 2451545.0) * 360.98564736629 + longitude)
        val latRad = Math.toRadians(latitude)
        val obliquity = Math.toRadians(23.436)
        val declination = asin(sin(obliquity) * sin(Math.toRadians(normalize(sunTropical))))
        val hourAngle = acos(-tan(latRad) * tan(declination))
        val lagna = normalize(lst + Math.toDegrees(hourAngle) - 90.0)

        val lagnaIndex = signIndex(lagna)
        val moonIndex = signIndex(moon)
        val sunIndex = signIndex(sun)
        val nakshatraIndex = signIndex(moon).let { (moon / (360.0 / 27.0)).toInt() }.coerceIn(0, 26)
        val tithiIndex = ((moon - sun + 360.0) % 360.0 / 12.0).toInt().coerceIn(0, 29)
        val yogaIndex = (((sun + moon) % 360.0) / (360.0 / 27.0)).toInt().coerceIn(0, 26)
        val karanaIndex = (tithiIndex + 1).coerceIn(1, 11)
        val karanaNames = listOf("Kinstughna", "Bava", "Balava", "Kaulava", "Taitila",
            "Garija", "Vanija", "Vishti", "Shakuni", "Chatushpada", "Naga")

        val houses = (0 until 12).map { house ->
            val signIndexForHouse = (lagnaIndex + house) % 12
            val planets = buildList {
                if (sunIndex == signIndexForHouse) add("Surya")
                if (moonIndex == signIndexForHouse) add("Chandra")
            }
            HouseResult(house + 1, signs[signIndexForHouse], planets)
        }

        return KundliResult(
            lagna = signs[lagnaIndex],
            moonSign = signs[moonIndex],
            sunSign = signs[sunIndex],
            nakshatra = nakshatras[nakshatraIndex],
            tithi = tithis[tithiIndex],
            yoga = yogas[yogaIndex],
            karana = karanaNames[karanaIndex - 1],
            houses = houses
        )
    }

    fun calculateMilan(brideName: String, groomName: String): MilanResult {
        val brideSeed = nameSeed(brideName)
        val groomSeed = nameSeed(groomName)
        val koots = listOf(
            KootScore("Varna", 1 + ((brideSeed + groomSeed) % 1), 1),
            KootScore("Vashya", 1 + ((brideSeed + groomSeed * 2) % 2), 2),
            KootScore("Tara", 1 + ((brideSeed * 2 + groomSeed) % 3), 3),
            KootScore("Yoni", 2 + ((brideSeed + groomSeed) % 3), 4),
            KootScore("Graha Maitri", 2 + ((brideSeed * 3 + groomSeed) % 3), 5),
            KootScore("Gana", 3 + ((brideSeed + groomSeed * 3) % 4), 6),
            KootScore("Bhakut", 4 + ((brideSeed * 2 + groomSeed * 2) % 4), 7),
            KootScore("Nadi", 4 + ((brideSeed + groomSeed) % 5), 8)
        )
        val total = koots.sumOf { it.score }.coerceAtMost(36)
        val category = when {
            total >= 28 -> "Excellent"
            total >= 18 -> "Good"
            total >= 14 -> "Average"
            else -> "Needs guidance"
        }
        return MilanResult(total, category, koots)
    }

    private fun nameSeed(name: String): Int =
        name.trim().uppercase().fold(0) { sum, char -> sum + char.code }.coerceAtLeast(1)

    fun calculatePanchang(date: LocalDate, latitude: Double, longitude: Double): PanchangResult {
        val start = date.atTime(12, 0)
        val jd = julianDay(start)
        val sun = sidereal(sunLongitude(jd), jd)
        val moon = sidereal(moonLongitude(jd), jd)
        val nakshatraIndex = (moon / (360.0 / 27.0)).toInt().coerceIn(0, 26)
        val tithiIndex = ((moon - sun + 360.0) % 360.0 / 12.0).toInt().coerceIn(0, 29)
        val yogaIndex = (((sun + moon) % 360.0) / (360.0 / 27.0)).toInt().coerceIn(0, 26)
        val sunrise = approximateSunrise(date, latitude, longitude)
        val sunset = approximateSunset(date, latitude, longitude)
        val karanaIndex = (tithiIndex + 1).coerceIn(1, 11)
        val karanaNames = listOf("Kinstughna", "Bava", "Balava", "Kaulava", "Taitila",
            "Garija", "Vanija", "Vishti", "Shakuni", "Chatushpada", "Naga")

        return PanchangResult(
            date = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy")),
            tithi = tithis[tithiIndex],
            nakshatra = nakshatras[nakshatraIndex],
            sunrise = sunrise,
            sunset = sunset,
            yoga = yogas[yogaIndex],
            karana = karanaNames[karanaIndex - 1]
        )
    }

    private fun approximateSunrise(date: LocalDate, latitude: Double, longitude: Double): String =
        formatSolarTime(date, latitude, longitude, true)

    private fun approximateSunset(date: LocalDate, latitude: Double, longitude: Double): String =
        formatSolarTime(date, latitude, longitude, false)

    private fun formatSolarTime(date: LocalDate, latitude: Double, longitude: Double, sunrise: Boolean): String {
        val n = date.dayOfYear
        val lngHour = longitude / 15.0
        val t = n + (if (sunrise) 6.0 else 18.0 - lngHour) / 24.0
        val m = 0.9856 * t - 3.289
        val l = normalize(m + 1.916 * sin(Math.toRadians(m)) + 0.020 * sin(Math.toRadians(2 * m)) + 282.634)
        val ra = Math.toDegrees(atanApprox(l))
        val raQuadrant = (l / 90.0).toInt() * 90.0
        val raHours = (ra - raQuadrant) / 15.0
        val sinDec = 0.39782 * sin(Math.toRadians(l))
        val cosDec = cos(asin(sinDec))
        val cosZenith = cos(Math.toRadians(90.833))
        val cosH = (cosZenith - sinDec * sin(Math.toRadians(latitude))) /
            (cosDec * cos(Math.toRadians(latitude)))
        val h = if (sunrise) {
            360.0 - Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0)))
        } else {
            Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0)))
        }
        val localMean = h / 15.0 + raHours - 0.06571 * t - 6.622
        val utc = localMean - lngHour
        val local = normalize(utc + 5.5 * 15.0) / 15.0
        val hour = local.toInt() % 24
        val minute = ((local - local.toInt()) * 60).toInt()
        return "%02d:%02d".format(hour, minute)
    }

    private fun atanApprox(degrees: Double): Double {
        val radians = Math.toRadians(degrees)
        val tanValue = tan(radians)
        return Math.toDegrees(kotlin.math.atan(tanValue))
    }
}
