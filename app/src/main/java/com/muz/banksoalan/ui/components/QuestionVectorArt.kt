package com.muz.banksoalan.ui.components

import androidx.annotation.DrawableRes
import com.muz.banksoalan.R

/**
 * Pemetaan terus kunci JSON ("gambar") ke R.drawable vektor.
 * Pemetaan statik ini memastikan R8 / isShrinkResources TIDAK memadam mana-mana vektor.
 */
object QuestionVectorArt {
    @DrawableRes
    fun resolve(key: String?): Int? {
        return when (key?.trim()) {
            // RBT: Simbol Keselamatan Bengkel
            "rbt_mudah_terbakar" -> R.drawable.q_rbt_mudah_terbakar
            "rbt_beracun" -> R.drawable.q_rbt_beracun
            "rbt_voltan_tinggi" -> R.drawable.q_rbt_voltan_tinggi
            "rbt_pemadam_api" -> R.drawable.q_rbt_pemadam_api

            // RBT: Mata Jahitan Asas
            "rbt_jahitan_jelujur" -> R.drawable.q_rbt_jahitan_jelujur
            "rbt_jahitan_kia" -> R.drawable.q_rbt_jahitan_kia
            "rbt_jahitan_insang_pari" -> R.drawable.q_rbt_jahitan_insang_pari

            // RBT: Simbol Carta Alir
            "rbt_carta_terminal" -> R.drawable.q_rbt_carta_terminal
            "rbt_carta_proses" -> R.drawable.q_rbt_carta_proses
            "rbt_carta_pilihan" -> R.drawable.q_rbt_carta_pilihan

            // RBT: Simbol Komponen Litar Elektronik
            "rbt_litar_sel_kering" -> R.drawable.q_rbt_litar_sel_kering
            "rbt_litar_suis" -> R.drawable.q_rbt_litar_suis
            "rbt_litar_led" -> R.drawable.q_rbt_litar_led
            "rbt_litar_perintang" -> R.drawable.q_rbt_litar_perintang

            else -> null
        }
    }
}
