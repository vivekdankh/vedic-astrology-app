package com.vivekdankh.vedic.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vivekdankh.vedic.data.BirthDetails
import com.vivekdankh.vedic.data.HouseResult
import java.time.LocalDate

private data class Destination(val label: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VedicApp(viewModel: VedicViewModel = viewModel()) {
    val destinations = listOf(
        Destination("Home", Icons.Filled.Home),
        Destination("Kundli", Icons.Filled.Person),
        Destination("Milan", Icons.Filled.Favorite),
        Destination("Panchang", Icons.Filled.CalendarMonth),
        Destination("Rashifal", Icons.Filled.WbSunny)
    )
    var selected by remember { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text("Vedic Astrology") },
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            NavigationBar {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selected) {
                0 -> HomeScreen(viewModel) { selected = it }
                1 -> KundliScreen(viewModel)
                2 -> MilanScreen(viewModel)
                3 -> PanchangScreen(viewModel)
                4 -> RashifalScreen(viewModel)
            }
        }
    }
}

@Composable
private fun HomeScreen(viewModel: VedicViewModel, openScreen: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Namaste, ${viewModel.birthDetails.name.ifBlank { "Stargazer" }}",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Today's cosmic energy", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("A fresh start favours learning and careful plans.")
                    }
                }
            }
        }
        item {
            Text("Explore", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        }
        item {
            val cards = listOf(
                Triple("Janam Kundli", "Birth chart", 1),
                Triple("Kundli Milan", "Compatibility", 2),
                Triple("Panchang", "Today's muhurta", 3)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(cards) { card ->
                    Card(
                        modifier = Modifier
                            .width(170.dp)
                            .height(130.dp),
                        onClick = { openScreen(card.third) }
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                            Text(card.first, fontWeight = FontWeight.Bold)
                            Text(card.second)
                        }
                    }
                }
            }
        }
        item {
            SectionCard("Current placement") {
                InfoRow("Moon sign", viewModel.kundli.moonSign)
                InfoRow("Sun sign", viewModel.kundli.sunSign)
                InfoRow("Nakshatra", viewModel.kundli.nakshatra)
            }
        }
    }
}

@Composable
private fun KundliScreen(viewModel: VedicViewModel) {
    var details by remember { mutableStateOf(viewModel.birthDetails) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard("Birth details") {
                OutlinedTextField(
                    value = details.name,
                    onValueChange = { details = details.copy(name = it) },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = details.date,
                    onValueChange = { details = details.copy(date = it) },
                    label = { Text("Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = details.time,
                    onValueChange = { details = details.copy(time = it) },
                    label = { Text("Time (24-hour)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = details.latitude,
                        onValueChange = { details = details.copy(latitude = it) },
                        label = { Text("Latitude") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = details.longitude,
                        onValueChange = { details = details.copy(longitude = it) },
                        label = { Text("Longitude") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.generateKundli(details) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Generate Kundli")
                }
            }
        }
        item {
            SectionCard("Chart summary") {
                InfoRow("Lagna", viewModel.kundli.lagna)
                InfoRow("Moon sign", viewModel.kundli.moonSign)
                InfoRow("Sun sign", viewModel.kundli.sunSign)
                InfoRow("Nakshatra", viewModel.kundli.nakshatra)
                InfoRow("Tithi", viewModel.kundli.tithi)
            }
        }
        item {
            SectionCard("North Indian chart") {
                ChartGrid(viewModel.kundli.houses)
            }
        }
        item {
            SectionCard("Houses") {
                viewModel.kundli.houses.forEach { house ->
                    InfoRow("${house.number}. ${house.sign}", house.planets.joinToString().ifBlank { "—" })
                }
            }
        }
    }
}

@Composable
private fun ChartGrid(houses: List<HouseResult>) {
    val primary = androidx.compose.material3.MaterialTheme.colorScheme.primary
    val onSurface = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(260.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val line = 2.dp.toPx()
                drawLine(primary, Offset(0f, 0f), Offset(w, h), line)
                drawLine(primary, Offset(w, 0f), Offset(0f, h), line)
                drawLine(primary, Offset(w / 2, 0f), Offset(w / 2, h), line)
                drawLine(primary, Offset(0f, h / 2), Offset(w, h / 2), line)
                drawLine(primary, Offset(w / 4, 0f), Offset(w * 3 / 4, h), line)
                drawLine(primary, Offset(w * 3 / 4, 0f), Offset(w / 4, h), line)
            }
            if (houses.size >= 12) {
                val labels = listOf(
                    houses[11], houses[0], houses[1],
                    houses[10], houses[2],
                    houses[9], houses[3],
                    houses[8], houses[7], houses[6], houses[5], houses[4]
                )
                val positions = listOf(
                    Offset(0.44f, 0.02f), Offset(0.69f, 0.02f), Offset(0.82f, 0.14f),
                    Offset(0.82f, 0.44f), Offset(0.82f, 0.69f),
                    Offset(0.69f, 0.82f), Offset(0.44f, 0.82f),
                    Offset(0.14f, 0.82f), Offset(0.02f, 0.69f),
                    Offset(0.02f, 0.44f), Offset(0.02f, 0.14f),
                    Offset(0.14f, 0.02f)
                )
                Box(modifier = Modifier.fillMaxSize()) {
                    labels.forEachIndexed { index, house ->
                        val pos = positions[index]
                        Text(
                            text = "${house.number}\n${house.sign.take(3)}",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(when (index) {
                                    1, 2, 3, 4 -> Alignment.TopCenter
                                    7, 8, 9, 10 -> Alignment.BottomCenter
                                    else -> Alignment.Center
                                })
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MilanScreen(viewModel: VedicViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard("Kundli Milan") {
                OutlinedTextField(
                    value = viewModel.brideName,
                    onValueChange = viewModel::updateBrideName,
                    label = { Text("Bride name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = viewModel.groomName,
                    onValueChange = viewModel::updateGroomName,
                    label = { Text("Groom name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = viewModel::calculateMilan,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Calculate Milan")
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "${viewModel.milan.total}/36",
                        style = androidx.compose.material3.MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(viewModel.milan.category)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { viewModel.milan.total / 36f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            SectionCard("Ashtakoot details") {
                viewModel.milan.koots.forEach { koot ->
                    InfoRow(koot.name, "${koot.score}/${koot.maximum}")
                }
            }
        }
    }
}

@Composable
private fun PanchangScreen(viewModel: VedicViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard("Today") {
                Text(viewModel.panchang.date, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.updatePanchang(LocalDate.now(), 28.6139, 77.2090)
                    }
                ) {
                    Text("Refresh New Delhi")
                }
            }
        }
        item {
            SectionCard("Panchang") {
                InfoRow("Tithi", viewModel.panchang.tithi)
                InfoRow("Nakshatra", viewModel.panchang.nakshatra)
                InfoRow("Yoga", viewModel.panchang.yoga)
                InfoRow("Karana", viewModel.panchang.karana)
                InfoRow("Sunrise", viewModel.panchang.sunrise)
                InfoRow("Sunset", viewModel.panchang.sunset)
            }
        }
    }
}

@Composable
private fun RashifalScreen(viewModel: VedicViewModel) {
    val signs = listOf(
        "Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya",
        "Tula", "Vrischika", "Dhanu", "Makara", "Kumbha", "Meena"
    )
    var selectedSign by remember { mutableIntStateOf(0) }
    val forecast = listOf(
        "Take initiative, but avoid impulsive decisions.",
        "A steady approach brings progress in money matters.",
        "Communication and planning open new opportunities.",
        "Focus on family, wellbeing and emotional balance.",
        "Creative work gets appreciation; lead with confidence.",
        "Organise your routines and finish pending tasks.",
        "Be diplomatic and give important relationships attention.",
        "Research deeply before making a commitment.",
        "Learning and travel can expand your perspective.",
        "Career discipline creates visible results.",
        "Friends and teamwork support your next step.",
        "Rest, reflection and compassion help you recover."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Choose your sign", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(signs.indices.toList()) { index ->
                    AssistChip(
                        onClick = { selectedSign = index },
                        label = { Text(signs[index]) },
                        colors = if (selectedSign == index) {
                            AssistChipDefaults.assistChipColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                            )
                        } else {
                            AssistChipDefaults.assistChipColors()
                        }
                    )
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(
                                    androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                signs[selectedSign].first().toString(),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "${signs[selectedSign]} Rashifal",
                                style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                            )
                            Text("Today's guidance")
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(forecast[selectedSign])
                }
            }
        }
        item {
            SectionCard("Useful areas") {
                InfoRow("Love", "Give attention to honest communication")
                InfoRow("Career", "Prioritise one important task")
                InfoRow("Health", "Keep a regular routine")
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
