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
import androidx.compose.material.icons.rounded.ContentCopy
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
import com.muz.banksoalan.data.DevSecurityManager
import com.muz.banksoalan.data.GitHubImagePublisher
import com.muz.banksoalan.data.ImageSourceType
import com.muz.banksoalan.data.PublishProgressState
import com.muz.banksoalan.data.PublishResultSummary
import com.muz.banksoalan.data.QuestionImageRepository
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
    WEBP_OFFICIAL("WebP Rasmi"),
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

    var pendingUploadKey by remember { mutableStateOf<String?>(null) }
    var busyImageKey by remember { mutableStateOf<String?>(null) }
    var previewGroup by remember { mutableStateOf<ManagedImageGroup?>(null) }
    var resetConfirmKey by remember { mutableStateOf<String?>(null) }

    // Keadaan Hantar ke GitHub (OTA) & Eksport ZIP
    var isPublishing by remember { mutableStateOf(false) }
    var publishProgress by remember { mutableStateOf(PublishProgressState()) }
    var showPublishConfirmDialog by remember { mutableStateOf(false) }
    var showMissingTokenDialog by remember { mutableStateOf(false) }
    var publishResultSummary by remember { mutableStateOf<PublishResultSummary?>(null) }
    var exportedZipCount by remember { mutableStateOf<Int?>(null) }
    var isExportingZip by remember { mutableStateOf(false) }

    BackHandler(enabled = !isPublishing, onBack = onNavigateBack)

    // Imbas semua bank soalan JSON secara latar belakang untuk mendapatkan soalan bergambar
    LaunchedEffect(Unit) {
        isLoading = true
        val scanned = withContext(Dispatchers.IO) {
            scanPicturedQuestions(questionRepository, questionImageRepository)
        }
        allGroups = scanned
        isLoading = false
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val targetKey = pendingUploadKey
        pendingUploadKey = null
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

    val exportZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            val keysToExport = questionImageRepository.getDevDraftKeys()
            if (keysToExport.isEmpty()) {
                Toast.makeText(context, "Tiada draf gambar untuk dieksport.", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
            isExportingZip = true
            scope.launch {
                val res = gitHubImagePublisher.exportDraftsToZip(uri, keysToExport)
                isExportingZip = false
                res.onSuccess { count ->
                    exportedZipCount = count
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

    val draftKeys = remember(allGroups, imageRefreshTick) {
        questionImageRepository.getDevDraftKeys()
    }
    val draftCount = draftKeys.size

    val officialWebpCount = remember(allGroups, imageRefreshTick) {
        allGroups.count {
            val st = questionImageRepository.getImageSourceType(it.imageKey)
            st == ImageSourceType.OTA_WEBP || st == ImageSourceType.BUNDLED_WEBP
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
            val srcType = questionImageRepository.getImageSourceType(group.imageKey)
            val matchStatus = when (selectedStatusFilter) {
                ImageStatusFilter.ALL -> true
                ImageStatusFilter.DRAFT -> srcType == ImageSourceType.DEV_DRAFT
                ImageStatusFilter.WEBP_OFFICIAL ->
                    srcType == ImageSourceType.OTA_WEBP || srcType == ImageSourceType.BUNDLED_WEBP
                ImageStatusFilter.VECTOR_ONLY -> srcType == ImageSourceType.VECTOR_ORIGINAL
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
                            text = "${allGroups.size} kunci gambar • $totalQuestionsWithImages soalan bergambar",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { if (!isPublishing) onNavigateBack() },
                        enabled = !isPublishing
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
                // 1. Kad Ringkasan & Panel Hantar Kemas Kini Akhir ke Pengguna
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
                                text = "Muat naik gambar WebP, PNG, atau JPG untuk menggantikan gambar soalan serta-merta. Gambar akan dimampatkan secara automatik ke format WebP (lebar maksimum 720 piksel).",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = Color(0xFF455A64)
                            )

                            // Panel Hantar Kemas Kini (Muncul apabila ada draf tempatan atau sedang menghantar)
                            if (draftCount > 0 || isPublishing) {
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
                                            text = "Menghantar gambar ke GitHub (${publishProgress.current} / ${publishProgress.total})...",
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
                                        if (publishProgress.currentKey.isNotBlank()) {
                                            Text(
                                                text = "Fail semasa: ${publishProgress.currentKey}.webp",
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color(0xFF5D4037)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "$draftCount draf gambar sedia diterbitkan ke pengguna melalui OTA tanpa perlu membina semula APK.",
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
                                                enabled = !isExportingZip,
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
                                                enabled = !isExportingZip,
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
                            placeholder = { Text("Cari kunci gambar, ID (contohnya PAM-005), atau teks soalan...", fontSize = 13.sp) },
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
                                    ImageStatusFilter.WEBP_OFFICIAL -> "${filter.label} ($officialWebpCount)"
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
                                    text = "Tiada gambar sepadan dengan penapis semasa.",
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
                            isBusy = busyImageKey == group.imageKey || isPublishing,
                            onUploadClick = {
                                onPlayClick()
                                pendingUploadKey = group.imageKey
                                imagePickerLauncher.launch(
                                    arrayOf("image/webp", "image/png", "image/jpeg", "image/*")
                                )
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
        val keysNow = questionImageRepository.getDevDraftKeys()
        AlertDialog(
            onDismissRequest = { showPublishConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CloudUpload,
                    contentDescription = null,
                    tint = DeepSkyBlue
                )
            },
            title = { Text("Hantar Kemas Kini Gambar?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${keysNow.size} fail gambar WebP akan dimuat naik ke repositori MuzRC/Bank-Soalan (folder bank_soalan/gambar/). GitHub Actions akan mengemas kini manifest.json secara automatik supaya semua pengguna menerima gambar baharu melalui OTA."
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
                            Text(
                                text = "• $key.webp",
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
                            val summary = gitHubImagePublisher.publishDraftImages(
                                token = token,
                                imageKeys = keysNow,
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
                    text = "Untuk menghantar gambar terus ke GitHub dari dalam aplikasi, kembali ke Dev Menu di tab Tetapan dan simpan Fine-grained PAT bagi repositori MuzRC/Bank-Soalan (kebenaran Contents: Read and write).\n\nSebagai alternatif tanpa token, anda boleh menekan butang Eksport ZIP dan memuat naik secara manual melalui Termux."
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
                        Text(
                            text = "${summary.succeededKeys.size} daripada ${summary.totalAttempted} gambar WebP berjaya dimuat naik ke GitHub dan dipindahkan ke storan OTA rasmi.",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = "Tunggu kira-kira 30 saat untuk GitHub Actions mengemas kini manifest.json. Selepas itu, pengguna hanya perlu menekan butang Semak Kemas Kini Manual di tab Tetapan untuk menerima gambar baharu tanpa memasang APK baharu.",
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
    exportedZipCount?.let { count ->
        AlertDialog(
            onDismissRequest = { exportedZipCount = null },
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
                        text = "$count fail gambar WebP telah dibungkus dengan struktur folder bank_soalan/gambar/. Jalankan arahan berikut di Termux untuk menerbitkannya ke GitHub:"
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
                                "Arahan Termux Gambar",
                                GitHubImagePublisher.TERMUX_MANUAL_PUSH_CMD
                            )
                        )
                        Toast.makeText(context, "Arahan Termux disalin ke papan keratan.", Toast.LENGTH_SHORT).show()
                        exportedZipCount = null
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
                TextButton(onClick = { exportedZipCount = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    // Dialog Pengesahan Tetap Semula Draf Tempatan
    resetConfirmKey?.let { keyToReset ->
        AlertDialog(
            onDismissRequest = { resetConfirmKey = null },
            title = { Text("Tetap Semula Gambar?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(
                    text = "Draf WebP tempatan bagi kunci '$keyToReset' akan dipadam dan paparan akan kembali kepada versi OTA atau vektor asal."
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
    onUploadClick: () -> Unit,
    onPreviewClick: () -> Unit,
    onResetClick: () -> Unit
) {
    var expandedQuestions by remember(group.imageKey) { mutableStateOf(false) }

    val sourceType = remember(group.imageKey, refreshToken) {
        imageRepository.getImageSourceType(group.imageKey)
    }
    val fileSizeBytes = remember(group.imageKey, refreshToken) {
        imageRepository.getImageFileSizeBytes(group.imageKey)
    }
    val hasDraft = sourceType == ImageSourceType.DEV_DRAFT
    val isRaster = sourceType == ImageSourceType.DEV_DRAFT ||
        sourceType == ImageSourceType.OTA_WEBP ||
        sourceType == ImageSourceType.BUNDLED_WEBP

    val (badgeLabel, badgeBg, badgeFg) = when (sourceType) {
        ImageSourceType.DEV_DRAFT -> Triple("Draf Tempatan", Color(0xFFFFF3E0), Color(0xFFE65100))
        ImageSourceType.OTA_WEBP -> Triple("WebP OTA", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        ImageSourceType.BUNDLED_WEBP -> Triple("WebP Terbenam", Color(0xFFE3F2FD), DeepSkyBlue)
        ImageSourceType.VECTOR_ORIGINAL -> Triple("Vektor Asal", Color(0xFFF3E5F5), SoftPurple)
        ImageSourceType.MISSING -> Triple("Tiada Gambar", Color(0xFFFFEBEE), Color(0xFFC62828))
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

            // Pratonton Gambar Nisbah 3:2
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
                if (sourceType != ImageSourceType.MISSING) {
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
                    text = "Belum ada soalan JSON yang memautkan kunci gambar ini.",
                    fontSize = 12.sp,
                    color = Color(0xFF78909C)
                )
            }

            // 3 Butang Tindakan: Muat Naik, Pratonton, Tetap Semula
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onUploadClick,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Muat Naik",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onPreviewClick,
                    enabled = !isBusy && group.questions.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Pratonton",
                        fontSize = 12.sp,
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

    // Pastikan semua kunci vektor rasmi dan fail WebP tempatan/OTA turut tersenarai
    val orderedKeys = linkedSetOf<String>()
    orderedKeys.addAll(groupedRefs.keys)
    orderedKeys.addAll(KNOWN_VECTOR_KEYS)
    orderedKeys.addAll(questionImageRepository.getDevDraftKeys())
    orderedKeys.addAll(questionImageRepository.getOtaImageKeys())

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
