package com.vivekdankh.vedic.data

data class BirthDetails(
    val name: String = "",
    val date: String = "1995-08-15",
    val time: String = "10:30",
    val latitude: String = "28.6139",
    val longitude: String = "77.2090",
    val place: String = "New Delhi"
)

data class KundliResult(
    val lagna: String,
    val moonSign: String,
    val sunSign: String,
    val nakshatra: String,
    val tithi: String,
    val yoga: String,
    val karana: String,
    val houses: List<HouseResult>
)

data class HouseResult(
    val number: Int,
    val sign: String,
    val planets: List<String>
)

data class MilanResult(
    val total: Int,
    val category: String,
    val koots: List<KootScore>
)

data class KootScore(
    val name: String,
    val score: Int,
    val maximum: Int
)

data class PanchangResult(
    val date: String,
    val tithi: String,
    val nakshatra: String,
    val sunrise: String,
    val sunset: String,
    val yoga: String,
    val karana: String
)
