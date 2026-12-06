package com.muz.banksoalan

import android.os.Bundle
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.muz.banksoalan.audio.SoundEngine
import com.muz.banksoalan.data.ProfileRepository
import com.muz.banksoalan.model.CategoryCatalog
import com.muz.banksoalan.model.MainCategory
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.screens.CategoryScreen
import com.muz.banksoalan.ui.screens.ProfileHubScreen
import com.muz.banksoalan.ui.screens.QuizSetupPlaceholderScreen
import com.muz.banksoalan.ui.screens.SettingsPlaceholderScreen
import com.muz.banksoalan.ui.screens.SubCategoryScreen
import com.muz.banksoalan.ui.theme.BankSoalanTheme

class MainActivity : ComponentActivity() {
    private lateinit var soundEngine: SoundEngine
    private lateinit var profileRepository: ProfileRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundEngine = SoundEngine(this)
        profileRepository = ProfileRepository(this)

        setContent {
            BankSoalanTheme {
                BankSoalanApp(
                    soundEngine = soundEngine,
                    profileRepository = profileRepository
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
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
        if (::soundEngine.isInitialized) {
            soundEngine.release()
        }
    }
}

@Composable
fun BankSoalanApp(
    soundEngine: SoundEngine,
    profileRepository: ProfileRepository
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedMainCategory by remember { mutableStateOf<MainCategory?>(null) }
    var selectedSubCategory by remember { mutableStateOf<SubCategory?>(null) }
    var showQuizSetup by remember { mutableStateOf(false) }

    var profiles by remember { mutableStateOf(profileRepository.loadProfiles()) }
    var activeProfileId by remember {
        mutableStateOf(profileRepository.getActiveProfileId(profiles))
    }
    val activeProfile = profiles.find { it.id == activeProfileId } ?: profiles.first()

    var bgmEnabled by remember { mutableStateOf(soundEngine.bgmEnabled) }
    var sfxEnabled by remember { mutableStateOf(soundEngine.sfxEnabled) }

    Scaffold(
        bottomBar = {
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedTab == 0) {
                when {
                    selectedSubCategory != null && showQuizSetup -> {
                        QuizSetupPlaceholderScreen(
                            subCategory = selectedSubCategory!!,
                            activeProfile = activeProfile,
                            onBack = {
                                soundEngine.playClick()
                                showQuizSetup = false
                            }
                        )
                    }
                    selectedSubCategory != null -> {
                        ProfileHubScreen(
                            subCategory = selectedSubCategory!!,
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
                SettingsPlaceholderScreen(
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
                    }
                )
            }
        }
    }
}
