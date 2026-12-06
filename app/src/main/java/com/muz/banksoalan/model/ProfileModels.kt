package com.muz.banksoalan.model

data class SubCategoryStats(
    val totalCorrect: Int = 0,
    val bestStreak: Int = 0,
    val sessionsCompleted: Int = 0,
    val perfectSessions: Int = 0
)

data class PlayerProfile(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val claimedAchievementIds: Set<String> = emptySet(),
    val statsBySubCategory: Map<String, SubCategoryStats> = emptyMap()
)

enum class AchievementMetric {
    // Metrik Sub-Topik
    PROFILE_READY,
    TOTAL_CORRECT,
    BEST_STREAK,
    SESSIONS_COMPLETED,

    // Metrik Jangka Masa Panjang (Terkumpul Merentas Semua Sub-Topik Kategori Utama)
    CATEGORY_TOTAL_CORRECT,
    CATEGORY_BEST_STREAK,
    CATEGORY_SESSIONS_COMPLETED,
    CATEGORY_PERFECT_SESSIONS,
    CATEGORY_ALL_SUBTOPICS_30
}

data class AchievementDef(
    val id: String,
    val subCategoryId: String,
    val title: String,
    val description: String,
    val medalEmoji: String,
    val medalName: String,
    val metric: AchievementMetric,
    val target: Int,
    val mainCategoryId: String = "",
    val isLongTerm: Boolean = false
)

object AvatarCatalog {
    val emojis: List<String> = listOf(
        "🦁", "🐼", "🦊", "🐰", "🐱", "🐯",
        "🦉", "🐧", "🦄", "🐝", "🌟", "🚀"
    )
}

object AchievementCatalog {
    private val subTopicAchievements: List<AchievementDef> = listOf(
        // --- AGAMA: AKIDAH ---
        AchievementDef("akidah_welcome", "akidah", "Langkah Pertama Akidah", "Sedia memulakan pengembaraan ilmu Akidah!", "🌱", "Tunas Iman", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("akidah_correct_10", "akidah", "Bintang Akidah", "Jawab 10 soalan Akidah dengan betul.", "⭐", "Bintang Akidah", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("akidah_streak_5", "akidah", "Pantas & Tepat", "Capai 5 jawapan betul berturut-turut dalam Akidah.", "🔥", "Api Semangat", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("akidah_sessions_3", "akidah", "Murid Rajin Akidah", "Tamatkan 3 sesi kuiz Akidah.", "🏆", "Piala Akidah", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("akidah_correct_30", "akidah", "Juara Akidah", "Kumpul 30 jawapan betul dalam Akidah.", "👑", "Mahkota Akidah", AchievementMetric.TOTAL_CORRECT, 30),

        // --- AGAMA: IBADAH ---
        AchievementDef("ibadah_welcome", "ibadah", "Langkah Pertama Ibadah", "Sedia belajar ilmu Ibadah dengan ceria!", "💧", "Titisan Wuduk", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("ibadah_correct_10", "ibadah", "Anak Soleh", "Jawab 10 soalan Ibadah dengan betul.", "🕌", "Lencana Solat", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("ibadah_streak_5", "ibadah", "Tekun Beribadah", "Capai 5 jawapan betul berturut-turut dalam Ibadah.", "🌟", "Sinar Ibadah", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("ibadah_sessions_3", "ibadah", "Istiqamah Ibadah", "Tamatkan 3 sesi kuiz Ibadah.", "🏅", "Pingat Istiqamah", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("ibadah_correct_30", "ibadah", "Juara Ibadah", "Kumpul 30 jawapan betul dalam Ibadah.", "👑", "Mahkota Ibadah", AchievementMetric.TOTAL_CORRECT, 30),

        // --- AGAMA: SIRAH ---
        AchievementDef("sirah_welcome", "sirah", "Pengembara Sirah", "Sedia meneroka kisah Nabi dan Rasul!", "🧭", "Kompas Sirah", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("sirah_correct_10", "sirah", "Pencinta Sirah", "Jawab 10 soalan Sirah dengan betul.", "📜", "Skrol Sirah", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("sirah_streak_5", "sirah", "Ingatan Tajam", "Capai 5 jawapan betul berturut-turut dalam Sirah.", "⚡", "Kilat Sejarah", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("sirah_sessions_3", "sirah", "Pengkaji Sirah", "Tamatkan 3 sesi kuiz Sirah.", "🏆", "Piala Sirah", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("sirah_correct_30", "sirah", "Juara Sirah", "Kumpul 30 jawapan betul dalam Sirah.", "👑", "Mahkota Sirah", AchievementMetric.TOTAL_CORRECT, 30),

        // --- AGAMA: ADAB & AKHLAK ---
        AchievementDef("adab_welcome", "adab", "Hati Mulia", "Sedia mengamalkan adab dan akhlak terpuji!", "🌸", "Bunga Adab", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("adab_correct_10", "adab", "Anak Berbudi", "Jawab 10 soalan Adab & Akhlak dengan betul.", "💖", "Lencana Budi", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("adab_streak_5", "adab", "Akhlak Terpuji", "Capai 5 jawapan betul berturut-turut dalam Adab.", "✨", "Kilauan Akhlak", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("adab_sessions_3", "adab", "Sahabat Baik", "Tamatkan 3 sesi kuiz Adab & Akhlak.", "🎖️", "Pingat Akhlak", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("adab_correct_30", "adab", "Ikon Adab", "Kumpul 30 jawapan betul dalam Adab & Akhlak.", "👑", "Mahkota Adab", AchievementMetric.TOTAL_CORRECT, 30),

        // --- AGAMA: AL-QURAN & JAWI ---
        AchievementDef("quran_jawi_welcome", "quran_jawi", "Celik Al-Quran & Jawi", "Sedia menguasai Al-Quran, Tajwid & Jawi!", "📖", "Kitab Ilmu", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("quran_jawi_correct_10", "quran_jawi", "Pintar Jawi", "Jawab 10 soalan Al-Quran & Jawi dengan betul.", "✒️", "Pena Jawi", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("quran_jawi_streak_5", "quran_jawi", "Fasih Tajwid", "Capai 5 jawapan betul berturut-turut dalam Al-Quran & Jawi.", "🌙", "Bulan Tajwid", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("quran_jawi_sessions_3", "quran_jawi", "Rajin Mengaji", "Tamatkan 3 sesi kuiz Al-Quran & Jawi.", "🏆", "Piala Mengaji", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("quran_jawi_correct_30", "quran_jawi", "Juara Al-Quran & Jawi", "Kumpul 30 jawapan betul dalam Al-Quran & Jawi.", "👑", "Mahkota Al-Quran", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SAINS: HIDUPAN ---
        AchievementDef("hidupan_welcome", "hidupan", "Peneroka Alam", "Sedia meneroka dunia haiwan dan tumbuhan!", "🌿", "Daun Hijau", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("hidupan_correct_10", "hidupan", "Sahabat Alam", "Jawab 10 soalan Hidupan dengan betul.", "🦋", "Rama-Rama", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("hidupan_streak_5", "hidupan", "Pakar Ekosistem", "Capai 5 jawapan betul berturut-turut dalam Hidupan.", "🌻", "Bunga Matahari", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("hidupan_sessions_3", "hidupan", "Saintis Alam", "Tamatkan 3 sesi kuiz Hidupan.", "🏆", "Piala Alam", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("hidupan_correct_30", "hidupan", "Juara Hidupan", "Kumpul 30 jawapan betul dalam Hidupan.", "👑", "Mahkota Alam", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SAINS: MANUSIA & KESIHATAN ---
        AchievementDef("manusia_welcome", "manusia", "Doktor Cilik", "Sedia mengenali tubuh badan manusia!", "🩺", "Stetoskop Cilik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("manusia_correct_10", "manusia", "Badan Sihat", "Jawab 10 soalan Manusia & Kesihatan dengan betul.", "🍎", "Epal Sihat", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("manusia_streak_5", "manusia", "Otak Cerdas", "Capai 5 jawapan betul berturut-turut dalam Manusia.", "🧠", "Minda Cerdas", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("manusia_sessions_3", "manusia", "Wira Kesihatan", "Tamatkan 3 sesi kuiz Manusia & Kesihatan.", "🏅", "Pingat Sihat", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("manusia_correct_30", "manusia", "Juara Kesihatan", "Kumpul 30 jawapan betul dalam Manusia & Kesihatan.", "👑", "Mahkota Kesihatan", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SAINS: FIZIK & BAHAN ---
        AchievementDef("bahan_welcome", "bahan", "Pencipta Cilik", "Sedia menguji magnet, elektrik dan cahaya!", "🧲", "Magnet Hebat", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("bahan_correct_10", "bahan", "Bijak Bahan", "Jawab 10 soalan Fizik & Bahan dengan betul.", "💡", "Mentol Pintar", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("bahan_streak_5", "bahan", "Kilat Fizik", "Capai 5 jawapan betul berturut-turut dalam Fizik & Bahan.", "⚡", "Kilat Tenaga", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("bahan_sessions_3", "bahan", "Jurutera Muda", "Tamatkan 3 sesi kuiz Fizik & Bahan.", "🏆", "Piala Makmal", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("bahan_correct_30", "bahan", "Juara Fizik & Bahan", "Kumpul 30 jawapan betul dalam Fizik & Bahan.", "👑", "Mahkota Fizik", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SAINS: BUMI & ANGKASA ---
        AchievementDef("angkasa_welcome", "angkasa", "Angkasawan Cilik", "Sedia meneroka Sistem Suria dan angkasa!", "🚀", "Roket Cilik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("angkasa_correct_10", "angkasa", "Peneroka Planet", "Jawab 10 soalan Bumi & Angkasa dengan betul.", "🪐", "Cincin Zuhal", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("angkasa_streak_5", "angkasa", "Pemburu Bintang", "Capai 5 jawapan betul berturut-turut dalam Angkasa.", "☄️", "Komet Pantas", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("angkasa_sessions_3", "angkasa", "Kapten Galaksi", "Tamatkan 3 sesi kuiz Bumi & Angkasa.", "🏆", "Piala Galaksi", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("angkasa_correct_30", "angkasa", "Juara Angkasa", "Kumpul 30 jawapan betul dalam Bumi & Angkasa.", "👑", "Mahkota Galaksi", AchievementMetric.TOTAL_CORRECT, 30),

        // --- MATEMATIK: OPERASI ASAS ---
        AchievementDef("operasi_welcome", "operasi", "Jaguh Nombor", "Sedia menakluki tambah, tolak, darab dan bahagi!", "➕", "Bintang Nombor", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("operasi_correct_10", "operasi", "Cekap Mengira", "Jawab 10 soalan Operasi Asas dengan betul.", "🔢", "Lencana Kira", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("operasi_streak_5", "operasi", "Kilat Sifir", "Capai 5 jawapan betul berturut-turut dalam Operasi Asas.", "⚡", "Kilat Sifir", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("operasi_sessions_3", "operasi", "Tekun Mengira", "Tamatkan 3 sesi kuiz Operasi Asas.", "🏆", "Piala Operasi", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("operasi_correct_30", "operasi", "Juara Operasi Asas", "Kumpul 30 jawapan betul dalam Operasi Asas.", "👑", "Mahkota Nombor", AchievementMetric.TOTAL_CORRECT, 30),

        // --- MATEMATIK: PECAHAN, PERPULUHAN & PERATUS ---
        AchievementDef("pecahan_welcome", "pecahan", "Pemotong Piza", "Sedia menguasai pecahan, perpuluhan dan peratus!", "🍰", "Kek Pecahan", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("pecahan_correct_10", "pecahan", "Bijak Pecahan", "Jawab 10 soalan Pecahan & Peratus dengan betul.", "🎯", "Sasaran Tepat", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("pecahan_streak_5", "pecahan", "Pakar Peratus", "Capai 5 jawapan betul berturut-turut dalam Pecahan.", "🔥", "Api Peratus", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("pecahan_sessions_3", "pecahan", "Rajin Berlatih", "Tamatkan 3 sesi kuiz Pecahan & Peratus.", "🏅", "Pingat Pecahan", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("pecahan_correct_30", "pecahan", "Juara Pecahan", "Kumpul 30 jawapan betul dalam Pecahan & Peratus.", "👑", "Mahkota Peratus", AchievementMetric.TOTAL_CORRECT, 30),

        // --- MATEMATIK: WANG, MASA & UKURAN ---
        AchievementDef("ukuran_welcome", "ukuran", "Pengukur Hebat", "Sedia mengira wang, masa dan unit ukuran!", "⏱️", "Jam Emas", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("ukuran_correct_10", "ukuran", "Bijak Wang & Masa", "Jawab 10 soalan Wang, Masa & Ukuran dengan betul.", "💰", "Tabung Pintar", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("ukuran_streak_5", "ukuran", "Tepat Masa", "Capai 5 jawapan betul berturut-turut dalam Ukuran.", "🌟", "Bintang Masa", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("ukuran_sessions_3", "ukuran", "Pakar Unit", "Tamatkan 3 sesi kuiz Wang, Masa & Ukuran.", "🏆", "Piala Ukuran", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("ukuran_correct_30", "ukuran", "Juara Ukuran", "Kumpul 30 jawapan betul dalam Wang, Masa & Ukuran.", "👑", "Mahkota Ukuran", AchievementMetric.TOTAL_CORRECT, 30),

        // --- MATEMATIK: BENTUK & RUANG ---
        AchievementDef("bentuk_welcome", "bentuk", "Arkitek Cilik", "Sedia meneroka bentuk 2D, 3D, luas dan sudut!", "📐", "Sesiku Cilik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("bentuk_correct_10", "bentuk", "Pakar Bentuk", "Jawab 10 soalan Bentuk & Ruang dengan betul.", "🔷", "Permata Geometri", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("bentuk_streak_5", "bentuk", "Mata Tajam", "Capai 5 jawapan betul berturut-turut dalam Bentuk.", "✨", "Kilau Sudut", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("bentuk_sessions_3", "bentuk", "Pereka Muda", "Tamatkan 3 sesi kuiz Bentuk & Ruang.", "🏆", "Piala Geometri", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("bentuk_correct_30", "bentuk", "Juara Geometri", "Kumpul 30 jawapan betul dalam Bentuk & Ruang.", "👑", "Mahkota Ruang", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA MELAYU: TATABAHASA ---
        AchievementDef("tatabahasa_welcome", "tatabahasa", "Munsyi Cilik", "Sedia memantapkan tatabahasa Bahasa Melayu!", "📝", "Buku Bahasa", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("tatabahasa_correct_10", "tatabahasa", "Bijak Ayat", "Jawab 10 soalan Tatabahasa dengan betul.", "📖", "Lencana Ayat", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("tatabahasa_streak_5", "tatabahasa", "Tepat Tatabahasa", "Capai 5 jawapan betul berturut-turut dalam Tatabahasa.", "⚡", "Kilat Bahasa", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("tatabahasa_sessions_3", "tatabahasa", "Pejuang Bahasa", "Tamatkan 3 sesi kuiz Tatabahasa.", "🏆", "Piala Tatabahasa", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("tatabahasa_correct_30", "tatabahasa", "Juara Tatabahasa", "Kumpul 30 jawapan betul dalam Tatabahasa.", "👑", "Mahkota Bahasa", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA MELAYU: SIMPULAN BAHASA & PERIBAHASA ---
        AchievementDef("peribahasa_welcome", "peribahasa", "Pujangga Muda", "Sedia meneroka keindahan simpulan bahasa & peribahasa!", "💬", "Sinar Kata", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("peribahasa_correct_10", "peribahasa", "Pintar Kiasan", "Jawab 10 soalan Simpulan Bahasa & Peribahasa dengan betul.", "🌺", "Bunga Bahasa", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("peribahasa_streak_5", "peribahasa", "Otak Cair", "Capai 5 jawapan betul berturut-turut dalam Peribahasa.", "🔥", "Api Pujangga", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("peribahasa_sessions_3", "peribahasa", "Ulat Buku", "Tamatkan 3 sesi kuiz Simpulan Bahasa & Peribahasa.", "🏅", "Pingat Ulat Buku", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("peribahasa_correct_30", "peribahasa", "Juara Peribahasa", "Kumpul 30 jawapan betul dalam Simpulan Bahasa & Peribahasa.", "👑", "Mahkota Pujangga", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA MELAYU: SINONIM & ANTONIM ---
        AchievementDef("kosa_kata_welcome", "kosa_kata", "Pemburu Kata", "Sedia memperkaya kosa kata sinonim & antonim!", "🔄", "Roda Kata", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("kosa_kata_correct_10", "kosa_kata", "Kaya Bahasa", "Jawab 10 soalan Sinonim & Antonim dengan betul.", "💎", "Permata Kata", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("kosa_kata_streak_5", "kosa_kata", "Lancar Bicara", "Capai 5 jawapan betul berturut-turut dalam Sinonim & Antonim.", "🌟", "Bintang Kata", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("kosa_kata_sessions_3", "kosa_kata", "Kamus Bergerak", "Tamatkan 3 sesi kuiz Sinonim & Antonim.", "🏆", "Piala Kosa Kata", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("kosa_kata_correct_30", "kosa_kata", "Juara Kosa Kata", "Kumpul 30 jawapan betul dalam Sinonim & Antonim.", "👑", "Mahkota Kosa Kata", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA MELAYU: EJAAN & IMBUHAN ---
        AchievementDef("ejaan_welcome", "ejaan", "Penulis Cilik", "Sedia menguasai ejaan tepat DBP & imbuhan!", "✍️", "Pena Emas", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("ejaan_correct_10", "ejaan", "Tepat Ejaan", "Jawab 10 soalan Ejaan & Imbuhan dengan betul.", "✅", "Lencana Ejaan", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("ejaan_streak_5", "ejaan", "Pakar Imbuhan", "Capai 5 jawapan betul berturut-turut dalam Ejaan & Imbuhan.", "✨", "Kilau Ejaan", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("ejaan_sessions_3", "ejaan", "Penyunting Muda", "Tamatkan 3 sesi kuiz Ejaan & Imbuhan.", "🏆", "Piala Ejaan", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("ejaan_correct_30", "ejaan", "Juara Ejaan & Imbuhan", "Kumpul 30 jawapan betul dalam Ejaan & Imbuhan.", "👑", "Mahkota Ejaan", AchievementMetric.TOTAL_CORRECT, 30),

        // --- ENGLISH: GRAMMAR & TENSES ---
        AchievementDef("grammar_welcome", "grammar", "Grammar Starter", "Ready to master English Grammar & Tenses!", "📘", "Blue Book", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("grammar_correct_10", "grammar", "Grammar Star", "Answer 10 Grammar & Tenses questions correctly.", "⭐", "Grammar Star", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("grammar_streak_5", "grammar", "Tense Ace", "Get 5 correct answers in a row in Grammar.", "⚡", "Tense Bolt", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("grammar_sessions_3", "grammar", "Grammar Pro", "Complete 3 Grammar & Tenses quiz sessions.", "🏆", "Grammar Cup", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("grammar_correct_30", "grammar", "Grammar Champion", "Collect 30 correct answers in Grammar & Tenses.", "👑", "Grammar Crown", AchievementMetric.TOTAL_CORRECT, 30),

        // --- ENGLISH: VOCABULARY ---
        AchievementDef("vocabulary_welcome", "vocabulary", "Word Explorer", "Ready to build a rich English vocabulary!", "🔤", "ABC Badge", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("vocabulary_correct_10", "vocabulary", "Word Wizard", "Answer 10 Vocabulary questions correctly.", "🪄", "Word Wand", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("vocabulary_streak_5", "vocabulary", "Super Speller", "Get 5 correct answers in a row in Vocabulary.", "🔥", "Word Flame", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("vocabulary_sessions_3", "vocabulary", "Dictionary Kid", "Complete 3 Vocabulary quiz sessions.", "🏅", "Vocab Medal", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("vocabulary_correct_30", "vocabulary", "Vocabulary Champion", "Collect 30 correct answers in Vocabulary.", "👑", "Vocab Crown", AchievementMetric.TOTAL_CORRECT, 30),

        // --- ENGLISH: IDIOMS & SIMILES ---
        AchievementDef("idioms_welcome", "idioms", "Busy Bee", "Ready to learn fun English idioms and similes!", "🐝", "Golden Bee", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("idioms_correct_10", "idioms", "Wise Owl", "Answer 10 Idioms & Similes questions correctly.", "🦉", "Wise Owl", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("idioms_streak_5", "idioms", "Piece of Cake", "Get 5 correct answers in a row in Idioms & Similes.", "🍰", "Sweet Streak", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("idioms_sessions_3", "idioms", "Proverb Master", "Complete 3 Idioms & Similes quiz sessions.", "🏆", "Idiom Trophy", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("idioms_correct_30", "idioms", "Idioms Champion", "Collect 30 correct answers in Idioms & Similes.", "👑", "Idiom Crown", AchievementMetric.TOTAL_CORRECT, 30),

        // --- ENGLISH: SOCIAL EXPRESSIONS & SPELLING ---
        AchievementDef("social_welcome", "social", "Polite Speaker", "Ready to practise polite English and spelling!", "🗣️", "Kind Voice", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("social_correct_10", "social", "Spelling Bee", "Answer 10 Social Expressions & Spelling questions correctly.", "✨", "Sparkle Spell", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("social_streak_5", "social", "Sharp Scribe", "Get 5 correct answers in a row in Social & Spelling.", "🌟", "Bright Star", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("social_sessions_3", "social", "Polite Star", "Complete 3 Social Expressions & Spelling sessions.", "🏆", "Polite Cup", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("social_correct_30", "social", "English Champion", "Collect 30 correct answers in Social & Spelling.", "👑", "English Crown", AchievementMetric.TOTAL_CORRECT, 30),

        // --- RBT: KESELAMATAN BENGKEL & ALATAN ---
        AchievementDef("bengkel_welcome", "bengkel", "Wira Keselamatan", "Sedia mematuhi peraturan dan simbol keselamatan bengkel!", "🦺", "Jaket Selamat", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("bengkel_correct_10", "bengkel", "Pakar Alatan", "Jawab 10 soalan Keselamatan Bengkel & Alatan dengan betul.", "🔧", "Sepana Cilik", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("bengkel_streak_5", "bengkel", "Peka Bahaya", "Capai 5 jawapan betul berturut-turut dalam Bengkel.", "⚠️", "Perisai Bengkel", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("bengkel_sessions_3", "bengkel", "Pengawas Bengkel", "Tamatkan 3 sesi kuiz Keselamatan Bengkel & Alatan.", "🏆", "Piala Bengkel", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("bengkel_correct_30", "bengkel", "Juara Bengkel RBT", "Kumpul 30 jawapan betul dalam Keselamatan Bengkel & Alatan.", "👑", "Mahkota Bengkel", AchievementMetric.TOTAL_CORRECT, 30),

        // --- RBT: REKA BENTUK & JAHITAN ---
        AchievementDef("rekabentuk_welcome", "rekabentuk", "Pereka Cilik", "Sedia melakar reka bentuk dan menjahit artikel!", "🧵", "Benang Emas", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("rekabentuk_correct_10", "rekabentuk", "Tukang Jahit Muda", "Jawab 10 soalan Reka Bentuk & Jahitan dengan betul.", "🪡", "Jarum Pintar", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("rekabentuk_streak_5", "rekabentuk", "Idea Kreatif", "Capai 5 jawapan betul berturut-turut dalam Reka Bentuk.", "✨", "Kilau Kreatif", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("rekabentuk_sessions_3", "rekabentuk", "Inovator Sekolah", "Tamatkan 3 sesi kuiz Reka Bentuk & Jahitan.", "🏅", "Pingat Inovasi", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("rekabentuk_correct_30", "rekabentuk", "Juara Reka Bentuk", "Kumpul 30 jawapan betul dalam Reka Bentuk & Jahitan.", "👑", "Mahkota Pereka", AchievementMetric.TOTAL_CORRECT, 30),

        // --- RBT: TEKNOLOGI PERTANIAN MODEN ---
        AchievementDef("pertanian_welcome", "pertanian", "Petani Bandar", "Sedia meneroka hidroponik, fertigasi dan akuaponik!", "🌱", "Tunas Moden", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("pertanian_correct_10", "pertanian", "Bijak Hidroponik", "Jawab 10 soalan Teknologi Pertanian Moden dengan betul.", "🥬", "Sayur Segar", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("pertanian_streak_5", "pertanian", "Tangan Hijau", "Capai 5 jawapan betul berturut-turut dalam Pertanian.", "🌿", "Daun Subur", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("pertanian_sessions_3", "pertanian", "Usahawan Agro", "Tamatkan 3 sesi kuiz Teknologi Pertanian Moden.", "🏆", "Piala Agro", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("pertanian_correct_30", "pertanian", "Juara Agro Moden", "Kumpul 30 jawapan betul dalam Teknologi Pertanian Moden.", "👑", "Mahkota Agro", AchievementMetric.TOTAL_CORRECT, 30),

        // --- RBT: PENGATURCARAAN & ELEKTRONIK ---
        AchievementDef("koding_welcome", "koding", "Pengaturcara Cilik", "Sedia membina algoritma, carta alir dan litar!", "🤖", "Robot Cilik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("koding_correct_10", "koding", "Pakar Carta Alir", "Jawab 10 soalan Pengaturcaraan & Elektronik dengan betul.", "💻", "Lencana Kod", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("koding_streak_5", "koding", "Kilat Litar", "Capai 5 jawapan betul berturut-turut dalam Pengaturcaraan.", "⚡", "Kilat Kod", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("koding_sessions_3", "koding", "Jurutera Robotik", "Tamatkan 3 sesi kuiz Pengaturcaraan & Elektronik.", "🏆", "Piala Robotik", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("koding_correct_30", "koding", "Juara Koding & Litar", "Kumpul 30 jawapan betul dalam Pengaturcaraan & Elektronik.", "👑", "Mahkota Robotik", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SEJARAH: ASAS SEJARAH & PRASEJARAH ---
        AchievementDef("asas_welcome", "asas", "Arkeologi Cilik", "Sedia menggali sumber sejarah dan Zaman Prasejarah!", "🏺", "Tembikar Purba", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("asas_correct_10", "asas", "Pengkaji Purba", "Jawab 10 soalan Asas Sejarah & Prasejarah dengan betul.", "🪨", "Batu Bersurat", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("asas_streak_5", "asas", "Jejak Zaman", "Capai 5 jawapan betul berturut-turut dalam Asas Sejarah.", "⏳", "Jam Pasir", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("asas_sessions_3", "asas", "Kurator Muda", "Tamatkan 3 sesi kuiz Asas Sejarah & Prasejarah.", "🏆", "Piala Muzium", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("asas_correct_30", "asas", "Juara Prasejarah", "Kumpul 30 jawapan betul dalam Asas Sejarah & Prasejarah.", "👑", "Mahkota Arkeologi", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SEJARAH: KESULTANAN MELAYU MELAKA ---
        AchievementDef("melaka_welcome", "melaka", "Laksamana Cilik", "Sedia meneroka kegemilangan Kesultanan Melayu Melaka!", "⚔️", "Keris Melaka", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("melaka_correct_10", "melaka", "Pelayar Selat", "Jawab 10 soalan Kesultanan Melayu Melaka dengan betul.", "⛵", "Kapal Dagang", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("melaka_streak_5", "melaka", "Pahlawan Setia", "Capai 5 jawapan betul berturut-turut dalam Sejarah Melaka.", "🔥", "Semangat Tuah", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("melaka_sessions_3", "melaka", "Bendahara Bijak", "Tamatkan 3 sesi kuiz Kesultanan Melayu Melaka.", "🏆", "Piala Melaka", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("melaka_correct_30", "melaka", "Juara Melaka", "Kumpul 30 jawapan betul dalam Kesultanan Melayu Melaka.", "👑", "Mahkota Melaka", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SEJARAH: IDENTITI & KEMERDEKAAN ---
        AchievementDef("negara_welcome", "negara", "Anak Merdeka", "Sedia mengenali Jalur Gemilang, Bunga Raya & kemerdekaan!", "🇲🇾", "Lencana Merdeka", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("negara_correct_10", "negara", "Cinta Negara", "Jawab 10 soalan Identiti & Kemerdekaan dengan betul.", "🌺", "Bunga Raya", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("negara_streak_5", "negara", "Semangat 1957", "Capai 5 jawapan betul berturut-turut dalam Identiti Negara.", "⭐", "Bintang 14", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("negara_sessions_3", "negara", "Patriot Muda", "Tamatkan 3 sesi kuiz Identiti & Kemerdekaan.", "🏅", "Pingat Patriot", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("negara_correct_30", "negara", "Juara Kemerdekaan", "Kumpul 30 jawapan betul dalam Identiti & Kemerdekaan.", "👑", "Mahkota Malaysia", AchievementMetric.TOTAL_CORRECT, 30),

        // --- SEJARAH: TOKOH & WARISAN MALAYSIA ---
        AchievementDef("warisan_welcome", "warisan", "Pewaris Bangsa", "Sedia menghargai tokoh pejuang dan warisan Malaysia!", "🏛️", "Tiang Warisan", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("warisan_correct_10", "warisan", "Penjaga Budaya", "Jawab 10 soalan Tokoh & Warisan Malaysia dengan betul.", "🪁", "Wau Bulan", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("warisan_streak_5", "warisan", "Wira Tanah Air", "Capai 5 jawapan betul berturut-turut dalam Warisan.", "✨", "Kilau Warisan", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("warisan_sessions_3", "warisan", "Duta Budaya", "Tamatkan 3 sesi kuiz Tokoh & Warisan Malaysia.", "🏆", "Piala Warisan", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("warisan_correct_30", "warisan", "Juara Warisan", "Kumpul 30 jawapan betul dalam Tokoh & Warisan Malaysia.", "👑", "Mahkota Warisan", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA ARAB: NOMBOR & MASA ---
        AchievementDef("nombor_welcome", "nombor", "Langkah Pertama Nombor Arab", "Sedia mempelajari nombor dan masa dalam Bahasa Arab!", "🔢", "Angka Arab", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("nombor_correct_10", "nombor", "Bijak Bilangan", "Jawab 10 soalan Nombor & Masa Bahasa Arab dengan betul.", "⏱️", "Lencana Masa", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("nombor_streak_5", "nombor", "Pantas Mengira Arab", "Capai 5 jawapan betul berturut-turut dalam Nombor & Masa.", "⚡", "Kilat Bilangan", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("nombor_sessions_3", "nombor", "Tekun Bilangan", "Tamatkan 3 sesi kuiz Nombor & Masa Bahasa Arab.", "🏆", "Piala Bilangan", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("nombor_correct_30", "nombor", "Juara Nombor & Masa", "Kumpul 30 jawapan betul dalam Nombor & Masa Bahasa Arab.", "👑", "Mahkota Masa", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA ARAB: KELUARGA & SEKOLAH ---
        AchievementDef("sekolah_welcome", "sekolah", "Sahabat Sekolah Arab", "Sedia mengenali ahli keluarga, sekolah dan pekerjaan!", "🎒", "Beg Ilmu", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("sekolah_correct_10", "sekolah", "Celik Perbendaharaan", "Jawab 10 soalan Keluarga & Sekolah dengan betul.", "🏫", "Lencana Madrasah", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("sekolah_streak_5", "sekolah", "Ingatan Mantap", "Capai 5 jawapan betul berturut-turut dalam Keluarga & Sekolah.", "🔥", "Semangat Madrasah", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("sekolah_sessions_3", "sekolah", "Murid Cemerlang", "Tamatkan 3 sesi kuiz Keluarga & Sekolah Bahasa Arab.", "🏅", "Pingat Madrasah", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("sekolah_correct_30", "sekolah", "Juara Keluarga & Sekolah", "Kumpul 30 jawapan betul dalam Keluarga & Sekolah.", "👑", "Mahkota Madrasah", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA ARAB: HAIWAN, BUAH & WARNA ---
        AchievementDef("alam_welcome", "alam", "Pencinta Alam Arab", "Sedia mengenali haiwan, buah-buahan dan warna dalam Bahasa Arab!", "🍎", "Buah Ilmu", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("alam_correct_10", "alam", "Pintar Warna & Alam", "Jawab 10 soalan Haiwan, Buah & Warna dengan betul.", "🎨", "Palet Arab", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("alam_streak_5", "alam", "Lancar Kosa Kata", "Capai 5 jawapan betul berturut-turut dalam Haiwan, Buah & Warna.", "🌟", "Bintang Alam", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("alam_sessions_3", "alam", "Penjelajah Kosa Kata", "Tamatkan 3 sesi kuiz Haiwan, Buah & Warna.", "🏆", "Piala Alam Arab", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("alam_correct_30", "alam", "Juara Alam Arab", "Kumpul 30 jawapan betul dalam Haiwan, Buah & Warna.", "👑", "Mahkota Alam Arab", AchievementMetric.TOTAL_CORRECT, 30),

        // --- BAHASA ARAB: ANGGOTA BADAN & KATA ASAS ---
        AchievementDef("tatabahasa_arab_welcome", "tatabahasa_arab", "Penutur Cilik Arab", "Sedia menguasai anggota badan, kata ganti nama dan ucapan harian!", "🗣️", "Suara Fasih", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("tatabahasa_arab_correct_10", "tatabahasa_arab", "Bijak Kata Asas", "Jawab 10 soalan Anggota Badan & Kata Asas dengan betul.", "📘", "Lencana Kata Arab", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("tatabahasa_arab_streak_5", "tatabahasa_arab", "Fasih Berbual", "Capai 5 jawapan betul berturut-turut dalam Anggota Badan & Kata Asas.", "✨", "Kilau Fasih", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("tatabahasa_arab_sessions_3", "tatabahasa_arab", "Rajin Berlatih Arab", "Tamatkan 3 sesi kuiz Anggota Badan & Kata Asas.", "🏆", "Piala Kata Arab", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("tatabahasa_arab_correct_30", "tatabahasa_arab", "Juara Kata Asas Arab", "Kumpul 30 jawapan betul dalam Anggota Badan & Kata Asas.", "👑", "Mahkota Fasih", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PJPK: PERGERAKAN & KECERGASAN ---
        AchievementDef("kecergasan_welcome", "kecergasan", "Mula Cergas", "Sedia memulakan aktiviti pergerakan dan kecergasan!", "🤸", "Lencana Cergas", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("kecergasan_correct_10", "kecergasan", "Badan Aktif", "Jawab 10 soalan Pergerakan & Kecergasan dengan betul.", "💪", "Otot Kuat", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("kecergasan_streak_5", "kecergasan", "Stamina Mantap", "Capai 5 jawapan betul berturut-turut dalam Kecergasan.", "⚡", "Kilat Stamina", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("kecergasan_sessions_3", "kecergasan", "Bintang SEGAK", "Tamatkan 3 sesi kuiz Pergerakan & Kecergasan.", "🏆", "Piala SEGAK", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("kecergasan_correct_30", "kecergasan", "Juara Kecergasan", "Kumpul 30 jawapan betul dalam Pergerakan & Kecergasan.", "👑", "Mahkota Cergas", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PJPK: PERMAINAN & SUKAN ---
        AchievementDef("sukan_welcome", "sukan", "Atlet Cilik", "Sedia mempelajari peraturan permainan dan semangat kesukanan!", "⚽", "Bola Semangat", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("sukan_correct_10", "sukan", "Pemain Cemerlang", "Jawab 10 soalan Permainan & Sukan dengan betul.", "🏸", "Raket Emas", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("sukan_streak_5", "sukan", "Pantas di Padang", "Capai 5 jawapan betul berturut-turut dalam Permainan & Sukan.", "🔥", "Obor Sukan", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("sukan_sessions_3", "sukan", "Olahragawan Muda", "Tamatkan 3 sesi kuiz Permainan & Sukan.", "🏅", "Pingat Sukan", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("sukan_correct_30", "sukan", "Juara Sukan", "Kumpul 30 jawapan betul dalam Permainan & Sukan.", "👑", "Mahkota Sukan", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PJPK: PEMAKANAN & KESIHATAN DIRI ---
        AchievementDef("kesihatan_welcome", "kesihatan", "Gaya Hidup Sihat", "Sedia mengamalkan pemakanan seimbang dan kesihatan diri!", "🥗", "Pinggan Sihat", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("kesihatan_correct_10", "kesihatan", "Bijak Nutrisi", "Jawab 10 soalan Pemakanan & Kesihatan Diri dengan betul.", "🍎", "Buah Nutrisi", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("kesihatan_streak_5", "kesihatan", "Celik Kesihatan", "Capai 5 jawapan betul berturut-turut dalam Kesihatan Diri.", "🌟", "Bintang Sihat", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("kesihatan_sessions_3", "kesihatan", "Duta Sihat", "Tamatkan 3 sesi kuiz Pemakanan & Kesihatan Diri.", "🏆", "Piala Kesihatan", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("kesihatan_correct_30", "kesihatan", "Juara Kesihatan Diri", "Kumpul 30 jawapan betul dalam Pemakanan & Kesihatan Diri.", "👑", "Mahkota Nutrisi", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PJPK: KESELAMATAN & PERTOLONGAN CEMAS ---
        AchievementDef("keselamatan_welcome", "keselamatan", "Penyelamat Cilik", "Sedia mempelajari keselamatan harian dan pertolongan cemas!", "⛑️", "Topi Selamat", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("keselamatan_correct_10", "keselamatan", "Peka Selamat", "Jawab 10 soalan Keselamatan & Pertolongan Cemas dengan betul.", "🩹", "Lencana Cemas", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("keselamatan_streak_5", "keselamatan", "Tindakan Pantas", "Capai 5 jawapan betul berturut-turut dalam Keselamatan.", "✨", "Kilau Selamat", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("keselamatan_sessions_3", "keselamatan", "Wira Pertolongan Cemas", "Tamatkan 3 sesi kuiz Keselamatan & Pertolongan Cemas.", "🏆", "Piala Selamat", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("keselamatan_correct_30", "keselamatan", "Juara Keselamatan", "Kumpul 30 jawapan betul dalam Keselamatan & Pertolongan Cemas.", "👑", "Mahkota Selamat", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PSV & MUZIK: WARNA & UNSUR SENI ---
        AchievementDef("warna_welcome", "warna", "Pelukis Cilik", "Sedia meneroka roda warna dan unsur seni visual!", "🌈", "Pelangi Cilik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("warna_correct_10", "warna", "Bijak Warna", "Jawab 10 soalan Warna & Unsur Seni dengan betul.", "🎨", "Palet Warna", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("warna_streak_5", "warna", "Mata Seni", "Capai 5 jawapan betul berturut-turut dalam Warna & Unsur Seni.", "✨", "Kilau Warna", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("warna_sessions_3", "warna", "Pengkarya Muda", "Tamatkan 3 sesi kuiz Warna & Unsur Seni.", "🏆", "Piala Warna", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("warna_correct_30", "warna", "Juara Warna & Seni", "Kumpul 30 jawapan betul dalam Warna & Unsur Seni.", "👑", "Mahkota Pelangi", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PSV & MUZIK: TEKNIK & KRAF TRADISIONAL ---
        AchievementDef("kraf_welcome", "kraf", "Pewaris Kraf", "Sedia mengenali anyaman, batik, tembikar dan kraf warisan!", "🧺", "Anyaman Emas", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("kraf_correct_10", "kraf", "Tangan Kreatif", "Jawab 10 soalan Teknik & Kraf Tradisional dengan betul.", "🏺", "Lencana Kraf", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("kraf_streak_5", "kraf", "Halus Seni", "Capai 5 jawapan betul berturut-turut dalam Teknik & Kraf.", "🔥", "Semangat Kraf", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("kraf_sessions_3", "kraf", "Adiguru Cilik", "Tamatkan 3 sesi kuiz Teknik & Kraf Tradisional.", "🏅", "Pingat Kraf", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("kraf_correct_30", "kraf", "Juara Kraf Warisan", "Kumpul 30 jawapan betul dalam Teknik & Kraf Tradisional.", "👑", "Mahkota Kraf", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PSV & MUZIK: ALATAN & MEDIA SENI ---
        AchievementDef("media_welcome", "media", "Sahabat Studio", "Sedia mengenali media kering, media basah dan alatan seni!", "🖌️", "Berus Cilik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("media_correct_10", "media", "Bijak Media Seni", "Jawab 10 soalan Alatan & Media Seni dengan betul.", "🖍️", "Krayon Emas", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("media_streak_5", "media", "Kemas Berkarya", "Capai 5 jawapan betul berturut-turut dalam Alatan & Media.", "🌟", "Bintang Studio", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("media_sessions_3", "media", "Artis Muda", "Tamatkan 3 sesi kuiz Alatan & Media Seni.", "🏆", "Piala Studio", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("media_correct_30", "media", "Juara Media Seni", "Kumpul 30 jawapan betul dalam Alatan & Media Seni.", "👑", "Mahkota Studio", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PSV & MUZIK: ASAS MUZIK & ALAT TRADISIONAL ---
        AchievementDef("muzik_welcome", "muzik", "Pemuzik Cilik", "Sedia mengenali not muzik, tempo dan alat muzik Malaysia!", "🎵", "Not Pertama", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("muzik_correct_10", "muzik", "Tepat Irama", "Jawab 10 soalan Asas Muzik & Alat Tradisional dengan betul.", "🎼", "Klef Emas", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("muzik_streak_5", "muzik", "Melodi Harmoni", "Capai 5 jawapan betul berturut-turut dalam Asas Muzik.", "⚡", "Kilat Irama", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("muzik_sessions_3", "muzik", "Komposer Muda", "Tamatkan 3 sesi kuiz Asas Muzik & Alat Tradisional.", "🏆", "Piala Muzik", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("muzik_correct_30", "muzik", "Juara Muzik", "Kumpul 30 jawapan betul dalam Asas Muzik & Alat Tradisional.", "👑", "Mahkota Muzik", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PENGETAHUAN AM & IQ: MALAYSIA & NEGERI-NEGERI ---
        AchievementDef("malaysia_welcome", "malaysia", "Kenali Malaysia", "Sedia meneroka bendera, ibu negeri dan keunikan Malaysia!", "🇲🇾", "Peta Malaysia", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("malaysia_correct_10", "malaysia", "Celik Negeri", "Jawab 10 soalan Malaysia & Negeri-Negeri dengan betul.", "🏙️", "Lencana Negeri", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("malaysia_streak_5", "malaysia", "Jelajah Borneo & Semenanjung", "Capai 5 jawapan betul berturut-turut dalam topik Malaysia.", "🔥", "Semangat Malaysia", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("malaysia_sessions_3", "malaysia", "Duta Kecil Malaysia", "Tamatkan 3 sesi kuiz Malaysia & Negeri-Negeri.", "🏆", "Piala Malaysia", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("malaysia_correct_30", "malaysia", "Juara Malaysia", "Kumpul 30 jawapan betul dalam Malaysia & Negeri-Negeri.", "👑", "Mahkota Negaraku", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PENGETAHUAN AM & IQ: DUNIA & GEOGRAFI ---
        AchievementDef("dunia_welcome", "dunia", "Pengembara Dunia", "Sedia menjelajah 7 benua, lautan dan negara dunia!", "🌍", "Glob Cilik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("dunia_correct_10", "dunia", "Celik Geografi", "Jawab 10 soalan Dunia & Geografi dengan betul.", "🧭", "Kompas Dunia", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("dunia_streak_5", "dunia", "Peneroka Benua", "Capai 5 jawapan betul berturut-turut dalam Dunia & Geografi.", "✈️", "Sayap Kembara", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("dunia_sessions_3", "dunia", "Pakar Peta", "Tamatkan 3 sesi kuiz Dunia & Geografi.", "🏅", "Pingat Geografi", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("dunia_correct_30", "dunia", "Juara Geografi", "Kumpul 30 jawapan betul dalam Dunia & Geografi.", "👑", "Mahkota Dunia", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PENGETAHUAN AM & IQ: LOGIK & POLA IQ ---
        AchievementDef("logik_welcome", "logik", "Minda Pintar", "Sedia mengasah ketajaman logik dan pola IQ!", "🧩", "Kepingan Logik", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("logik_correct_10", "logik", "Detektif Pola", "Jawab 10 soalan Logik & Pola IQ dengan betul.", "🔍", "Kanta Pintar", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("logik_streak_5", "logik", "Pemikir Pantas", "Capai 5 jawapan betul berturut-turut dalam Logik & Pola IQ.", "⚡", "Kilat Minda", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("logik_sessions_3", "logik", "Ahli Strategi Cilik", "Tamatkan 3 sesi kuiz Logik & Pola IQ.", "🏆", "Piala Logik", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("logik_correct_30", "logik", "Juara Logik IQ", "Kumpul 30 jawapan betul dalam Logik & Pola IQ.", "👑", "Mahkota Logik", AchievementMetric.TOTAL_CORRECT, 30),

        // --- PENGETAHUAN AM & IQ: TEKA-TEKI & FAKTA UNIK ---
        AchievementDef("fakta_welcome", "fakta", "Pemburu Fakta", "Sedia membongkar teka-teki pintar dan fakta unik dunia!", "💡", "Mentol Idea", AchievementMetric.PROFILE_READY, 1),
        AchievementDef("fakta_correct_10", "fakta", "Pintar Teka-Teki", "Jawab 10 soalan Teka-Teki & Fakta Unik dengan betul.", "🎯", "Lencana Fakta", AchievementMetric.TOTAL_CORRECT, 10),
        AchievementDef("fakta_streak_5", "fakta", "Otak Tajam", "Capai 5 jawapan betul berturut-turut dalam Teka-Teki & Fakta.", "🌟", "Bintang Idea", AchievementMetric.BEST_STREAK, 5),
        AchievementDef("fakta_sessions_3", "fakta", "Ensiklopedia Cilik", "Tamatkan 3 sesi kuiz Teka-Teki & Fakta Unik.", "🏆", "Piala Fakta", AchievementMetric.SESSIONS_COMPLETED, 3),
        AchievementDef("fakta_correct_30", "fakta", "Juara Fakta Unik", "Kumpul 30 jawapan betul dalam Teka-Teki & Fakta Unik.", "👑", "Mahkota Fakta", AchievementMetric.TOTAL_CORRECT, 30)
    )

    // =========================================================================
    // PENCAPAIAN JANGKA MASA PANJANG (7 Kategori Utama x 6 = 42 Pingat Gah)
    // 100 Betul & 500 Betul DIASINGKAN sebagai 2 pencapaian & pingat berbeza
    // =========================================================================
    private val longTermCategoryAchievements: List<AchievementDef> = listOf(
        // 1. SOALAN AGAMA (5 Sub-Topik)
        AchievementDef("lt_agama_correct_100", "", "Cendekiawan Agama", "Kumpul 100 jawapan betul merentas semua topik Agama.", "🌙", "Cendekiawan Agama", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "agama", true),
        AchievementDef("lt_agama_sessions_15", "", "Tekun Ilmu Agama", "Tamatkan 15 sesi kuiz merentas semua topik Agama.", "📿", "Istiqamah Emas", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "agama", true),
        AchievementDef("lt_agama_streak_15", "", "Streak Emas Agama", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik Agama.", "🌟", "Nur Emas", AchievementMetric.CATEGORY_BEST_STREAK, 15, "agama", true),
        AchievementDef("lt_agama_perfect_5", "", "Sempurna Agama", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz Agama.", "💯", "Bintang Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "agama", true),
        AchievementDef("lt_agama_all_topics", "", "Pakar Semua Topik Agama", "Kumpul sekurang-kurangnya 30 betul bagi setiap 5 sub-topik Agama.", "🕌", "Ilmuwan 5 Teras", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 5, "agama", true),
        AchievementDef("lt_agama_correct_500", "", "Legenda Agama", "Kumpul 500 jawapan betul merentas semua topik Agama.", "💎", "Legenda Agama", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "agama", true),

        // 2. SAINS (4 Sub-Topik)
        AchievementDef("lt_sains_correct_100", "", "Cendekiawan Sains", "Kumpul 100 jawapan betul merentas semua topik Sains.", "🔬", "Cendekiawan Sains", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "sains", true),
        AchievementDef("lt_sains_sessions_15", "", "Rajin Eksperimen", "Tamatkan 15 sesi kuiz merentas semua topik Sains.", "🧪", "Saintis Tekun", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "sains", true),
        AchievementDef("lt_sains_streak_15", "", "Streak Emas Sains", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik Sains.", "⚡", "Kilat Sains", AchievementMetric.CATEGORY_BEST_STREAK, 15, "sains", true),
        AchievementDef("lt_sains_perfect_5", "", "Sempurna Sains", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz Sains.", "💯", "Geni Sains", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "sains", true),
        AchievementDef("lt_sains_all_topics", "", "Pakar Semua Topik Sains", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik Sains.", "🌌", "Profesor Cilik", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "sains", true),
        AchievementDef("lt_sains_correct_500", "", "Legenda Sains", "Kumpul 500 jawapan betul merentas semua topik Sains.", "💎", "Legenda Sains", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "sains", true),

        // 3. MATEMATIK (4 Sub-Topik)
        AchievementDef("lt_matematik_correct_100", "", "Cendekiawan Matematik", "Kumpul 100 jawapan betul merentas semua topik Matematik.", "🧮", "Cendekiawan Kira", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "matematik", true),
        AchievementDef("lt_matematik_sessions_15", "", "Rajin Mengira", "Tamatkan 15 sesi kuiz merentas semua topik Matematik.", "📏", "Tekun Matematik", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "matematik", true),
        AchievementDef("lt_matematik_streak_15", "", "Streak Emas Matematik", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik Matematik.", "🔥", "Kalkulator Kilat", AchievementMetric.CATEGORY_BEST_STREAK, 15, "matematik", true),
        AchievementDef("lt_matematik_perfect_5", "", "Sempurna Matematik", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz Matematik.", "💯", "Sifar Silap", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "matematik", true),
        AchievementDef("lt_matematik_all_topics", "", "Pakar Semua Topik Matematik", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik Matematik.", "🏆", "Master Matematik", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "matematik", true),
        AchievementDef("lt_matematik_correct_500", "", "Legenda Matematik", "Kumpul 500 jawapan betul merentas semua topik Matematik.", "💎", "Legenda Matematik", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "matematik", true),

        // 4. BAHASA MELAYU (4 Sub-Topik)
        AchievementDef("lt_bm_correct_100", "", "Cendekiawan Bahasa", "Kumpul 100 jawapan betul merentas semua topik Bahasa Melayu.", "📚", "Cendekiawan BM", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "bm", true),
        AchievementDef("lt_bm_sessions_15", "", "Rajin Membaca", "Tamatkan 15 sesi kuiz merentas semua topik Bahasa Melayu.", "🖋️", "Tekun Bahasa", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "bm", true),
        AchievementDef("lt_bm_streak_15", "", "Streak Emas Bahasa", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik BM.", "🌟", "Pujangga Emas", AchievementMetric.CATEGORY_BEST_STREAK, 15, "bm", true),
        AchievementDef("lt_bm_perfect_5", "", "Sempurna Bahasa", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz Bahasa Melayu.", "💯", "Munsyi Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "bm", true),
        AchievementDef("lt_bm_all_topics", "", "Pakar Semua Topik BM", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik BM.", "🏅", "Sasterawan Cilik", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "bm", true),
        AchievementDef("lt_bm_correct_500", "", "Legenda Bahasa Melayu", "Kumpul 500 jawapan betul merentas semua topik Bahasa Melayu.", "💎", "Legenda BM", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "bm", true),

        // 5. ENGLISH (4 Sub-Topik)
        AchievementDef("lt_english_correct_100", "", "English Scholar", "Collect 100 correct answers across all English sub-topics.", "📘", "English Scholar", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "english", true),
        AchievementDef("lt_english_sessions_15", "", "Dedicated Learner", "Complete 15 quiz sessions across all English sub-topics.", "🎓", "Steady Learner", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "english", true),
        AchievementDef("lt_english_streak_15", "", "Golden English Streak", "Reach a 15-question streak in any English sub-topic.", "⚡", "Golden Streak", AchievementMetric.CATEGORY_BEST_STREAK, 15, "english", true),
        AchievementDef("lt_english_perfect_5", "", "Flawless English", "Score 100% perfect marks 5 times in English quizzes.", "💯", "Flawless Ace", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "english", true),
        AchievementDef("lt_english_all_topics", "", "All-Rounder English", "Reach at least 30 correct answers in all 4 English sub-topics.", "🌍", "English Master", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "english", true),
        AchievementDef("lt_english_correct_500", "", "English Legend", "Collect 500 correct answers across all English sub-topics.", "💎", "English Legend", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "english", true),

        // 6. RBT (4 Sub-Topik)
        AchievementDef("lt_rbt_correct_100", "", "Cendekiawan RBT", "Kumpul 100 jawapan betul merentas semua topik RBT.", "🛠️", "Cendekiawan RBT", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "rbt", true),
        AchievementDef("lt_rbt_sessions_15", "", "Tekun Berinovasi", "Tamatkan 15 sesi kuiz merentas semua topik RBT.", "⚙️", "Inovator Tekun", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "rbt", true),
        AchievementDef("lt_rbt_streak_15", "", "Streak Emas RBT", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik RBT.", "⚡", "Teknologi Emas", AchievementMetric.CATEGORY_BEST_STREAK, 15, "rbt", true),
        AchievementDef("lt_rbt_perfect_5", "", "Sempurna RBT", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz RBT.", "💯", "Rekaan Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "rbt", true),
        AchievementDef("lt_rbt_all_topics", "", "Pakar Semua Topik RBT", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik RBT.", "🤖", "Jurutera Serba Boleh", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "rbt", true),
        AchievementDef("lt_rbt_correct_500", "", "Legenda RBT", "Kumpul 500 jawapan betul merentas semua topik RBT.", "💎", "Legenda RBT", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "rbt", true),

        // 7. SEJARAH (4 Sub-Topik)
        AchievementDef("lt_sejarah_correct_100", "", "Cendekiawan Sejarah", "Kumpul 100 jawapan betul merentas semua topik Sejarah.", "🏛️", "Cendekiawan Sejarah", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "sejarah", true),
        AchievementDef("lt_sejarah_sessions_15", "", "Tekun Mengkaji", "Tamatkan 15 sesi kuiz merentas semua topik Sejarah.", "📜", "Pengkaji Tekun", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "sejarah", true),
        AchievementDef("lt_sejarah_streak_15", "", "Streak Emas Sejarah", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik Sejarah.", "🔥", "Wira Sejarah", AchievementMetric.CATEGORY_BEST_STREAK, 15, "sejarah", true),
        AchievementDef("lt_sejarah_perfect_5", "", "Sempurna Sejarah", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz Sejarah.", "💯", "Fakta Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "sejarah", true),
        AchievementDef("lt_sejarah_all_topics", "", "Pakar Semua Topik Sejarah", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik Sejarah.", "🇲🇾", "Sejarawan Cilik", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "sejarah", true),
        AchievementDef("lt_sejarah_correct_500", "", "Legenda Sejarah", "Kumpul 500 jawapan betul merentas semua topik Sejarah.", "💎", "Legenda Sejarah", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "sejarah", true),

        // 8. BAHASA ARAB (4 Sub-Topik)
        AchievementDef("lt_arab_correct_100", "", "Cendekiawan Bahasa Arab", "Kumpul 100 jawapan betul merentas semua topik Bahasa Arab.", "🌙", "Cendekiawan Arab", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "arab", true),
        AchievementDef("lt_arab_sessions_15", "", "Tekun Bahasa Arab", "Tamatkan 15 sesi kuiz merentas semua topik Bahasa Arab.", "📖", "Tekun Bahasa Arab", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "arab", true),
        AchievementDef("lt_arab_streak_15", "", "Streak Emas Bahasa Arab", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik Bahasa Arab.", "⚡", "Kilat Bahasa Arab", AchievementMetric.CATEGORY_BEST_STREAK, 15, "arab", true),
        AchievementDef("lt_arab_perfect_5", "", "Sempurna Bahasa Arab", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz Bahasa Arab.", "💯", "Fasih Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "arab", true),
        AchievementDef("lt_arab_all_topics", "", "Pakar Semua Topik Arab", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik Bahasa Arab.", "🕌", "Munsyi Bahasa Arab", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "arab", true),
        AchievementDef("lt_arab_correct_500", "", "Legenda Bahasa Arab", "Kumpul 500 jawapan betul merentas semua topik Bahasa Arab.", "💎", "Legenda Arab", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "arab", true),

        // 9. PJPK (4 Sub-Topik)
        AchievementDef("lt_pjpk_correct_100", "", "Cendekiawan PJPK", "Kumpul 100 jawapan betul merentas semua topik PJPK.", "🏃", "Cendekiawan PJPK", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "pjpk", true),
        AchievementDef("lt_pjpk_sessions_15", "", "Tekun Bersukan & Sihat", "Tamatkan 15 sesi kuiz merentas semua topik PJPK.", "🏅", "Atlet Tekun", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "pjpk", true),
        AchievementDef("lt_pjpk_streak_15", "", "Streak Emas PJPK", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik PJPK.", "🔥", "Obor Emas", AchievementMetric.CATEGORY_BEST_STREAK, 15, "pjpk", true),
        AchievementDef("lt_pjpk_perfect_5", "", "Sempurna PJPK", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz PJPK.", "💯", "Cergas Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "pjpk", true),
        AchievementDef("lt_pjpk_all_topics", "", "Pakar Semua Topik PJPK", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik PJPK.", "🏆", "Ikon Sihat & Cergas", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "pjpk", true),
        AchievementDef("lt_pjpk_correct_500", "", "Legenda PJPK", "Kumpul 500 jawapan betul merentas semua topik PJPK.", "💎", "Legenda PJPK", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "pjpk", true),

        // 10. PSV & MUZIK (4 Sub-Topik)
        AchievementDef("lt_psv_correct_100", "", "Cendekiawan Seni & Muzik", "Kumpul 100 jawapan betul merentas semua topik PSV & Muzik.", "🎨", "Cendekiawan Seni", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "psv", true),
        AchievementDef("lt_psv_sessions_15", "", "Tekun Berkarya", "Tamatkan 15 sesi kuiz merentas semua topik PSV & Muzik.", "🖌️", "Seniman Tekun", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "psv", true),
        AchievementDef("lt_psv_streak_15", "", "Streak Emas Seni", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik PSV & Muzik.", "🌟", "Inspirasi Emas", AchievementMetric.CATEGORY_BEST_STREAK, 15, "psv", true),
        AchievementDef("lt_psv_perfect_5", "", "Sempurna Seni & Muzik", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz PSV & Muzik.", "💯", "Karya Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "psv", true),
        AchievementDef("lt_psv_all_topics", "", "Pakar Semua Topik Seni", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik PSV & Muzik.", "🎼", "Seniman Serba Boleh", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "psv", true),
        AchievementDef("lt_psv_correct_500", "", "Legenda PSV & Muzik", "Kumpul 500 jawapan betul merentas semua topik PSV & Muzik.", "💎", "Legenda Seni", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "psv", true),

        // 11. PENGETAHUAN AM & IQ (4 Sub-Topik)
        AchievementDef("lt_am_iq_correct_100", "", "Cendekiawan Minda", "Kumpul 100 jawapan betul merentas semua topik Pengetahuan Am & IQ.", "🧠", "Cendekiawan IQ", AchievementMetric.CATEGORY_TOTAL_CORRECT, 100, "am_iq", true),
        AchievementDef("lt_am_iq_sessions_15", "", "Tekun Mengasah Minda", "Tamatkan 15 sesi kuiz merentas semua topik Pengetahuan Am & IQ.", "📚", "Pengkaji Tekun", AchievementMetric.CATEGORY_SESSIONS_COMPLETED, 15, "am_iq", true),
        AchievementDef("lt_am_iq_streak_15", "", "Streak Emas IQ", "Capai 15 jawapan betul berturut-turut dalam mana-mana topik Pengetahuan Am & IQ.", "⚡", "Minda Kilat", AchievementMetric.CATEGORY_BEST_STREAK, 15, "am_iq", true),
        AchievementDef("lt_am_iq_perfect_5", "", "Sempurna IQ", "Capai skor penuh 100% sebanyak 5 kali dalam kuiz Pengetahuan Am & IQ.", "💯", "Genius Sempurna", AchievementMetric.CATEGORY_PERFECT_SESSIONS, 5, "am_iq", true),
        AchievementDef("lt_am_iq_all_topics", "", "Pakar Semua Topik Am & IQ", "Kumpul sekurang-kurangnya 30 betul bagi setiap 4 sub-topik Pengetahuan Am & IQ.", "🌍", "Ensiklopedia Hidup", AchievementMetric.CATEGORY_ALL_SUBTOPICS_30, 4, "am_iq", true),
        AchievementDef("lt_am_iq_correct_500", "", "Legenda Pengetahuan Am & IQ", "Kumpul 500 jawapan betul merentas semua topik Pengetahuan Am & IQ.", "💎", "Legenda IQ", AchievementMetric.CATEGORY_TOTAL_CORRECT, 500, "am_iq", true)
    )

    val allAchievements: List<AchievementDef> = subTopicAchievements + longTermCategoryAchievements

    fun forSubCategory(subCategoryId: String): List<AchievementDef> {
        return subTopicAchievements.filter { it.subCategoryId == subCategoryId }
    }

    fun forMainCategory(mainCategoryId: String): List<AchievementDef> {
        return longTermCategoryAchievements.filter { it.mainCategoryId == mainCategoryId }
    }

    fun findById(id: String): AchievementDef? {
        return allAchievements.find { it.id == id }
    }

    fun getProgress(profile: PlayerProfile, def: AchievementDef): Int {
        if (!def.isLongTerm) {
            val stats = profile.statsBySubCategory[def.subCategoryId] ?: SubCategoryStats()
            return when (def.metric) {
                AchievementMetric.PROFILE_READY -> 1
                AchievementMetric.TOTAL_CORRECT -> stats.totalCorrect
                AchievementMetric.BEST_STREAK -> stats.bestStreak
                AchievementMetric.SESSIONS_COMPLETED -> stats.sessionsCompleted
                else -> 0
            }
        }

        val subIds = CategoryCatalog.mainCategories
            .find { it.id == def.mainCategoryId }
            ?.subCategories
            ?.map { it.id }
            .orEmpty()

        if (subIds.isEmpty()) return 0

        return when (def.metric) {
            AchievementMetric.CATEGORY_TOTAL_CORRECT ->
                subIds.sumOf { profile.statsBySubCategory[it]?.totalCorrect ?: 0 }
            AchievementMetric.CATEGORY_BEST_STREAK ->
                subIds.maxOfOrNull { profile.statsBySubCategory[it]?.bestStreak ?: 0 } ?: 0
            AchievementMetric.CATEGORY_SESSIONS_COMPLETED ->
                subIds.sumOf { profile.statsBySubCategory[it]?.sessionsCompleted ?: 0 }
            AchievementMetric.CATEGORY_PERFECT_SESSIONS ->
                subIds.sumOf { profile.statsBySubCategory[it]?.perfectSessions ?: 0 }
            AchievementMetric.CATEGORY_ALL_SUBTOPICS_30 ->
                subIds.count { (profile.statsBySubCategory[it]?.totalCorrect ?: 0) >= 30 }
            else -> 0
        }
    }
}
