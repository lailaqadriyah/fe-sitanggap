package com.example.sitanggapp.screens.pengaduan

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.sitanggapp.data.remote.retrofit.ApiConfig
import com.example.sitanggapp.ui.viewmodel.PengaduanViewModel
import com.example.sitanggapp.ui.viewmodel.ViewModelFactory
import com.example.sitanggapp.util.UiFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPengaduanScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    pengaduanId: String,
    viewModelFactory: ViewModelFactory
) {
    val context = LocalContext.current
    val viewModel: PengaduanViewModel = viewModel(factory = viewModelFactory)

    val idInt = pengaduanId.trim().toIntOrNull()
    val listPengaduan by viewModel.listPengaduan.observeAsState(initial = emptyList())

    val currentItem by remember(idInt, listPengaduan) {
        derivedStateOf {
            if (idInt == null) null else listPengaduan.firstOrNull { it.idPengaduan == idInt }
        }
    }

    LaunchedEffect(idInt) {
        if (idInt != null && listPengaduan.isEmpty()) {
            viewModel.getPengaduan()
        }
    }

    fun buildFotoModel(foto: String?): Any? {
        val raw = foto?.trim().orEmpty()
        if (raw.isBlank()) return null
        val baseHost = "https://z0v580wf-3000.asse.devtunnels.ms"
        if (raw.startsWith("http://", ignoreCase = true) || raw.startsWith("https://", ignoreCase = true)) {
            val lowered = raw.lowercase()
            if (lowered.contains("localhost:3000") || lowered.contains("127.0.0.1:3000")) {
                return try {
                    val uri = Uri.parse(raw)
                    val path = uri.encodedPath?.trimStart('/') ?: ""
                    baseHost.trimEnd('/') + "/" + path
                } catch (_: Exception) {
                    baseHost.trimEnd('/') + "/" + raw.substringAfter("/uploads/", "uploads/").trimStart('/')
                }
            }
            return raw
        }
        val normalized = if (!raw.contains("/") && !raw.contains("\\")) {
            "uploads/$raw"
        } else {
            raw.replace('\\', '/')
        }
        return ApiConfig.run {
            baseHost.trimEnd('/') + "/" + normalized.trimStart('/')
        }
    }

    val cookieImageLoader = remember {
        ImageLoader.Builder(context)
            .okHttpClient { ApiConfig.getOkHttpClient() }
            .build()
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Detail Pengaduan",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        fun extractAlamatFromDeskripsi(text: String?): Pair<String, String> {
            val raw = UiFormatter.normalizeText(text)
            if (raw.isBlank()) return "" to ""
            val marker = "Alamat:"
            val idx = raw.indexOf(marker)
            if (idx < 0) return raw.trim() to ""
            val before = raw.substring(0, idx).trimEnd()
            val after = raw.substring(idx + marker.length).trim()
            return before.trim() to after
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .padding(bottom = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val item = currentItem
            if (item == null) {
                Text("Memuat...", color = Color.Gray)
                return@Column
            }

            Text(
                text = UiFormatter.normalizeText(item.judul).ifBlank { "Tanpa Judul" },
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF003366)
            )

            val tanggal = UiFormatter.formatTanggalFromServer(item.createdAt ?: item.updatedAt)
            val (descOnly, alamatOnly) = extractAlamatFromDeskripsi(item.deskripsi)
            val deskripsi = descOnly.ifBlank { "Tidak ada deskripsi" }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F7F7))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Tanggal", fontSize = 12.sp, color = Color.Gray)
                    Text(text = tanggal, fontSize = 14.sp, color = Color.Black)
                    if (alamatOnly.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Alamat", fontSize = 12.sp, color = Color.Gray)
                        Text(text = alamatOnly, fontSize = 14.sp, color = Color.Black)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F7F7))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Deskripsi", fontSize = 12.sp, color = Color.Gray)
                    Text(text = deskripsi, fontSize = 14.sp, color = Color.Black)
                }
            }

            val fotoModel = buildFotoModel(item.foto)
            if (fotoModel != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6))
                ) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(fotoModel)
                            .crossfade(true)
                            .build(),
                        imageLoader = cookieImageLoader,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        when (painter.state) {
                            is coil.compose.AsyncImagePainter.State.Loading -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = Color(0xFFFF9800))
                                }
                            }
                            is coil.compose.AsyncImagePainter.State.Error -> {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.BrokenImage,
                                        contentDescription = null,
                                        tint = Color.Gray
                                    )
                                }
                            }
                            else -> {
                                SubcomposeAsyncImageContent(modifier = Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
