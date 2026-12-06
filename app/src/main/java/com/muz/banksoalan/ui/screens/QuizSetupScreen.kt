package com.muz.banksoalan.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muz.banksoalan.model.PlayerProfile
import com.muz.banksoalan.model.QuizSessionConfig
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.theme.MintGreen
import com.muz.banksoalan.ui.theme.SkyBlue
import com.muz.banksoalan.ui.theme.SunnyYellow
import com.muz.banksoalan.ui.theme.WarmOrange

@Composable
fun QuizSetupScreen(
    subCategory: SubCategory,
    activeProfile: PlayerProfile,
    availableQuestionCount: Int,
    unseenQuestionCount: Int,
    onBack: () -> Unit,
    onPlayClick: () -> Unit,
    onStartSession: (QuizSessionConfig) -> Unit
) {
    var selectedCount by remember { mutableIntStateOf(10) }
    var timerEnabled by remember { mutableStateOf(true) }

    val countOptions = listOf(10, 20, 30)

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(subCategory.accentColor)
                .padding(horizontal = 12.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                onPlayClick()
                onBack()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = "Tetapan Kuiz ${subCategory.title}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${activeProfile.avatarEmoji} ${activeProfile.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Info Bank Soalan & Shuffle Bag
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Bank Soalan Tersedia",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "$availableQuestionCount Soalan",
                            style = MaterialTheme.typography.titleLarge,
                            color = SkyBlue,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Soalan Belum Dijawab",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "$unseenQuestionCount Soalan",
                            style = MaterialTheme.typography.titleLarge,
                            color = MintGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Pilihan Jumlah Soalan (10 / 20 / 30)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Pilih Jumlah Soalan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        countOptions.forEach { count ->
                            val isSelected = selectedCount == count
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isSelected) SkyBlue else Color(0xFFF3EFE6)
                                    )
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) SkyBlue else Color(0xFFE0D8C8),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable {
                                        onPlayClick()
                                        selectedCount = count
                                    }
                                    .padding(vertical = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$count",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Soalan",
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.9f)
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    if (availableQuestionCount in 1 until selectedCount) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Nota: Bank kini mempunyai $availableQuestionCount soalan, sesi akan menggunakan semua $availableQuestionCount soalan.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = 12.sp,
                            color = WarmOrange
                        )
                    }
                }
            }

            // Pilihan Mod Masa (Timer 30s / Santai)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Pilih Mod Masa",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Mod Timer (30 saat default)
                        ModeCard(
                            modifier = Modifier.weight(1f),
                            title = "Timer",
                            subtitle = "30 saat / soalan",
                            icon = Icons.Rounded.Timer,
                            selected = timerEnabled,
                            accent = WarmOrange,
                            onClick = {
                                onPlayClick()
                                timerEnabled = true
                            }
                        )
                        // Mod Santai
                        ModeCard(
                            modifier = Modifier.weight(1f),
                            title = "Santai",
                            subtitle = "Tiada had masa",
                            icon = Icons.Rounded.SelfImprovement,
                            selected = !timerEnabled,
                            accent = MintGreen,
                            onClick = {
                                onPlayClick()
                                timerEnabled = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Butang Mula Main
            Button(
                onClick = {
                    onPlayClick()
                    onStartSession(
                        QuizSessionConfig(
                            questionCount = selectedCount,
                            timerEnabled = timerEnabled,
                            secondsPerQuestion = 30
                        )
                    )
                },
                enabled = availableQuestionCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WarmOrange),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MULA MAIN SEKARANG!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun ModeCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else Color(0xFFF3EFE6))
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) accent else Color(0xFFE0D8C8),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (selected) accent else Color(0xFF78909C),
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
