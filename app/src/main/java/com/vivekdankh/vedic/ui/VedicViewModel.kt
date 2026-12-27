package com.vivekdankh.vedic.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.vivekdankh.vedic.data.BirthDetails
import com.vivekdankh.vedic.data.KundliResult
import com.vivekdankh.vedic.data.MilanResult
import com.vivekdankh.vedic.data.PanchangResult
import com.vivekdankh.vedic.domain.AstrologyCalculator
import java.time.LocalDate

class VedicViewModel : ViewModel() {
    var birthDetails by mutableStateOf(BirthDetails())
        private set

    var kundli by mutableStateOf(AstrologyCalculator.calculateKundli(BirthDetails()))
        private set

    var milan by mutableStateOf(AstrologyCalculator.calculateMilan("Priya", "Aarav"))
        private set

    var panchang by mutableStateOf(
        AstrologyCalculator.calculatePanchang(LocalDate.now(), 28.6139, 77.2090)
    )
        private set

    var brideName by mutableStateOf("Priya")
        private set

    var groomName by mutableStateOf("Aarav")
        private set

    fun updateBirthDetails(details: BirthDetails) {
        birthDetails = details
    }

    fun generateKundli(details: BirthDetails) {
        birthDetails = details
        kundli = AstrologyCalculator.calculateKundli(details)
    }

    fun updateBrideName(value: String) {
        brideName = value
    }

    fun updateGroomName(value: String) {
        groomName = value
    }

    fun calculateMilan() {
        milan = AstrologyCalculator.calculateMilan(brideName, groomName)
    }

    fun updatePanchang(date: LocalDate, latitude: Double, longitude: Double) {
        panchang = AstrologyCalculator.calculatePanchang(date, latitude, longitude)
    }
}
