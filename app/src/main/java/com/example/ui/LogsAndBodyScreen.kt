package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BodyMeasurementEntity
import com.example.data.DailyLogEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsAndBodyScreen(
    currentLog: DailyLogEntity,
    currentMeasurement: BodyMeasurementEntity,
    allMeasurements: List<BodyMeasurementEntity>,
    viewModel: Project22ViewModel,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableStateOf("CHECKIN") } // "CHECKIN" or "MEASURE"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        // Toggle HUD Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .background(CarbonBlack, shape = RoundedCornerShape(8.dp))
                .border(0.5.dp, ElectricBlue.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { activeSubTab = "CHECKIN" },
                modifier = Modifier.weight(1f).testTag("checkin_subtab"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "CHECKIN") CardGray else Color.Transparent,
                    contentColor = if (activeSubTab == "CHECKIN") NeonCyan else LightGray
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("DAILY CHECK-IN", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            
            Button(
                onClick = { activeSubTab = "MEASURE" },
                modifier = Modifier.weight(1f).testTag("measure_subtab"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (activeSubTab == "MEASURE") CardGray else Color.Transparent,
                    contentColor = if (activeSubTab == "MEASURE") NeonCyan else LightGray
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Outlined.Architecture, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("MEASUREMENTS", style = MaterialTheme.typography.labelSmall, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (activeSubTab == "CHECKIN") {
            DailyCheckInView(log = currentLog, viewModel = viewModel)
        } else {
            MeasurementsView(measurement = currentMeasurement, history = allMeasurements, viewModel = viewModel)
        }
    }
}

@Composable
fun DailyCheckInView(
    log: DailyLogEntity,
    viewModel: Project22ViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 4.dp)
    ) {
        // Morning stats grid
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "MORNING PHY DEPLOYMENT",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Weight inputs
                        Column(modifier = Modifier.weight(1f)) {
                            Text("WEIGHT (KG)", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { viewModel.updateLog(log.copy(weight = (log.weight - 0.1).coerceAtLeast(40.0))) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CarbonBlack),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("-", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = String.format("%.1f", log.weight),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = { viewModel.updateLog(log.copy(weight = log.weight + 0.1)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CarbonBlack),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Body fat inputs
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BODY FAT %", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = { viewModel.updateLog(log.copy(bodyFat = (log.bodyFat - 0.1).coerceAtLeast(3.0))) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CarbonBlack),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("-", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = String.format("%.1f%%", log.bodyFat),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = { viewModel.updateLog(log.copy(bodyFat = log.bodyFat + 0.1)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CarbonBlack),
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Biological Health (Sleep & Resting HR)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "VITAL COGNITION SYSTEMS",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Sleep hour row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("SLEEP REST", color = Color.White, style = MaterialTheme.typography.titleLarge, fontSize = 14.sp)
                            Text("Target: 7.5 hrs", color = LightGray, style = MaterialTheme.typography.bodyMedium, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateLog(log.copy(sleepHours = (log.sleepHours - 0.5).coerceAtLeast(0.0))) }) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, tint = NeonCyan)
                            }
                            Text("${log.sleepHours}h", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(44.dp), textAlign = TextAlign.Center)
                            IconButton(onClick = { viewModel.updateLog(log.copy(sleepHours = log.sleepHours + 0.5)) }) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = NeonCyan)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = CarbonBlack)
                    Spacer(modifier = Modifier.height(10.dp))

                    // Resting Heart rate
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("RESTING HEART RATE", color = Color.White, style = MaterialTheme.typography.titleLarge, fontSize = 14.sp)
                            Text("Cardiovascular baseline", color = LightGray, style = MaterialTheme.typography.bodyMedium, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${log.restingHeartRate} BPM", color = NeonCyan, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(8.dp))
                            Slider(
                                value = log.restingHeartRate.toFloat(),
                                onValueChange = { viewModel.updateLog(log.copy(restingHeartRate = it.toInt())) },
                                valueRange = 40f..100f,
                                modifier = Modifier.width(120.dp),
                                colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = ElectricBlue)
                            )
                        }
                    }
                }
            }
        }

        // Mood & Energy HUD selectors
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "NERVOUS SYSTEM READOUT",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Energy selection
                    Text("ENERGY CHARGE LEVEL", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (level in 1..5) {
                            val isSelected = log.energyLevel == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .background(
                                        if (isSelected) ElectricBlue else CarbonBlack,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .border(0.5.dp, if (isSelected) NeonCyan else LightGray.copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp))
                                    .clickable { viewModel.updateLog(log.copy(energyLevel = level)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "⚡".repeat(level),
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color.White else LightGray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Mood selection
                    Text("PSYCHOLOGICAL COGNITION", color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    val moods = listOf("Fired Up", "Focused", "Motivated", "Neutral", "Tired")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        moods.forEach { mood ->
                            val isSelected = log.mood == mood
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .background(
                                        if (isSelected) NeonCyan else CarbonBlack,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .border(0.5.dp, if (isSelected) Color.White else LightGray.copy(alpha = 0.1f), shape = RoundedCornerShape(6.dp))
                                    .clickable { viewModel.updateLog(log.copy(mood = mood)) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mood,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) DeepBlack else Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Vitamin D Tracker
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "VITAMIN D DEPLOYMENT",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("SUNLIGHT DURATION", color = Color.White, style = MaterialTheme.typography.titleLarge, fontSize = 14.sp)
                            Text("Target: 15 mins exposure", color = LightGray, style = MaterialTheme.typography.bodyMedium, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${log.vitaminDSunlight} min", color = NeonCyan, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(onClick = { viewModel.updateLog(log.copy(vitaminDSunlight = (log.vitaminDSunlight - 5).coerceAtLeast(0))) }) {
                                Icon(Icons.Default.Remove, tint = Color.White, contentDescription = null)
                            }
                            IconButton(onClick = { viewModel.updateLog(log.copy(vitaminDSunlight = log.vitaminDSunlight + 5)) }) {
                                Icon(Icons.Default.Add, tint = Color.White, contentDescription = null)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = CarbonBlack)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("SUPPLEMENT TAKEN", color = Color.White, style = MaterialTheme.typography.titleLarge, fontSize = 14.sp)
                            Text("Daily 5000 IU softgel", color = LightGray, style = MaterialTheme.typography.bodyMedium, fontSize = 11.sp)
                        }
                        Switch(
                            checked = log.vitaminDSupplement,
                            onCheckedChange = { viewModel.updateLog(log.copy(vitaminDSupplement = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = EmeraldGreen,
                                checkedTrackColor = EmeraldGreen.copy(alpha = 0.4f),
                                uncheckedThumbColor = DarkGray,
                                uncheckedTrackColor = CarbonBlack
                            )
                        )
                    }
                }
            }
        }
        
        // Notes Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "MISSION LOG NOTES",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    TextField(
                        value = log.notes,
                        onValueChange = { viewModel.updateLog(log.copy(notes = it)) },
                        modifier = Modifier.fillMaxWidth().testTag("log_notes_input"),
                        placeholder = { Text("Log any biological metrics or training warnings here...", color = DarkGray, fontSize = 12.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = CarbonBlack,
                            unfocusedContainerColor = CarbonBlack,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = ElectricBlue,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasurementsView(
    measurement: BodyMeasurementEntity,
    history: List<BodyMeasurementEntity>,
    viewModel: Project22ViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 4.dp)
    ) {
        // Measurement history chart
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "WAIST SUB-ARCHIVE TREND (CM)",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Simple custom drawing path representing the waist graph
                    if (history.isNotEmpty()) {
                        val waistPoints = history.sortedBy { it.date }.map { it.waist }
                        CustomTrendLineChart(points = waistPoints, modifier = Modifier.fillMaxWidth().height(120.dp))
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Logging weekly measurements creates dynamic metrics...", color = DarkGray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Active measurement entry list
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "周 SECTION STRUCTURE PROFILE (CM)",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    val fields = listOf(
                        "Neck" to measurement.neck,
                        "Shoulders" to measurement.shoulders,
                        "Chest" to measurement.chest,
                        "Waist" to measurement.waist,
                        "Hips" to measurement.hips,
                        "Biceps" to measurement.biceps,
                        "Thighs" to measurement.thighs,
                        "Calves" to measurement.calves
                    )

                    fields.chunked(2).forEach { rowFields ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowFields.forEach { (name, value) ->
                                Column(modifier = Modifier.weight(1f).background(CarbonBlack, shape = RoundedCornerShape(6.dp)).padding(8.dp)) {
                                    Text(name.uppercase(), color = LightGray, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("$value cm", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Row {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(CardGray, RoundedCornerShape(4.dp))
                                                    .clickable {
                                                        val nextVal = (value - 0.5).coerceAtLeast(0.0)
                                                        viewModel.updateMeasurement(modifyMeasurementField(measurement, name, nextVal))
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("-", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(CardGray, RoundedCornerShape(4.dp))
                                                    .clickable {
                                                        val nextVal = value + 0.5
                                                        viewModel.updateMeasurement(modifyMeasurementField(measurement, name, nextVal))
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun modifyMeasurementField(
    m: BodyMeasurementEntity,
    name: String,
    v: Double
): BodyMeasurementEntity {
    return when (name) {
        "Neck" -> m.copy(neck = v)
        "Shoulders" -> m.copy(shoulders = v)
        "Chest" -> m.copy(chest = v)
        "Waist" -> m.copy(waist = v)
        "Hips" -> m.copy(hips = v)
        "Biceps" -> m.copy(biceps = v)
        "Thighs" -> m.copy(thighs = v)
        "Calves" -> m.copy(calves = v)
        else -> m
    }
}

@Composable
fun CustomTrendLineChart(
    points: List<Double>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        
        val maxVal = points.maxOrNull() ?: 100.0
        val minVal = points.minOrNull() ?: 50.0
        val range = (maxVal - minVal).coerceAtLeast(1.0)
        
        val width = size.width
        val height = size.height
        
        val path = Path()
        val spacingX = width / (points.size - 1)
        
        points.forEachIndexed { idx, value ->
            // Invert Y because canvas coordinates start top-left
            val x = idx * spacingX
            val y = height - (((value - minVal) / range) * (height - 20.dp.toPx())).toFloat() - 10.dp.toPx()
            
            if (idx == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            
            // Draw numerical indicator on active node
            if (idx == points.size - 1 || idx == 0) {
                drawCircle(
                    color = NeonCyan,
                    radius = 4.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
        
        drawPath(
            path = path,
            color = ElectricBlue,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
