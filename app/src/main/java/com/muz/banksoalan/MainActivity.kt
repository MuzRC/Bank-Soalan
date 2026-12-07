package com.muz.banksoalan

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.muz.banksoalan.audio.SoundEngine
import com.muz.banksoalan.data.ApkDownloadProgress
import com.muz.banksoalan.data.ApkDownloadStatus
import com.muz.banksoalan.data.ApkUpdateInfo
import com.muz.banksoalan.data.DevSecurityManager
import com.muz.banksoalan.data.GitHubImagePublisher
import com.muz.banksoalan.data.ProfileRepository
import com.muz.banksoalan.data.QuestionImageRepository
import com.muz.banksoalan.data.QuestionRepository
import com.muz.banksoalan.data.UpdateManager
import com.muz.banksoalan.model.CategoryCatalog
import com.muz.banksoalan.model.MainCategory
import com.muz.banksoalan.model.QuizQuestion
import com.muz.banksoalan.model.QuizSessionConfig
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.screens.CategoryScreen
import com.muz.banksoalan.ui.screens.ProfileHubScreen
import com.muz.banksoalan.ui.screens.QuizPlayScreen
import com.muz.banksoalan.ui.screens.QuizSetupScreen
import com.muz.banksoalan.ui.screens.SettingsScreen
import com.muz.banksoalan.ui.screens.SubCategoryScreen
import com.muz.banksoalan.ui.screens.VectorGalleryScreen
import com.muz.banksoalan.ui.theme.BankSoalanTheme
import kotlinx.coroutines.delay
import java.io.File

class MainActivity : ComponentActivity() {
    private lateinit var soundEngine: SoundEngine
    private lateinit var profileRepository: ProfileRepository
    private lateinit var questionRepository: QuestionRepository
    private lateinit var questionImageRepository: QuestionImageRepository
    private lateinit var updateManager: UpdateManager
    private lateinit var devSecurityManager: DevSecurityManager
    private lateinit var gitHubImagePublisher: GitHubImagePublisher

    private val apkDownloadProgressState = mutableStateOf(ApkDownloadProgress())

    private val downloadCompleteReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val completedId = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: -1L
            val pendingId = updateManager.getPendingDownloadId()
            if (completedId != -1L && completedId == pendingId) {
                val updated = updateManager.syncCurrentDownloadState()
                apkDownloadProgressState.value = updated
                val apkFile = updated.downloadedFile
                if (updated.status == ApkDownloadStatus.COMPLETED && apkFile != null) {
                    val launched = updateManager.launchApkInstaller(this@MainActivity, apkFile)
                    if (!launched) {
                        Toast.makeText(
                            this@MainActivity,
                            "Muat turun selesai. Tekan butang 'Pasang APK Sekarang' di tab Tetapan.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundEngine = SoundEngine(this)
        profileRepository = ProfileRepository(this)
        questionRepository = QuestionRepository(this)
        questionImageRepository = QuestionImageRepository(this)
        updateManager = UpdateManager(this, questionRepository, questionImageRepository)
        devSecurityManager = DevSecurityManager(this)
        gitHubImagePublisher = GitHubImagePublisher(this, questionImageRepository)

        apkDownloadProgressState.value = updateManager.syncCurrentDownloadState()

        ContextCompat.registerReceiver(
            this,
            downloadCompleteReceiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )

        setContent {
            BankSoalanTheme {
                BankSoalanApp(
                    soundEngine = soundEngine,
                    profileRepository = profileRepository,
                    questionRepository = questionRepository,
                    questionImageRepository = questionImageRepository,
                    updateManager = updateManager,
                    devSecurityManager = devSecurityManager,
                    gitHubImagePublisher = gitHubImagePublisher,
                    apkDownloadProgress = apkDownloadProgressState.value,
                    onRefreshDownloadProgress = {
                        apkDownloadProgressState.value = updateManager.syncCurrentDownloadState()
                    },
                    onStartApkDownload = { info ->
                        updateManager.startBackgroundApkDownload(info)
                        apkDownloadProgressState.value = ApkDownloadProgress(
                            status = ApkDownloadStatus.DOWNLOADING,
                            progressPercent = -1,
                            versionName = info.versionName,
                            versionCode = info.versionCode
                        )
                    },
                    onInstallApk = { apkFile ->
                        val launched = updateManager.launchApkInstaller(this@MainActivity, apkFile)
                        if (!launched) {
                            Toast.makeText(
                                this@MainActivity,
                                "Gagal membuka pemasang APK. Sila cuba semula.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::updateManager.isInitialized) {
            apkDownloadProgressState.value = updateManager.syncCurrentDownloadState()
        }
        if (::soundEngine.isInitialized && soundEngine.bgmEnabled) {
            soundEngine.startBgm()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::soundEngine.isInitialized) {
            soundEngine.stopBgm()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(downloadCompleteReceiver)
        } catch (_: Exception) {
        }
        if (::soundEngine.isInitialized) {
            soundEngine.release()
        }
    }
}

@Composable
fun BankSoalanApp(
    soundEngine: SoundEngine,
    profileRepository: ProfileRepository,
    questionRepository: QuestionRepository,
    questionImageRepository: QuestionImageRepository,
    updateManager: UpdateManager,
    devSecurityManager: DevSecurityManager,
    gitHubImagePublisher: GitHubImagePublisher,
    apkDownloadProgress: ApkDownloadProgress,
    onRefreshDownloadProgress: () -> Unit,
    onStartApkDownload: (ApkUpdateInfo) -> Unit,
    onInstallApk: (File) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedMainCategory by remember { mutableStateOf<MainCategory?>(null) }
    var selectedSubCategory by remember { mutableStateOf<SubCategory?>(null) }
    var showQuizSetup by remember { mutableStateOf(false) }
    var showVectorGallery by remember { mutableStateOf(false) }

    var activeSessionConfig by remember { mutableStateOf<QuizSessionConfig?>(null) }
    var activeSessionQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var sessionInstanceKey by remember { mutableIntStateOf(0) }

    var profiles by remember { mutableStateOf(profileRepository.loadProfiles()) }
    var activeProfileId by remember {
        mutableStateOf(profileRepository.getActiveProfileId(profiles))
    }
    val activeProfile = profiles.find { it.id == activeProfileId } ?: profiles.first()

    var bgmEnabled by remember { mutableStateOf(soundEngine.bgmEnabled) }
    var sfxEnabled by remember { mutableStateOf(soundEngine.sfxEnabled) }

    // Kemas kini bar kemajuan secara masa nyata semasa muat turun APK sedang berjalan
    LaunchedEffect(apkDownloadProgress.status) {
        while (apkDownloadProgress.status == ApkDownloadStatus.DOWNLOADING) {
            delay(450L)
            onRefreshDownloadProgress()
        }
    }

    val isPlayingQuiz = selectedTab == 0 && selectedSubCategory != null && activeSessionConfig != null

    Scaffold(
        bottomBar = {
            if (!isPlayingQuiz) {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = {
                            soundEngine.playClick()
                            selectedTab = 0
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = "Kuiz"
                            )
                        },
                        label = { Text("Kuiz") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = {
                            soundEngine.playClick()
                            onRefreshDownloadProgress()
                            selectedTab = 1
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Info & Tetapan"
                            )
                        },
                        label = { Text("Tetapan") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedTab == 0) {
                when {
                    selectedSubCategory != null && activeSessionConfig != null -> {
                        val sub = selectedSubCategory!!
                        val cfg = activeSessionConfig!!
                        androidx.compose.runtime.key(sessionInstanceKey) {
                            QuizPlayScreen(
                                subCategory = sub,
                                activeProfile = activeProfile,
                                questions = activeSessionQuestions,
                                config = cfg,
                                questionImageRepository = questionImageRepository,
                                onQuestionAnswered = { qId ->
                                    questionRepository.markQuestionAnswered(activeProfile.id, sub.id, qId)
                                },
                                onSessionFinished = { summary ->
                                    val isPerfect = summary.totalQuestions > 0 &&
                                        summary.correctCount == summary.totalQuestions
                                    profiles = profileRepository.recordQuizResult(
                                        profileId = activeProfile.id,
                                        subCategoryId = sub.id,
                                        correctAdded = summary.correctCount,
                                        sessionBestStreak = summary.bestStreak,
                                        isPerfectSession = isPerfect
                                    )
                                },
                                onPlayCorrect = { soundEngine.playCorrect() },
                                onPlayWrong = { soundEngine.playWrong() },
                                onPlayFanfare = { soundEngine.playFanfare() },
                                onPlayClick = { soundEngine.playClick() },
                                onReplay = {
                                    val bank = questionRepository.loadQuestionBank(sub.jsonRelativePath)
                                    activeSessionQuestions = questionRepository.drawQuestionsForSession(
                                        profileId = activeProfile.id,
                                        subCategoryId = sub.id,
                                        allQuestions = bank.soalan,
                                        requestedCount = cfg.questionCount
                                    )
                                    sessionInstanceKey += 1
                                },
                                onExitToProfile = {
                                    activeSessionConfig = null
                                    showQuizSetup = false
                                }
                            )
                        }
                    }
                    selectedSubCategory != null && showQuizSetup -> {
                        val sub = selectedSubCategory!!
                        val bank = remember(sub.jsonRelativePath, activeProfile.id, sessionInstanceKey) {
                            questionRepository.loadQuestionBank(sub.jsonRelativePath)
                        }
                        val unseenCount = remember(bank, activeProfile.id, sessionInstanceKey) {
                            questionRepository.getRemainingUnseenCount(activeProfile.id, sub.id, bank.soalan)
                        }
                        QuizSetupScreen(
                            subCategory = sub,
                            activeProfile = activeProfile,
                            availableQuestionCount = bank.soalan.size,
                            unseenQuestionCount = unseenCount,
                            onBack = { showQuizSetup = false },
                            onPlayClick = { soundEngine.playClick() },
                            onStartSession = { cfg ->
                                activeSessionQuestions = questionRepository.drawQuestionsForSession(
                                    profileId = activeProfile.id,
                                    subCategoryId = sub.id,
                                    allQuestions = bank.soalan,
                                    requestedCount = cfg.questionCount
                                )
                                activeSessionConfig = cfg
                                sessionInstanceKey += 1
                            }
                        )
                    }
                    selectedSubCategory != null -> {
                        val sub = selectedSubCategory!!
                        val parentMain = selectedMainCategory
                            ?: CategoryCatalog.mainCategories.find { it.id == sub.parentId }
                            ?: CategoryCatalog.mainCategories.first()
                        ProfileHubScreen(
                            mainCategory = parentMain,
                            subCategory = sub,
                            profiles = profiles,
                            activeProfile = activeProfile,
                            onBack = {
                                selectedSubCategory = null
                            },
                            onSelectProfile = { id ->
                                profileRepository.setActiveProfileId(id)
                                activeProfileId = id
                            },
                            onCreateProfile = { name, avatar ->
                                val (updatedList, created) = profileRepository.createProfile(name, avatar)
                                profiles = updatedList
                                activeProfileId = created.id
                                soundEngine.playCorrect()
                            },
                            onEditProfile = { id, name, avatar ->
                                profiles = profileRepository.updateProfile(id, name, avatar)
                                soundEngine.playClick()
                            },
                            onClaimAchievement = { ach ->
                                val updated = profileRepository.claimAchievementOnce(activeProfile.id, ach.id)
                                if (updated != null) {
                                    profiles = updated
                                    soundEngine.playFanfare()
                                    true
                                } else {
                                    false
                                }
                            },
                            onStartQuiz = {
                                showQuizSetup = true
                            },
                            onPlayClick = { soundEngine.playClick() }
                        )
                    }
                    selectedMainCategory != null -> {
                        SubCategoryScreen(
                            mainCategory = selectedMainCategory!!,
                            onBack = {
                                soundEngine.playClick()
                                selectedMainCategory = null
                            },
                            onSelectSubCategory = { sub ->
                                soundEngine.playClick()
                                selectedSubCategory = sub
                            }
                        )
                    }
                    else -> {
                        CategoryScreen(
                            categories = CategoryCatalog.mainCategories,
                            onSelectCategory = { main ->
                                soundEngine.playClick()
                                selectedMainCategory = main
                            }
                        )
                    }
                }
            } else {
                if (showVectorGallery) {
                    VectorGalleryScreen(
                        questionRepository = questionRepository,
                        questionImageRepository = questionImageRepository,
                        devSecurityManager = devSecurityManager,
                        gitHubImagePublisher = gitHubImagePublisher,
                        onPlayClick = { soundEngine.playClick() },
                        onNavigateBack = {
                            soundEngine.playClick()
                            showVectorGallery = false
                        }
                    )
                } else {
                    SettingsScreen(
                        bgmEnabled = bgmEnabled,
                        sfxEnabled = sfxEnabled,
                        onToggleBgm = { enabled ->
                            bgmEnabled = enabled
                            soundEngine.bgmEnabled = enabled
                        },
                        onToggleSfx = { enabled ->
                            sfxEnabled = enabled
                            soundEngine.sfxEnabled = enabled
                            if (enabled) soundEngine.playClick()
                        },
                        updateManager = updateManager,
                        questionRepository = questionRepository,
                        questionImageRepository = questionImageRepository,
                        devSecurityManager = devSecurityManager,
                        gitHubImagePublisher = gitHubImagePublisher,
                        apkDownloadProgress = apkDownloadProgress,
                        onStartApkDownload = onStartApkDownload,
                        onInstallApk = onInstallApk,
                        onPlayClick = { soundEngine.playClick() },
                        onOpenVectorGallery = {
                            soundEngine.playClick()
                            showVectorGallery = true
                        }
                    )
                }
            }
        }
    }
}
