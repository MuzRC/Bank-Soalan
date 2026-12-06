# PANDUAN AI — Repositori Bank Soalan (`MuzRC/Bank-Soalan`)

Fail ini ialah panduan rasmi untuk mana-mana AI yang membantu membangunkan aplikasi **Bank Soalan** atau menjana/mengemas kini bank soalan kuiz.

---

## 1. Peraturan Wajib Untuk AI
1. **JANGAN jana sebarang fail kod atau skrip tanpa arahan eksplisit daripada pengguna.** Bincang dahulu jika diminta atau jika ada perkara yang perlu disahkan.
2. **Jangan ubah fail `manifest.json` secara manual.** GitHub Actions (`update-manifest.yml`) akan mengira versi, jumlah soalan, hash SHA-256, dan mengemas kini jadual folder dalam fail ini secara automatik setiap kali fail JSON di dalam `bank_soalan/` dikemas kini.
3. **Semak zon Peta Folder Automatik di bawah** sebelum menjana soalan baharu supaya ID soalan tidak bertindih dan sambung terus dari ID terakhir.
4. **Gaya Bahasa Soalan:** Bahasa Melayu yang ringkas, tepat fakta (mengikut sukatan KSSR / KAFA / DBP Malaysia), dan mesra kanak-kanak sekolah rendah (Tahun 1 hingga Tahun 6). Untuk subjek **English** (CEFR Year 1–6), gunakan Bahasa Inggeris yang jelas serta `nota_ilmu` dwibahasa ringkas (penerangan English + terjemahan BM pendek dalam kurungan). Wajib sertakan `nota_ilmu` bagi setiap soalan.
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
- **Tambah kategori/sub-kategori baharu atau ubah kod aplikasi** (`app/`, `build.gradle.kts`, dll.): Mencetuskan **Build Bank Soalan Release APK** (`build-apk.yml`) secara automatik.
- Untuk trigger manual dari GitHub CLI (jika perlu): `gh workflow run build-apk.yml`

---

## 3. Cara Menambah Sub-Kategori / Kategori Baharu
Jika pengguna meminta menambah sub-kategori baharu (bukan sekadar menambah soalan dalam fail sedia ada):
1. Cipta fail JSON baharu di **kedua-dua lokasi**: `bank_soalan/<kategori>/<sub_kategori>.json` **dan** `app/src/main/assets/bank_soalan/<kategori>/<sub_kategori>.json`.
2. Daftarkan `SubCategory` (atau `MainCategory`) baharu dalam `app/src/main/java/com/muz/banksoalan/model/CategoryModels.kt`.
3. Tambah senarai `AchievementDef` khas bagi sub-kategori tersebut dalam `app/src/main/java/com/muz/banksoalan/model/ProfileModels.kt`.
4. Dev Menu (`SettingsScreen.kt`) akan memaparkan sub-kategori baharu secara automatik daripada `CategoryCatalog`.

---

## 4. Skema JSON Wajib & Kod Awalan ID (`bank_soalan/<kategori>/<sub_kategori>.json`)

```json
{
  "kategori": "english",
  "sub_kategori": "grammar",
  "tajuk": "Grammar & Tenses",
  "soalan": [
    {
      "id": "ENG-001",
      "tahap": 1,
      "soalan": "Ali eats _______ apple every morning.",
      "pilihan": ["a", "an", "the", "are"],
      "jawapan_index": 1,
      "nota_ilmu": "Use 'an' before words starting with a vowel sound. (Guna 'an' sebelum bunyi vokal.)"
    }
  ]
}
```

Kod awalan ID standard:
- **Kategori Agama (`agama/`):**
  - `akidah.json` → `AKD-001`, ...
  - `ibadah.json` → `IBD-001`, ...
  - `sirah.json` → `SRH-001`, ...
  - `adab.json` → `ADB-001`, ...
  - `quran_jawi.json` → `QRJ-001`, ...
- **Kategori Sains (`sains/`):**
  - `hidupan.json` → `SHD-001`, ...
  - `manusia.json` → `SMN-001`, ...
  - `bahan.json` → `SBH-001`, ...
  - `angkasa.json` → `SAK-001`, ...
- **Kategori Matematik (`matematik/`):**
  - `operasi.json` → `MOP-001`, ...
  - `pecahan.json` → `MPC-001`, ...
  - `ukuran.json` → `MUK-001`, ...
  - `bentuk.json` → `MBT-001`, ...
- **Kategori Bahasa Melayu (`bm/`):**
  - `tatabahasa.json` → `BMT-001`, ...
  - `peribahasa.json` → `BMP-001`, ...
  - `kosa_kata.json` → `BMK-001`, ...
  - `ejaan.json` → `BME-001`, ...
- **Kategori English (`english/`):**
  - `grammar.json` → `ENG-001`, ...
  - `vocabulary.json` → `ENV-001`, ...
  - `idioms.json` → `ENI-001`, ...
  - `social.json` → `ENS-001`, ...

Syarat medan:
- `tahap`: `1` (Tahun 1–3) atau `2` (Tahun 4–6).
- `pilihan`: Tepat 3 atau 4 pilihan jawapan.
- `jawapan_index`: Indeks berasaskan 0 (`0` = A, `1` = B, `2` = C, `3` = D).

---

## 5. Peta Folder & Status Bank Soalan (Dikemas Kini Automatik oleh GitHub Actions)

<!-- AUTO_FOLDER_MAP_START -->
| Laluan Fail | Kategori | Sub-Kategori | Versi | Jumlah Soalan | ID Terakhir |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `bank_soalan/agama/adab.json` | agama | adab | v1 | 30 | `ADB-030` |
| `bank_soalan/agama/akidah.json` | agama | akidah | v2 | 30 | `AKD-030` |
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
| `bank_soalan/sains/angkasa.json` | sains | angkasa | v1 | 30 | `SAK-030` |
| `bank_soalan/sains/bahan.json` | sains | bahan | v1 | 30 | `SBH-030` |
| `bank_soalan/sains/hidupan.json` | sains | hidupan | v1 | 30 | `SHD-030` |
| `bank_soalan/sains/manusia.json` | sains | manusia | v1 | 30 | `SMN-030` |
<!-- AUTO_FOLDER_MAP_END -->
