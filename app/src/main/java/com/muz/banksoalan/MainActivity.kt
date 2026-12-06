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
import com.muz.banksoalan.model.CategoryCatalog
import com.muz.banksoalan.model.MainCategory
import com.muz.banksoalan.model.SubCategory
import com.muz.banksoalan.ui.screens.CategoryScreen
import com.muz.banksoalan.ui.screens.ProfileHubPlaceholderScreen
import com.muz.banksoalan.ui.screens.SettingsPlaceholderScreen
import com.muz.banksoalan.ui.screens.SubCategoryScreen
import com.muz.banksoalan.ui.theme.BankSoalanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BankSoalanTheme {
                BankSoalanApp()
            }
        }
    }
}

@Composable
fun BankSoalanApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedMainCategory by remember { mutableStateOf<MainCategory?>(null) }
    var selectedSubCategory by remember { mutableStateOf<SubCategory?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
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
                    onClick = { selectedTab = 1 },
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
                    selectedSubCategory != null -> {
                        ProfileHubPlaceholderScreen(
                            subCategory = selectedSubCategory!!,
                            onBack = { selectedSubCategory = null }
                        )
                    }
                    selectedMainCategory != null -> {
                        SubCategoryScreen(
                            mainCategory = selectedMainCategory!!,
                            onBack = { selectedMainCategory = null },
                            onSelectSubCategory = { sub -> selectedSubCategory = sub }
                        )
                    }
                    else -> {
                        CategoryScreen(
                            categories = CategoryCatalog.mainCategories,
                            onSelectCategory = { main -> selectedMainCategory = main }
                        )
                    }
                }
            } else {
                SettingsPlaceholderScreen()
            }
        }
    }
}
