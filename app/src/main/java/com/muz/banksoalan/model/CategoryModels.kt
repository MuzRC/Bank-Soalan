package com.muz.banksoalan.model

import androidx.compose.ui.graphics.Color
import com.muz.banksoalan.ui.theme.MintGreen
import com.muz.banksoalan.ui.theme.SkyBlue

data class SubCategory(
    val id: String,
    val parentId: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val jsonRelativePath: String,
    val accentColor: Color
)

data class MainCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val accentColor: Color,
    val subCategories: List<SubCategory>
)

object CategoryCatalog {
    val mainCategories: List<MainCategory> = listOf(
        MainCategory(
            id = "agama",
            title = "Soalan Agama",
            subtitle = "Pendidikan Islam Sekolah Rendah (Tahun 1 - 6)",
            emoji = "🕌",
            accentColor = MintGreen,
            subCategories = listOf(
                SubCategory(
                    id = "akidah",
                    parentId = "agama",
                    title = "Akidah",
                    subtitle = "Rukun Iman, Rukun Islam, Malaikat & Sifat Allah",
                    emoji = "✨",
                    jsonRelativePath = "agama/akidah.json",
                    accentColor = SkyBlue
                )
            )
        )
    )
}
