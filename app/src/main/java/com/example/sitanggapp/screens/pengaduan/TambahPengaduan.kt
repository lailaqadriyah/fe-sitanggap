package com.example.sitanggapp.screens.pengaduan

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sitanggapp.ui.viewmodel.PengaduanViewModel
import com.example.sitanggapp.ui.viewmodel.ViewModelFactory
import com.example.sitanggapp.notification.LocalNotification
import coil.compose.AsyncImage
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePengaduanScreen(
    modifier: Modifier = Modifier,
    navController: NavController?,
    pengaduanId: Int,
    viewModelFactory: ViewModelFactory
) {
    val existingData = if (pengaduanId != 0) {
        mapOf(
            "jenisMasalah" to "Lampu Jalan Mati",
            "tanggal" to "27 Oktober 2025",
            "deskripsi" to "Lampu jalan di depan kampus padam sejak 3 hari lalu"
        )
    } else null
    var jenisMasalah by remember { mutableStateOf(existingData?.get("jenisMasalah") ?: "") }
    var tanggal by remember { mutableStateOf(existingData?.get("tanggal") ?: "") }
    var deskripsi by remember { mutableStateOf(existingData?.get("deskripsi") ?: "") }
    var alamat by remember { mutableStateOf("") }

    val context = androidx.compose.ui.platform.LocalContext.current

    var pendingNotification by remember { mutableStateOf<Pair<String, String>?>(null) }
    val requestNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                pendingNotification?.let { (title, body) ->
                    LocalNotification.show(context = context, title = title, body = body)
                }
                pendingNotification = null
            } else {
                pendingNotification = null
                Toast.makeText(context, "Izin notifikasi ditolak", Toast.LENGTH_SHORT).show()
            }
        }
    )

    fun showLocalNotificationOrRequest(title: String, body: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            LocalNotification.show(context = context, title = title, body = body)
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            LocalNotification.show(context = context, title = title, body = body)
        } else {
            pendingNotification = title to body
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val calendar = remember { Calendar.getInstance() }
    var selectedBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var fotoPart by remember { mutableStateOf<MultipartBody.Part?>(null) }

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
        val extension = when (mimeType.lowercase()) {
            "image/jpeg", "image/jpg" -> ".jpg"
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            else -> ""
        }
        return MultipartBody.Part.createFormData("foto", "pengaduan$extension", requestBody)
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

    val viewModel: PengaduanViewModel = viewModel(factory = viewModelFactory)
    val uploadResult by viewModel.uploadResult.observeAsState()

    val scrollState = rememberScrollState()
    val callback: () -> Unit = {
        navController?.navigate("pengaduan") {
            popUpTo("pengaduan") { inclusive = true }
        }
    }

    var handledUploadResult by remember { mutableStateOf<Result<*>?>(null) }
    LaunchedEffect(uploadResult) {
        val result = uploadResult
        if (result != null && result != handledUploadResult) {
            handledUploadResult = result
            result
                .onSuccess {
                    showLocalNotificationOrRequest(
                        title = "SITanggap",
                        body = "Terima Kasih sudah ikut menjaga fasilitas kota lewat SITanggap"
                    )
                    navController?.navigate("pengaduan") {
                        launchSingleTop = true
                        popUpTo("pengaduan") { inclusive = false }
                    }
                }
                .onFailure { e ->
                    showToast(e.message ?: "Gagal mengirim pengaduan")
                }
        }
    }
    val darkBlue = Color(0xFF003366)
    val orange = Color(0xFFFF9800)
    val borderColor = Color(0xFFE0E0E0)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (pengaduanId != 0) "Edit Pengaduan" else "Aspirasi dan Pengaduan",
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
                    Image(
                        bitmap = selectedBitmap!!.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }

                if (selectedBitmap == null && selectedImageUri != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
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
                    viewModel.uploadPengaduan(
                        judul = jenisMasalah,
                        deskripsi = deskripsiKirim,
                        latitude = null,
                        longitude = null,
                        foto = fotoPart,
                        navController = null
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = orange),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    "Kirim Laporan",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

}
