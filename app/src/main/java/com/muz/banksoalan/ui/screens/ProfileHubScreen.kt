package com.muz.banksoalan.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.muz.banksoalan.model.AchievementCatalog
import com.muz.banksoalan.model.AchievementDef
import com.muz.banksoalan.model.AvatarCatalog
import com.muz.banksoalan.model.MainCategory
import com.muz.banksoalan.model.PlayerProfile
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.theme.MintGreen
import com.muz.banksoalan.ui.theme.SkyBlue
import com.muz.banksoalan.ui.theme.SoftPurple
import com.muz.banksoalan.ui.theme.SunnyYellow
import com.muz.banksoalan.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val LegendaryGold = Color(0xFFFFB300)
private val LegendaryPurple = Color(0xFF7B1FA2)

@Composable
fun ProfileHubScreen(
    mainCategory: MainCategory,
    subCategory: SubCategory,
    profiles: List<PlayerProfile>,
    activeProfile: PlayerProfile,
    onBack: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (name: String, avatar: String) -> Unit,
    onEditProfile: (profileId: String, name: String, avatar: String) -> Unit,
    onClaimAchievement: (AchievementDef) -> Boolean,
    onStartQuiz: () -> Unit,
    onPlayClick: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showSwitchDialog by remember { mutableStateOf(false) }
    var celebratedAchievement by remember { mutableStateOf<AchievementDef?>(null) }

    // 0 = Sub-Topik, 1 = Jangka Panjang Kategori Utama
    var selectedAchTab by remember { mutableIntStateOf(0) }

    val subAchievements = remember(subCategory.id) {
        AchievementCatalog.forSubCategory(subCategory.id)
    }
    val longTermAchievements = remember(mainCategory.id) {
        AchievementCatalog.forMainCategory(mainCategory.id)
    }

    val hasReadySubClaim = remember(activeProfile, subAchievements) {
        subAchievements.any { ach ->
            !activeProfile.claimedAchievementIds.contains(ach.id) &&
                AchievementCatalog.getProgress(activeProfile, ach) >= ach.target
        }
    }
    val hasReadyLongTermClaim = remember(activeProfile, longTermAchievements) {
        longTermAchievements.any { ach ->
            !activeProfile.claimedAchievementIds.contains(ach.id) &&
                AchievementCatalog.getProgress(activeProfile, ach) >= ach.target
        }
    }

    // Semua pingat global milik profil aktif (pingat Jangka Panjang didahulukan)
    val collectedMedals = remember(activeProfile.claimedAchievementIds) {
        activeProfile.claimedAchievementIds
            .mapNotNull { AchievementCatalog.findById(it) }
            .sortedByDescending { it.isLongTerm }
    }
    val longTermMedalCount = remember(collectedMedals) {
        collectedMedals.count { it.isLongTerm }
    }

    val displayedAchievements = if (selectedAchTab == 0) subAchievements else longTermAchievements

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Sub-Kategori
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${subCategory.emoji} ${subCategory.title}",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${mainCategory.title} • Profil & Pencapaian",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // BAHAGIAN ATAS: Kad Profil Global + Koleksi Pingat
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(SunnyYellow.copy(alpha = 0.25f))
                                    .border(3.dp, SunnyYellow, CircleShape)
                                    .clickable {
                                        onPlayClick()
                                        showEditDialog = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = activeProfile.avatarEmoji, fontSize = 36.sp)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeProfile.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (longTermMedalCount > 0) {
                                        "${collectedMedals.size} Pingat ($longTermMedalCount Gred Legenda)"
                                    } else {
                                        "${collectedMedals.size} Pingat Dikumpul"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MintGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = {
                                onPlayClick()
                                showEditDialog = true
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Sunting Profil",
                                    tint = SkyBlue
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onPlayClick()
                                    showSwitchDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tukar (${profiles.size})", fontSize = 13.sp)
                            }
                            Button(
                                onClick = {
                                    onPlayClick()
                                    showCreateDialog = true
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Profil Baru", fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Koleksi Pingat",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (collectedMedals.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF6F4EE))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Belum ada pingat. Capai achievement di bawah dan tekan Claim!",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(collectedMedals, key = { it.id }) { medal ->
                                    if (medal.isLongTerm) {
                                        // Pingat Gred Legenda (Jangka Panjang): Bingkai Emas & Latar Gradien Diraja
                                        Column(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        colors = listOf(Color(0xFFFFF8E1), Color(0xFFF3E5F5))
                                                    )
                                                )
                                                .border(2.dp, LegendaryGold, RoundedCornerShape(16.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = medal.medalEmoji, fontSize = 26.sp)
                                            Text(
                                                text = medal.medalName,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = LegendaryPurple
                                            )
                                            Text(
                                                text = "★ LEGENDA",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = LegendaryGold
                                            )
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(SunnyYellow.copy(alpha = 0.2f))
                                                .border(1.5.dp, SunnyYellow, RoundedCornerShape(16.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = medal.medalEmoji, fontSize = 26.sp)
                                            Text(
                                                text = medal.medalName,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // BAHAGIAN TENGAH: Butang MULA Besar & Ceria
            item {
                Button(
                    onClick = {
                        onPlayClick()
                        onStartQuiz()
                    },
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
                        text = "MULA KUIZ ${subCategory.title.uppercase()}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // BAHAGIAN BAWAH: Suis 2 Tab Pil (Sub-Topik vs Jangka Panjang Kategori Utama)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFEDE7DC))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AchievementTabPill(
                            modifier = Modifier.weight(1f),
                            label = "Sub-Topik",
                            selected = selectedAchTab == 0,
                            hasNotificationDot = hasReadySubClaim,
                            accentColor = subCategory.accentColor,
                            onClick = {
                                onPlayClick()
                                selectedAchTab = 0
                            }
                        )
                        AchievementTabPill(
                            modifier = Modifier.weight(1f),
                            label = "Jangka Panjang",
                            selected = selectedAchTab == 1,
                            hasNotificationDot = hasReadyLongTermClaim,
                            accentColor = LegendaryPurple,
                            onClick = {
                                onPlayClick()
                                selectedAchTab = 1
                            }
                        )
                    }

                    Text(
                        text = if (selectedAchTab == 0) {
                            "Pencapaian ${subCategory.title} (Sekali Claim Sahaja)"
                        } else {
                            "Pencapaian Jangka Panjang ${mainCategory.title} (Terkumpul Semua Sub-Topik)"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 14.sp,
                        color = if (selectedAchTab == 1) LegendaryPurple else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(displayedAchievements, key = { it.id }) { ach ->
                val progress = AchievementCatalog.getProgress(activeProfile, ach)
                val isClaimed = activeProfile.claimedAchievementIds.contains(ach.id)
                val isReadyToClaim = !isClaimed && progress >= ach.target

                AchievementCard(
                    def = ach,
                    progress = progress,
                    isClaimed = isClaimed,
                    isReadyToClaim = isReadyToClaim,
                    onClaim = {
                        val claimedNow = onClaimAchievement(ach)
                        if (claimedNow) {
                            celebratedAchievement = ach
                        }
                    }
                )
            }
        }
    }

    if (showCreateDialog) {
        ProfileEditorDialog(
            dialogTitle = "Cipta Profil Baru",
            initialName = "",
            initialAvatar = AvatarCatalog.emojis.first(),
            confirmLabel = "Cipta",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, avatar ->
                onCreateProfile(name, avatar)
                showCreateDialog = false
            }
        )
    }

    if (showEditDialog) {
        ProfileEditorDialog(
            dialogTitle = "Sunting Profil",
            initialName = activeProfile.name,
            initialAvatar = activeProfile.avatarEmoji,
            confirmLabel = "Simpan",
            onDismiss = { showEditDialog = false },
            onConfirm = { name, avatar ->
                onEditProfile(activeProfile.id, name, avatar)
                showEditDialog = false
            }
        )
    }

    if (showSwitchDialog) {
        AlertDialog(
            onDismissRequest = { showSwitchDialog = false },
            title = { Text("Pilih Profil Pemain", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    profiles.forEach { p ->
                        val selected = p.id == activeProfile.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) SkyBlue.copy(alpha = 0.16f) else Color(0xFFF6F4EE)
                                )
                                .clickable {
                                    onPlayClick()
                                    onSelectProfile(p.id)
                                    showSwitchDialog = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = p.avatarEmoji, fontSize = 26.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = p.name, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${p.claimedAchievementIds.size} pingat",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Aktif",
                                    tint = MintGreen
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSwitchDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    celebratedAchievement?.let { ach ->
        MedalUnlockedDialog(
            achievement = ach,
            onDismiss = { celebratedAchievement = null }
        )
    }
}

@Composable
private fun AchievementTabPill(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    hasNotificationDot: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accentColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else Color(0xFF5D534A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (hasNotificationDot) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(if (selected) SunnyYellow else WarmOrange)
            )
        }
    }
}

@Composable
private fun AchievementCard(
    def: AchievementDef,
    progress: Int,
    isClaimed: Boolean,
    isReadyToClaim: Boolean,
    onClaim: () -> Unit
) {
    val clampedProgress = progress.coerceAtMost(def.target)
    val fraction = (clampedProgress.toFloat() / def.target.toFloat()).coerceIn(0f, 1f)

    val containerColor = when {
        isClaimed && def.isLongTerm -> Color(0xFFFFF8E1)
        isClaimed -> Color(0xFFE8F5E9)
        def.isLongTerm -> Color(0xFFFDFAFF)
        else -> Color.White
    }

    val cardModifier = if (def.isLongTerm) {
        Modifier
            .fillMaxWidth()
            .border(
                width = if (isClaimed || isReadyToClaim) 2.dp else 1.2.dp,
                color = if (isClaimed || isReadyToClaim) LegendaryGold else SoftPurple.copy(alpha = 0.45f),
                shape = RoundedCornerShape(20.dp)
            )
    } else {
        Modifier.fillMaxWidth()
    }

    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (def.isLongTerm) 4.dp else 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            def.isLongTerm && isClaimed -> LegendaryGold.copy(alpha = 0.28f)
                            def.isLongTerm -> LegendaryPurple.copy(alpha = 0.14f)
                            isClaimed -> MintGreen.copy(alpha = 0.2f)
                            isReadyToClaim -> SunnyYellow.copy(alpha = 0.3f)
                            else -> Color(0xFFECEFF1)
                        }
                    )
                    .then(
                        if (def.isLongTerm) {
                            Modifier.border(1.5.dp, LegendaryGold, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = def.medalEmoji, fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (def.isLongTerm) {
                    Text(
                        text = "★ GRED LEGENDA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = LegendaryGold
                    )
                }
                Text(
                    text = def.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (def.isLongTerm) LegendaryPurple else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = def.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = when {
                        isClaimed && def.isLongTerm -> LegendaryGold
                        isClaimed -> MintGreen
                        def.isLongTerm -> LegendaryPurple
                        else -> SkyBlue
                    },
                    trackColor = Color(0xFFE0E0E0)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$clampedProgress / ${def.target}",
                    fontSize = 11.sp,
                    fontWeight = if (def.isLongTerm) FontWeight.Bold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            when {
                isClaimed -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Sudah Dituntut",
                            tint = if (def.isLongTerm) LegendaryGold else MintGreen,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "Dituntut",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (def.isLongTerm) LegendaryPurple else MintGreen
                        )
                    }
                }
                isReadyToClaim -> {
                    Button(
                        onClick = onClaim,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (def.isLongTerm) LegendaryGold else SunnyYellow
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Claim",
                            color = Color(0xFF3E2723),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
                else -> {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Terkunci",
                        tint = Color(0xFFB0BEC5),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileEditorDialog(
    dialogTitle: String,
    initialName: String,
    initialAvatar: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, avatar: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedAvatar by remember { mutableStateOf(initialAvatar) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 20) name = it },
                    label = { Text("Nama Pemain") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Pilih Avatar:",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 14.sp
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AvatarCatalog.emojis) { emoji ->
                        val isSelected = emoji == selectedAvatar
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) SunnyYellow.copy(alpha = 0.35f)
                                    else Color(0xFFF3EFE6)
                                )
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) WarmOrange else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedAvatar = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 24.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, selectedAvatar) },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun MedalUnlockedDialog(
    achievement: AchievementDef,
    onDismiss: () -> Unit
) {
    val scale = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sparkle")
    val sparklePulse by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val isLegendary = achievement.isLongTerm

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale.value),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isLegendary) {
                                listOf(Color(0xFFFFF3C4), Color(0xFFF3E5F5), Color.White)
                            } else {
                                listOf(Color(0xFFFFF8E1), Color.White)
                            }
                        )
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isLegendary) "TAHNIAH, LEGENDA!" else "TAHNIAH!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (isLegendary) LegendaryPurple else WarmOrange,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isLegendary) "Pingat Jangka Panjang Diperolehi!" else "Pingat Baharu Diperolehi!",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier.size(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = size.minDimension * 0.44f * sparklePulse
                        val sparkleColors = if (isLegendary) {
                            listOf(LegendaryGold, LegendaryPurple, WarmOrange, SkyBlue)
                        } else {
                            listOf(SunnyYellow, WarmOrange, SkyBlue, MintGreen)
                        }
                        for (i in 0 until 8) {
                            val angle = (i * 45.0) * PI / 180.0
                            val x = center.x + (radius * cos(angle)).toFloat()
                            val y = center.y + (radius * sin(angle)).toFloat()
                            drawCircle(
                                color = sparkleColors[i % sparkleColors.size],
                                radius = if (i % 2 == 0) 7.5f else 5f,
                                center = Offset(x, y)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(
                                if (isLegendary) LegendaryGold.copy(alpha = 0.32f)
                                else SunnyYellow.copy(alpha = 0.28f)
                            )
                            .border(
                                width = if (isLegendary) 3.5.dp else 3.dp,
                                color = if (isLegendary) LegendaryGold else SunnyYellow,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = achievement.medalEmoji, fontSize = 46.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = achievement.medalName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isLegendary) LegendaryPurple else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = achievement.title,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLegendary) LegendaryPurple else MintGreen
                    )
                ) {
                    Text(
                        text = if (isLegendary) "Luar Biasa!" else "Hebat!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
