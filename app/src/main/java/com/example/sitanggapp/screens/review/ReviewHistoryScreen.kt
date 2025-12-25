package com.example.sitanggapp.screens.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sitanggapp.data.remote.response.ReviewResponse
import com.example.sitanggapp.ui.viewmodel.ReviewViewModel
import com.example.sitanggapp.ui.viewmodel.ViewModelFactory

@Composable
fun ReviewHistoryScreen(
    navController: NavController,
    viewModel: ReviewViewModel = viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {
    var idToDelete by remember { mutableStateOf<Int?>(null) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val refreshLiveData = backStackEntry?.savedStateHandle?.getLiveData<Boolean>("refresh_reviews")
    val refreshFlag = refreshLiveData?.observeAsState(initial = false)?.value ?: false

    LaunchedEffect(Unit) {
        viewModel.getMyReviews()
    }

    LaunchedEffect(refreshFlag) {
        if (refreshFlag) {
            viewModel.getMyReviews()
            backStackEntry?.savedStateHandle?.set("refresh_reviews", false)
        }
    }

    val listReview by viewModel.listReview.observeAsState(initial = emptyList())
    val isLoading by viewModel.isLoading.observeAsState(initial = false)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("review_form") {
                        launchSingleTop = true
                    }
                },
                containerColor = Color(0xFFFF9800),
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Review")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            Column {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "History Review",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFFF9800))
                    }
                } else if (listReview.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Belum ada review", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(listReview, key = { it.id ?: -1 }) { review ->
                            ReviewHistoryItem(
                                review = review,
                                onEditClick = {
                                    val id = review.id ?: return@ReviewHistoryItem
                                    navController.navigate("review_form/$id")
                                },
                                onDeleteClick = {
                                    val id = review.id ?: return@ReviewHistoryItem
                                    idToDelete = id
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (idToDelete != null) {
        AlertHapusReview(
            onCancel = { idToDelete = null },
            onConfirm = {
                idToDelete?.let { id ->
                    viewModel.deleteReview(
                        id = id,
                        onSuccess = { viewModel.getMyReviews() },
                        onError = { }
                    )
                }
                idToDelete = null
            }
        )
    }
}

@Composable
private fun ReviewHistoryItem(
    review: ReviewResponse,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val darkBlue = Color(0xFF003366)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = review.facilityName?.ifBlank { "Tanpa Nama Tempat" } ?: "Tanpa Nama Tempat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = darkBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = review.facilityAddress?.ifBlank { "-" } ?: "-",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Rating: ${(review.rating ?: 0)}/5",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                val comment = review.comment
                if (!comment.isNullOrBlank()) {
                    Text(
                        text = comment,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Row {
                IconButton(onClick = onEditClick) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Review",
                        tint = Color.Gray
                    )
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Review",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertHapusReview(
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x80000000)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = "Kamu yakin ingin menghapus?",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Text(
                text = "Data yang dihapus tidak dapat dikembalikan.",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Ya, Hapus", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
                OutlinedButton(
                    onClick = onCancel,
                    border = BorderStroke(1.dp, Color(0xFFFF9800)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Batal", fontSize = 16.sp, color = Color(0xFFFF9800))
                }
            }
        }
    }
}
