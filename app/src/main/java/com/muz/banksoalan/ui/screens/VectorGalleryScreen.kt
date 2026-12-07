package com.muz.banksoalan.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muz.banksoalan.ui.components.QuestionVectorArt
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VectorGalleryScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    
    val allVectors = listOf(
        "rbt_mudah_terbakar", "rbt_beracun", "rbt_voltan_tinggi", "rbt_pemadam_api",
        "rbt_jahitan_jelujur", "rbt_jahitan_kia", "rbt_jahitan_insang_pari",
        "rbt_carta_terminal", "rbt_carta_proses", "rbt_carta_pilihan",
        "rbt_litar_sel_kering", "rbt_litar_suis", "rbt_litar_led", "rbt_litar_perintang",
        "sej_jalur_gemilang", "sej_bunga_raya", "sej_keris", "sej_a_famosa",
        "sej_batu_bersurat", "sej_alat_batu", "sej_kapal_layar", "sej_tengkolok_diraja",
        "pjpk_piramid_makanan", "pjpk_pinggan_sihat", "pjpk_lintasan_belang",
        "pjpk_dilarang_berenang", "pjpk_peti_cemas", "pjpk_larangan_merokok",
        "psv_roda_warna", "psv_garisan_beralun", "psv_garisan_zig_zag", "psv_anyaman_kelarai",
        "psv_not_semibrif", "psv_not_minim", "psv_not_krocet", "psv_not_kuaver",
        "am_bendera_sabah", "am_bendera_sarawak", "am_menara_petronas", "am_bunga_rafflesia",
        "am_pola_bentuk", "am_pola_putaran", "am_pola_bilangan", "am_pola_warna",
        "sains_sistem_suria", "sains_bentuk_muka_bumi", "sains_jenis_tanah",
        "sains_kitaran_air", "sains_arah_bayang", "sains_siang_malam", "sains_fasa_bulan",
        "sains_gerhana_bulan", "sains_gerhana_matahari", "sains_buruj_biduk",
        "sains_buruj_pari", "sains_buruj_belantik"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Galeri Vektor (Dev Mode)") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(allVectors) { imageKey ->
                VectorCard(imageKey = imageKey, context = context)
            }
        }
    }
}

@Composable
fun VectorCard(imageKey: String, context: Context) {
    val resId = QuestionVectorArt.resolve(imageKey)
    
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.5f)
                    .background(Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                if (resId != null) {
                    Image(
                        painter = painterResource(id = resId),
                        contentDescription = imageKey,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text("Imej Tidak Dijumpai", color = Color.Red, fontSize = 12.sp)
                }
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = imageKey,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            if (resId != null) {
                                copyXmlToClipboard(context, imageKey, resId)
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Salin XML",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    IconButton(
                        onClick = {
                            if (resId != null) {
                                downloadXmlFile(context, imageKey, resId)
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Muat Turun XML",
                            tint = Color(0xFF0288D1),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun copyXmlToClipboard(context: Context, key: String, resId: Int) {
    try {
        val inputStream = context.resources.openRawResource(resId)
        val reader = BufferedReader(InputStreamReader(inputStream))
        val xmlContent = reader.use { it.readText() }
        
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Vector XML: $key", xmlContent)
        clipboard.setPrimaryClip(clip)
        
        Toast.makeText(context, "Kod XML '$key' disalin ke Clipboard!", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal membaca fail XML: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

private fun downloadXmlFile(context: Context, key: String, resId: Int) {
    try {
        val inputStream = context.resources.openRawResource(resId)
        val reader = BufferedReader(InputStreamReader(inputStream))
        val xmlContent = reader.use { it.readText() }
        
        val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
        val file = java.io.File(downloadsDir, "$key.xml")
        file.writeText(xmlContent)
        
        Toast.makeText(context, "Fail $key.xml disimpan di folder Download!", Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Gagal menyimpan fail: ${e.message}", Toast.LENGTH_LONG).show()
    }
}
