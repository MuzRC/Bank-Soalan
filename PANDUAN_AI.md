# PANDUAN AI — Repositori Bank Soalan (`MuzRC/Bank-Soalan`)

Fail ini ialah panduan rasmi untuk mana-mana AI yang membantu membangunkan aplikasi **Bank Soalan** atau menjana serta mengemas kini bank soalan, gambar WebP, dan vektor XML kuiz.

---

## 1. Peraturan Wajib Untuk AI
1. **JANGAN jana sebarang fail kod atau skrip tanpa arahan eksplisit daripada pengguna.** Bincang dahulu jika diminta atau jika ada perkara yang perlu disahkan.
2. **Jangan ubah fail `manifest.json` secara manual.** GitHub Actions (`update-manifest.yml`) akan mengira versi, jumlah soalan, saiz fail, hash SHA-256 bagi bank soalan JSON (`files`), gambar WebP (`images`), serta vektor XML (`vectors`), dan mengemas kini jadual folder dalam fail ini secara automatik setiap kali fail di dalam `bank_soalan/` dikemas kini.
3. **Semak zon Peta Folder Automatik di bawah** sebelum menjana soalan baharu supaya ID soalan tidak bertindih dan sambung terus daripada ID terakhir.
4. **Piawaian Bahasa Melayu Rasmi DBP (Wajib):**
   - Semua soalan, pilihan jawapan, `nota_ilmu`, dan teks antara muka (UI) dalam Bahasa Melayu **WAJIB mematuhi ejaan rasmi Kamus Dewan (DBP) dan Tatabahasa Dewan** mengikut sukatan KSSR / KAFA Malaysia.
   - **Dilarang** menggunakan dialek daerah, bahasa pasar, singkatan tidak rasmi (`cth:`, `cth.`, `dll.`, `yg`, `dgn`), kata lewah (`hanya ... sahaja`, `saling bantu-membantu`, `amat ... sekali`), atau kesilapan tatabahasa lazim (`adalah` di hadapan frasa nama — gunakan `ialah`; `oleh kerana` — gunakan `oleh sebab`).
   - Patuhi ejaan rasmi DBP (contohnya: `aiskrim`, `sunah`, `reda`, `hari bulan`, `bandar raya`, `pesisiran`, `overhed`, `perlit`, `wang syiling`, `mi goreng`, `nanas`, `pensel`, `istirahat`, `kuih`, `kemas kini`, `mengemas kini`).
   - **Subjek English (CEFR Year 1–6):** Gunakan Bahasa Inggeris yang tepat serta `nota_ilmu` dwibahasa ringkas (penerangan English bersama terjemahan Bahasa Melayu rasmi dalam kurungan).
   - **Subjek Bahasa Arab (KSSR & KAFA Tahun 1–6):** Semua perkataan dan ayat Arab **wajib berbaris penuh** (harakat/baris lengkap, contohnya `كِتَابٌ`, `مَدْرَسَةٌ`) bagi memudahkan murid sekolah rendah membaca, manakala `nota_ilmu` wajib menyertakan sebutan Rumi dan maksud Bahasa Melayu rasmi.
   - **Subjek Tahap 2 (RBT & Sejarah):** Gunakan `tahap: 2`. Wajib sertakan `nota_ilmu` yang pendek dan mendidik bagi setiap soalan.
5. **R8 Minify & Shrink Resources Wajib Aktif:** Pastikan `isMinifyEnabled = true` dan `isShrinkResources = true` kekal aktif dalam `app/build.gradle.kts` (`minSdk = 24`, `compileSdk = 35`, `targetSdk = 35`), kekalkan seni bina ringan tanpa pustaka pihak ketiga yang tidak perlu, serta lindungi kelas model dan data melalui `app/proguard-rules.pro` (`com.muz.banksoalan.model.**` dan `com.muz.banksoalan.data.**`).
6. **Format Penghantaran (Wajib `.sh` Tulen Bash + Base64 dalam `.zip`):**
   - Sediakan fail skrip `.sh` berformat `base64` dan **bungkus ke dalam fail `.zip`** (contohnya: `update_soalan.zip`) supaya paparan sembang kekal bersih tanpa kod panjang terpapar.
   - Semua skrip `.sh` yang dijalankan di Termux **wajib menggunakan `bash`, `base64`, `awk`, atau `sed` tulen** — **DILARANG bergantung pada `python3`** di dalam skrip Termux kerana `python3` tidak dipasang pada persekitaran Termux pengguna.
   - Sertakan arahan Termux ringkas (masuk folder, `git pull --rebase`, `unzip -o`, jalankan skrip, padam skrip, `git push`).

---

## 2. Aliran Kerja Termux Standard & Automasi GitHub Actions
Setiap kali menghantar fail `.zip` kemas kini (contohnya: `update_soalan.zip` yang mengandungi `update_soalan.sh`), sertakan arahan Termux mengikut turutan ini:

```bash
cd ~/Bank-Soalan && git pull --rebase && unzip -o ~/storage/downloads/NAMA_FAIL.zip -d ~/Bank-Soalan && chmod +x NAMA_SKRIP.sh && bash NAMA_SKRIP.sh && rm -f NAMA_SKRIP.sh && git add . && git commit -m "kemaskini: penerangan ringkas" && git push origin main
```

Nota Workflow GitHub Actions:
- **Kemas kini kandungan OTA sahaja** (`bank_soalan/**/*.json`, `bank_soalan/gambar/*.webp`, atau `bank_soalan/vektor/*.xml`): Mencetuskan **Auto Kemaskini Manifest & Panduan AI** (`update-manifest.yml`) secara beratur (`concurrency: update-manifest-sync`, lengkap `git pull --rebase`) **tanpa membina semula APK** (kerana `build-apk.yml` mengabaikan `bank_soalan/**`). Pengguna sedia ada boleh menarik soalan, gambar WebP, dan vektor XML baharu melalui butang **Semak Kemas Kini Manual** di Tab 2.
- **Kemas kini kod aplikasi atau aset drawable** (`app/`, `build.gradle.kts`, dan sebagainya): Mencetuskan **Build Bank Soalan Release APK** (`build-apk.yml`) secara automatik. Pada langkah `6a`, workflow menyalin semua fail `bank_soalan/gambar/*.webp` ke `app/src/main/assets/gambar_soalan/` serta `bank_soalan/vektor/*.xml` ke `app/src/main/assets/vektor_soalan/` supaya pemasangan APK baharu tersedia secara luar talian sepenuhnya.
- Untuk pencetus manual daripada GitHub CLI (jika perlu): `gh workflow run build-apk.yml`

---

## 3. Cara Menambah Sub-Kategori, Pencapaian & Rajah Baharu
Jika pengguna meminta menambah sub-kategori atau kategori utama baharu:
1. Cipta fail JSON baharu di **kedua-dua lokasi**: `bank_soalan/<kategori>/<sub_kategori>.json` **dan** `app/src/main/assets/bank_soalan/<kategori>/<sub_kategori>.json`.
2. Daftarkan `SubCategory` (atau `MainCategory`) baharu dalam `app/src/main/java/com/muz/banksoalan/model/CategoryModels.kt`. Pastikan `SubCategory.id` unik merentas seluruh aplikasi (contohnya: gunakan `tatabahasa_arab` agar tidak bertindih dengan `tatabahasa` Bahasa Melayu).
3. Tambah senarai `AchievementDef` dalam `app/src/main/java/com/muz/banksoalan/model/ProfileModels.kt`:
   - **5 Pencapaian Sub-Topik** (`isLongTerm = false`) bagi setiap sub-kategori baharu.
   - **6 Pencapaian Jangka Masa Panjang** (`isLongTerm = true`, `mainCategoryId = "<id>"`) bagi setiap kategori utama baharu: **100 Betul** (berasingan), **500 Betul** (berasingan), **15 Sesi**, **15 Streak**, **5× Skor Penuh 100%**, dan **Pakar Semua Sub-Topik** (sekurang-kurangnya 30 betul bagi setiap sub-topik). Semua pencapaian kekal terkunci **sekali tuntutan per profil**.
4. Dev Menu (`SettingsScreen.kt`) dan Pengurus Gambar Soalan (`VectorGalleryScreen.kt`) akan mengesan sub-kategori serta soalan bergambar baharu secara automatik daripada `CategoryCatalog`.

Jika soalan memerlukan **kunci rajah/gambar baharu** (medan pilihan `"gambar"` dalam JSON):
1. Lukis Android Vector Drawable XML baharu di `app/src/main/res/drawable/q_<kunci>.xml`.
2. Daftarkan pemetaan statik `"<kunci>" -> R.drawable.q_<kunci>` dalam `app/src/main/java/com/muz/banksoalan/ui/components/QuestionVectorArt.kt` supaya **kebal daripada R8 `isShrinkResources = true`**.
3. Gunakan `"gambar": "<kunci>"` dalam objek soalan JSON.
4. Untuk menaik taraf rajah sedia ada tanpa membina semula APK, gunakan aliran **OTA Vektor XML / Gambar WebP** seperti yang dihuraikan dalam Bahagian 5 di bawah.

---

## 4. Skema JSON Wajib & Kod Awalan ID (`bank_soalan/<kategori>/<sub_kategori>.json`)

```json
{
  "kategori": "am_iq",
  "sub_kategori": "malaysia",
  "tajuk": "Malaysia & Negeri-Negeri",
  "soalan": [
    {
      "id": "PAM-001",
      "tahap": 1,
      "gambar": "am_bendera_sabah",
      "soalan": "Bendera negeri manakah yang ditunjukkan dalam rajah di atas dengan lakaran Gunung Kinabalu di sudut kiri atas?",
      "pilihan": ["Sabah", "Sarawak", "Johor", "Perak"],
      "jawapan_index": 0,
      "nota_ilmu": "Bendera Negeri Sabah memaparkan siluet Gunung Kinabalu dengan lima warna: biru zirkon, biru salak, biru tua, putih, dan merah cili."
    }
  ]
}
```

Kod awalan ID standard (11 Kategori Utama, 45 Sub-Kategori):
- **Kategori Agama (`agama/`):** `AKD` (akidah), `IBD` (ibadah), `SRH` (sirah), `ADB` (adab), `QRJ` (quran_jawi).
- **Kategori Sains (`sains/`):** `SHD` (hidupan), `SMN` (manusia), `SBH` (bahan), `SAK` (angkasa).
- **Kategori Matematik (`matematik/`):** `MOP` (operasi), `MPC` (pecahan), `MUK` (ukuran), `MBT` (bentuk).
- **Kategori Bahasa Melayu (`bm/`):** `BMT` (tatabahasa), `BMP` (peribahasa), `BMK` (kosa_kata), `BME` (ejaan).
- **Kategori English (`english/`):** `ENG` (grammar), `ENV` (vocabulary), `ENI` (idioms), `ENS` (social).
- **Kategori RBT (`rbt/`):** `RBB` (bengkel), `RBR` (rekabentuk), `RBP` (pertanian), `RBK` (koding).
- **Kategori Sejarah (`sejarah/`):** `SJA` (asas), `SJM` (melaka), `SJN` (negara), `SJW` (warisan).
- **Kategori Bahasa Arab (`arab/`):** `ARN` (nombor), `ARS` (sekolah), `ARA` (alam), `ART` (tatabahasa).
- **Kategori PJPK (`pjpk/`):** `PJK` (kecergasan), `PJS` (sukan), `PJH` (kesihatan), `PJL` (keselamatan).
- **Kategori PSV & Muzik (`psv/`):** `PSW` (warna), `PSK` (kraf), `PSM` (media), `PSZ` (muzik).
- **Kategori Pengetahuan Am & IQ (`am_iq/`):** `PAM` (malaysia), `PAD` (dunia), `PAL` (logik), `PAF` (fakta).

Kunci rajah vektor tersedia dalam `QuestionVectorArt.kt` (56 vektor):
- **RBT Keselamatan Bengkel:** `rbt_mudah_terbakar`, `rbt_beracun`, `rbt_voltan_tinggi`, `rbt_pemadam_api`
- **RBT Mata Jahitan Asas:** `rbt_jahitan_jelujur`, `rbt_jahitan_kia`, `rbt_jahitan_insang_pari`
- **RBT Simbol Carta Alir:** `rbt_carta_terminal`, `rbt_carta_proses`, `rbt_carta_pilihan`
- **RBT Simbol Litar Elektronik:** `rbt_litar_sel_kering`, `rbt_litar_suis`, `rbt_litar_led`, `rbt_litar_perintang`
- **Sejarah & Warisan:** `sej_jalur_gemilang`, `sej_bunga_raya`, `sej_keris`, `sej_a_famosa`, `sej_batu_bersurat`, `sej_alat_batu`, `sej_kapal_layar`, `sej_tengkolok_diraja`
- **PJPK Pemakanan & Keselamatan:** `pjpk_piramid_makanan`, `pjpk_pinggan_sihat`, `pjpk_lintasan_belang`, `pjpk_dilarang_berenang`, `pjpk_peti_cemas`, `pjpk_larangan_merokok`
- **PSV & Muzik:** `psv_roda_warna`, `psv_garisan_beralun`, `psv_garisan_zig_zag`, `psv_anyaman_kelarai`, `psv_not_semibrif`, `psv_not_minim`, `psv_not_krocet`, `psv_not_kuaver`
- **Pengetahuan Am & IQ:** `am_bendera_sabah`, `am_bendera_sarawak`, `am_menara_petronas`, `am_bunga_rafflesia`, `am_pola_bentuk`, `am_pola_putaran`, `am_pola_bilangan`, `am_pola_warna`
- **Sains (Bumi & Angkasa):** `sains_sistem_suria`, `sains_bentuk_muka_bumi`, `sains_jenis_tanah`, `sains_kitaran_air`, `sains_arah_bayang`, `sains_siang_malam`, `sains_fasa_bulan`, `sains_gerhana_bulan`, `sains_gerhana_matahari`, `sains_buruj_biduk`, `sains_buruj_pari`, `sains_buruj_belantik`

Syarat medan:
- `tahap`: `1` (Tahun 1–3) atau `2` (Tahun 4–6).
- `gambar`: Pilihan (boleh digugurkan jika soalan berasaskan teks semata-mata).
- `pilihan`: Tepat 3 atau 4 pilihan jawapan.
- `jawapan_index`: Indeks berasaskan 0 (`0` = A, `1` = B, `2` = C, `3` = D) merujuk susunan asal dalam JSON; susunan paparan akan dirombak secara automatik pada masa jalan oleh enjin **Smart Shuffle**.

### Enjin Smart Shuffle Pilihan Jawapan (Aktif Automatik Setiap Pusingan)
Aplikasi ini menggunakan `SmartOptionShuffler.kt` (di bawah `com.muz.banksoalan.data`, dilindungi automatik oleh R8 melalui `proguard-rules.pro`) yang dipanggil secara automatik dalam `QuestionRepository.drawQuestionsForSession()` setiap kali sesi kuiz dimulakan (`onStartSession`) dan diulang (`onReplay`):
- **Ketepatan Jawapan 100% Terjamin:** Setiap pilihan jawapan diikat dengan indeks asalnya sebelum dirombak supaya `jawapanIndex` baharu sentiasa sepadan dengan teks jawapan tepat dan `nota_ilmu`.
- **Skop Pengaktifan:** Sentiasa aktif pada skrin permainan kuiz (`QuizPlayScreen.kt`), tetapi dikecualikan daripada paparan Pratonton dan editor Mod Pembangun (`VectorGalleryScreen.kt`) supaya susunan A/B/C/D kekal mengikut fail JSON asal semasa semakan.
- **Penapis Kes Khas Automatik:**
  - **Langkau Rombak (*Skip*):** Mengekalkan susunan asal JSON jika mana-mana pilihan merujuk huruf kedudukan secara eksplisit (contohnya: `"A dan B"`, `"B dan C sahaja"`, `"Pilihan A dan D"`, `"Both A and B"`). Frasa kandungan biasa seperti `"Not B, A, dan G"` atau `"Kedua-duanya sama berat"` tidak disekat dan tetap dirombak penuh.
  - **Kunci Pilihan Hujung (*Pin Last*):** Jika pilihan terakhir ialah frasa pengumpul seperti `"Semua di atas"`, `"Semua jawapan di atas"`, `"Tiada di atas"`, `"Tiada jawapan yang betul"`, `"All of the above"`, atau `"None of the above"`, pilihan terakhir dikunci di bawah manakala pilihan lain di atasnya dirombak.
- **Garis Panduan Wajib Untuk AI Semasa Menjana Soalan Baharu:**
  - **Manfaatkan Smart Shuffle:** Semua soalan baharu yang mengikut skema JSON standard akan menggunakan fungsi ini secara automatik; tidak perlu mengubah susunan `jawapan_index` fail JSON lama secara manual semata-mata untuk mengimbangi huruf (tetapi digalakkan tetap mempelbagaikan `jawapan_index` 0–3 secara semula jadi bagi soalan baharu).
  - **Elakkan Pilihan Rujukan Huruf:** Elakkan menulis pilihan seperti `"A dan B sahaja"` atau `"B dan C"` supaya soalan tidak dikecualikan daripada rombakan penuh; gantikan dengan pernyataan fakta yang berdiri sendiri.
  - **Kedudukan Frasa Pengumpul:** Jika soalan benar-benar memerlukan pilihan `"Semua di atas"` atau `"Tiada di atas"`, **wajib letakkannya sebagai elemen terakhir** dalam tatasusunan `pilihan` agar peraturan *Pin Last* berfungsi dengan tepat.
  - **Larangan Merujuk Huruf dalam `nota_ilmu`:** Tulis penerangan `nota_ilmu` berdasarkan fakta atau teks jawapan sebenar sahaja — **dilarang menyebut huruf kedudukan** (contohnya: jangan tulis `"Jawapan ialah B kerana..."`) kerana huruf paparan berubah pada setiap pusingan.

---

## 5. Sistem Pengurusan Media Soalan (Vektor XML & Gambar WebP OTA)

### Prinsip Keutamaan Media
- **Utamakan baiki vektor dahulu:** Apabila menaik taraf rajah soalan, muat turun fail XML asal terlebih dahulu dan cuba baiki fail Android Vector Drawable XML supaya saiz fail kekal ringan (beberapa KB). Gantikan dengan gambar WebP apabila subjek terlalu kompleks atau memerlukan imej fotorealistik.

### Seni Bina 4 Lapisan Pemuatan (`QuestionImageRepository.kt` & `QuestionImageView.kt`)
Semua skrin (`QuizPlayScreen.kt` dan `VectorGalleryScreen.kt`) memaparkan rajah melalui komponen tunggal `QuestionImageView` dengan keutamaan berikut (dilengkapi `LruCache` 16 MB bagi kelancaran tatalan):
1. **Lapisan 1 — Draf Tempatan Dev Mode:** `filesDir/dev_images/<kunci>.webp` atau `filesDir/dev_vectors/<kunci>.xml`. Kedua-duanya saling eksklusif per kunci; memuat naik draf jenis baharu akan memadam draf jenis berlawanan bagi kunci yang sama.
2. **Lapisan 2 — Kemas Kini OTA Rasmi:** `filesDir/ota_images/<kunci>.webp` atau `filesDir/ota_vectors/<kunci>.xml`. Disegerakkan melalui `UpdateManager.kt` daripada bahagian `"images"` dan `"vectors"` dalam `manifest.json` berasaskan hash SHA-256, termasuk pembersihan automatik fail OTA lama yang dikeluarkan daripada manifest.
3. **Lapisan 3 — Aset Terbenam dalam APK:** `app/src/main/assets/gambar_soalan/<kunci>.webp` dan `app/src/main/assets/vektor_soalan/<kunci>.xml` (disalin secara automatik oleh `build-apk.yml`).
4. **Lapisan 4 — Vektor Asal Drawable:** `app/src/main/res/drawable/q_<kunci>.xml` melalui `QuestionVectorArt.kt`.

*(Nota paparan kuiz: `QuizPlayScreen.kt` melaraskan tinggi kotak rajah secara automatik — `172dp` untuk gambar WebP dan `126dp` untuk vektor XML.)*

### Enjin Pemprosesan Gambar WebP & Vektor XML Masa Nyata
- **Pemprosesan Gambar (`QuestionImageRepository.kt`):**
  - Menerima fail `.webp`, `.png`, dan `.jpg` daripada pemilih fail Android.
  - Menyalin aliran `Uri` sekali ke fail sementara dalam `cacheDir` (mengelakkan sekatan aliran berganda penyedia fail Android serta ralat `inJustDecodeBounds`), membetulkan orientasi EXIF, mengecilkan lebar maksimum kepada `720px`, memampatkan ke format WebP kualiti `82%` (`WEBP_LOSSY` pada Android 11+, `WEBP` pada Android 7–10), dan memadam fail sementara dalam blok `finally`.
- **Penghurai & Pelukis Vektor XML (`VectorXmlRenderer.kt`):**
  - Menghurai dan melukis fail Android Vector Drawable XML teks biasa pada masa jalan menggunakan `XmlPullParser` dan `androidx.core.graphics.PathParser` tanpa pustaka luar.
  - Menyokong `<vector>`, `<group>` (putaran, skala, anjakan), `<clip-path>`, `<path>`, `fillType`, serta gradien `linear`, `radial`, dan `sweep` melalui `<aapt:attr>`.
  - Menjalankan semakan keselamatan sebelum simpan: tag akar `<vector>`, `viewportWidth` dan `viewportHeight` melebihi 0, saiz fail maksimum `512 KB`, panjang `pathData` di bawah had AAPT2 (`32,766` aksara), serta warna heksadesimal sah (`#RGB`, `#ARGB`, `#RRGGBB`, `#AARRGGBB`; tanpa rujukan `@color/`).

### Mod Pembangun: Pengurus Gambar Soalan (`VectorGalleryScreen.kt` & `SettingsScreen.kt`)
- **Imbasan Automatik Soalan Bergambar:** Mengimbas semua fail bank soalan JSON secara latar belakang (`Dispatchers.IO`) dan menghimpunkan semua soalan yang mempunyai medan `"gambar"` mengikut kunci gambar (`imageKey`), berserta carian pantas (kunci, ID soalan, atau teks soalan), penapis status (`Semua`, `Ada Draf`, `OTA / Rasmi`, `Vektor Asal`), dan penapis kategori.
- **Lencana Status & Kawalan Pada Setiap Kad:**
  - Memaparkan status semasa (`Draf Vektor`, `Draf WebP`, `Vektor OTA`, `WebP OTA`, `Vektor Terbenam`, `WebP Terbenam`, atau `Vektor Asal`) berserta saiz fail dan senarai soalan berkaitan.
  - **Baris Butang 1 (Muat Naik):** `Vektor (.xml)` dan `Gambar (WebP)`.
  - **Baris Butang 2 (Tindakan):** `Muat Turun XML` (menarik teks XML bersih daripada draf/OTA tempatan atau mentah daripada GitHub `bank_soalan/vektor/<kunci>.xml` / `app/src/main/res/drawable/q_<kunci>.xml`, bukan binari APK), `Pratonton` (dialog kad kuiz sebenar lengkap jawapan betul, nota ilmu, dan penukar soalan), serta `Tetap Semula` (padam draf tempatan).
- **Kotak Kemas Kini Terakhir (`SettingsScreen.kt`):** Memaparkan ringkasan segerakan lengkap meliputi bilangan fail sub-topik, jumlah soalan, gambar WebP, dan vektor OTA.

### Penerbitan Kemas Kini Akhir ke Pengguna & Keselamatan Token (`DevSecurityManager.kt` & `GitHubImagePublisher.kt`)
- **Penyimpanan Token GitHub (PAT) Tersulit:**
  - Token disimpan secara tempatan pada peranti pembangun melalui penyulitan **AES-256-GCM (Android Keystore)** di sebalik kunci PIN Dev (`SettingsScreen.kt` menyediakan butang **Simpan**, **Uji**, dan **Padam**).
  - Gunakan **Fine-grained Personal Access Token (PAT)** yang dikunci khusus kepada repositori `MuzRC/Bank-Soalan` dengan kebenaran **Contents (Read and write)** dan **Metadata (Read-only)**. **Dilarang keras** meletakkan token di dalam kod sumber atau repositori GitHub.
- **Hantar Terus ke GitHub (OTA):** `GitHubImagePublisher.publishAllDraftMedia()` memuat naik draf WebP ke `bank_soalan/gambar/<kunci>.webp` dan draf vektor ke `bank_soalan/vektor/<kunci>.xml` melalui GitHub Contents API, memadam fail jenis berlawanan di GitHub secara automatik jika pembangun menukar jenis media bagi kunci yang sama, serta memindahkan draf ke storan OTA rasmi selepas berjaya.
- **Sandaran Eksport ZIP:** `exportAllDraftsToZip()` membungkus semua draf tempatan ke dalam `media_soalan_ota.zip` (dengan struktur folder `bank_soalan/gambar/` dan `bank_soalan/vektor/`) berserta arahan Termux sedia disalin jika mahu menerbitkan kemas kini secara manual tanpa PAT.

---

## 6. Peta Folder & Status Bank Soalan (Dikemas Kini Automatik oleh GitHub Actions)

<!-- AUTO_FOLDER_MAP_START -->
| Laluan Fail | Kategori | Sub-Kategori | Versi | Jumlah Soalan | ID Terakhir |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `bank_soalan/agama/adab.json` | agama | adab | v3 | 150 | `ADB-150` |
| `bank_soalan/agama/akidah.json` | agama | akidah | v4 | 150 | `AKD-150` |
| `bank_soalan/agama/ibadah.json` | agama | ibadah | v3 | 150 | `IBD-150` |
| `bank_soalan/agama/quran_jawi.json` | agama | quran_jawi | v2 | 150 | `QRJ-150` |
| `bank_soalan/agama/sirah.json` | agama | sirah | v2 | 150 | `SRH-150` |
| `bank_soalan/am_iq/dunia.json` | am_iq | dunia | v1 | 30 | `PAD-030` |
| `bank_soalan/am_iq/fakta.json` | am_iq | fakta | v1 | 30 | `PAF-030` |
| `bank_soalan/am_iq/logik.json` | am_iq | logik | v1 | 30 | `PAL-030` |
| `bank_soalan/am_iq/malaysia.json` | am_iq | malaysia | v1 | 30 | `PAM-030` |
| `bank_soalan/arab/alam.json` | arab | alam | v1 | 30 | `ARA-030` |
| `bank_soalan/arab/nombor.json` | arab | nombor | v1 | 30 | `ARN-030` |
| `bank_soalan/arab/sekolah.json` | arab | sekolah | v1 | 30 | `ARS-030` |
| `bank_soalan/arab/tatabahasa.json` | arab | tatabahasa | v1 | 30 | `ART-030` |
| `bank_soalan/bm/ejaan.json` | bm | ejaan | v2 | 30 | `BME-030` |
| `bank_soalan/bm/kosa_kata.json` | bm | kosa_kata | v1 | 30 | `BMK-030` |
| `bank_soalan/bm/peribahasa.json` | bm | peribahasa | v2 | 30 | `BMP-030` |
| `bank_soalan/bm/tatabahasa.json` | bm | tatabahasa | v2 | 30 | `BMT-030` |
| `bank_soalan/english/grammar.json` | english | grammar | v2 | 30 | `ENG-030` |
| `bank_soalan/english/idioms.json` | english | idioms | v2 | 30 | `ENI-030` |
| `bank_soalan/english/social.json` | english | social | v1 | 30 | `ENS-030` |
| `bank_soalan/english/vocabulary.json` | english | vocabulary | v2 | 30 | `ENV-030` |
| `bank_soalan/matematik/bentuk.json` | matematik | bentuk | v2 | 30 | `MBT-030` |
| `bank_soalan/matematik/operasi.json` | matematik | operasi | v2 | 30 | `MOP-030` |
| `bank_soalan/matematik/pecahan.json` | matematik | pecahan | v2 | 30 | `MPC-030` |
| `bank_soalan/matematik/ukuran.json` | matematik | ukuran | v2 | 30 | `MUK-030` |
| `bank_soalan/pjpk/kecergasan.json` | pjpk | kecergasan | v1 | 30 | `PJK-030` |
| `bank_soalan/pjpk/keselamatan.json` | pjpk | keselamatan | v1 | 30 | `PJL-030` |
| `bank_soalan/pjpk/kesihatan.json` | pjpk | kesihatan | v1 | 30 | `PJH-030` |
| `bank_soalan/pjpk/sukan.json` | pjpk | sukan | v1 | 30 | `PJS-030` |
| `bank_soalan/psv/kraf.json` | psv | kraf | v1 | 30 | `PSK-030` |
| `bank_soalan/psv/media.json` | psv | media | v1 | 30 | `PSM-030` |
| `bank_soalan/psv/muzik.json` | psv | muzik | v1 | 30 | `PSZ-030` |
| `bank_soalan/psv/warna.json` | psv | warna | v1 | 30 | `PSW-030` |
| `bank_soalan/rbt/bengkel.json` | rbt | bengkel | v2 | 30 | `RBB-030` |
| `bank_soalan/rbt/koding.json` | rbt | koding | v2 | 30 | `RBK-030` |
| `bank_soalan/rbt/pertanian.json` | rbt | pertanian | v2 | 30 | `RBP-030` |
| `bank_soalan/rbt/rekabentuk.json` | rbt | rekabentuk | v2 | 30 | `RBR-030` |
| `bank_soalan/sains/angkasa.json` | sains | angkasa | v3 | 150 | `SAK-150` |
| `bank_soalan/sains/bahan.json` | sains | bahan | v3 | 150 | `SBH-150` |
| `bank_soalan/sains/hidupan.json` | sains | hidupan | v2 | 30 | `SHD-030` |
| `bank_soalan/sains/manusia.json` | sains | manusia | v2 | 30 | `SMN-030` |
| `bank_soalan/sejarah/asas.json` | sejarah | asas | v2 | 30 | `SJA-030` |
| `bank_soalan/sejarah/melaka.json` | sejarah | melaka | v2 | 30 | `SJM-030` |
| `bank_soalan/sejarah/negara.json` | sejarah | negara | v2 | 30 | `SJN-030` |
| `bank_soalan/sejarah/warisan.json` | sejarah | warisan | v2 | 30 | `SJW-030` |
<!-- AUTO_FOLDER_MAP_END -->
