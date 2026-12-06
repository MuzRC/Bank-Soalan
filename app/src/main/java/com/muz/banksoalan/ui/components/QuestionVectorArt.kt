package com.muz.banksoalan.ui.components

import com.muz.banksoalan.R

object QuestionVectorArt {
    fun resolve(imageKey: String?): Int? {
        if (imageKey == null) return null
        return when (imageKey) {
            // RBT: Keselamatan Bengkel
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

            // RBT: Simbol Litar Elektronik
            "rbt_litar_sel_kering" -> R.drawable.q_rbt_litar_sel_kering
            "rbt_litar_suis" -> R.drawable.q_rbt_litar_suis
            "rbt_litar_led" -> R.drawable.q_rbt_litar_led
            "rbt_litar_perintang" -> R.drawable.q_rbt_litar_perintang

            // Sejarah & Warisan
            "sej_jalur_gemilang" -> R.drawable.q_sej_jalur_gemilang
            "sej_bunga_raya" -> R.drawable.q_sej_bunga_raya
            "sej_keris" -> R.drawable.q_sej_keris
            "sej_a_famosa" -> R.drawable.q_sej_a_famosa
            "sej_batu_bersurat" -> R.drawable.q_sej_batu_bersurat
            "sej_alat_batu" -> R.drawable.q_sej_alat_batu
            "sej_kapal_layar" -> R.drawable.q_sej_kapal_layar
            "sej_tengkolok_diraja" -> R.drawable.q_sej_tengkolok_diraja

            // PJPK: Pemakanan & Keselamatan
            "pjpk_piramid_makanan" -> R.drawable.q_pjpk_piramid_makanan
            "pjpk_pinggan_sihat" -> R.drawable.q_pjpk_pinggan_sihat
            "pjpk_lintasan_belang" -> R.drawable.q_pjpk_lintasan_belang
            "pjpk_dilarang_berenang" -> R.drawable.q_pjpk_dilarang_berenang
            "pjpk_peti_cemas" -> R.drawable.q_pjpk_peti_cemas
            "pjpk_larangan_merokok" -> R.drawable.q_pjpk_larangan_merokok

            // PSV & Muzik
            "psv_roda_warna" -> R.drawable.q_psv_roda_warna
            "psv_garisan_beralun" -> R.drawable.q_psv_garisan_beralun
            "psv_garisan_zig_zag" -> R.drawable.q_psv_garisan_zig_zag
            "psv_anyaman_kelarai" -> R.drawable.q_psv_anyaman_kelarai
            "psv_not_semibrif" -> R.drawable.q_psv_not_semibrif
            "psv_not_minim" -> R.drawable.q_psv_not_minim
            "psv_not_krocet" -> R.drawable.q_psv_not_krocet
            "psv_not_kuaver" -> R.drawable.q_psv_not_kuaver

            // Pengetahuan Am & IQ
            "am_bendera_sabah" -> R.drawable.q_am_bendera_sabah
            "am_bendera_sarawak" -> R.drawable.q_am_bendera_sarawak
            "am_menara_petronas" -> R.drawable.q_am_menara_petronas
            "am_bunga_rafflesia" -> R.drawable.q_am_bunga_rafflesia
            "am_pola_bentuk" -> R.drawable.q_am_pola_bentuk
            "am_pola_putaran" -> R.drawable.q_am_pola_putaran
            "am_pola_bilangan" -> R.drawable.q_am_pola_bilangan
            "am_pola_warna" -> R.drawable.q_am_pola_warna

            // Sains (Bumi & Angkasa)
            "sains_sistem_suria" -> R.drawable.q_sains_sistem_suria
            "sains_bentuk_muka_bumi" -> R.drawable.q_sains_bentuk_muka_bumi
            "sains_jenis_tanah" -> R.drawable.q_sains_jenis_tanah
            "sains_kitaran_air" -> R.drawable.q_sains_kitaran_air
            "sains_arah_bayang" -> R.drawable.q_sains_arah_bayang
            "sains_siang_malam" -> R.drawable.q_sains_siang_malam
            "sains_fasa_bulan" -> R.drawable.q_sains_fasa_bulan
            "sains_gerhana_bulan" -> R.drawable.q_sains_gerhana_bulan
            "sains_gerhana_matahari" -> R.drawable.q_sains_gerhana_matahari
            "sains_buruj_biduk" -> R.drawable.q_sains_buruj_biduk
            "sains_buruj_pari" -> R.drawable.q_sains_buruj_pari
            "sains_buruj_belantik" -> R.drawable.q_sains_buruj_belantik

            else -> null
        }
    }
}
