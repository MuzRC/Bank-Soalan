# PANDUAN AI — Repositori Bank Soalan (`MuzRC/Bank-Soalan`)

Fail ini ialah panduan rasmi untuk mana-mana AI yang membantu membangunkan aplikasi **Bank Soalan** atau menjana/mengemas kini bank soalan kuiz.

---

## 1. Peraturan Wajib Untuk AI
1. **JANGAN jana sebarang fail kod atau skrip tanpa arahan eksplisit daripada pengguna.** Bincang dahulu jika diminta atau jika ada perkara yang perlu disahkan.
2. **Jangan ubah fail `manifest.json` secara manual.** GitHub Actions (`update-manifest.yml`) akan mengira versi, jumlah soalan, hash SHA-256, dan mengemas kini jadual folder dalam fail ini secara automatik setiap kali fail JSON di dalam `bank_soalan/` dikemas kini.
3. **Semak zon Peta Folder Automatik di bawah** sebelum menjana soalan baharu supaya ID soalan tidak bertindih dan sambung terus dari ID terakhir.
4. **Piawaian Bahasa Melayu Rasmi DBP (Wajib):**
   - Semua soalan, pilihan jawapan, `nota_ilmu`, dan teks antara muka (UI) dalam Bahasa Melayu **WAJIB mematuhi ejaan rasmi Kamus Dewan (DBP) dan Tatabahasa Dewan** mengikut sukatan KSSR / KAFA Malaysia.
   - **Dilarang** menggunakan dialek daerah, bahasa pasar, singkatan tidak rasmi (`cth:`, `dll.`, `yg`, `dgn`), kata lewah (`hanya ... sahaja`, `saling bantu-membantu`, `amat ... sekali`), atau kesilapan tatabahasa lazim (`adalah` di hadapan frasa nama — gunakan `ialah`; `oleh kerana` — gunakan `oleh sebab`).
   - Patuhi ejaan rasmi DBP (contohnya: `aiskrim`, `sunah`, `reda`, `hari bulan`, `bandar raya`, `pesisiran`, `overhed`, `perlit`, `wang syiling`, `mi goreng`, `nanas`, `pensel`, `istirahat`, `kuih`).
   - **Subjek English (CEFR Year 1–6):** Gunakan Bahasa Inggeris yang tepat serta `nota_ilmu` dwibahasa ringkas (penerangan English + terjemahan Bahasa Melayu rasmi dalam kurungan).
   - **Subjek Bahasa Arab (KSSR & KAFA Tahun 1–6):** Semua perkataan dan ayat Arab **wajib berbaris penuh** (harakat/baris lengkap, contohnya `كِتَابٌ`, `مَدْرَسَةٌ`) bagi memudahkan murid sekolah rendah membaca, manakala `nota_ilmu` wajib menyertakan sebutan Rumi dan maksud Bahasa Melayu rasmi.
   - **Subjek Tahap 2 (RBT & Sejarah):** Gunakan `tahap: 2`. Wajib sertakan `nota_ilmu` yang pendek dan mendidik bagi setiap soalan.
5. **R8 Minify & Shrink Resources Wajib Aktif:** Pastikan `isMinifyEnabled = true` dan `isShrinkResources = true` kekal aktif dalam `app/build.gradle.kts` serta tambah peraturan selamat dalam `app/proguard-rules.pro` jika menambah kelas model baharu.
6. **Format Penghantaran (Wajib `.sh` dalam `.zip`):** Sediakan fail skrip `.sh` (berformat `base64` agar selamat di Termux) dan **bungkus ke dalam fail `.zip`** (contohnya: `update_soalan.zip`) supaya paparan chat kekal bersih tanpa kod panjang terpapar. Sertakan arahan Termux ringkas (masuk folder, `git pull`, `unzip -o`, jalankan skrip, `git push`).

---

## 2. Aliran Kerja Termux Standard (Rujukan Untuk AI)
Setiap kali menghantar fail `.zip` kemas kini (contohnya: `update_soalan.zip` yang mengandungi `update_soalan.sh`), sertakan arahan Termux mengikut turutan ini:

```bash
cd ~/Bank-Soalan && git pull --rebase && unzip -o ~/storage/downloads/NAMA_FAIL.zip -d ~/Bank-Soalan && chmod +x NAMA_SKRIP.sh && bash NAMA_SKRIP.sh && rm -f NAMA_SKRIP.sh && git add . && git commit -m "kemaskini: penerangan ringkas" && git push origin main
```

Nota Workflow:
- **Tambah soalan sahaja** (ubah fail di `bank_soalan/**/*.json`): Hanya mencetuskan **Auto Kemaskini Manifest & Panduan AI** (`update-manifest.yml`) tanpa membina semula APK. Pengguna sedia ada boleh tarik soalan baharu melalui butang **Semak Kemaskini Manual** di Tab 2 (OTA Sync).
- **Tambah kategori/sub-kategori baharu, gambar vektor baharu, atau ubah kod aplikasi** (`app/`, `build.gradle.kts`, dll.): Mencetuskan **Build Bank Soalan Release APK** (`build-apk.yml`) secara automatik.
- Untuk trigger manual dari GitHub CLI (jika perlu): `gh workflow run build-apk.yml`

---

## 3. Cara Menambah Sub-Kategori, Pencapaian & Gambar Vektor Baharu
Jika pengguna meminta menambah sub-kategori atau kategori utama baharu:
1. Cipta fail JSON baharu di **kedua-dua lokasi**: `bank_soalan/<kategori>/<sub_kategori>.json` **dan** `app/src/main/assets/bank_soalan/<kategori>/<sub_kategori>.json`.
2. Daftarkan `SubCategory` (atau `MainCategory`) baharu dalam `app/src/main/java/com/muz/banksoalan/model/CategoryModels.kt`. Pastikan `SubCategory.id` adalah unik merentas seluruh aplikasi (contohnya: gunakan `tatabahasa_arab` agar tidak bertindih dengan `tatabahasa` Bahasa Melayu).
3. Tambah senarai `AchievementDef` dalam `app/src/main/java/com/muz/banksoalan/model/ProfileModels.kt`:
   - **5 Pencapaian Sub-Topik** (`isLongTerm = false`) bagi setiap sub-kategori baharu.
   - **6 Pencapaian Jangka Masa Panjang** (`isLongTerm = true`, `mainCategoryId = "<id>"`) bagi setiap kategori utama baharu: **100 Betul** (berasingan), **500 Betul** (berasingan), **15 Sesi**, **15 Streak**, **5× Skor Penuh 100%**, dan **Pakar Semua Sub-Topik** (≥30 betul bagi setiap sub-topik). Semua pencapaian kekal terkunci **sekali claim sahaja** per profil.
4. Dev Menu (`SettingsScreen.kt`) akan memaparkan sub-kategori baharu secara automatik daripada `CategoryCatalog`.

Jika soalan memerlukan **gambar vektor** (medan pilihan `"gambar"` dalam JSON):
1. Lukis Android Vector Drawable XML baharu di `app/src/main/res/drawable/q_<kunci>.xml`.
2. Daftarkan pemetaan statik `"<kunci>" -> R.drawable.q_<kunci>` dalam `app/src/main/java/com/muz/banksoalan/ui/components/QuestionVectorArt.kt` supaya **kebal daripada R8 `isShrinkResources = true`**.
3. Gunakan `"gambar": "<kunci>"` dalam objek soalan JSON.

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

Kunci gambar vektor tersedia dalam `QuestionVectorArt.kt` (44 vektor):
- **RBT Keselamatan Bengkel:** `rbt_mudah_terbakar`, `rbt_beracun`, `rbt_voltan_tinggi`, `rbt_pemadam_api`
- **RBT Mata Jahitan Asas:** `rbt_jahitan_jelujur`, `rbt_jahitan_kia`, `rbt_jahitan_insang_pari`
- **RBT Simbol Carta Alir:** `rbt_carta_terminal`, `rbt_carta_proses`, `rbt_carta_pilihan`
- **RBT Simbol Litar Elektronik:** `rbt_litar_sel_kering`, `rbt_litar_suis`, `rbt_litar_led`, `rbt_litar_perintang`
- **Sejarah & Warisan:** `sej_jalur_gemilang`, `sej_bunga_raya`, `sej_keris`, `sej_a_famosa`, `sej_batu_bersurat`, `sej_alat_batu`, `sej_kapal_layar`, `sej_tengkolok_diraja`
- **PJPK Pemakanan & Keselamatan:** `pjpk_piramid_makanan`, `pjpk_pinggan_sihat`, `pjpk_lintasan_belang`, `pjpk_dilarang_berenang`, `pjpk_peti_cemas`, `pjpk_larangan_merokok`
- **PSV & Muzik:** `psv_roda_warna`, `psv_garisan_beralun`, `psv_garisan_zig_zag`, `psv_anyaman_kelarai`, `psv_not_semibrif`, `psv_not_minim`, `psv_not_krocet`, `psv_not_kuaver`
- **Pengetahuan Am & IQ:** `am_bendera_sabah`, `am_bendera_sarawak`, `am_menara_petronas`, `am_bunga_rafflesia`, `am_pola_bentuk`, `am_pola_putaran`, `am_pola_bilangan`, `am_pola_warna`

Syarat medan:
- `tahap`: `1` (Tahun 1–3) atau `2` (Tahun 4–6).
- `gambar`: Pilihan (boleh digugurkan jika soalan berasaskan teks sahaja).
- `pilihan`: Tepat 3 atau 4 pilihan jawapan.
- `jawapan_index`: Indeks berasaskan 0 (`0` = A, `1` = B, `2` = C, `3` = D).

---

### Sistem Gambar WebP & Vektor XML OTA (`bank_soalan/gambar/` & `bank_soalan/vektor/`)
- **Keutamaan baiki vektor dahulu:** Apabila menaik taraf rajah soalan, cuba baiki fail Android Vector Drawable XML terlebih dahulu supaya saiz fail kekal kecil (beberapa KB). Jika subjek terlalu kompleks atau realistik, gantikan dengan gambar WebP.
- **4 Lapisan Keutamaan Pemuatan Media:**
  1. **Draf Tempatan Dev Mode:** `filesDir/dev_images/<kunci>.webp` atau `filesDir/dev_vectors/<kunci>.xml` (saling eksklusif per kunci).
  2. **Kemas Kini OTA Rasmi:** `filesDir/ota_images/<kunci>.webp` atau `filesDir/ota_vectors/<kunci>.xml` (disegerakkan melalui `manifest.json` di Tab 2 tanpa membina semula APK).
  3. **Aset Terbenam dalam APK:** `app/src/main/assets/gambar_soalan/` dan `app/src/main/assets/vektor_soalan/` (disalin secara automatik oleh `build-apk.yml` daripada `bank_soalan/gambar/` dan `bank_soalan/vektor/`).
  4. **Vektor Asal Drawable:** `app/src/main/res/drawable/q_<kunci>.xml` melalui pemetaan statik `QuestionVectorArt.kt`.
- **Piawaian Vektor XML Masa Nyata (`VectorXmlRenderer.kt`):**
  - Mesti menggunakan tag akar `<vector>` dengan `android:viewportWidth` dan `android:viewportHeight` melebihi 0.
  - Menyokong `<group>` (putaran, skala, anjakan), `<clip-path>`, `<path>`, `fillType`, serta gradien `linear`, `radial`, dan `sweep` melalui `<aapt:attr>`.
  - Panjang `pathData` wajib di bawah 32,766 aksara (had AAPT2) dan kod warna wajib menggunakan format heksadesimal (`#RGB`, `#ARGB`, `#RRGGBB`, `#AARRGGBB`) tanpa rujukan `@color/`.
- **Automasi Manifest & Skrip Termux:**
  - Setiap kemas kini fail dalam `bank_soalan/gambar/*.webp` atau `bank_soalan/vektor/*.xml` akan mencetuskan `update-manifest.yml` untuk mengemas kini bahagian `"images"` dan `"vectors"` dalam `manifest.json` secara automatik tanpa mencetuskan `build-apk.yml`.
  - Semua skrip `.sh` penghantaran untuk Termux **wajib menggunakan `bash` dan `base64` tulen** (dilarang bergantung kepada `python3` di dalam skrip Termux).

---

## 5. Peta Folder & Status Bank Soalan (Dikemas Kini Automatik oleh GitHub Actions)

<!-- AUTO_FOLDER_MAP_START -->
| Laluan Fail | Kategori | Sub-Kategori | Versi | Jumlah Soalan | ID Terakhir |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `bank_soalan/agama/adab.json` | agama | adab | v2 | 30 | `ADB-030` |
| `bank_soalan/agama/akidah.json` | agama | akidah | v3 | 30 | `AKD-030` |
| `bank_soalan/agama/ibadah.json` | agama | ibadah | v2 | 30 | `IBD-030` |
| `bank_soalan/agama/quran_jawi.json` | agama | quran_jawi | v1 | 30 | `QRJ-030` |
| `bank_soalan/agama/sirah.json` | agama | sirah | v1 | 30 | `SRH-030` |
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
| `bank_soalan/sains/bahan.json` | sains | bahan | v2 | 30 | `SBH-030` |
| `bank_soalan/sains/hidupan.json` | sains | hidupan | v2 | 30 | `SHD-030` |
| `bank_soalan/sains/manusia.json` | sains | manusia | v2 | 30 | `SMN-030` |
| `bank_soalan/sejarah/asas.json` | sejarah | asas | v2 | 30 | `SJA-030` |
| `bank_soalan/sejarah/melaka.json` | sejarah | melaka | v2 | 30 | `SJM-030` |
| `bank_soalan/sejarah/negara.json` | sejarah | negara | v2 | 30 | `SJN-030` |
| `bank_soalan/sejarah/warisan.json` | sejarah | warisan | v2 | 30 | `SJW-030` |
<!-- AUTO_FOLDER_MAP_END -->
