package com.example.sitanggapp.screens.pengaduan

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.ImageLoader
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.example.sitanggapp.data.remote.retrofit.ApiConfig
import com.example.sitanggapp.ui.theme.SitanggappTheme
import com.example.sitanggapp.ui.viewmodel.PengaduanViewModel
import com.example.sitanggapp.ui.viewmodel.ViewModelFactory
import com.example.sitanggapp.util.UiFormatter
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPengaduanScreen(
    modifier: Modifier = Modifier,
    navController: NavController? = null,
    pengaduanId: String, // ID untuk mengambil data yang akan diedit
    existingData: Map<String, String>, // Data yang ada untuk diedit
    viewModelFactory: ViewModelFactory
) {
    var jenisMasalah by remember { mutableStateOf(UiFormatter.normalizeText(existingData["jenisMasalah"])) }
    var tanggal by remember { mutableStateOf(UiFormatter.normalizeText(existingData["tanggal"])) }
    var deskripsi by remember { mutableStateOf(UiFormatter.normalizeText(existingData["deskripsi"])) }
    var alamat by remember { mutableStateOf("") }
    var existingFotoModel by remember { mutableStateOf<Any?>(null) }

    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    var selectedBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var fotoPart by remember { mutableStateOf<MultipartBody.Part?>(null) }

    val cookieImageLoader = remember {
        ImageLoader.Builder(context)
            .okHttpClient { ApiConfig.getOkHttpClient() }
            .build()
    }

    fun showToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun showDatePicker() {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        DatePickerDialog(
            context,
            { _, y, m, d ->
                calendar.set(y, m, d)
                tanggal = SimpleDateFormat(
                    "dd MMMM yyyy",
                    Locale("id", "ID")
                ).format(calendar.time)
            },
            year,
            month,
            day
        ).show()
    }

    val viewModel: PengaduanViewModel = viewModel(factory = viewModelFactory)

    val listPengaduan by viewModel.listPengaduan.observeAsState(initial = emptyList())
    val updateResult by viewModel.updateResult.observeAsState()
    val pengaduanIdTrimmed = pengaduanId.trim()
    val idInt = pengaduanIdTrimmed.toIntOrNull()
    val currentItem by remember(idInt, listPengaduan) {
        derivedStateOf {
            if (idInt == null) null else listPengaduan.firstOrNull { it.idPengaduan == idInt }
        }
    }

    var handledUpdateResult by remember { mutableStateOf<Result<*>?>(null) }
    LaunchedEffect(updateResult) {
        val result = updateResult
        if (result != null && result != handledUpdateResult) {
            handledUpdateResult = result
            result
                .onSuccess {
                    showToast("Perubahan berhasil disimpan")
                    navController?.navigate("pengaduan") {
                        launchSingleTop = true
                        popUpTo("pengaduan") { inclusive = true }
                    }
                }
                .onFailure { e ->
                    showToast(e.message ?: "Gagal menyimpan perubahan")
                }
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

    LaunchedEffect(idInt) {
        if (idInt != null && listPengaduan.isEmpty()) {
            viewModel.getPengaduan()
        }
    }

    LaunchedEffect(currentItem) {
        val item = currentItem ?: return@LaunchedEffect
        if (jenisMasalah.isBlank() && !item.judul.isNullOrBlank()) jenisMasalah = UiFormatter.normalizeText(item.judul)
        if (deskripsi.isBlank() && !item.deskripsi.isNullOrBlank()) {
            val (descOnly, alamatOnly) = extractAlamatFromDeskripsi(item.deskripsi)
            deskripsi = descOnly
            if (alamat.isBlank() && alamatOnly.isNotBlank()) alamat = alamatOnly
        }
        if (tanggal.isBlank()) {
            val source = item.createdAt ?: item.updatedAt
            tanggal = UiFormatter.formatTanggalFromServer(source)
        }
        if (existingFotoModel == null && !item.foto.isNullOrBlank()) {
            existingFotoModel = buildFotoModel(item.foto)
            println("Foto pengaduan model: $existingFotoModel")
        }
    }

    fun bitmapToPart(bitmap: android.graphics.Bitmap): MultipartBody.Part {
        val baos = java.io.ByteArrayOutputStream()
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, baos)
        val bytes = baos.toByteArray()
        val requestBody = bytes.toRequestBody("image/jpeg".toMediaType())
        return MultipartBody.Part.createFormData("foto", "pengaduan.jpg", requestBody)
    }

    fun uriToPart(context: Context, uri: Uri): MultipartBody.Part? {
        val mimeType = context.contentResolver.getType(uri) ?: "image/*"
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val bytes = inputStream.use { it.readBytes() }
        val requestBody = bytes.toRequestBody(mimeType.toMediaType())
        return MultipartBody.Part.createFormData("foto", "pengaduan", requestBody)
    }

    val takePicturePreviewLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            if (bitmap != null) {
                selectedBitmap = bitmap
                selectedImageUri = null
                fotoPart = bitmapToPart(bitmap)
            }
        }
    )

    val pickFromGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                fotoPart = uriToPart(context, uri)
                selectedBitmap = null
                selectedImageUri = uri
            }
        }
    )

    val scrollState = rememberScrollState()
    val darkBlue = Color(0xFF003366)
    val orange = Color(0xFFFF9800)
    val borderColor = Color(0xFFE0E0E0)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Edit Pengaduan",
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

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .padding(bottom = 16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Jenis Masalah
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Jenis Masalah",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = jenisMasalah,
                    onValueChange = { jenisMasalah = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = borderColor,
                        focusedBorderColor = darkBlue
                    )
                )
            }

            // Hari/Tanggal
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Hari/Tanggal",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker() }
                ) {
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = false,
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledBorderColor = borderColor,
                            disabledTextColor = Color.Black,
                            disabledContainerColor = Color.White
                        )
                    )
                }
            }

            // Deskripsi
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Deskripsi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = borderColor,
                        focusedBorderColor = darkBlue
                    )
                )
            }

            // Upload Foto
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Upload Foto",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { takePicturePreviewLauncher.launch(null) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Text("Ambil Foto", fontSize = 14.sp)
                    }

                    OutlinedButton(
                        onClick = { pickFromGalleryLauncher.launch("image/*") },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Text("Pilih dari Galeri", fontSize = 14.sp)
                    }
                }

                if (selectedBitmap != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, borderColor),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6))
                    ) {
                        Image(
                            bitmap = selectedBitmap!!.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                if (selectedBitmap == null && selectedImageUri != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, borderColor),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6))
                    ) {
                        SubcomposeAsyncImage(
                            model = selectedImageUri,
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

                if (selectedBitmap == null && selectedImageUri == null && existingFotoModel != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, borderColor),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F6))
                    ) {
                        SubcomposeAsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(existingFotoModel)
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
            }

            // Lokasi
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Lokasi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = alamat,
                    onValueChange = { alamat = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    shape = RoundedCornerShape(8.dp),
                    placeholder = { Text("Tulis alamat lokasi kejadian") },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = borderColor,
                        focusedBorderColor = darkBlue
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tombol Kirim
            Button(
                onClick = {
                    if (jenisMasalah.isBlank()) {
                        showToast("Jenis masalah tidak boleh kosong")
                        return@Button
                    }
                    if (deskripsi.isBlank()) {
                        showToast("Deskripsi tidak boleh kosong")
                        return@Button
                    }

                    val deskripsiKirim = if (alamat.isBlank()) {
                        deskripsi
                    } else {
                        "$deskripsi\nAlamat: $alamat"
                    }
                    // Kirim data yang telah diperbarui ke API untuk disimpan
                    viewModel.updatePengaduan(
                        id = pengaduanIdTrimmed.toInt(),
                        judul = jenisMasalah,
                        deskripsi = deskripsiKirim,
                        latitude = null,
                        longitude = null,
                        foto = fotoPart
                    )
                    showToast("Menyimpan perubahan...")
                },
                colors = ButtonDefaults.buttonColors(containerColor = orange),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    "Simpan Perubahan",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun EditPengaduanScreenPreview() {
    SitanggappTheme {
        // Data dummy untuk simulasi tampilan edit
        val dummyData = mapOf(
            "jenisMasalah" to "Lampu Jalan Rusak",
            "tanggal" to "12 Oktober 2025",
            "deskripsi" to "Lampu di perempatan jalan mawar mati total, sangat gelap saat malam hari."
        )

        // Menggunakan LocalContext untuk mendapatkan instance factory
        // Catatan: Pada preview mode, fungsi ViewModel mungkin tidak berjalan sempurna
        // tanpa mocking repository, tapi ini cukup untuk melihat tampilan UI.
        val context = LocalContext.current

        EditPengaduanScreen(
            pengaduanId = "1", // ID Dummy
            existingData = dummyData,
            viewModelFactory = ViewModelFactory.getInstance(context)
        )
    }
}
