package com.muz.banksoalan.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DriveFolderUpload
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muz.banksoalan.data.BulkDraftImportResult
import com.muz.banksoalan.data.DevSecurityManager
import com.muz.banksoalan.data.ExportZipSummary
import com.muz.banksoalan.data.GitHubImagePublisher
import com.muz.banksoalan.data.PublishProgressState
import com.muz.banksoalan.data.PublishResultSummary
import com.muz.banksoalan.data.QuestionImageRepository
import com.muz.banksoalan.data.QuestionMediaStatus
import com.muz.banksoalan.data.QuestionRepository
import com.muz.banksoalan.data.UpdateManager
import com.muz.banksoalan.model.CategoryCatalog
import com.muz.banksoalan.model.MainCategory
import com.muz.banksoalan.model.QuizQuestion
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.components.QuestionImageView
import com.muz.banksoalan.ui.theme.DeepSkyBlue
import com.muz.banksoalan.ui.theme.MintGreen
import com.muz.banksoalan.ui.theme.SkyBlue
import com.muz.banksoalan.ui.theme.SoftPurple
import com.muz.banksoalan.ui.theme.WarmOrange
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class PicturedQuestionRef(
    val mainCategory: MainCategory,
    val subCategory: SubCategory,
    val question: QuizQuestion
)

private data class ManagedImageGroup(
    val imageKey: String,
    val categoryId: String,
    val categoryTitle: String,
    val categoryEmoji: String,
    val questions: List<PicturedQuestionRef>
)

private enum class ImageStatusFilter(val label: String) {
    ALL("Semua"),
    DRAFT("Ada Draf"),
    OTA_OFFICIAL("OTA / Rasmi"),
    VECTOR_ONLY("Vektor Asal")
}

private val KNOWN_VECTOR_KEYS = listOf(
    "rbt_mudah_terbakar", "rbt_beracun", "rbt_voltan_tinggi", "rbt_pemadam_api",
    "rbt_jahitan_jelujur", "rbt_jahitan_kia", "rbt_jahitan_insang_pari",
    "rbt_carta_terminal", "rbt_carta_proses", "rbt_carta_pilihan",
    "rbt_litar_sel_kering", "rbt_litar_suis", "rbt_litar_led", "rbt_litar_perintang",
    "sej_jalur_gemilang", "sej_bunga_raya", "sej_keris", "sej_a_famosa",
    "sej_batu_bersurat", "sej_alat_batu", "sej_kapal_layar", "sej_tengkolok_diraja",
    "pjpk_piramid_makanan", "pjpk_pinggan_sihat", "pjpk_lintasan_belang",
    "pjpk_dilarang_berenang", "pjpk_peti_cemas", "pjpk_larangan_merokok",
    "psv_roda_warna", "psv_garisan_beralun", "psv_garisan_zig_zag", "psv_anyaman_kelarai",
    "psv_not_semibrif", "psv_not_minim", "psv_not_krocet", "psv_not_kuaver",
    "am_bendera_sabah", "am_bendera_sarawak", "am_menara_petronas", "am_bunga_rafflesia",
    "am_pola_bentuk", "am_pola_putaran", "am_pola_bilangan", "am_pola_warna",
    "sains_sistem_suria", "sains_bentuk_muka_bumi", "sains_jenis_tanah",
    "sains_kitaran_air", "sains_arah_bayang", "sains_siang_malam", "sains_fasa_bulan",
    "sains_gerhana_bulan", "sains_gerhana_matahari", "sains_buruj_biduk",
    "sains_buruj_pari", "sains_buruj_belantik"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VectorGalleryScreen(
    questionRepository: QuestionRepository,
    questionImageRepository: QuestionImageRepository,
    devSecurityManager: DevSecurityManager,
    gitHubImagePublisher: GitHubImagePublisher,
    onPlayClick: () -> Unit = {},
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoading by remember { mutableStateOf(true) }
    var allGroups by remember { mutableStateOf<List<ManagedImageGroup>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("all") }
    var selectedStatusFilter by remember { mutableStateOf(ImageStatusFilter.ALL) }
    var imageRefreshTick by remember { mutableIntStateOf(0) }

    var pendingImageUploadKey by remember { mutableStateOf<String?>(null) }
    var pendingVectorUploadKey by remember { mutableStateOf<String?>(null) }
    var pendingXmlDownloadKey by remember { mutableStateOf<String?>(null) }
    var pendingXmlDownloadText by remember { mutableStateOf<String?>(null) }
    var busyImageKey by remember { mutableStateOf<String?>(null) }
    var previewGroup by remember { mutableStateOf<ManagedImageGroup?>(null) }
    var resetConfirmKey by remember { mutableStateOf<String?>(null) }
    var showPasteXmlDialog by remember { mutableStateOf(false) }
    var pasteXmlContent by remember { mutableStateOf("") }
    var targetPasteKey by remember { mutableStateOf<String?>(null) }

    // Keadaan Muat Naik Pukal (.zip / .xml / Gambar)
    var isBulkImporting by remember { mutableStateOf(false) }
    var bulkImportResult by remember { mutableStateOf<BulkDraftImportResult?>(null) }

    // Keadaan Hantar ke GitHub (OTA) & Eksport ZIP
    var isPublishing by remember { mutableStateOf(false) }
    var publishProgress by remember { mutableStateOf(PublishProgressState()) }
    var showPublishConfirmDialog by remember { mutableStateOf(false) }
    var showMissingTokenDialog by remember { mutableStateOf(false) }
    var publishResultSummary by remember { mutableStateOf<PublishResultSummary?>(null) }
    var exportedZipSummary by remember { mutableStateOf<ExportZipSummary?>(null) }
    var isExportingZip by remember { mutableStateOf(false) }

    BackHandler(enabled = !isPublishing && !isBulkImporting, onBack = onNavigateBack)

    // Imbas semua bank soalan JSON secara latar belakang untuk mendapatkan soalan bergambar
    LaunchedEffect(Unit) {
        isLoading = true
        val scanned = withContext(Dispatchers.IO) {
            scanPicturedQuestions(questionRepository, questionImageRepository)
        }
        allGroups = scanned
        isLoading = false
    }

    // Pemilih Fail Pukal (1 fail .zip atau banyak fail .xml / gambar serentak)
    val bulkMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            isBulkImporting = true
            val validKeys = allGroups.map { it.imageKey }.toSet()
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    questionImageRepository.importBulkDevDraftsFromUris(uris, validKeys)
                }
                isBulkImporting = false
                if (result.totalImportedCount > 0) {
                    imageRefreshTick += 1
                }
                bulkImportResult = result
            }
        }
    }

    // Pemilih Fail Gambar (WebP / PNG / JPG)
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val targetKey = pendingImageUploadKey
        pendingImageUploadKey = null
        if (uri != null && !targetKey.isNullOrBlank()) {
            busyImageKey = targetKey
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    questionImageRepository.saveDevDraftFromUri(uri, targetKey)
                }
                busyImageKey = null
                result.onSuccess { savedFile ->
                    imageRefreshTick += 1
                    val sizeText = UpdateManager.formatBytes(savedFile.length())
                    Toast.makeText(
                        context,
                        "Gambar '$targetKey' disimpan sebagai draf WebP ($sizeText).",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.message ?: "Gagal memuat naik gambar.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Pemilih Fail Vektor XML (.xml)
    val vectorPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val targetKey = pendingVectorUploadKey
        pendingVectorUploadKey = null
        if (uri != null && !targetKey.isNullOrBlank()) {
            busyImageKey = targetKey
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    questionImageRepository.saveDevVectorDraftFromUri(uri, targetKey)
                }
                busyImageKey = null
                result.onSuccess { savedFile ->
                    imageRefreshTick += 1
                    val sizeText = UpdateManager.formatBytes(savedFile.length())
                    Toast.makeText(
                        context,
                        "Vektor '$targetKey.xml' disahkan dan disimpan sebagai draf ($sizeText).",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.message ?: "Gagal memuat naik fail vektor XML.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Simpan Fail XML Vektor Bersih ke Storan Telefon
    val saveXmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/xml")
    ) { uri ->
        val key = pendingXmlDownloadKey
        val xmlContent = pendingXmlDownloadText
        pendingXmlDownloadKey = null
        pendingXmlDownloadText = null
        if (uri != null && !xmlContent.isNullOrBlank()) {
            scope.launch {
                val saved = gitHubImagePublisher.saveTextToUri(uri, xmlContent)
                saved.onSuccess {
                    Toast.makeText(
                        context,
                        "Fail XML bersih '${key ?: "vektor"}.xml' berjaya disimpan!",
                        Toast.LENGTH_LONG
                    ).show()
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.message ?: "Gagal menyimpan fail XML.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    // Eksport ZIP Gabungan (bank_soalan/gambar/ & bank_soalan/vektor/)
    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            isExportingZip = true
            scope.launch {
                val res = gitHubImagePublisher.exportAllDraftsToZip(uri)
                isExportingZip = false
                res.onSuccess { summary ->
                    exportedZipSummary = summary
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.message ?: "Gagal mengeksport ZIP.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    val totalQuestionsWithImages = remember(allGroups) {
        allGroups.sumOf { it.questions.size }
    }

    val draftWebpKeys = remember(allGroups, imageRefreshTick) {
        questionImageRepository.getDevWebpDraftKeys()
    }
    val draftVectorKeys = remember(allGroups, imageRefreshTick) {
        questionImageRepository.getDevVectorDraftKeys()
    }
    val allDraftKeys = remember(allGroups, imageRefreshTick) {
        questionImageRepository.getAllDevDraftKeys()
    }
    val draftCount = allDraftKeys.size

    val officialOtaCount = remember(allGroups, imageRefreshTick) {
        allGroups.count {
            when (questionImageRepository.getMediaStatus(it.imageKey)) {
                QuestionMediaStatus.OTA_WEBP,
                QuestionMediaStatus.OTA_VECTOR,
                QuestionMediaStatus.BUNDLED_WEBP,
                QuestionMediaStatus.BUNDLED_VECTOR -> true
                else -> false
            }
        }
    }

    val availableCategories = remember(allGroups) {
        allGroups
            .map { Triple(it.categoryId, it.categoryTitle, it.categoryEmoji) }
            .distinctBy { it.first }
    }

    val filteredGroups = remember(
        allGroups,
        searchQuery,
        selectedCategoryId,
        selectedStatusFilter,
        imageRefreshTick
    ) {
        val q = searchQuery.trim().lowercase()
        allGroups.filter { group ->
            val matchCat = selectedCategoryId == "all" || group.categoryId == selectedCategoryId
            val status = questionImageRepository.getMediaStatus(group.imageKey)
            val matchStatus = when (selectedStatusFilter) {
                ImageStatusFilter.ALL -> true
                ImageStatusFilter.DRAFT ->
                    status == QuestionMediaStatus.DEV_DRAFT_WEBP || status == QuestionMediaStatus.DEV_DRAFT_VECTOR
                ImageStatusFilter.OTA_OFFICIAL ->
                    status == QuestionMediaStatus.OTA_WEBP ||
                        status == QuestionMediaStatus.OTA_VECTOR ||
                        status == QuestionMediaStatus.BUNDLED_WEBP ||
                        status == QuestionMediaStatus.BUNDLED_VECTOR
                ImageStatusFilter.VECTOR_ONLY -> status == QuestionMediaStatus.VECTOR_ORIGINAL
            }
            val matchSearch = if (q.isEmpty()) {
                true
            } else {
                group.imageKey.lowercase().contains(q) ||
                    group.categoryTitle.lowercase().contains(q) ||
                    group.questions.any { ref ->
                        ref.question.id.lowercase().contains(q) ||
                            ref.question.soalan.lowercase().contains(q) ||
                            ref.subCategory.title.lowercase().contains(q)
                    }
            }
            matchCat && matchStatus && matchSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pengurus Gambar Soalan",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "${allGroups.size} kunci rajah • $totalQuestionsWithImages soalan bergambar",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { if (!isPublishing && !isBulkImporting) onNavigateBack() },
                        enabled = !isPublishing && !isBulkImporting
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepSkyBlue,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = SkyBlue)
                    Text(
                        text = "Mengimbas semua soalan bergambar...",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF6F8FB)),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Kad Ringkasan, Muat Naik Pukal & Panel Hantar Kemas Kini Akhir ke Pengguna
                item(key = "summary_card") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = DeepSkyBlue
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Mod Pembangun (Dev Mode)",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = DeepSkyBlue
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (draftCount > 0) WarmOrange.copy(alpha = 0.16f)
                                            else MintGreen.copy(alpha = 0.16f)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (draftCount > 0) "$draftCount Draf Belum Dihantar" else "Tiada Draf",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (draftCount > 0) Color(0xFFE65100) else Color(0xFF2E7D32)
                                    )
                                }
                            }

                            Text(
                                text = "Muat naik secara pukal menggunakan fail .zip atau pilih banyak fail .xml / gambar sekali gus — sistem akan memadankan nama fail dengan kunci rajah secara automatik.",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = Color(0xFF455A64)
                            )

                            // Butang Muat Naik Pukal (.zip / .xml / Gambar)
                            Button(
                                onClick = {
                                    onPlayClick()
                                    bulkMediaPickerLauncher.launch(
                                        arrayOf(
                                            "application/zip",
                                            "application/x-zip-compressed",
                                            "text/xml",
                                            "application/xml",
                                            "image/webp",
                                            "image/png",
                                            "image/jpeg",
                                            "*/*"
                                        )
                                    )
                                },
                                enabled = !isBulkImporting && !isPublishing && busyImageKey == null,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SoftPurple)
                            ) {
                                if (isBulkImporting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Memproses fail muat naik pukal...",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.DriveFolderUpload,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Muat Naik Pukal (.zip / .xml / Gambar)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            // Panel Hantar Kemas Kini (Muncul apabila ada draf tempatan atau sedang menghantar)
                            if (draftCount > 0 || isPublishing) {
                                val draftBreakdown = buildList {
                                    if (draftVectorKeys.isNotEmpty()) add("${draftVectorKeys.size} vektor XML")
                                    if (draftWebpKeys.isNotEmpty()) add("${draftWebpKeys.size} gambar WebP")
                                }.joinToString(" dan ")

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFFFF8E1))
                                        .border(1.dp, Color(0xFFFFCC80), RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (isPublishing) {
                                        val progressFrac = if (publishProgress.total > 0) {
                                            (publishProgress.current.toFloat() / publishProgress.total.toFloat()).coerceIn(0f, 1f)
                                        } else {
                                            0f
                                        }
                                        Text(
                                            text = "Menghantar kemas kini ke GitHub (${publishProgress.current} / ${publishProgress.total})...",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFBF360C)
                                        )
                                        LinearProgressIndicator(
                                            progress = { progressFrac },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(6.dp)),
                                            color = WarmOrange,
                                            trackColor = Color.White
                                        )
                                        val activeLabel = publishProgress.fileLabel.ifBlank { publishProgress.currentKey }
                                        if (activeLabel.isNotBlank()) {
                                            Text(
                                                text = "Fail semasa: $activeLabel",
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFF5D4037)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Sedia diterbitkan melalui OTA ($draftBreakdown) tanpa perlu membina semula APK.",
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = Color(0xFFBF360C),
                                            fontWeight = FontWeight.Bold
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    onPlayClick()
                                                    if (devSecurityManager.hasGitHubToken()) {
                                                        showPublishConfirmDialog = true
                                                    } else {
                                                        showMissingTokenDialog = true
                                                    }
                                                },
                                                enabled = !isExportingZip && !isBulkImporting,
                                                modifier = Modifier.weight(1.3f),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CloudUpload,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Hantar ke GitHub (OTA)",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    maxLines = 1
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    onPlayClick()
                                                    exportZipLauncher.launch(GitHubImagePublisher.DEFAULT_EXPORT_ZIP_NAME)
                                                },
                                                enabled = !isExportingZip && !isBulkImporting,
                                                modifier = Modifier.weight(0.95f),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                                            ) {
                                                if (isExportingZip) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.FolderZip,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text(
                                                        text = "Eksport ZIP",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Bar Carian & Cip Penapis
                item(key = "filter_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari kunci rajah, ID (contohnya PAM-005), atau teks soalan...", fontSize = 13.sp) },
                            leadingIcon = {
                                Icon(imageVector = Icons.Rounded.Search, contentDescription = "Cari")
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(imageVector = Icons.Rounded.Close, contentDescription = "Kosongkan")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Penapis Status
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ImageStatusFilter.entries) { filter ->
                                val isSelected = selectedStatusFilter == filter
                                val chipText = when (filter) {
                                    ImageStatusFilter.ALL -> "${filter.label} (${allGroups.size})"
                                    ImageStatusFilter.DRAFT -> "${filter.label} ($draftCount)"
                                    ImageStatusFilter.OTA_OFFICIAL -> "${filter.label} ($officialOtaCount)"
                                    ImageStatusFilter.VECTOR_ONLY -> filter.label
                                }
                                FilterChipPill(
                                    text = chipText,
                                    selected = isSelected,
                                    selectedColor = DeepSkyBlue,
                                    onClick = {
                                        onPlayClick()
                                        selectedStatusFilter = filter
                                    }
                                )
                            }
                        }

                        // Penapis Kategori
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item(key = "cat_all") {
                                FilterChipPill(
                                    text = "Semua Kategori",
                                    selected = selectedCategoryId == "all",
                                    selectedColor = MintGreen,
                                    onClick = {
                                        onPlayClick()
                                        selectedCategoryId = "all"
                                    }
                                )
                            }
                            items(availableCategories, key = { it.first }) { (catId, catTitle, catEmoji) ->
                                FilterChipPill(
                                    text = "$catEmoji $catTitle",
                                    selected = selectedCategoryId == catId,
                                    selectedColor = MintGreen,
                                    onClick = {
                                        onPlayClick()
                                        selectedCategoryId = catId
                                    }
                                )
                            }
                        }
                    }
                }

                // 3. Senarai Kad Gambar & Soalan Berkaitan
                if (filteredGroups.isEmpty()) {
                    item(key = "empty_state") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = Color(0xFF90A4AE),
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "Tiada gambar atau vektor sepadan dengan penapis semasa.",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF546E7A)
                                )
                            }
                        }
                    }
                } else {
                    items(filteredGroups, key = { it.imageKey }) { group ->
                        ManagedImageCard(
                            group = group,
                            imageRepository = questionImageRepository,
                            refreshToken = imageRefreshTick,
                            isBusy = busyImageKey == group.imageKey || isPublishing || isBulkImporting,
                            onUploadVectorClick = {
                                onPlayClick()
                                pendingVectorUploadKey = group.imageKey
                                vectorPickerLauncher.launch(
                                    arrayOf("text/xml", "application/xml", "text/plain", "*/*")
                                )
                            },
                            onUploadImageClick = {
                                onPlayClick()
                                pendingImageUploadKey = group.imageKey
                                imagePickerLauncher.launch(
                                    arrayOf("image/webp", "image/png", "image/jpeg", "image/*")
                                )
                            },
                            onPasteXmlClick = {
                                onPlayClick()
                                targetPasteKey = group.imageKey
                                pasteXmlContent = ""
                                showPasteXmlDialog = true
                            },
                            onDownloadXmlClick = {
                                onPlayClick()
                                busyImageKey = group.imageKey
                                scope.launch {
                                    val res = gitHubImagePublisher.fetchSourceVectorXml(group.imageKey)
                                    busyImageKey = null
                                    res.onSuccess { xmlText ->
                                        pendingXmlDownloadKey = group.imageKey
                                        pendingXmlDownloadText = xmlText
                                        saveXmlLauncher.launch("${group.imageKey}.xml")
                                    }.onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            err.message ?: "Gagal mendapatkan fail XML vektor.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            },
                            onPreviewClick = {
                                onPlayClick()
                                previewGroup = group
                            },
                            onResetClick = {
                                onPlayClick()
                                resetConfirmKey = group.imageKey
                            }
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    // Dialog Keputusan Muat Naik Pukal
    bulkImportResult?.let { res ->
        AlertDialog(
            onDismissRequest = { bulkImportResult = null },
            icon = {
                Icon(
                    imageVector = if (res.totalImportedCount > 0 && res.failedDetails.isEmpty()) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.Warning
                    },
                    contentDescription = null,
                    tint = if (res.totalImportedCount > 0 && res.failedDetails.isEmpty()) MintGreen else WarmOrange
                )
            },
            title = {
                Text(
                    text = "Keputusan Muat Naik Pukal",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (res.totalImportedCount > 0) {
                        val parts = buildList {
                            if (res.importedVectorKeys.isNotEmpty()) {
                                add("${res.importedVectorKeys.size} vektor XML")
                            }
                            if (res.importedWebpKeys.isNotEmpty()) {
                                add("${res.importedWebpKeys.size} gambar WebP")
                            }
                        }.joinToString(" dan ")
                        Text(
                            text = "Berjaya menyimpan ${res.totalImportedCount} draf ($parts) daripada ${res.totalFilesProcessed} fail diproses.",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    } else {
                        Text(
                            text = "Tiada draf baharu berjaya disimpan daripada ${res.totalFilesProcessed} fail yang dipilih.",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                    }

                    if (res.skippedFiles.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFF8E1))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Dilangkau (${res.skippedFiles.size}):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE65100)
                            )
                            res.skippedFiles.take(8).forEach { item ->
                                Text(
                                    text = "• $item",
                                    fontSize = 11.sp,
                                    color = Color(0xFF5D4037)
                                )
                            }
                            if (res.skippedFiles.size > 8) {
                                Text(
                                    text = "... dan ${res.skippedFiles.size - 8} fail lagi",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }
                    }

                    if (res.failedDetails.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFEBEE))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Ralat (${res.failedDetails.size}):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFC62828)
                            )
                            res.failedDetails.take(8).forEach { err ->
                                Text(
                                    text = "• $err",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB71C1C)
                                )
                            }
                            if (res.failedDetails.size > 8) {
                                Text(
                                    text = "... dan ${res.failedDetails.size - 8} ralat lagi",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { bulkImportResult = null },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
                ) {
                    Text("Tutup")
                }
            }
        )
    }

    // Dialog Pratonton Kad Kuiz Sebenar
    previewGroup?.let { group ->
        QuizCardPreviewDialog(
            group = group,
            imageRepository = questionImageRepository,
            refreshToken = imageRefreshTick,
            onPlayClick = onPlayClick,
            onDismiss = { previewGroup = null }
        )
    }

    // Dialog Pengesahan Hantar ke GitHub (OTA)
    if (showPublishConfirmDialog) {
        val keysNow = questionImageRepository.getAllDevDraftKeys()
        AlertDialog(
            onDismissRequest = { showPublishConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CloudUpload,
                    contentDescription = null,
                    tint = DeepSkyBlue
                )
            },
            title = { Text("Hantar Kemas Kini Media?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${keysNow.size} fail draf akan dimuat naik ke repositori MuzRC/Bank-Soalan. Fail jenis lama bagi kunci yang sama (jika ada) akan dibersihkan secara automatik dan manifest.json akan dikemas kini untuk semua pengguna melalui OTA."
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF3F8FC))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        keysNow.take(8).forEach { key ->
                            val isVec = questionImageRepository.getMediaStatus(key) == QuestionMediaStatus.DEV_DRAFT_VECTOR
                            val label = if (isVec) "vektor/$key.xml" else "gambar/$key.webp"
                            Text(
                                text = "• $label",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF263238)
                            )
                        }
                        if (keysNow.size > 8) {
                            Text(
                                text = "... dan ${keysNow.size - 8} fail lagi",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepSkyBlue
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPublishConfirmDialog = false
                        val token = devSecurityManager.getGitHubToken()
                        if (token.isNullOrBlank()) {
                            showMissingTokenDialog = true
                            return@Button
                        }
                        isPublishing = true
                        publishProgress = PublishProgressState(current = 0, total = keysNow.size)
                        scope.launch {
                            val summary = gitHubImagePublisher.publishAllDraftMedia(
                                token = token,
                                onProgress = { st -> publishProgress = st }
                            )
                            isPublishing = false
                            imageRefreshTick += 1
                            publishResultSummary = summary
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
                ) {
                    Text("Hantar Sekarang")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPublishConfirmDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Peringatan Jika PAT Belum Ditetapkan
    if (showMissingTokenDialog) {
        AlertDialog(
            onDismissRequest = { showMissingTokenDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = WarmOrange
                )
            },
            title = { Text("Token GitHub Belum Ditetapkan", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    text = "Untuk menghantar vektor atau gambar terus ke GitHub dari dalam aplikasi, kembali ke Dev Menu di tab Tetapan dan simpan Fine-grained PAT bagi repositori MuzRC/Bank-Soalan (kebenaran Contents: Read and write).\n\nSebagai alternatif tanpa token, anda boleh menekan butang Eksport ZIP dan memuat naik secara manual melalui Termux."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMissingTokenDialog = false
                        exportZipLauncher.launch(GitHubImagePublisher.DEFAULT_EXPORT_ZIP_NAME)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WarmOrange)
                ) {
                    Text("Eksport ZIP Sahaja")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMissingTokenDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    // Dialog Keputusan Hantar ke GitHub
    publishResultSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = { publishResultSummary = null },
            icon = {
                Icon(
                    imageVector = if (summary.isAllSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = if (summary.isAllSuccess) MintGreen else WarmOrange
                )
            },
            title = {
                Text(
                    text = if (summary.isAllSuccess) "Kemas Kini Berjaya Dihantar!" else "Keputusan Penghantaran",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (summary.succeededKeys.isNotEmpty()) {
                        val detailParts = buildList {
                            if (summary.succeededVectorCount > 0) add("${summary.succeededVectorCount} vektor XML")
                            if (summary.succeededWebpCount > 0) add("${summary.succeededWebpCount} gambar WebP")
                        }.joinToString(" dan ")
                        Text(
                            text = "${summary.succeededKeys.size} daripada ${summary.totalAttempted} fail ($detailParts) berjaya dimuat naik ke GitHub dan dipindahkan ke storan OTA rasmi.",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "Tunggu kira-kira 30 saat untuk GitHub Actions mengemas kini manifest.json. Selepas itu, pengguna hanya perlu menekan butang Semak Kemas Kini Manual di tab Tetapan untuk menerima paparan baharu tanpa memasang APK baharu.",
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                    if (summary.failedDetails.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFFEBEE))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Ralat (${summary.failedDetails.size}):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFC62828)
                            )
                            summary.failedDetails.forEach { err ->
                                Text(
                                    text = "• $err",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB71C1C)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { publishResultSummary = null },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
                ) {
                    Text("Faham")
                }
            }
        )
    }

    // Dialog Kejayaan Eksport ZIP + Arahan Termux Sedia Disalin
    exportedZipSummary?.let { zipInfo ->
        val zipBreakdown = buildList {
            if (zipInfo.vectorCount > 0) add("${zipInfo.vectorCount} vektor XML")
            if (zipInfo.webpCount > 0) add("${zipInfo.webpCount} gambar WebP")
        }.joinToString(" dan ")

        AlertDialog(
            onDismissRequest = { exportedZipSummary = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.FolderZip,
                    contentDescription = null,
                    tint = MintGreen
                )
            },
            title = { Text("ZIP Berjaya Dieksport", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${zipInfo.totalCount} fail ($zipBreakdown) telah dibungkus dengan struktur folder rasmi bank_soalan/. Jalankan arahan berikut di Termux untuk menerbitkannya ke GitHub:"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E293B))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = GitHubImagePublisher.TERMUX_MANUAL_PUSH_CMD,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(
                            ClipData.newPlainText(
                                "Arahan Termux Media OTA",
                                GitHubImagePublisher.TERMUX_MANUAL_PUSH_CMD
                            )
                        )
                        Toast.makeText(context, "Arahan Termux disalin ke papan keratan.", Toast.LENGTH_SHORT).show()
                        exportedZipSummary = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin Arahan")
                }
            },
            dismissButton = {
                TextButton(onClick = { exportedZipSummary = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    // Dialog Tampal Kod XML
    if (showPasteXmlDialog && targetPasteKey != null) {
        AlertDialog(
            onDismissRequest = { showPasteXmlDialog = false },
            title = { Text("Tampal Kod Vektor XML", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tampal keseluruhan teks Android Vector Drawable (<vector>...</vector>) bagi kunci '${targetPasteKey}'.",
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = pasteXmlContent,
                        onValueChange = { pasteXmlContent = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        placeholder = { Text("<?xml version=\"1.0\"...\n<vector>\n...", fontSize = 12.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPasteXmlDialog = false
                        val key = targetPasteKey!!
                        busyImageKey = key
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                questionImageRepository.saveDevVectorDraftXml(key, pasteXmlContent)
                            }
                            busyImageKey = null
                            result.onSuccess {
                                imageRefreshTick += 1
                                Toast.makeText(
                                    context,
                                    "Vektor XML berjaya disimpan!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.onFailure { err ->
                                Toast.makeText(
                                    context,
                                    err.message ?: "Ralat menyimpan Vektor XML.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    enabled = pasteXmlContent.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
                ) {
                    Text("Simpan Draf")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteXmlDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Dialog Pengesahan Tetap Semula Draf Tempatan
    resetConfirmKey?.let { keyToReset ->
        AlertDialog(
            onDismissRequest = { resetConfirmKey = null },
            title = { Text("Tetap Semula Draf?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    text = "Draf tempatan (Vektor XML atau WebP) bagi kunci '$keyToReset' akan dipadam dan paparan akan kembali kepada versi OTA atau vektor asal."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deleted = questionImageRepository.deleteDevDraft(keyToReset)
                        resetConfirmKey = null
                        if (deleted) {
                            imageRefreshTick += 1
                            Toast.makeText(
                                context,
                                "Draf tempatan '$keyToReset' telah dipadam.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Padam Draf")
                }
            },
            dismissButton = {
                TextButton(onClick = { resetConfirmKey = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun FilterChipPill(
    text: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedColor else Color.White)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) selectedColor else Color(0xFFDCE3EC),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else Color(0xFF37474F)
        )
    }
}

@Composable
private fun ManagedImageCard(
    group: ManagedImageGroup,
    imageRepository: QuestionImageRepository,
    refreshToken: Int,
    isBusy: Boolean,
    onUploadVectorClick: () -> Unit,
    onUploadImageClick: () -> Unit,
    onPasteXmlClick: () -> Unit,
    onDownloadXmlClick: () -> Unit,
    onPreviewClick: () -> Unit,
    onResetClick: () -> Unit
) {
    var expandedQuestions by remember(group.imageKey) { mutableStateOf(false) }

    val mediaStatus = remember(group.imageKey, refreshToken) {
        imageRepository.getMediaStatus(group.imageKey)
    }
    val fileSizeBytes = remember(group.imageKey, refreshToken) {
        imageRepository.getImageFileSizeBytes(group.imageKey)
    }
    val hasDraft = mediaStatus == QuestionMediaStatus.DEV_DRAFT_WEBP ||
        mediaStatus == QuestionMediaStatus.DEV_DRAFT_VECTOR
    val isRaster = mediaStatus == QuestionMediaStatus.DEV_DRAFT_WEBP ||
        mediaStatus == QuestionMediaStatus.OTA_WEBP ||
        mediaStatus == QuestionMediaStatus.BUNDLED_WEBP

    val (badgeLabel, badgeBg, badgeFg) = when (mediaStatus) {
        QuestionMediaStatus.DEV_DRAFT_WEBP -> Triple("Draf WebP", Color(0xFFFFF3E0), Color(0xFFE65100))
        QuestionMediaStatus.DEV_DRAFT_VECTOR -> Triple("Draf Vektor", Color(0xFFFFF8E1), Color(0xFFEF6C00))
        QuestionMediaStatus.OTA_WEBP -> Triple("WebP OTA", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        QuestionMediaStatus.OTA_VECTOR -> Triple("Vektor OTA", Color(0xFFE0F2F1), Color(0xFF00695C))
        QuestionMediaStatus.BUNDLED_WEBP -> Triple("WebP Terbenam", Color(0xFFE3F2FD), DeepSkyBlue)
        QuestionMediaStatus.BUNDLED_VECTOR -> Triple("Vektor Terbenam", Color(0xFFE3F2FD), DeepSkyBlue)
        QuestionMediaStatus.VECTOR_ORIGINAL -> Triple("Vektor Asal", Color(0xFFF3E5F5), SoftPurple)
        QuestionMediaStatus.MISSING -> Triple("Tiada Gambar", Color(0xFFFFEBEE), Color(0xFFC62828))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Baris Atas: Kategori + Lencana Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${group.categoryEmoji} ${group.categoryTitle}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF546E7A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (fileSizeBytes != null) {
                            "$badgeLabel • ${UpdateManager.formatBytes(fileSizeBytes)}"
                        } else {
                            badgeLabel
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeFg
                    )
                }
            }

            // Pratonton Gambar / Vektor Nisbah 3:2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF9F7F1))
                    .border(
                        width = if (hasDraft) 2.dp else 1.dp,
                        color = if (hasDraft) WarmOrange else Color(0xFFE5DFD2),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(if (isRaster) 4.dp else 12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (mediaStatus != QuestionMediaStatus.MISSING) {
                    QuestionImageView(
                        imageKey = group.imageKey,
                        imageRepository = imageRepository,
                        contentDescription = group.imageKey,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Fit,
                        refreshToken = refreshToken
                    )
                } else {
                    Text(
                        text = "Imej tidak ditemui",
                        color = Color(0xFFC62828),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isBusy) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp)
                    }
                }
            }

            // Kunci Gambar & Bilangan Soalan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = group.imageKey,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = Color(0xFF263238),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${group.questions.size} soalan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepSkyBlue
                )
            }

            // Senarai Soalan Yang Menggunakan Gambar Ini
            if (group.questions.isNotEmpty()) {
                val visibleQuestions = if (expandedQuestions) group.questions else group.questions.take(2)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF4F7FA))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    visibleQuestions.forEachIndexed { idx, ref ->
                        if (idx > 0) {
                            HorizontalDivider(color = Color(0xFFE0E7EF))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${ref.question.id} • ${ref.subCategory.title}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepSkyBlue
                            )
                            Text(
                                text = ref.question.soalan,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = Color(0xFF263238),
                                maxLines = if (expandedQuestions) 6 else 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (group.questions.size > 2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { expandedQuestions = !expandedQuestions }
                                .padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (expandedQuestions) {
                                    "Ringkaskan senarai soalan"
                                } else {
                                    "Lihat semua ${group.questions.size} soalan"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SkyBlue
                            )
                            Icon(
                                imageVector = if (expandedQuestions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = SkyBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Belum ada soalan JSON yang memautkan kunci rajah ini.",
                    fontSize = 12.sp,
                    color = Color(0xFF78909C)
                )
            }

            // Baris Butang 1: Muat Naik Vektor (.xml) | Tampal XML | Muat Naik Gambar (WebP/JPG)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onUploadVectorClick,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftPurple)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Vektor XML",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onPasteXmlClick,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Tampal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onUploadImageClick,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "WebP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            // Baris Butang 2: Muat Turun XML | Pratonton | Tetap Semula
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDownloadXmlClick,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1.15f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = DeepSkyBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Muat Turun XML",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onPreviewClick,
                    enabled = !isBusy && group.questions.isNotEmpty(),
                    modifier = Modifier.weight(0.95f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Pratonton",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onResetClick,
                    enabled = !isBusy && hasDraft,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Tetap Semula Draf",
                        tint = if (hasDraft) Color(0xFFD32F2F) else Color(0xFFB0BEC5),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizCardPreviewDialog(
    group: ManagedImageGroup,
    imageRepository: QuestionImageRepository,
    refreshToken: Int,
    onPlayClick: () -> Unit,
    onDismiss: () -> Unit
) {
    if (group.questions.isEmpty()) {
        onDismiss()
        return
    }

    var currentIndex by remember(group.imageKey) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, group.questions.lastIndex)
    val ref = group.questions[safeIndex]
    val q = ref.question
    val isRaster = remember(group.imageKey, refreshToken) {
        imageRepository.hasRasterImage(group.imageKey)
    }
    val optionLabels = listOf("A", "B", "C", "D")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Pratonton Kad Kuiz",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                )
                Text(
                    text = "${ref.subCategory.emoji} ${ref.subCategory.title} • ${q.id}",
                    fontSize = 12.sp,
                    color = DeepSkyBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (group.questions.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                onPlayClick()
                                currentIndex = if (safeIndex > 0) safeIndex - 1 else group.questions.lastIndex
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.ChevronLeft, contentDescription = "Sebelumnya")
                        }
                        Text(
                            text = "Soalan ${safeIndex + 1} / ${group.questions.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF334155)
                        )
                        IconButton(
                            onClick = {
                                onPlayClick()
                                currentIndex = if (safeIndex < group.questions.lastIndex) safeIndex + 1 else 0
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = "Seterusnya")
                        }
                    }
                }

                // Kad Soalan (Meniru paparan sebenar QuizPlayScreen)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE0E4EA), RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (q.tahap == 1) MintGreen.copy(alpha = 0.16f)
                                else SoftPurple.copy(alpha = 0.16f)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (q.tahap == 1) "Tahap 1 (Tahun 1–3)" else "Tahap 2 (Tahun 4–6)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (q.tahap == 1) MintGreen else SoftPurple
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF9F7F1))
                            .border(1.5.dp, Color(0xFFE8E2D5), RoundedCornerShape(14.dp))
                            .padding(
                                vertical = if (isRaster) 6.dp else 12.dp,
                                horizontal = if (isRaster) 6.dp else 10.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        QuestionImageView(
                            imageKey = group.imageKey,
                            imageRepository = imageRepository,
                            contentDescription = "Pratonton Rajah Soalan",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (isRaster) 164.dp else 120.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Fit,
                            refreshToken = refreshToken
                        )
                    }

                    Text(
                        text = q.soalan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 22.sp,
                        color = Color(0xFF1E293B)
                    )
                }

                // Pilihan Jawapan (Jawapan betul ditanda hijau)
                q.pilihan.forEachIndexed { idx, opt ->
                    val isCorrect = idx == q.jawapanIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isCorrect) Color(0xFFE8F5E9) else Color.White)
                            .border(
                                width = 1.5.dp,
                                color = if (isCorrect) Color(0xFF43A047) else Color(0xFFE0E0E0),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isCorrect) Color(0xFF43A047) else SkyBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLabels.getOrElse(idx) { "${idx + 1}" },
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = opt,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCorrect) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Jawapan Betul",
                                tint = Color(0xFF43A047),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Nota Ilmu
                if (q.notaIlmu.isNotBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFFFF8E1))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = WarmOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Nota Ilmu",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE65100)
                            )
                        }
                        Text(
                            text = q.notaIlmu,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = Color(0xFF37474F)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepSkyBlue)
            ) {
                Text("Tutup")
            }
        }
    )
}

private fun scanPicturedQuestions(
    questionRepository: QuestionRepository,
    questionImageRepository: QuestionImageRepository
): List<ManagedImageGroup> {
    val groupedRefs = linkedMapOf<String, MutableList<PicturedQuestionRef>>()

    for (main in CategoryCatalog.mainCategories) {
        for (sub in main.subCategories) {
            try {
                val bank = questionRepository.loadQuestionBank(sub.jsonRelativePath)
                for (q in bank.soalan) {
                    val key = q.gambar?.trim().orEmpty()
                    if (key.isNotEmpty()) {
                        groupedRefs.getOrPut(key) { mutableListOf() }
                            .add(PicturedQuestionRef(main, sub, q))
                    }
                }
            } catch (_: Exception) {
                // Abaikan sub-kategori yang gagal dibaca agar imbasan kekal selamat
            }
        }
    }

    // Pastikan semua kunci vektor rasmi serta fail WebP & Vektor tempatan/OTA turut tersenarai
    val orderedKeys = linkedSetOf<String>()
    orderedKeys.addAll(groupedRefs.keys)
    orderedKeys.addAll(KNOWN_VECTOR_KEYS)
    orderedKeys.addAll(questionImageRepository.getAllDevDraftKeys())
    orderedKeys.addAll(questionImageRepository.getOtaImageKeys())
    orderedKeys.addAll(questionImageRepository.getOtaVectorKeys())

    val mainById = CategoryCatalog.mainCategories.associateBy { it.id }

    return orderedKeys.map { key ->
        val refs = groupedRefs[key].orEmpty()
        val firstMain = refs.firstOrNull()?.mainCategory ?: inferMainCategoryFromKey(key, mainById)
        ManagedImageGroup(
            imageKey = key,
            categoryId = firstMain?.id ?: "lain",
            categoryTitle = firstMain?.title ?: "Lain-Lain",
            categoryEmoji = firstMain?.emoji ?: "🖼️",
            questions = refs
        )
    }
}

private fun inferMainCategoryFromKey(
    imageKey: String,
    mainById: Map<String, MainCategory>
): MainCategory? {
    val lower = imageKey.lowercase()
    return when {
        lower.startsWith("rbt_") -> mainById["rbt"]
        lower.startsWith("sej_") -> mainById["sejarah"]
        lower.startsWith("pjpk_") -> mainById["pjpk"]
        lower.startsWith("psv_") -> mainById["psv"]
        lower.startsWith("am_") -> mainById["am_iq"]
        lower.startsWith("sains_") -> mainById["sains"]
        lower.startsWith("agama_") -> mainById["agama"]
        lower.startsWith("mat_") -> mainById["matematik"]
        lower.startsWith("bm_") -> mainById["bm"]
        lower.startsWith("eng_") -> mainById["english"]
        lower.startsWith("arab_") -> mainById["arab"]
        else -> null
    }
}
