package com.muz.banksoalan.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muz.banksoalan.data.QuestionImageRepository
import com.muz.banksoalan.model.PlayerProfile
import com.muz.banksoalan.model.QuizQuestion
import com.muz.banksoalan.model.QuizSessionConfig
import com.muz.banksoalan.model.QuizSessionSummary
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.components.QuestionImageView
import com.muz.banksoalan.ui.theme.MintGreen
import com.muz.banksoalan.ui.theme.SkyBlue
import com.muz.banksoalan.ui.theme.SoftPurple
import com.muz.banksoalan.ui.theme.SunnyYellow
import com.muz.banksoalan.ui.theme.WarmOrange
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun QuizPlayScreen(
    subCategory: SubCategory,
    activeProfile: PlayerProfile,
    questions: List<QuizQuestion>,
    config: QuizSessionConfig,
    questionImageRepository: QuestionImageRepository,
    onQuestionAnswered: (questionId: String) -> Unit,
    onSessionFinished: (QuizSessionSummary) -> Unit,
    onPlayCorrect: () -> Unit,
    onPlayWrong: () -> Unit,
    onPlayFanfare: () -> Unit,
    onPlayClick: () -> Unit,
    onReplay: () -> Unit,
    onExitToProfile: () -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isAnswered by remember { mutableStateOf(false) }
    var isTimeUp by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(config.secondsPerQuestion) }

    var correctCount by remember { mutableIntStateOf(0) }
    var currentStreak by remember { mutableIntStateOf(0) }
    var bestStreak by remember { mutableIntStateOf(0) }
    var finishedSummary by remember { mutableStateOf<QuizSessionSummary?>(null) }

    val bounceScale = remember { Animatable(1f) }
    val shakeOffset = remember { Animatable(0f) }
    val confettiProgress = remember { Animatable(0f) }
    var showConfetti by remember { mutableStateOf(false) }

    val confettiParticles = remember {
        val colors = listOf(SunnyYellow, WarmOrange, SkyBlue, MintGreen, SoftPurple, Color(0xFFEC407A))
        List(28) {
            ConfettiParticle(
                angleRad = (Random.nextFloat() * 360f * PI.toFloat() / 180f),
                speed = 110f + Random.nextFloat() * 240f,
                radius = 5f + Random.nextFloat() * 6f,
                color = colors[it % colors.size]
            )
        }
    }

    if (finishedSummary != null) {
        QuizResultScreen(
            subCategory = subCategory,
            activeProfile = activeProfile,
            summary = finishedSummary!!,
            onReplay = {
                onPlayClick()
                onReplay()
            },
            onBackToProfile = {
                onPlayClick()
                onExitToProfile()
            }
        )
        return
    }

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Tiada soalan ditemui.", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onExitToProfile) {
                    Text("Kembali")
                }
            }
        }
        return
    }

    val currentQuestion = questions[currentIndex]
    val imageRevision = questionImageRepository.currentRevision()
    val hasQuestionImage = remember(currentQuestion.gambar, imageRevision) {
        questionImageRepository.hasAnyImage(currentQuestion.gambar)
    }
    val isRasterImage = remember(currentQuestion.gambar, imageRevision) {
        questionImageRepository.hasRasterImage(currentQuestion.gambar)
    }

    LaunchedEffect(currentIndex, isAnswered, config.timerEnabled) {
        if (config.timerEnabled && !isAnswered) {
            timeLeft = config.secondsPerQuestion
            while (timeLeft > 0 && !isAnswered) {
                delay(1000L)
                timeLeft -= 1
            }
            if (timeLeft == 0 && !isAnswered) {
                isAnswered = true
                isTimeUp = true
                currentStreak = 0
                onQuestionAnswered(currentQuestion.id)
                onPlayWrong()
            }
        }
    }

    LaunchedEffect(isAnswered, selectedOption, isTimeUp) {
        if (!isAnswered) {
            bounceScale.snapTo(1f)
            shakeOffset.snapTo(0f)
            showConfetti = false
            confettiProgress.snapTo(0f)
        } else {
            val isRight = !isTimeUp && selectedOption == currentQuestion.jawapanIndex
            if (isRight) {
                showConfetti = true
                confettiProgress.snapTo(0f)
                bounceScale.snapTo(0.92f)
                bounceScale.animateTo(
                    targetValue = 1.04f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                bounceScale.animateTo(1f, animationSpec = tween(150))
                confettiProgress.animateTo(1f, animationSpec = tween(750))
                showConfetti = false
            } else {
                val shakes = listOf(-14f, 14f, -10f, 10f, -5f, 5f, 0f)
                for (x in shakes) {
                    shakeOffset.animateTo(x, animationSpec = tween(40))
                }
            }
        }
    }

    val optionLabels = listOf("A", "B", "C", "D")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Bar Atas: Tutup, Kemajuan Soalan, Skor & Streak
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(subCategory.accentColor)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        onPlayClick()
                        onExitToProfile()
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Keluar",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "Soalan ${currentIndex + 1} / ${questions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (currentStreak >= 2) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WarmOrange)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$currentStreak",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        if (config.timerEnabled) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (timeLeft <= 8) Color(0xFFD32F2F) else Color.White.copy(alpha = 0.25f)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = "Masa",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${timeLeft}s",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = SunnyYellow,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }

            // Kandungan Soalan & Pilihan Jawapan
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Kad Soalan (Menyokong gambar WebP OTA/Tempatan dan vektor asal)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (currentQuestion.tahap == 1) MintGreen.copy(alpha = 0.16f)
                                    else SoftPurple.copy(alpha = 0.16f)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (currentQuestion.tahap == 1) "Tahap 1 (Tahun 1–3)" else "Tahap 2 (Tahun 4–6)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentQuestion.tahap == 1) MintGreen else SoftPurple
                            )
                        }

                        if (hasQuestionImage) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFFF9F7F1))
                                    .border(1.5.dp, Color(0xFFE8E2D5), RoundedCornerShape(18.dp))
                                    .padding(
                                        vertical = if (isRasterImage) 6.dp else 14.dp,
                                        horizontal = if (isRasterImage) 6.dp else 12.dp
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                QuestionImageView(
                                    imageKey = currentQuestion.gambar,
                                    imageRepository = questionImageRepository,
                                    contentDescription = "Rajah Soalan",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isRasterImage) 172.dp else 126.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Fit,
                                    refreshToken = imageRevision
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = currentQuestion.soalan,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 28.sp
                        )
                    }
                }

                // Pilihan Jawapan
                currentQuestion.pilihan.forEachIndexed { idx, optionText ->
                    val isCorrectOption = idx == currentQuestion.jawapanIndex
                    val isChosen = selectedOption == idx

                    val bgColor = when {
                        !isAnswered -> Color.White
                        isCorrectOption -> Color(0xFFE8F5E9)
                        isChosen && !isCorrectOption -> Color(0xFFFFEBEE)
                        else -> Color.White.copy(alpha = 0.7f)
                    }
                    val borderColor = when {
                        !isAnswered -> Color(0xFFE0E0E0)
                        isCorrectOption -> Color(0xFF43A047)
                        isChosen && !isCorrectOption -> Color(0xFFE53935)
                        else -> Color(0xFFEEEEEE)
                    }
                    val badgeColor = when {
                        !isAnswered -> SkyBlue
                        isCorrectOption -> Color(0xFF43A047)
                        isChosen && !isCorrectOption -> Color(0xFFE53935)
                        else -> Color(0xFFB0BEC5)
                    }

                    val animModifier = when {
                        isAnswered && isChosen && isCorrectOption -> Modifier.scale(bounceScale.value)
                        isAnswered && isChosen && !isCorrectOption -> Modifier.offset {
                            IntOffset(shakeOffset.value.roundToInt(), 0)
                        }
                        else -> Modifier
                    }

                    Row(
                        modifier = animModifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(bgColor)
                            .border(2.dp, borderColor, RoundedCornerShape(18.dp))
                            .clickable(enabled = !isAnswered) {
                                selectedOption = idx
                                isAnswered = true
                                isTimeUp = false
                                onQuestionAnswered(currentQuestion.id)
                                if (idx == currentQuestion.jawapanIndex) {
                                    correctCount += 1
                                    currentStreak += 1
                                    if (currentStreak > bestStreak) bestStreak = currentStreak
                                    onPlayCorrect()
                                } else {
                                    currentStreak = 0
                                    onPlayWrong()
                                }
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(badgeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLabels.getOrElse(idx) { "${idx + 1}" },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrectOption) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Betul",
                                tint = Color(0xFF43A047)
                            )
                        }
                    }
                }

                // Kad Nota Ilmu
                AnimatedVisibility(
                    visible = isAnswered,
                    enter = fadeIn(tween(220)) + slideInVertically(initialOffsetY = { it / 3 })
                ) {
                    val isRight = !isTimeUp && selectedOption == currentQuestion.jawapanIndex
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isRight) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = if (isRight) Color(0xFF2E7D32) else WarmOrange
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        isRight -> "Betul! Hebat sekali!"
                                        isTimeUp -> "Masa tamat! Jangan putus asa, jom baca nota:"
                                        else -> "Hampir tepat! Cuba ingat nota ini:"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isRight) Color(0xFF2E7D32) else Color(0xFFE65100)
                                )
                            }
                            if (currentQuestion.notaIlmu.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentQuestion.notaIlmu,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    onPlayClick()
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex += 1
                                        selectedOption = null
                                        isAnswered = false
                                        isTimeUp = false
                                    } else {
                                        val percent = (correctCount * 100) / questions.size
                                        val stars = when {
                                            percent >= 80 -> 3
                                            percent >= 50 -> 2
                                            else -> 1
                                        }
                                        val summary = QuizSessionSummary(
                                            totalQuestions = questions.size,
                                            correctCount = correctCount,
                                            bestStreak = bestStreak,
                                            starsEarned = stars
                                        )
                                        finishedSummary = summary
                                        onSessionFinished(summary)
                                        if (stars >= 2) onPlayFanfare() else onPlayClick()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRight) MintGreen else WarmOrange
                                )
                            ) {
                                Text(
                                    text = if (currentIndex + 1 < questions.size) "Soalan Seterusnya" else "Lihat Keputusan",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showConfetti) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val origin = Offset(size.width / 2f, size.height * 0.42f)
                val p = confettiProgress.value
                val alpha = (1f - p).coerceIn(0f, 1f)
                confettiParticles.forEach { particle ->
                    val dx = cos(particle.angleRad) * particle.speed * p * 1.4f
                    val dy = sin(particle.angleRad) * particle.speed * p * 1.4f + (p * p * 180f)
                    drawCircle(
                        color = particle.color.copy(alpha = alpha),
                        radius = particle.radius * (1f - 0.35f * p),
                        center = Offset(origin.x + dx, origin.y + dy)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizResultScreen(
    subCategory: SubCategory,
    activeProfile: PlayerProfile,
    summary: QuizSessionSummary,
    onReplay: () -> Unit,
    onBackToProfile: () -> Unit
) {
    val starsText = buildString {
        repeat(summary.starsEarned) { append("⭐") }
        repeat(3 - summary.starsEarned) { append("☆") }
    }
    val message = when (summary.starsEarned) {
        3 -> "Cemerlang, ${activeProfile.name}! Kamu memang juara ${subCategory.title}!"
        2 -> "Bagus, ${activeProfile.name}! Teruskan usaha untuk dapat 3 bintang!"
        else -> "Syabas kerana mencuba, ${activeProfile.name}! Jom ulang lagi supaya makin mahir!"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE1F5FE), Color(0xFFFFFBF2))
                )
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = activeProfile.avatarEmoji, fontSize = 62.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Kuiz Tamat!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = starsText, fontSize = 42.sp)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ResultStatItem(
                    label = "Betul",
                    value = "${summary.correctCount} / ${summary.totalQuestions}",
                    color = MintGreen
                )
                ResultStatItem(
                    label = "Streak Terbaik",
                    value = "${summary.bestStreak}",
                    color = WarmOrange
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onReplay,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WarmOrange)
        ) {
            Icon(imageVector = Icons.Rounded.Replay, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Main Lagi", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onBackToProfile,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text("Kembali ke Profil & Pingat", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ResultStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
