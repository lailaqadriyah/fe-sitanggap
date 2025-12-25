package com.example.sitanggapp.screens.review

import android.Manifest
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.core.content.ContextCompat
import com.example.sitanggapp.notification.LocalNotification
import com.example.sitanggapp.ui.viewmodel.ReviewViewModel
import com.example.sitanggapp.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    navController: NavController,
    reviewId: Int? = null,
    viewModel: ReviewViewModel = viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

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
                scope.launch {
                    snackbarHostState.showSnackbar(
                        message = "Izin notifikasi ditolak",
                        withDismissAction = true
                    )
                }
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
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (granted) {
            LocalNotification.show(context = context, title = title, body = body)
        } else {
            pendingNotification = title to body
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val isEditMode = reviewId != null

    var facilityName by remember { mutableStateOf("") }
    var facilityAddress by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }

    val detailResult by viewModel.detail.observeAsState()
    val submitResult by viewModel.submitResult.observeAsState()

    val scrollState = rememberScrollState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, reviewId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && reviewId != null) {
                viewModel.getReview(reviewId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(detailResult) {
        val res = detailResult
        if (res != null) {
            res.onSuccess { data ->
                facilityName = data.facilityName ?: ""
                facilityAddress = data.facilityAddress ?: ""
                rating = data.rating ?: 0
                comment = data.comment ?: ""
            }
        }
    }

    LaunchedEffect(submitResult) {
        val res = submitResult
        if (res != null) {
            res.onSuccess {
                showLocalNotificationOrRequest(
                    title = if (reviewId != null) "Review diperbarui" else "Review terkirim",
                    body = if (reviewId != null)
                        "Review berhasil diperbarui"
                    else
                        "Review berhasil dikirim"
                )
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("refresh_reviews", true)
                navController.popBackStack()
            }
            res.onFailure { err ->
                snackbarHostState.showSnackbar(
                    message = err.message ?: "Gagal mengirim review",
                    withDismissAction = true
                )
            }
        }
    }

    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
        onResult = { bitmap ->
            if (bitmap != null) {
                capturedBitmap = bitmap
                selectedImageUri = null
            }
        }
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                selectedImageUri = uri
                capturedBitmap = null
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (reviewId != null) "Edit Review" else "Review") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Beri Penilaian",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = facilityName,
                onValueChange = { facilityName = it },
                label = { Text("Nama tempat") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = facilityAddress,
                onValueChange = { facilityAddress = it },
                label = { Text("Alamat") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row {
                for (i in 1..5) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Star $i",
                        tint = if (i <= rating) Color(0xFFFFC107) else Color.Gray,
                        modifier = Modifier
                            .size(40.dp)
                            .clickable { rating = i }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Komentar") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { cameraLauncher.launch(null) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ambil foto")
                }
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Pilih galeri")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val previewBitmap = remember(selectedImageUri) {
                val uri = selectedImageUri ?: return@remember null
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source = ImageDecoder.createSource(context.contentResolver, uri)
                        ImageDecoder.decodeBitmap(source)
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                    }
                } catch (_: Exception) {
                    null
                }
            }

            val bitmapToShow = capturedBitmap ?: previewBitmap
            if (bitmapToShow != null) {
                Image(
                    bitmap = bitmapToShow.asImageBitmap(),
                    contentDescription = "Preview foto",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    scope.launch {
                        if (facilityName.isBlank()) {
                            snackbarHostState.showSnackbar(
                                message = "Nama tempat wajib diisi",
                                withDismissAction = true
                            )
                            return@launch
                        }
                        if (rating !in 1..5) {
                            snackbarHostState.showSnackbar(
                                message = "Rating harus 1-5",
                                withDismissAction = true
                            )
                            return@launch
                        }

                        if (isEditMode) {
                            viewModel.updateReview(
                                id = reviewId!!,
                                facilityName = facilityName,
                                facilityAddress = facilityAddress.ifBlank { null },
                                rating = rating,
                                comment = comment.ifBlank { null }
                            )
                        } else {
                            viewModel.createReview(
                                facilityName = facilityName,
                                facilityAddress = facilityAddress.ifBlank { null },
                                rating = rating,
                                comment = comment.ifBlank { null }
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isEditMode) "Simpan Perubahan" else "Kirim Review")
            }
        }
    }
}
