# PANDUAN AI — Repositori Bank Soalan (`MuzRC/Bank-Soalan`)

Fail ini ialah panduan rasmi untuk mana-mana AI yang membantu membangunkan aplikasi **Bank Soalan** atau menjana/mengemas kini bank soalan kuiz.

---

## 1. Peraturan Wajib Untuk AI
1. **JANGAN jana sebarang fail kod atau skrip tanpa arahan eksplisit daripada pengguna.** Bincang dahulu jika diminta atau jika ada perkara yang perlu disahkan.
2. **Jangan ubah fail `manifest.json` secara manual.** GitHub Actions (`update-manifest.yml`) akan mengira versi, jumlah soalan, hash SHA-256, dan mengemas kini jadual folder dalam fail ini secara automatik setiap kali fail JSON di dalam `bank_soalan/` dikemas kini.
3. **Semak zon Peta Folder Automatik di bawah** sebelum menjana soalan baharu supaya ID soalan tidak bertindih dan sambung terus dari ID terakhir.
4. **Gaya Bahasa Soalan:** Bahasa Melayu yang ringkas, tepat fakta (mengikut sukatan KSSR / KAFA / DBP Malaysia), dan mesra kanak-kanak sekolah rendah (Tahun 1 hingga Tahun 6). Untuk subjek **English** (CEFR Year 1–6), gunakan Bahasa Inggeris yang jelas serta `nota_ilmu` dwibahasa ringkas. Untuk subjek **RBT** dan **Sejarah** (KSSR Tahun 4–6), gunakan `tahap: 2`. Wajib sertakan `nota_ilmu` bagi setiap soalan.
5. **R8 Minify & Shrink Resources Wajib Aktif:** Pastikan `isMinifyEnabled = true` dan `isShrinkResources = true` kekal aktif dalam `app/build.gradle.kts` serta tambah peraturan selamat dalam `app/proguard-rules.pro` jika menambah kelas model baharu.
6. **Format Penghantaran (Wajib `.sh` dalam `.zip`):** Sediakan fail skrip `.sh` (berformat `base64` agar selamat di Termux) dan **bungkus ke dalam fail `.zip`** (cth: `update_soalan.zip`) supaya paparan chat kekal bersih tanpa kod panjang terpapar. Sertakan arahan Termux ringkas (masuk folder, `git pull`, `unzip -o`, jalankan skrip, `git push`).

---

## 2. Aliran Kerja Termux Standard (Rujukan Untuk AI)
Setiap kali menghantar fail `.zip` kemas kini (cth: `update_soalan.zip` yang mengandungi `update_soalan.sh`), sertakan arahan Termux mengikut turutan ini:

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
2. Daftarkan `SubCategory` (atau `MainCategory`) baharu dalam `app/src/main/java/com/muz/banksoalan/model/CategoryModels.kt`.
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
  "kategori": "sejarah",
  "sub_kategori": "negara",
  "tajuk": "Identiti & Kemerdekaan",
  "soalan": [
    {
      "id": "SJN-001",
      "tahap": 2,
      "gambar": "sej_jalur_gemilang",
      "soalan": "Apakah nama rasmi bagi bendera kebangsaan Malaysia yang ditunjukkan dalam rajah di atas?",
      "pilihan": ["Jalur Gemilang", "Sang Saka", "Bintang Utara", "Panji Malaya"],
      "jawapan_index": 0,
      "nota_ilmu": "Bendera Malaysia dinamakan secara rasmi sebagai 'Jalur Gemilang' pada 31 Ogos 1997."
    }
  ]
}
```

Kod awalan ID standard:
- **Kategori Agama (`agama/`):** `AKD` (akidah), `IBD` (ibadah), `SRH` (sirah), `ADB` (adab), `QRJ` (quran_jawi).
- **Kategori Sains (`sains/`):** `SHD` (hidupan), `SMN` (manusia), `SBH` (bahan), `SAK` (angkasa).
- **Kategori Matematik (`matematik/`):** `MOP` (operasi), `MPC` (pecahan), `MUK` (ukuran), `MBT` (bentuk).
- **Kategori Bahasa Melayu (`bm/`):** `BMT` (tatabahasa), `BMP` (peribahasa), `BMK` (kosa_kata), `BME` (ejaan).
- **Kategori English (`english/`):** `ENG` (grammar), `ENV` (vocabulary), `ENI` (idioms), `ENS` (social).
- **Kategori RBT (`rbt/`):** `RBB` (bengkel), `RBR` (rekabentuk), `RBP` (pertanian), `RBK` (koding).
- **Kategori Sejarah (`sejarah/`):** `SJA` (asas), `SJM` (melaka), `SJN` (negara), `SJW` (warisan).

Kunci gambar vektor tersedia dalam `QuestionVectorArt.kt` (22 vektor):
- **RBT Keselamatan Bengkel:** `rbt_mudah_terbakar`, `rbt_beracun`, `rbt_voltan_tinggi`, `rbt_pemadam_api`
- **RBT Mata Jahitan Asas:** `rbt_jahitan_jelujur`, `rbt_jahitan_kia`, `rbt_jahitan_insang_pari`
- **RBT Simbol Carta Alir:** `rbt_carta_terminal`, `rbt_carta_proses`, `rbt_carta_pilihan`
- **RBT Simbol Litar Elektronik:** `rbt_litar_sel_kering`, `rbt_litar_suis`, `rbt_litar_led`, `rbt_litar_perintang`
- **Sejarah & Warisan:** `sej_jalur_gemilang`, `sej_bunga_raya`, `sej_keris`, `sej_a_famosa`, `sej_batu_bersurat`, `sej_alat_batu`, `sej_kapal_layar`, `sej_tengkolok_diraja`

Syarat medan:
- `tahap`: `1` (Tahun 1–3) atau `2` (Tahun 4–6).
- `gambar`: Pilihan (boleh digugurkan jika soalan berasaskan teks sahaja).
- `pilihan`: Tepat 3 atau 4 pilihan jawapan.
- `jawapan_index`: Indeks berasaskan 0 (`0` = A, `1` = B, `2` = C, `3` = D).

---

## 5. Peta Folder & Status Bank Soalan (Dikemas Kini Automatik oleh GitHub Actions)

<!-- AUTO_FOLDER_MAP_START -->
| Laluan Fail | Kategori | Sub-Kategori | Versi | Jumlah Soalan | ID Terakhir |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `bank_soalan/agama/adab.json` | agama | adab | v1 | 30 | `ADB-030` |
| `bank_soalan/agama/akidah.json` | agama | akidah | v1 | 30 | `AKD-030` |
| `bank_soalan/agama/ibadah.json` | agama | ibadah | v1 | 30 | `IBD-030` |
| `bank_soalan/agama/quran_jawi.json` | agama | quran_jawi | v1 | 30 | `QRJ-030` |
| `bank_soalan/agama/sirah.json` | agama | sirah | v1 | 30 | `SRH-030` |
| `bank_soalan/bm/ejaan.json` | bm | ejaan | v1 | 30 | `BME-030` |
| `bank_soalan/bm/kosa_kata.json` | bm | kosa_kata | v1 | 30 | `BMK-030` |
| `bank_soalan/bm/peribahasa.json` | bm | peribahasa | v1 | 30 | `BMP-030` |
| `bank_soalan/bm/tatabahasa.json` | bm | tatabahasa | v1 | 30 | `BMT-030` |
| `bank_soalan/english/grammar.json` | english | grammar | v1 | 30 | `ENG-030` |
| `bank_soalan/english/idioms.json` | english | idioms | v1 | 30 | `ENI-030` |
| `bank_soalan/english/social.json` | english | social | v1 | 30 | `ENS-030` |
| `bank_soalan/english/vocabulary.json` | english | vocabulary | v1 | 30 | `ENV-030` |
| `bank_soalan/matematik/bentuk.json` | matematik | bentuk | v1 | 30 | `MBT-030` |
| `bank_soalan/matematik/operasi.json` | matematik | operasi | v1 | 30 | `MOP-030` |
| `bank_soalan/matematik/pecahan.json` | matematik | pecahan | v1 | 30 | `MPC-030` |
| `bank_soalan/matematik/ukuran.json` | matematik | ukuran | v1 | 30 | `MUK-030` |
| `bank_soalan/rbt/bengkel.json` | rbt | bengkel | v1 | 30 | `RBB-030` |
| `bank_soalan/rbt/koding.json` | rbt | koding | v1 | 30 | `RBK-030` |
| `bank_soalan/rbt/pertanian.json` | rbt | pertanian | v1 | 30 | `RBP-030` |
| `bank_soalan/rbt/rekabentuk.json` | rbt | rekabentuk | v1 | 30 | `RBR-030` |
| `bank_soalan/sains/angkasa.json` | sains | angkasa | v1 | 30 | `SAK-030` |
| `bank_soalan/sains/bahan.json` | sains | bahan | v1 | 30 | `SBH-030` |
| `bank_soalan/sains/hidupan.json` | sains | hidupan | v1 | 30 | `SHD-030` |
| `bank_soalan/sains/manusia.json` | sains | manusia | v1 | 30 | `SMN-030` |
| `bank_soalan/sejarah/asas.json` | sejarah | asas | v1 | 30 | `SJA-030` |
| `bank_soalan/sejarah/melaka.json` | sejarah | melaka | v1 | 30 | `SJM-030` |
| `bank_soalan/sejarah/negara.json` | sejarah | negara | v1 | 30 | `SJN-030` |
| `bank_soalan/sejarah/warisan.json` | sejarah | warisan | v1 | 30 | `SJW-030` |
<!-- AUTO_FOLDER_MAP_END -->
