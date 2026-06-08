package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyLogEntity
import com.example.ui.theme.*

@Composable
fun ProgressPhotosScreen(
    currentLog: DailyLogEntity,
    viewModel: Project22ViewModel,
    modifier: Modifier = Modifier
) {
    var activePose by remember { mutableStateOf("FRONT") } // "FRONT", "SIDE", "BACK"
    var comparisonSliderRatio by remember { mutableStateOf(0.5f) } // 0f to 1f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp, top = 8.dp)
    ) {
        // Selector Pose HUD switch
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CarbonBlack, shape = RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("FRONT", "SIDE", "BACK").forEach { pose ->
                    val isSelected = activePose == pose
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .background(
                                if (isSelected) ElectricBlue else Color.Transparent,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { activePose = pose }
                            .testTag("pose_$pose"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pose,
                            color = if (isSelected) Color.White else LightGray,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Before vs After Interactive Swipe Slider
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TACTICAL PROFILE SHRED SLIDER // INTERACTIVE",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Drag swipe line to compare Week 1 vs Day 23 silhouette",
                        color = DarkGray,
                        fontSize = 9.sp,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Swipe Canvas frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(CarbonBlack, shape = RoundedCornerShape(8.dp))
                            .border(0.5.dp, LightGray.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                            // Handle slide drags
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    val delta = dragAmount / size.width
                                    comparisonSliderRatio = (comparisonSliderRatio + delta).coerceIn(0f, 1f)
                                }
                            }
                    ) {
                        // Drawing body outlines based on Active Pose
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val dividerX = w * comparisonSliderRatio

                            // Draw split indicators
                            // Draw BEFORE grid (Left of dividerX)
                            clipRect(left = 0f, top = 0f, right = dividerX, bottom = h) {
                                // Subtle grid lines
                                for (i in 1..8) {
                                    drawLine(
                                        color = Color(0x11FF3D00),
                                        start = Offset(0f, i * (h / 8)),
                                        end = Offset(w, i * (h / 8))
                                    )
                                }
                                // Red broad silhouette outline (BEFORE)
                                drawBodyOutline(pose = activePose, shredded = false, center = Offset(w / 2, h / 2), size = Size(w, h))
                            }

                            // Draw AFTER grid (Right of dividerX)
                            clipRect(left = dividerX, top = 0f, right = w, bottom = h) {
                                // Subtle grid lines
                                for (i in 1..8) {
                                    drawLine(
                                        color = Color(0x1100C853),
                                        start = Offset(0f, i * (h / 8)),
                                        end = Offset(w, i * (h / 8))
                                    )
                                }
                                // Cyan shred silhouette outline (AFTER)
                                drawBodyOutline(pose = activePose, shredded = true, center = Offset(w / 2, h / 2), size = Size(w, h))
                            }

                            // Draw Vertical Division Swipe Line
                            drawLine(
                                color = NeonCyan,
                                start = Offset(dividerX, 0f),
                                end = Offset(dividerX, h),
                                strokeWidth = 2.dp.toPx()
                            )
                            
                            // Draw target circle at swipe line center
                            drawCircle(
                                color = NeonCyan,
                                radius = 10.dp.toPx(),
                                center = Offset(dividerX, h / 2)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 4.dp.toPx(),
                                center = Offset(dividerX, h / 2)
                            )
                        }

                        // Text tags Overlay left/right
                        Text(
                            text = "BEFORE // JUN 13",
                            color = RedDanger,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        )

                        Text(
                            text = "CURRENT // SHREDDED",
                            color = EmeraldGreen,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        )
                        
                        // Swipe instructions overlay bottom center
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(10.dp)
                                .background(DeepBlack.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("DRAG DIVIDER TO REVEAL TRANSFORMATION", color = Color.White, fontSize = 7.sp, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Mock Photo Gallery upload logs
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "TACTICAL BIOLOGICAL CAMERA RECORD",
                        color = ElectricBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().testTag("photo_upload_trigger"),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("Front Profile", "Side Profile", "Back Profile").forEach { label ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(CarbonBlack, shape = RoundedCornerShape(8.dp))
                                    .border(0.5.dp, LightGray.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                                    .clickable { /* Simulate secure camera launch */ }
                                    .padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = LightGray, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("SECURE BLOCK", color = DarkGray, fontSize = 7.sp, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBodyOutline(
    pose: String,
    shredded: Boolean,
    center: Offset,
    size: Size
) {
    val h = size.height
    val w = size.width
    val cx = center.x
    val cy = center.y
    
    // Scale outline down slightly so it sits nicely in black canvas
    val scale = if (shredded) 0.85f else 1.0f
    val color = if (shredded) NeonCyan else RedDanger.copy(alpha = 0.7f)
    
    val p = Path()
    
    when (pose) {
        "SIDE" -> {
            // Drawn body outline from Side perspective
            val startY = cy - 80 * scale
            p.moveTo(cx - 5 * scale, startY) // Head top
            p.cubicTo(cx - 15 * scale, startY + 5 * scale, cx - 18 * scale, startY + 25 * scale, cx - 5 * scale, startY + 30 * scale) // Neck back / nose front
            p.lineTo(cx - 12 * scale, startY + 33 * scale) // Chest back
            p.cubicTo(cx - 25 * scale, startY + 45 * scale, cx - 35 * scale, startY + 70 * scale, cx - 15 * scale, startY + 95 * scale) // Spine posture
            p.cubicTo(cx - 10 * scale, startY + 115 * scale, cx - 15 * scale, startY + 140 * scale, cx - 10 * scale, startY + 175 * scale) // Leg back
            p.lineTo(cx + 8 * scale, startY + 175 * scale) // Foot bottom
            p.cubicTo(cx + 15 * scale, startY + 130 * scale, cx + 22 * scale, startY + 95 * scale, cx + 14 * scale, startY + 80 * scale) // Front thigh
            p.cubicTo(cx + 25 * scale, startY + 65 * scale, cx + 18 * scale, startY + 45 * scale, cx + 5 * scale, startY + 35 * scale) // Stomach / Chest
            p.close()
        }
        "BACK" -> {
            // Symmetric broad back perspective
            val startY = cy - 80 * scale
            p.moveTo(cx, startY) // Head top
            p.cubicTo(cx - 12 * scale, startY, cx - 12 * scale, startY + 20 * scale, cx, startY + 25 * scale) // Head left/right symmetry
            p.lineTo(cx - 10 * scale, startY + 28 * scale) // Neck
            // Shoulders (shredded are broader / squared, before is slightly slumped)
            val shoulderW = if (shredded) 42 * scale else 35 * scale
            p.lineTo(cx - shoulderW, startY + 32 * scale)
            p.lineTo(cx - shoulderW + 5 * scale, startY + 55 * scale) // Left arm tricep
            p.lineTo(cx - 20 * scale, startY + 85 * scale) // Latissimus
            
            // Waist (shredded is significantly more narrow -> V-Shape!)
            val waistW = if (shredded) 14 * scale else 21 * scale
            p.lineTo(cx - waistW, startY + 95 * scale)
            p.lineTo(cx - 24 * scale, startY + 115 * scale) // Hips
            p.lineTo(cx - 18 * scale, startY + 155 * scale) // Left leg
            p.lineTo(cx - 20 * scale, startY + 175 * scale) // Foot
            p.lineTo(cx, startY + 175 * scale) // Inner legs crotch line
            
            // Mirror right side
            p.lineTo(cx + 20 * scale, startY + 175 * scale)
            p.lineTo(cx + 18 * scale, startY + 155 * scale)
            p.lineTo(cx + waistW, startY + 95 * scale)
            p.lineTo(cx + shoulderW - 5 * scale, startY + 55 * scale)
            p.lineTo(cx + shoulderW, startY + 32 * scale)
            p.close()
        }
        else -> { // "FRONT"
            val startY = cy - 80 * scale
            p.moveTo(cx, startY) // Head top
            p.cubicTo(cx - 11 * scale, startY, cx - 11 * scale, startY + 20 * scale, cx, startY + 23 * scale) // Face
            p.lineTo(cx - 8 * scale, startY + 26 * scale) // Neck
            // Lats & Shoulders
            val shoulderW = if (shredded) 40 * scale else 34 * scale
            p.lineTo(cx - shoulderW, startY + 30 * scale)
            p.lineTo(cx - shoulderW + 5 * scale, startY + 55 * scale) // Arms
            p.lineTo(cx - 20 * scale, startY + 80 * scale) // Chest level
            
            // Waist (V-taper shred)
            val waistW = if (shredded) 13 * scale else 20 * scale
            p.lineTo(cx - waistW, startY + 95 * scale)
            p.lineTo(cx - 22 * scale, startY + 115 * scale) // Hips
            p.lineTo(cx - 16 * scale, startY + 175 * scale) // Foot left
            p.lineTo(cx, startY + 170 * scale) // Crotch center
            
            p.lineTo(cx + 16 * scale, startY + 175 * scale) // Foot right
            p.lineTo(cx + waistW, startY + 95 * scale)
            p.lineTo(cx + shoulderW - 5 * scale, startY + 55 * scale)
            p.lineTo(cx + shoulderW, startY + 30 * scale)
            p.close()
        }
    }
    
    // Draw outer outline
    drawPath(
        path = p,
        color = color,
        style = Stroke(width = if (shredded) 2.5.dp.toPx() else 1.5.dp.toPx())
    )
    
    // Fill slightly for visual weight
    drawPath(
        path = p,
        brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.15f), Color.Transparent))
    )
}
