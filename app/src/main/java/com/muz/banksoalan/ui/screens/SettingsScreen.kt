package com.muz.banksoalan.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muz.banksoalan.BuildConfig
import com.muz.banksoalan.data.ApkDownloadProgress
import com.muz.banksoalan.data.ApkDownloadStatus
import com.muz.banksoalan.data.ApkUpdateInfo
import com.muz.banksoalan.data.DevSecurityManager
import com.muz.banksoalan.data.GitHubImagePublisher
import com.muz.banksoalan.data.LastUpdateRecord
import com.muz.banksoalan.data.QuestionImageRepository
import com.muz.banksoalan.data.QuestionRepository
import com.muz.banksoalan.data.UpdateManager
import com.muz.banksoalan.model.CategoryCatalog
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.theme.DeepSkyBlue
import com.muz.banksoalan.ui.theme.MintGreen
import com.muz.banksoalan.ui.theme.SkyBlue
import com.muz.banksoalan.ui.theme.WarmOrange
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SettingsScreen(
    bgmEnabled: Boolean,
    sfxEnabled: Boolean,
    onToggleBgm: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    updateManager: UpdateManager,
    questionRepository: QuestionRepository,
    questionImageRepository: QuestionImageRepository,
    devSecurityManager: DevSecurityManager,
    gitHubImagePublisher: GitHubImagePublisher,
    apkDownloadProgress: ApkDownloadProgress,
    onStartApkDownload: (ApkUpdateInfo) -> Unit,
    onInstallApk: (File) -> Unit,
    onPlayClick: () -> Unit,
    onOpenVectorGallery: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateStatusText by remember { mutableStateOf<String?>(null) }
    var pendingApkInfo by remember { mutableStateOf<ApkUpdateInfo?>(null) }
    var lastUpdateRecord by remember { mutableStateOf(updateManager.loadLastUpdateRecord()) }
    var showAllSyncedTopics by remember { mutableStateOf(false) }

    var showPinDialog by remember { mutableStateOf(false) }
    var showDevMenuDialog by remember { mutableStateOf(false) }

    val isApkDownloading = apkDownloadProgress.status == ApkDownloadStatus.DOWNLOADING
    val isApkReadyToInstall = apkDownloadProgress.status == ApkDownloadStatus.COMPLETED &&
        apkDownloadProgress.downloadedFile != null

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Tab 2
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SkyBlue, DeepSkyBlue)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Column {
                Text(
                    text = "Info & Tetapan",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Versi Semasa: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Bahagian Kemas Kini Manual (OTA Bank Soalan, Gambar & Vektor + Nota Keluaran + Pasang APK)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = SkyBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kemas Kini Aplikasi & Bank Soalan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Text(
                        text = "Semak versi APK baharu serta segerakkan soalan, gambar, dan vektor terkini secara automatik. Muat turun APK berjalan di latar belakang walaupun skrin dimatikan.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = {
                            onPlayClick()
                            if (!isCheckingUpdate) {
                                isCheckingUpdate = true
                                updateStatusText = "Menyemak kemas kini di GitHub..."
                                scope.launch {
                                    val result = updateManager.checkAllUpdates()
                                    isCheckingUpdate = false
                                    result.onSuccess { res ->
                                        updateStatusText = res.summaryMessage
                                        pendingApkInfo = res.apkUpdate
                                        lastUpdateRecord = res.lastUpdateRecord
                                        showAllSyncedTopics = false
                                    }.onFailure { err ->
                                        updateStatusText = err.message ?: "Gagal menyemak kemas kini."
                                    }
                                }
                            }
                        },
                        enabled = !isCheckingUpdate && !isApkDownloading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
                    ) {
                        if (isCheckingUpdate) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Menyemak...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Semak Kemas Kini Manual", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    if (!updateStatusText.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF3F8FC))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = updateStatusText!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepSkyBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Kotak Kemas Kini Terakhir (Kekal dipaparkan walaupun aplikasi sudah terkini & ketika luar talian)
                    if (lastUpdateRecord.hasData) {
                        LastUpdateSummaryBox(
                            record = lastUpdateRecord,
                            showAllTopics = showAllSyncedTopics,
                            onToggleShowAllTopics = {
                                onPlayClick()
                                showAllSyncedTopics = !showAllSyncedTopics
                            }
                        )
                    }

                    // A. Paparan Bar Kemajuan Semasa Muat Turun APK Berjalan
                    if (isApkDownloading) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE3F2FD))
                                .border(1.5.dp, SkyBlue, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (apkDownloadProgress.versionName.isNotBlank()) {
                                        "Memuat turun v${apkDownloadProgress.versionName}..."
                                    } else {
                                        "Memuat turun kemas kini APK..."
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepSkyBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (apkDownloadProgress.progressPercent >= 0) {
                                        "${apkDownloadProgress.progressPercent}%"
                                    } else {
                                        "Menyambung..."
                                    },
                                    color = DeepSkyBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }

                            if (apkDownloadProgress.progressPercent >= 0) {
                                LinearProgressIndicator(
                                    progress = { (apkDownloadProgress.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = DeepSkyBlue,
                                    trackColor = Color.White
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = DeepSkyBlue,
                                    trackColor = Color.White
                                )
                            }

                            val sizeText = if (apkDownloadProgress.totalBytes > 0L) {
                                "${UpdateManager.formatBytes(apkDownloadProgress.bytesDownloaded)} / ${UpdateManager.formatBytes(apkDownloadProgress.totalBytes)}"
                            } else if (apkDownloadProgress.bytesDownloaded > 0L) {
                                "${UpdateManager.formatBytes(apkDownloadProgress.bytesDownloaded)} dimuat turun"
                            } else {
                                "Menyediakan fail muat turun..."
                            }
                            Text(
                                text = "$sizeText • Berjalan di latar belakang walaupun skrin dimatikan.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 12.sp,
                                color = Color(0xFF455A64)
                            )
                        }
                    }

                    // B. Paparan Selesai Muat Turun + Butang 'Pasang APK Sekarang'
                    if (isApkReadyToInstall) {
                        val readyFile = apkDownloadProgress.downloadedFile!!
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE8F5E9))
                                .border(1.5.dp, MintGreen, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selesai",
                                        tint = MintGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Muat Turun Selesai!",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFF1B5E20),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                }
                                Text(
                                    text = "100%",
                                    color = Color(0xFF1B5E20),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }

                            LinearProgressIndicator(
                                progress = { 1f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = MintGreen,
                                trackColor = Color.White
                            )

                            val verLabel = if (apkDownloadProgress.versionName.isNotBlank()) {
                                "v${apkDownloadProgress.versionName} "
                            } else {
                                ""
                            }
                            Text(
                                text = "Fail APK ${verLabel}(${UpdateManager.formatBytes(readyFile.length())}) sedia dipasang pada peranti anda.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 13.sp,
                                color = Color(0xFF2E7D32)
                            )

                            Button(
                                onClick = {
                                    onPlayClick()
                                    if (!updateManager.canRequestInstallPackages()) {
                                        Toast.makeText(
                                            context,
                                            "Sila benarkan pemasangan aplikasi daripada sumber ini terlebih dahulu.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                        updateManager.openInstallPermissionSettings(context)
                                    } else {
                                        onInstallApk(readyFile)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                            ) {
                                Icon(imageVector = Icons.Rounded.Download, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pasang APK Sekarang",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    // C. Paparan Ralat Muat Turun (Jika Gagal)
                    if (apkDownloadProgress.status == ApkDownloadStatus.FAILED && !apkDownloadProgress.errorMessage.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFFEBEE))
                                .border(1.dp, Color(0xFFEF9A9A), RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = apkDownloadProgress.errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFC62828),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // D. Kad Versi Baharu Tersedia
                    pendingApkInfo?.let { apk ->
                        val sameVersionAlreadyReady = isApkReadyToInstall &&
                            apkDownloadProgress.versionCode == apk.versionCode
                        if (!sameVersionAlreadyReady) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFFFF8E1))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Versi Baharu v${apk.versionName} Tersedia!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmOrange,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (apk.releaseNotes.isNotBlank()) {
                                    Text(
                                        text = apk.releaseNotes,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Button(
                                    onClick = {
                                        onPlayClick()
                                        if (!updateManager.canRequestInstallPackages()) {
                                            Toast.makeText(
                                                context,
                                                "Sila benarkan pemasangan aplikasi daripada sumber ini terlebih dahulu.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            updateManager.openInstallPermissionSettings(context)
                                        } else {
                                            onStartApkDownload(apk)
                                            updateStatusText = "Muat turun APK v${apk.versionName} dimulakan. Kemajuan dipaparkan di bawah."
                                        }
                                    },
                                    enabled = !isApkDownloading,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange)
                                ) {
                                    Icon(imageVector = Icons.Rounded.Download, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isApkDownloading) "Sedang Memuat Turun..." else "Muat Turun Kemas Kini APK",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Tetapan Bunyi (BGM & SFX)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = MintGreen
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tetapan Bunyi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Muzik Latar Lembut (BGM)", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = bgmEnabled, onCheckedChange = onToggleBgm)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Kesan Bunyi (SFX)", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = sfxEnabled, onCheckedChange = onToggleSfx)
                    }
                }
            }

            // 3. Kredit kepada Pencipta + Pautan GitHub
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Kredit Pencipta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Dibangunkan oleh: MuzRC",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepSkyBlue
                    )
                    Text(
                        text = "Terima kasih kerana menggunakan aplikasi Bank Soalan ini! Semoga ia menjadi teman belajar yang menyeronokkan dan bermanfaat buat anak-anak kita. Jika terdapat sebarang kesilapan fakta, ejaan, atau masalah teknikal, sila hubungi pembangun aplikasi di GitHub dengan meninggalkan komen.",
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 21.sp
                    )
                    OutlinedButton(
                        onClick = {
                            onPlayClick()
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(UpdateManager.GITHUB_REPO_URL))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buka GitHub (MuzRC/Bank-Soalan)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 4. Bahagian Bawah Sekali: Ikon Gear Kecil untuk Dev Menu (Disulitkan PIN)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onPlayClick()
                        showPinDialog = true
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFECEFF1))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Dev Menu",
                        tint = Color(0xFF78909C),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (showPinDialog) {
        DevPinDialog(
            devSecurityManager = devSecurityManager,
            onDismiss = { showPinDialog = false },
            onUnlocked = {
                showPinDialog = false
                showDevMenuDialog = true
            }
        )
    }

    if (showDevMenuDialog) {
        DevMenuDialog(
            questionRepository = questionRepository,
            questionImageRepository = questionImageRepository,
            devSecurityManager = devSecurityManager,
            gitHubImagePublisher = gitHubImagePublisher,
            onDismiss = { showDevMenuDialog = false },
            onOpenVectorGallery = {
                showDevMenuDialog = false
                onOpenVectorGallery()
            }
        )
    }
}

@Composable
private fun LastUpdateSummaryBox(
    record: LastUpdateRecord,
    showAllTopics: Boolean,
    onToggleShowAllTopics: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFBF8F1))
            .border(1.dp, Color(0xFFE7DFCF), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = DeepSkyBlue,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Kemas Kini Terakhir",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = DeepSkyBlue
            )
        }

        if (record.apkVersionName.isNotBlank()) {
            val buildLabel = if (record.apkVersionCode > 0) " (Build ${record.apkVersionCode})" else ""
            val dateSuffix = if (record.apkUpdatedAt.isNotBlank()) " • ${record.apkUpdatedAt}" else ""
            Text(
                text = "Aplikasi: v${record.apkVersionName}$buildLabel$dateSuffix",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color(0xFF263238)
            )
        }

        if (record.apkReleaseNotes.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Nota Keluaran",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = WarmOrange
                )
                Text(
                    text = record.apkReleaseNotes,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = Color(0xFF37474F)
                )
            }
        }

        HorizontalDivider(color = Color(0xFFE7DFCF))

        Text(
            text = "Segerakan Bank Soalan, Gambar & Vektor (OTA)",
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MintGreen
        )

        val bankCountLine = buildString {
            if (record.totalManifestFiles > 0) {
                append("${record.totalManifestFiles} fail sub-topik")
                if (record.totalManifestQuestions > 0) {
                    append(" (${record.totalManifestQuestions} soalan)")
                }
            }
            if (record.totalManifestImages > 0) {
                if (isNotEmpty()) append(" • ")
                append("${record.totalManifestImages} gambar WebP")
            }
            if (record.totalManifestVectors > 0) {
                if (isNotEmpty()) append(" • ")
                append("${record.totalManifestVectors} vektor OTA")
            }
            if (record.lastCheckedAt.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append("Disemak pada ${record.lastCheckedAt}")
            }
        }
        if (bankCountLine.isNotEmpty()) {
            Text(
                text = bankCountLine,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp,
                color = Color(0xFF546E7A)
            )
        }

        if (record.lastSyncedSubTopics.isNotEmpty()) {
            val syncedHeader = if (record.lastSyncedAt.isNotBlank()) {
                "Sub-topik Terkini Dikemas Kini (${record.lastSyncedSubTopics.size} fail • ${record.lastSyncedAt}):"
            } else {
                "Sub-topik Terkini Dikemas Kini (${record.lastSyncedSubTopics.size} fail):"
            }
            Text(
                text = syncedHeader,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF37474F)
            )

            val visibleTopics = if (showAllTopics || record.lastSyncedSubTopics.size <= 5) {
                record.lastSyncedSubTopics
            } else {
                record.lastSyncedSubTopics.take(5)
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                visibleTopics.forEach { topic ->
                    Text(
                        text = "• $topic",
                        fontSize = 12.sp,
                        color = Color(0xFF455A64)
                    )
                }
            }

            if (record.lastSyncedSubTopics.size > 5) {
                Text(
                    text = if (showAllTopics) {
                        "Sembunyikan senarai"
                    } else {
                        "Lihat semua ${record.lastSyncedSubTopics.size} sub-topik..."
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SkyBlue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleShowAllTopics)
                        .padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun DevPinDialog(
    devSecurityManager: DevSecurityManager,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = SkyBlue
            )
        },
        title = { Text("Akses Dev Menu", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Masukkan kod PIN pembangun (disulitkan SHA-256).",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        if (it.length <= 12) {
                            pinInput = it
                            errorMsg = null
                        }
                    },
                    label = { Text("Kod PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = errorMsg != null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = Color(0xFFD32F2F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (devSecurityManager.verifyPin(pinInput)) {
                        onUnlocked()
                    } else {
                        errorMsg = "Kod PIN salah!"
                    }
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Masuk")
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
private fun DevMenuDialog(
    questionRepository: QuestionRepository,
    questionImageRepository: QuestionImageRepository,
    devSecurityManager: DevSecurityManager,
    gitHubImagePublisher: GitHubImagePublisher,
    onDismiss: () -> Unit,
    onOpenVectorGallery: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allSubs: List<SubCategory> = remember {
        CategoryCatalog.mainCategories.flatMap { it.subCategories }
    }
    var selectedSub by remember { mutableStateOf(allSubs.first()) }
    var refreshTick by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var newPinInput by remember { mutableStateOf("") }

    // Keadaan Token GitHub (PAT)
    var tokenInput by remember { mutableStateOf("") }
    var tokenRefreshTick by remember { mutableIntStateOf(0) }
    var isTestingToken by remember { mutableStateOf(false) }
    var tokenStatusMsg by remember { mutableStateOf<String?>(null) }
    var tokenStatusIsError by remember { mutableStateOf(false) }

    val maskedToken = remember(tokenRefreshTick) {
        devSecurityManager.getMaskedGitHubToken()
    }
    val hasSavedToken = maskedToken != null

    val currentBank = remember(selectedSub.jsonRelativePath, refreshTick) {
        questionRepository.loadQuestionBank(selectedSub.jsonRelativePath)
    }
    val hasOverride = remember(selectedSub.jsonRelativePath, refreshTick) {
        questionRepository.hasOverride(selectedSub.jsonRelativePath)
    }
    val devDraftCount = remember(refreshTick, questionImageRepository.currentRevision()) {
        questionImageRepository.getDevDraftCount()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val raw = questionRepository.getRawJson(selectedSub.jsonRelativePath)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(raw.toByteArray(Charsets.UTF_8))
                }
                statusMessage = "Berjaya muat turun / eksport ${selectedSub.id}.json (${currentBank.soalan.size} soalan)."
            } catch (e: Exception) {
                statusMessage = "Gagal eksport JSON: ${e.message}"
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val raw = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    ?: throw IllegalStateException("Tidak dapat membaca fail.")
                val result = questionRepository.validateAndSaveOverride(selectedSub.jsonRelativePath, raw)
                result.onSuccess { count ->
                    refreshTick += 1
                    statusMessage = "Berjaya muat naik! $count soalan sah disimpan untuk ${selectedSub.title}."
                }.onFailure { err ->
                    statusMessage = err.message ?: "Format JSON tidak sah."
                }
            } catch (e: Exception) {
                statusMessage = "Gagal baca fail: ${e.message}"
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = null,
                tint = WarmOrange
            )
        },
        title = { Text("Dev Menu — Pengurus JSON & Gambar", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pilih Sub-Kategori:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allSubs, key = { it.id }) { sub ->
                        val isChosen = sub.id == selectedSub.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isChosen) sub.accentColor else Color(0xFFF3EFE6))
                                .border(
                                    width = if (isChosen) 2.dp else 1.dp,
                                    color = if (isChosen) sub.accentColor else Color(0xFFE0D8C8),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selectedSub = sub
                                    statusMessage = null
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${sub.emoji} ${sub.title}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF3EFE6))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Fail Aktif: ${selectedSub.jsonRelativePath}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Sumber: ${currentBank.sourceLabel}",
                            fontSize = 12.sp,
                            color = DeepSkyBlue
                        )
                        Text(
                            text = "Jumlah Soalan: ${currentBank.soalan.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MintGreen
                        )
                    }
                }

                Button(
                    onClick = { exportLauncher.launch("${selectedSub.id}.json") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue)
                ) {
                    Icon(imageVector = Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Muat Turun JSON Semasa", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                ) {
                    Icon(imageVector = Icons.Rounded.Upload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Muat Naik JSON Baharu", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        val deleted = questionRepository.resetOverride(selectedSub.jsonRelativePath)
                        refreshTick += 1
                        statusMessage = if (deleted) {
                            "Fail kemas kini tempatan dipadam. Kembali ke bank soalan asal."
                        } else {
                            "Sedang menggunakan bank soalan asal."
                        }
                    },
                    enabled = hasOverride,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.RestartAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tetap Semula ke Bank Asal", fontWeight = FontWeight.Bold)
                }

                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage!!,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepSkyBlue,
                        textAlign = TextAlign.Start
                    )
                }

                HorizontalDivider()

                // Bahagian Pengurusan Gambar & Vektor Soalan
                Text(
                    text = "Pengurusan Gambar & Vektor Soalan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Button(
                    onClick = onOpenVectorGallery,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange)
                ) {
                    Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (devDraftCount > 0) {
                            "Pengurus Gambar Soalan ($devDraftCount draf)"
                        } else {
                            "Pengurus Gambar Soalan"
                        },
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                HorizontalDivider()

                // Bahagian Token GitHub (PAT) Tersulit untuk Push OTA Gambar & Vektor
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = DeepSkyBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Token GitHub (PAT)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (hasSavedToken) Color(0xFFE8F5E9) else Color(0xFFECEFF1))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (hasSavedToken) "Tersulit AES-GCM" else "Belum Ditetapkan",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (hasSavedToken) Color(0xFF2E7D32) else Color(0xFF607D8B)
                        )
                    }
                }

                Text(
                    text = "Gunakan Fine-grained PAT khas untuk repositori MuzRC/Bank-Soalan dengan kebenaran Contents (Read and write). Token disimpan secara tersulit pada peranti ini sahaja.",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Color(0xFF546E7A)
                )

                if (maskedToken != null) {
                    Text(
                        text = "Token aktif: $maskedToken",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }

                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = {
                        tokenInput = it
                        tokenStatusMsg = null
                    },
                    label = { Text("Tampal Token (github_pat_...)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val ok = devSecurityManager.saveGitHubToken(tokenInput)
                            if (ok) {
                                tokenInput = ""
                                tokenRefreshTick += 1
                                tokenStatusIsError = false
                                tokenStatusMsg = "Token GitHub berjaya disulitkan dan disimpan."
                            } else {
                                tokenStatusIsError = true
                                tokenStatusMsg = "Token terlalu pendek atau tidak sah."
                            }
                        },
                        enabled = tokenInput.trim().length >= 16 && !isTestingToken,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                    ) {
                        Text("Simpan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val candidate = tokenInput.trim().ifEmpty {
                                devSecurityManager.getGitHubToken().orEmpty()
                            }
                            if (candidate.isEmpty()) {
                                tokenStatusIsError = true
                                tokenStatusMsg = "Tiada token untuk diuji."
                                return@OutlinedButton
                            }
                            isTestingToken = true
                            tokenStatusIsError = false
                            tokenStatusMsg = "Menguji sambungan GitHub..."
                            scope.launch {
                                val res = gitHubImagePublisher.testConnection(candidate)
                                isTestingToken = false
                                res.onSuccess { msg ->
                                    tokenStatusIsError = false
                                    tokenStatusMsg = msg
                                }.onFailure { err ->
                                    tokenStatusIsError = true
                                    tokenStatusMsg = err.message ?: "Gagal mengesahkan token."
                                }
                            }
                        },
                        enabled = !isTestingToken && (hasSavedToken || tokenInput.trim().isNotEmpty()),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        if (isTestingToken) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Uji", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            devSecurityManager.clearGitHubToken()
                            tokenInput = ""
                            tokenRefreshTick += 1
                            tokenStatusIsError = false
                            tokenStatusMsg = "Token GitHub telah dipadam daripada peranti."
                        },
                        enabled = hasSavedToken && !isTestingToken,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Padam Token",
                            tint = if (hasSavedToken) Color(0xFFD32F2F) else Color(0xFFB0BEC5),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (!tokenStatusMsg.isNullOrBlank()) {
                    Text(
                        text = tokenStatusMsg!!,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (tokenStatusIsError) Color(0xFFC62828) else Color(0xFF2E7D32)
                    )
                }

                HorizontalDivider()

                Text(
                    text = "Keselamatan PIN Dev",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { if (it.length <= 12) newPinInput = it },
                        label = { Text("PIN Baharu") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (devSecurityManager.updatePin(newPinInput)) {
                                newPinInput = ""
                                statusMessage = "PIN Dev berjaya dikemas kini dan disulitkan."
                            } else {
                                statusMessage = "PIN mestilah sekurang-kurangnya 4 aksara."
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tukar")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}
