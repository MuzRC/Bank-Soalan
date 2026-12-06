package com.muz.banksoalan.model

import androidx.compose.ui.graphics.Color
import com.muz.banksoalan.ui.theme.DeepSkyBlue
import com.muz.banksoalan.ui.theme.MintGreen
import com.muz.banksoalan.ui.theme.SkyBlue
import com.muz.banksoalan.ui.theme.SoftPurple
import com.muz.banksoalan.ui.theme.WarmOrange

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
                ),
                SubCategory(
                    id = "ibadah",
                    parentId = "agama",
                    title = "Ibadah",
                    subtitle = "Wuduk, Solat, Puasa Ramadan, Zakat & Bersuci",
                    emoji = "🤲",
                    jsonRelativePath = "agama/ibadah.json",
                    accentColor = MintGreen
                ),
                SubCategory(
                    id = "sirah",
                    parentId = "agama",
                    title = "Sirah",
                    subtitle = "Kisah Nabi Muhammad SAW, Hijrah & Para Rasul",
                    emoji = "📜",
                    jsonRelativePath = "agama/sirah.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "adab",
                    parentId = "agama",
                    title = "Adab & Akhlak",
                    subtitle = "Doa Harian, Adab Ibu Bapa, Guru & Sifat Terpuji",
                    emoji = "💖",
                    jsonRelativePath = "agama/adab.json",
                    accentColor = Color(0xFFEC407A)
                ),
                SubCategory(
                    id = "quran_jawi",
                    parentId = "agama",
                    title = "Al-Quran & Jawi",
                    subtitle = "Surah Lazim, Huruf Hijaiyah, Tajwid Asas & Jawi",
                    emoji = "📖",
                    jsonRelativePath = "agama/quran_jawi.json",
                    accentColor = SoftPurple
                )
            )
        ),
        MainCategory(
            id = "sains",
            title = "Sains",
            subtitle = "Sains Sekolah Rendah KSSR (Tahun 1 - 6)",
            emoji = "🔬",
            accentColor = SkyBlue,
            subCategories = listOf(
                SubCategory(
                    id = "hidupan",
                    parentId = "sains",
                    title = "Hidupan (Haiwan & Tumbuhan)",
                    subtitle = "Kitaran Hidup, Fotosintesis, Rantai Makanan & Kemandirian",
                    emoji = "🌿",
                    jsonRelativePath = "sains/hidupan.json",
                    accentColor = Color(0xFF43A047)
                ),
                SubCategory(
                    id = "manusia",
                    parentId = "sains",
                    title = "Manusia & Kesihatan",
                    subtitle = "5 Deria, Gigi, Pernafasan, Rangka & Pencernaan",
                    emoji = "🫀",
                    jsonRelativePath = "sains/manusia.json",
                    accentColor = Color(0xFFEF5350)
                ),
                SubCategory(
                    id = "bahan",
                    parentId = "sains",
                    title = "Fizik & Bahan",
                    subtitle = "Magnet, Elektrik, Cahaya, Haba, Jirim & Daya",
                    emoji = "⚡",
                    jsonRelativePath = "sains/bahan.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "angkasa",
                    parentId = "sains",
                    title = "Bumi & Angkasa",
                    subtitle = "Sistem Suria, Planet, Fasa Bulan, Gerhana & Buruj",
                    emoji = "🪐",
                    jsonRelativePath = "sains/angkasa.json",
                    accentColor = DeepSkyBlue
                )
            )
        ),
        MainCategory(
            id = "matematik",
            title = "Matematik",
            subtitle = "Matematik Sekolah Rendah KSSR (Tahun 1 - 6)",
            emoji = "🧮",
            accentColor = WarmOrange,
            subCategories = listOf(
                SubCategory(
                    id = "operasi",
                    parentId = "matematik",
                    title = "Operasi Asas",
                    subtitle = "Tambah, Tolak, Darab, Bahagi, Nilai Tempat & Operasi Bergabung",
                    emoji = "➕",
                    jsonRelativePath = "matematik/operasi.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "pecahan",
                    parentId = "matematik",
                    title = "Pecahan, Perpuluhan & Peratus",
                    subtitle = "Pecahan Wajar, Perpuluhan, Peratus & Pengiraan Mudah",
                    emoji = "🍰",
                    jsonRelativePath = "matematik/pecahan.json",
                    accentColor = Color(0xFFAB47BC)
                ),
                SubCategory(
                    id = "ukuran",
                    parentId = "matematik",
                    title = "Wang, Masa & Ukuran",
                    subtitle = "Duit RM & Sen, Jam, Panjang (cm/m), Jisim (g/kg) & Isi Padu",
                    emoji = "⏱️",
                    jsonRelativePath = "matematik/ukuran.json",
                    accentColor = MintGreen
                ),
                SubCategory(
                    id = "bentuk",
                    parentId = "matematik",
                    title = "Bentuk & Ruang",
                    subtitle = "Bentuk 2D & 3D, Perimeter, Luas, Isi Padu & Sudut",
                    emoji = "📐",
                    jsonRelativePath = "matematik/bentuk.json",
                    accentColor = SkyBlue
                )
            )
        ),
        MainCategory(
            id = "bm",
            title = "Bahasa Melayu",
            subtitle = "Bahasa Melayu Sekolah Rendah KSSR (Tahun 1 - 6)",
            emoji = "📚",
            accentColor = SoftPurple,
            subCategories = listOf(
                SubCategory(
                    id = "tatabahasa",
                    parentId = "bm",
                    title = "Tatabahasa",
                    subtitle = "Kata Nama, Kata Kerja, Penjodoh Bilangan, Kata Hubung & Sendi",
                    emoji = "📝",
                    jsonRelativePath = "bm/tatabahasa.json",
                    accentColor = SoftPurple
                ),
                SubCategory(
                    id = "peribahasa",
                    parentId = "bm",
                    title = "Simpulan Bahasa & Peribahasa",
                    subtitle = "Simpulan Bahasa Popular & Peribahasa Sekolah Rendah",
                    emoji = "💬",
                    jsonRelativePath = "bm/peribahasa.json",
                    accentColor = Color(0xFFEC407A)
                ),
                SubCategory(
                    id = "kosa_kata",
                    parentId = "bm",
                    title = "Sinonim & Antonim",
                    subtitle = "Kata Seerti, Kata Berlawan & Perbendaharaan Kata",
                    emoji = "🔄",
                    jsonRelativePath = "bm/kosa_kata.json",
                    accentColor = MintGreen
                ),
                SubCategory(
                    id = "ejaan",
                    parentId = "bm",
                    title = "Ejaan & Imbuhan",
                    subtitle = "Ejaan Tepat DBP, Kata Majmuk, Kata Ganda & Imbuhan",
                    emoji = "✍️",
                    jsonRelativePath = "bm/ejaan.json",
                    accentColor = WarmOrange
                )
            )
        ),
        MainCategory(
            id = "english",
            title = "English",
            subtitle = "Primary School English CEFR (Year 1 - Year 6)",
            emoji = "🇬🇧",
            accentColor = Color(0xFF3949AB),
            subCategories = listOf(
                SubCategory(
                    id = "grammar",
                    parentId = "english",
                    title = "Grammar & Tenses",
                    subtitle = "Articles, Pronouns, Prepositions, Tenses & Conjunctions",
                    emoji = "📘",
                    jsonRelativePath = "english/grammar.json",
                    accentColor = Color(0xFF3949AB)
                ),
                SubCategory(
                    id = "vocabulary",
                    parentId = "english",
                    title = "Vocabulary",
                    subtitle = "Everyday Words, Occupations, Synonyms & Antonyms",
                    emoji = "🔤",
                    jsonRelativePath = "english/vocabulary.json",
                    accentColor = MintGreen
                ),
                SubCategory(
                    id = "idioms",
                    parentId = "english",
                    title = "Idioms & Similes",
                    subtitle = "Fun Similes, Common Idioms & Everyday Proverbs",
                    emoji = "🐝",
                    jsonRelativePath = "english/idioms.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "social",
                    parentId = "english",
                    title = "Social Expressions & Spelling",
                    subtitle = "Polite Greetings, Punctuation, Plurals & Correct Spelling",
                    emoji = "🗣️",
                    jsonRelativePath = "english/social.json",
                    accentColor = Color(0xFFEC407A)
                )
            )
        ),
        MainCategory(
            id = "rbt",
            title = "RBT (Reka Bentuk & Teknologi)",
            subtitle = "RBT Sekolah Rendah KSSR Tahap 2 (Tahun 4 - 6)",
            emoji = "🛠️",
            accentColor = Color(0xFF00897B),
            subCategories = listOf(
                SubCategory(
                    id = "bengkel",
                    parentId = "rbt",
                    title = "Keselamatan Bengkel & Alatan",
                    subtitle = "Simbol Keselamatan, Peraturan Bengkel & Fungsi Alatan Tangan",
                    emoji = "🦺",
                    jsonRelativePath = "rbt/bengkel.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "rekabentuk",
                    parentId = "rbt",
                    title = "Reka Bentuk & Jahitan",
                    subtitle = "Elemen Reka Bentuk, Pembungkusan & Mata Jahitan Asas",
                    emoji = "🧵",
                    jsonRelativePath = "rbt/rekabentuk.json",
                    accentColor = Color(0xFFEC407A)
                ),
                SubCategory(
                    id = "pertanian",
                    parentId = "rbt",
                    title = "Teknologi Pertanian Moden",
                    subtitle = "Pertanian Bandar, Hidroponik, Fertigasi & Akuaponik",
                    emoji = "🌱",
                    jsonRelativePath = "rbt/pertanian.json",
                    accentColor = Color(0xFF43A047)
                ),
                SubCategory(
                    id = "koding",
                    parentId = "rbt",
                    title = "Pengaturcaraan & Elektronik",
                    subtitle = "Algoritma, Carta Alir, Scratch & Simbol Litar Elektronik",
                    emoji = "🤖",
                    jsonRelativePath = "rbt/koding.json",
                    accentColor = DeepSkyBlue
                )
            )
        ),
        MainCategory(
            id = "sejarah",
            title = "Sejarah",
            subtitle = "Sejarah Sekolah Rendah KSSR Tahap 2 (Tahun 4 - 6)",
            emoji = "🏛️",
            accentColor = Color(0xFF8D6E63),
            subCategories = listOf(
                SubCategory(
                    id = "asas",
                    parentId = "sejarah",
                    title = "Asas Sejarah & Prasejarah",
                    subtitle = "Sumber Sejarah, Zaman Air Batu, Prasejarah & Kerajaan Awal",
                    emoji = "🏺",
                    jsonRelativePath = "sejarah/asas.json",
                    accentColor = Color(0xFF8D6E63)
                ),
                SubCategory(
                    id = "melaka",
                    parentId = "sejarah",
                    title = "Kesultanan Melayu Melaka",
                    subtitle = "Parameswara, Hang Tuah, Tun Perak, Pembesar & Kegemilangan",
                    emoji = "⚔️",
                    jsonRelativePath = "sejarah/melaka.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "negara",
                    parentId = "sejarah",
                    title = "Identiti & Kemerdekaan",
                    subtitle = "Jalur Gemilang, Bunga Raya, Rukun Negara, 1957 & Malaysia 1963",
                    emoji = "🇲🇾",
                    jsonRelativePath = "sejarah/negara.json",
                    accentColor = Color(0xFFD32F2F)
                ),
                SubCategory(
                    id = "warisan",
                    parentId = "sejarah",
                    title = "Tokoh & Warisan Malaysia",
                    subtitle = "Pejuang Tempatan, Yang di-Pertuan Agong & Warisan Kaum",
                    emoji = "👑",
                    jsonRelativePath = "sejarah/warisan.json",
                    accentColor = SoftPurple
                )
            )
        ),
        MainCategory(
            id = "arab",
            title = "Bahasa Arab",
            subtitle = "Bahasa Arab Sekolah Rendah KSSR & KAFA (Tahun 1 - 6)",
            emoji = "🌙",
            accentColor = Color(0xFF00796B),
            subCategories = listOf(
                SubCategory(
                    id = "nombor",
                    parentId = "arab",
                    title = "Nombor & Masa",
                    subtitle = "Nombor 1 - 100, Hari dalam Seminggu, Waktu & Bulan Asas",
                    emoji = "🔢",
                    jsonRelativePath = "arab/nombor.json",
                    accentColor = Color(0xFF00796B)
                ),
                SubCategory(
                    id = "sekolah",
                    parentId = "arab",
                    title = "Keluarga & Sekolah",
                    subtitle = "Ahli Keluarga, Peralatan Kelas, Tempat di Sekolah & Pekerjaan",
                    emoji = "🎒",
                    jsonRelativePath = "arab/sekolah.json",
                    accentColor = SkyBlue
                ),
                SubCategory(
                    id = "alam",
                    parentId = "arab",
                    title = "Haiwan, Buah & Warna",
                    subtitle = "Nama Haiwan, Buah-buahan, Sayur-sayuran & Warna Asas",
                    emoji = "🍎",
                    jsonRelativePath = "arab/alam.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "tatabahasa_arab",
                    parentId = "arab",
                    title = "Anggota Badan & Kata Asas",
                    subtitle = "Anggota Badan, Kata Ganti Nama, Kata Tunjuk & Ucapan Harian",
                    emoji = "🗣️",
                    jsonRelativePath = "arab/tatabahasa.json",
                    accentColor = SoftPurple
                )
            )
        ),
        MainCategory(
            id = "pjpk",
            title = "PJPK",
            subtitle = "Pendidikan Jasmani & Kesihatan KSSR (Tahun 1 - 6)",
            emoji = "🏃",
            accentColor = Color(0xFF2E7D32),
            subCategories = listOf(
                SubCategory(
                    id = "kecergasan",
                    parentId = "pjpk",
                    title = "Pergerakan & Kecergasan",
                    subtitle = "Lokomotor, Memanaskan Badan, Imbangan, SEGAK & Daya Tahan",
                    emoji = "🤸",
                    jsonRelativePath = "pjpk/kecergasan.json",
                    accentColor = Color(0xFF2E7D32)
                ),
                SubCategory(
                    id = "sukan",
                    parentId = "pjpk",
                    title = "Permainan & Sukan",
                    subtitle = "Bola Sepak, Badminton, Bola Jaring, Olahraga & Semangat Sukan",
                    emoji = "⚽",
                    jsonRelativePath = "pjpk/sukan.json",
                    accentColor = SkyBlue
                ),
                SubCategory(
                    id = "kesihatan",
                    parentId = "pjpk",
                    title = "Pemakanan & Kesihatan Diri",
                    subtitle = "Piramid Makanan, Pinggan Sihat, Kebersihan & Pengurusan Emosi",
                    emoji = "🥗",
                    jsonRelativePath = "pjpk/kesihatan.json",
                    accentColor = MintGreen
                ),
                SubCategory(
                    id = "keselamatan",
                    parentId = "pjpk",
                    title = "Keselamatan & Pertolongan Cemas",
                    subtitle = "Keselamatan Jalan Raya, Air, Bahaya Rokok/Vape & Rawatan Awal",
                    emoji = "⛑️",
                    jsonRelativePath = "pjpk/keselamatan.json",
                    accentColor = Color(0xFFD32F2F)
                )
            )
        ),
        MainCategory(
            id = "psv",
            title = "PSV & Muzik",
            subtitle = "Pendidikan Seni Visual & Muzik KSSR (Tahun 1 - 6)",
            emoji = "🎨",
            accentColor = Color(0xFFD81B60),
            subCategories = listOf(
                SubCategory(
                    id = "warna",
                    parentId = "psv",
                    title = "Warna & Unsur Seni",
                    subtitle = "Roda Warna, Garisan, Rupa, Bentuk, Jalinan & Prinsip Rekaan",
                    emoji = "🌈",
                    jsonRelativePath = "psv/warna.json",
                    accentColor = Color(0xFFD81B60)
                ),
                SubCategory(
                    id = "kraf",
                    parentId = "psv",
                    title = "Teknik & Kraf Tradisional",
                    subtitle = "Kolaj, Montaj, Resis Batik, Anyaman Kelarai, Tembikar & Wau",
                    emoji = "🧺",
                    jsonRelativePath = "psv/kraf.json",
                    accentColor = WarmOrange
                ),
                SubCategory(
                    id = "media",
                    parentId = "psv",
                    title = "Alatan & Media Seni",
                    subtitle = "Media Kering & Basah, Palet, Berus & Keselamatan Bahan Seni",
                    emoji = "🖌️",
                    jsonRelativePath = "psv/media.json",
                    accentColor = SkyBlue
                ),
                SubCategory(
                    id = "muzik",
                    parentId = "psv",
                    title = "Asas Muzik & Alat Tradisional",
                    subtitle = "Not Muzik, Tempo, Dinamik, Rekoder, Sompoton & Sape",
                    emoji = "🎵",
                    jsonRelativePath = "psv/muzik.json",
                    accentColor = SoftPurple
                )
            )
        ),
        MainCategory(
            id = "am_iq",
            title = "Pengetahuan Am & IQ",
            subtitle = "Fakta Malaysia, Dunia, Logik Pola & Teka-Teki Pintar",
            emoji = "🧠",
            accentColor = Color(0xFF5E35B1),
            subCategories = listOf(
                SubCategory(
                    id = "malaysia",
                    parentId = "am_iq",
                    title = "Malaysia & Negeri-Negeri",
                    subtitle = "Bendera Negeri, Ibu Negeri, Mercu Tanda & Khazanah Malaysia",
                    emoji = "🇲🇾",
                    jsonRelativePath = "am_iq/malaysia.json",
                    accentColor = Color(0xFFD32F2F)
                ),
                SubCategory(
                    id = "dunia",
                    parentId = "am_iq",
                    title = "Dunia & Geografi",
                    subtitle = "7 Benua, Lautan, Negara ASEAN, Ibu Negara & Haiwan Dunia",
                    emoji = "🌍",
                    jsonRelativePath = "am_iq/dunia.json",
                    accentColor = SkyBlue
                ),
                SubCategory(
                    id = "logik",
                    parentId = "am_iq",
                    title = "Logik & Pola IQ",
                    subtitle = "Pola Bentuk, Putaran, Turutan Nombor, Analogi & Penaakulan",
                    emoji = "🧩",
                    jsonRelativePath = "am_iq/logik.json",
                    accentColor = Color(0xFF5E35B1)
                ),
                SubCategory(
                    id = "fakta",
                    parentId = "am_iq",
                    title = "Teka-Teki & Fakta Unik",
                    subtitle = "Teka-Teki Pintar, Ciptaan Terkenal & Fakta Unik Harian",
                    emoji = "💡",
                    jsonRelativePath = "am_iq/fakta.json",
                    accentColor = WarmOrange
                )
            )
        )
    )
}
