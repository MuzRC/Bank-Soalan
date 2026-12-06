package com.muz.banksoalan.model

data class SubCategoryStats(
    val totalCorrect: Int = 0,
    val bestStreak: Int = 0,
    val sessionsCompleted: Int = 0
)

data class PlayerProfile(
    val id: String,
    val name: String,
    val avatarEmoji: String,
    val claimedAchievementIds: Set<String> = emptySet(),
    val statsBySubCategory: Map<String, SubCategoryStats> = emptyMap()
)

enum class AchievementMetric {
    PROFILE_READY,
    TOTAL_CORRECT,
    BEST_STREAK,
    SESSIONS_COMPLETED
}

data class AchievementDef(
    val id: String,
    val subCategoryId: String,
    val title: String,
    val description: String,
    val medalEmoji: String,
    val medalName: String,
    val metric: AchievementMetric,
    val target: Int
)

object AvatarCatalog {
    val emojis: List<String> = listOf(
        "🦁", "🐼", "🦊", "🐰", "🐱", "🐯",
        "🦉", "🐧", "🦄", "🐝", "🌟", "🚀"
    )
}

object AchievementCatalog {
    val allAchievements: List<AchievementDef> = listOf(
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
        AchievementDef("warisan_correct_30", "warisan", "Juara Warisan", "Kumpul 30 jawapan betul dalam Tokoh & Warisan Malaysia.", "👑", "Mahkota Warisan", AchievementMetric.TOTAL_CORRECT, 30)
    )

    fun forSubCategory(subCategoryId: String): List<AchievementDef> {
        return allAchievements.filter { it.subCategoryId == subCategoryId }
    }

    fun findById(id: String): AchievementDef? {
        return allAchievements.find { it.id == id }
    }

    fun getProgress(profile: PlayerProfile, def: AchievementDef): Int {
        val stats = profile.statsBySubCategory[def.subCategoryId] ?: SubCategoryStats()
        return when (def.metric) {
            AchievementMetric.PROFILE_READY -> 1
            AchievementMetric.TOTAL_CORRECT -> stats.totalCorrect
            AchievementMetric.BEST_STREAK -> stats.bestStreak
            AchievementMetric.SESSIONS_COMPLETED -> stats.sessionsCompleted
        }
    }
}
