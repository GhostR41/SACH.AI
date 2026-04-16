package com.sach.app.ui.screens.cases

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.alpha
import kotlinx.coroutines.delay
import com.sach.app.ui.i18n.tr

@Composable
fun AiProcessingScreen(
    onAnalysisComplete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    // Simulation of analysis steps
    var currentStep by remember { mutableStateOf(1) }
    
    LaunchedEffect(Unit) {
        delay(1500)
        currentStep = 2
        delay(1500)
        currentStep = 3
        delay(1500)
        currentStep = 4
        delay(1000)
        onAnalysisComplete()
    }

    // Pulse animation for rings
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    val opacity by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "opacity"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // TopAppBar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = null,
                tint = colors.onSurface.copy(alpha = 0.3f)
            )
            Spacer(Modifier.width(16.dp))
            Text(
                tr("LegalAI Processor"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Text
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = colors.primaryContainer.copy(alpha = 0.1f),
                    shape = CircleShape
                ) {
                    Text(
                        tr("RUNNING LEGAL ANALYSIS…"),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    tr("SACH is preparing your rights explanation and formal appeal."),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = colors.onSurfaceVariant
                )
            }

            Spacer(Modifier.weight(0.5f))

            // Central Engine Visual
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                // Animated Rings
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .scale(scale)
                        .border(2.dp, colors.primaryContainer.copy(alpha = opacity), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(scale * 0.9f)
                        .border(2.dp, colors.primaryContainer.copy(alpha = opacity * 0.5f), CircleShape)
                )

                // Central Chip
                Surface(
                    modifier = Modifier
                        .size(120.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 12.dp,
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        colors.primary.copy(alpha = 0.05f),
                                        Color.Transparent
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Memory,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(top = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    tr("AI Compute Engine"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    tr("OPTIMIZED ON AMD INSTINCT™ MI300X ACCELERATORS WITH ROCM™."),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.outline,
                    modifier = Modifier.alpha(0.8f)
                )
            }

            Spacer(Modifier.weight(0.5f))

            // 4-Step Progress Indicator
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(4) { index ->
                        val stepIndex = index + 1
                        val isActive = currentStep >= stepIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(if (isActive) colors.primary else colors.surfaceContainerHighest)
                        ) {
                            if (currentStep == stepIndex) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(colors.primary, CircleShape)
                                        .border(4.dp, colors.primaryContainer.copy(alpha = 0.2f), CircleShape)
                                        .align(Alignment.CenterStart)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    val steps = listOf(
                        tr("Reading your evidence"),
                        tr("Scanning payout history"),
                        tr("Mapping to Indian law"),
                        tr("Drafting appeal letter"),
                    )
                    steps.forEachIndexed { index, text ->
                        Text(
                            text = text,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = if (currentStep == index + 1) FontWeight.Bold else FontWeight.Medium,
                            color = if (currentStep == index + 1) colors.primary else colors.outline,
                            textAlign = when(index) {
                                0 -> TextAlign.Start
                                3 -> TextAlign.End
                                else -> TextAlign.Center
                            },
                            lineHeight = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Status Messages
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.surfaceContainerLow,
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusRow(
                        text = tr("Parsing platform warning and codes…"),
                        isActive = currentStep == 1,
                        isCompleted = currentStep > 1,
                        primaryColor = colors.primary
                    )
                    StatusRow(
                        text = tr("Checking for hidden restrictions…"),
                        isActive = currentStep == 2,
                        isCompleted = currentStep > 2,
                        primaryColor = colors.primary
                    )
                    StatusRow(
                        text = tr("Referencing DPDPA 2023 policy…"),
                        isActive = currentStep == 3,
                        isCompleted = currentStep > 3,
                        primaryColor = colors.primary
                    )
                    StatusRow(
                        text = tr("Structuring appeal in legal language…"),
                        isActive = currentStep == 4,
                        isCompleted = currentStep > 4,
                        primaryColor = colors.primary
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Bottom Area
            Text(
                tr("This may take a few seconds. You can close the app after we generate your letter; it will stay in your Document Vault."),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = colors.onSurfaceVariant,
                modifier = Modifier.alpha(0.8f).padding(horizontal = 16.dp),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
            
            Spacer(Modifier.height(16.dp))
            
            TextButton(
                onClick = { /* TODO */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.ManageSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr("View what SACH checks during analysis"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatusRow(text: String, isActive: Boolean, isCompleted: Boolean, primaryColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().alpha(if (isActive || isCompleted) 1f else 0.4f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isActive) {
            val infiniteTransition = rememberInfiniteTransition(label = "status_dot")
            val dotScale by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
                label = "dot_scale"
            )
            Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(8.dp).scale(dotScale).background(primaryColor, CircleShape))
            }
        } else {
            Icon(
                Icons.Default.Pending,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (isCompleted) primaryColor else MaterialTheme.colorScheme.outline
            )
        }
        
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isActive || isCompleted) primaryColor else MaterialTheme.colorScheme.onSurface
        )
    }
}
