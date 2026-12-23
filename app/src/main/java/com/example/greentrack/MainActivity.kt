
package com.example.greentrack


import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.app.DatePickerDialog
import android.app.TimePickerDialog

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.greentrack.data.GreenTrackDao
import com.example.greentrack.data.GreenTrackDatabase
import com.example.greentrack.data.PlantEntity
import com.example.greentrack.data.MonitoringEntity
import com.example.greentrack.data.CareRecordEntity
import com.example.greentrack.data.ReminderEntity
import com.example.greentrack.ui.theme.PlantCareTheme

import kotlinx.coroutines.launch

import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar

private val Green = Color(0xFF347A45)
private val BackgroundGreen = Color(0xFFF4F8F1)
private val DarkGreen = Color(0xFF244D30)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = GreenTrackDatabase.getDatabase(applicationContext)
        val dao = database.greenTrackDao()

        setContent {
            PlantCareTheme {
                PlantCareApp(dao = dao)
            }
        }
    }
}


@Composable
fun PlantCareApp(dao: GreenTrackDao) {
    var selectedMenu by remember { mutableIntStateOf(0) }
    var showSplash by remember { mutableStateOf(true) }

    val plants by dao.getAllPlants().collectAsState(
        initial = emptyList<PlantEntity>()
    )

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        showSplash = false
    }

    if (showSplash) {
        PlantCareSplashScreen()
    } else {
        val menus = listOf(
            "Beranda",
            "Tanaman",
            "Pantau",
            "Foto",
            "Rawat",
            "Profil"
        )

        val icons = listOf("⌂", "🌱", "📊", "📷", "💧", "👤")

        Scaffold(
            containerColor = BackgroundGreen,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    menus.forEachIndexed { index, menu ->
                        NavigationBarItem(
                            selected = selectedMenu == index,
                            onClick = { selectedMenu = index },
                            icon = {
                                Text(icons[index], fontSize = 20.sp)
                            },
                            label = {
                                Text(menu, fontSize = 10.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Green,
                                selectedTextColor = Green,
                                indicatorColor = BackgroundGreen,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        ) { padding ->

            when (selectedMenu) {
                0 -> DashboardScreen(
                    plants = plants,
                    modifier = Modifier.padding(padding),
                    onAddPlant = {
                        selectedMenu = 1
                    }
                )

                1 -> PlantScreen(
                    plants = plants,
                    modifier = Modifier.padding(padding),
                    onSavePlant = { plant ->
                        scope.launch {
                            dao.insertPlant(plant)
                        }
                    },
                    onUpdatePlant = { plant ->
                        scope.launch {
                            dao.updatePlant(plant)
                        }
                    },
                    onDeletePlant = { plant ->
                        scope.launch {
                            dao.deletePlant(plant)
                        }
                    }
                )

                2 -> MonitoringScreen(
                    dao = dao,
                    plants = plants,
                    modifier = Modifier.padding(padding)
                )

                3 -> PhotoScreen(
                    plants = plants,
                    modifier = Modifier.padding(padding),
                    onSavePhoto = { plant, photoPath ->
                        scope.launch {
                            dao.updatePlant(
                                plant.copy(photoUri = photoPath)
                            )
                        }
                    }
                )

                4 -> CareScreen(
                    dao = dao,
                    plants = plants,
                    modifier = Modifier.padding(padding)
                )

                5 -> ProfileScreen(
                    dao = dao,
                    plants = plants,
                    modifier = Modifier.padding(padding)
                )

                else -> PlaceholderScreen(
                    menu = menus[selectedMenu],
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(
    plants: List<PlantEntity>,
    modifier: Modifier = Modifier,
    onAddPlant: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PlantCare",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )
                Text(
                    text = "Plant Monitoring",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(Color.White, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🌿", fontSize = 24.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Kartu sambutan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Green
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Halo, Pecinta Tanaman! 🌱",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Pantau kondisi tanamanmu dan jangan lupa berikan perawatan terbaik setiap hari.",
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Rawat tanaman, tumbuhkan kehidupan.",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Ringkasan
        Text(
            text = "Ringkasan Tanaman",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                title = "Total Tanaman",
                value = plants.size.toString(),
                emoji = "🪴",
                modifier = Modifier.weight(1f)
            )

            SummaryCard(
                title = "Jenis Tanaman",
                value = plants.map { it.category }
                    .distinct()
                    .size.toString(),
                emoji = "🌿",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Daftar tanaman
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tanaman Saya",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            TextButton(onClick = onAddPlant) {
                Text("Lihat Semua", color = Green)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (plants.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🪴", fontSize = 42.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Belum Ada Tanaman",
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Tambahkan tanaman pertamamu untuk mulai melakukan pemantauan.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            plants.take(3).forEach { plant ->
                PlantCard(plant = plant)
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (plants.size > 3) {
                TextButton(onClick = onAddPlant) {
                    Text("Lihat semua tanaman", color = Green)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tombol tambah tanaman
        Button(
            onClick = onAddPlant,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Text(
                text = "+ Tambah Tanaman",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}


@Composable
fun SummaryCard(
    title: String,
    value: String,
    emoji: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(emoji, fontSize = 25.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )
            Text(title, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun PlantCard(plant: PlantEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🪴", fontSize = 35.sp)
            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    plant.name,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen,
                    fontSize = 15.sp
                )
                Text(plant.category, color = Color.Gray, fontSize = 12.sp)
                Text(plant.location, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}


@Composable
fun PlantScreen(
    plants: List<PlantEntity>,
    modifier: Modifier = Modifier,
    onSavePlant: (PlantEntity) -> Unit,
    onUpdatePlant: (PlantEntity) -> Unit,
    onDeletePlant: (PlantEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedPlant by remember { mutableStateOf<PlantEntity?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var plantName by remember { mutableStateOf("") }
    var plantType by remember { mutableStateOf("") }
    var plantDate by remember { mutableStateOf("") }
    var plantLocation by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    // Data sementara untuk Edit
    var editName by remember { mutableStateOf("") }
    var editType by remember { mutableStateOf("") }
    var editDate by remember { mutableStateOf("") }
    var editLocation by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Tanaman Saya 🌱",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Kelola dan pantau semua tanaman di rumahmu.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Ringkasan tanaman
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Green
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Total Tanaman",
                        color = Color.White,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = plants.size.toString(),
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Tanaman terdaftar",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }

                Text(text = "🪴", fontSize = 48.sp)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Judul daftar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Daftar Tanaman",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Text(
                text = "${plants.size} tanaman",
                fontSize = 12.sp,
                color = Green
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Daftar tanaman
        if (plants.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(25.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🌱", fontSize = 48.sp)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Belum Ada Tanaman",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Tambahkan tanaman pertamamu untuk mulai melakukan monitoring.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            plants.forEach { plant ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(55.dp)
                                .background(
                                    BackgroundGreen,
                                    RoundedCornerShape(15.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🪴", fontSize = 30.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = plant.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreen
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = plant.category,
                                fontSize = 12.sp,
                                color = Green
                            )

                            Spacer(modifier = Modifier.height(7.dp))

                            Text(
                                text = "📅 ${plant.plantedDate}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )

                            Text(
                                text = "📍 ${plant.location}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            TextButton(
                                onClick = {
                                    selectedPlant = plant
                                    editName = plant.name
                                    editType = plant.category
                                    editDate = plant.plantedDate
                                    editLocation = plant.location
                                    showEditDialog = true
                                }
                            ) {
                                Text("Edit", color = Green)
                            }

                            TextButton(
                                onClick = {
                                    selectedPlant = plant
                                    showDeleteDialog = true
                                }
                            ) {
                                Text("Hapus", color = Color.Red)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tombol tambah
        Button(
            onClick = {
                plantName = ""
                plantType = ""
                plantDate = ""
                plantLocation = ""
                errorMessage = ""
                showDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Text(
                text = "+ Tambah Tanaman",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }

    // =====================================
    // DIALOG TAMBAH TANAMAN
    // =====================================
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
            },
            title = {
                Text(
                    text = "Tambah Tanaman 🌱",
                    color = DarkGreen,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = plantName,
                        onValueChange = { plantName = it },
                        label = { Text("Nama Tanaman") },
                        placeholder = { Text("Contoh: Cabai Rawit") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = plantType,
                        onValueChange = { plantType = it },
                        label = { Text("Jenis Tanaman") },
                        placeholder = { Text("Contoh: Sayuran") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = plantDate,
                        onValueChange = { plantDate = it },
                        label = { Text("Tanggal Tanam") },
                        placeholder = { Text("Contoh: 24-11-2026") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = plantLocation,
                        onValueChange = { plantLocation = it },
                        label = { Text("Lokasi Tanaman") },
                        placeholder = { Text("Contoh: Halaman depan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            plantName.isBlank() ||
                            plantType.isBlank() ||
                            plantDate.isBlank() ||
                            plantLocation.isBlank()
                        ) {
                            errorMessage =
                                "Semua kolom harus diisi terlebih dahulu."
                        } else {
                            onSavePlant(
                                PlantEntity(
                                    name = plantName.trim(),
                                    category = plantType.trim(),
                                    plantedDate = plantDate.trim(),
                                    location = plantLocation.trim()
                                )
                            )

                            plantName = ""
                            plantType = ""
                            plantDate = ""
                            plantLocation = ""
                            errorMessage = ""
                            showDialog = false
                        }
                    }
                ) {
                    Text("Simpan", color = Green)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // =====================================
    // DIALOG EDIT TANAMAN
    // =====================================
    if (showEditDialog && selectedPlant != null) {
        AlertDialog(
            onDismissRequest = {
                showEditDialog = false
                selectedPlant = null
            },
            title = {
                Text(
                    text = "Edit Tanaman 🌱",
                    color = DarkGreen,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nama Tanaman") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = editType,
                        onValueChange = { editType = it },
                        label = { Text("Jenis Tanaman") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = editDate,
                        onValueChange = { editDate = it },
                        label = { Text("Tanggal Tanam") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = editLocation,
                        onValueChange = { editLocation = it },
                        label = { Text("Lokasi Tanaman") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (
                            editName.isBlank() ||
                            editType.isBlank() ||
                            editDate.isBlank() ||
                            editLocation.isBlank()
                        ) {
                            // Tidak menyimpan jika ada kolom kosong.
                        } else {
                            selectedPlant?.let { plant ->
                                onUpdatePlant(
                                    plant.copy(
                                        name = editName.trim(),
                                        category = editType.trim(),
                                        plantedDate = editDate.trim(),
                                        location = editLocation.trim()
                                    )
                                )
                            }

                            showEditDialog = false
                            selectedPlant = null
                        }
                    }
                ) {
                    Text("Simpan Perubahan", color = Green)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEditDialog = false
                        selectedPlant = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }

    // =====================================
    // DIALOG HAPUS TANAMAN
    // =====================================
    if (showDeleteDialog && selectedPlant != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedPlant = null
            },
            title = {
                Text(
                    text = "Hapus Tanaman?",
                    color = DarkGreen,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Apakah kamu yakin ingin menghapus tanaman ${selectedPlant?.name}? Data monitoring dan perawatan terkait juga akan terhapus."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedPlant?.let { plant ->
                            onDeletePlant(plant)
                        }

                        showDeleteDialog = false
                        selectedPlant = null
                    }
                ) {
                    Text("Ya, Hapus", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedPlant = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


@Composable
fun PlaceholderScreen(
    menu: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGreen)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            menu,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            "Halaman $menu akan kita buat pada tahap berikutnya.",
            color = Color.Gray
        )
    }
}


@Composable
fun MonitoringScreen(
    dao: GreenTrackDao,
    plants: List<PlantEntity>,
    modifier: Modifier = Modifier
) {
    val monitoring by dao.getAllMonitoring()
        .collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()

    var selectedPlantId by remember { mutableStateOf(0) }
    var plantMenuOpen by remember { mutableStateOf(false) }

    var heightText by remember { mutableStateOf("") }
    var leafCondition by remember { mutableStateOf("") }
    var generalCondition by remember { mutableStateOf("") }
    var leafMenuOpen by remember { mutableStateOf(false) }
    var generalMenuOpen by remember { mutableStateOf(false) }

    var notes by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(plants) {
        if (selectedPlantId == 0 && plants.isNotEmpty()) {
            selectedPlantId = plants.first().id
        }
    }

    val selectedPlant = plants.firstOrNull {
        it.id == selectedPlantId
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // HEADER
        Text(
            text = "Monitoring Tanaman 🌱",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Pantau perkembangan dan kondisi tanamanmu.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        // RINGKASAN
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Green
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        "Total Pemantauan",
                        color = Color.White,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        monitoring.size.toString(),
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Catatan perkembangan tersimpan",
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }

                Text("📊", fontSize = 45.sp)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // FORM PEMANTAUAN
        Text(
            "Catat Kondisi Tanaman",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "Pilih Tanaman",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedPlant?.name
                            ?: if (plants.isEmpty()) "Belum ada tanaman"
                            else "Pilih tanaman",
                        onValueChange = {},
                        readOnly = true,
                        textStyle = LocalTextStyle.current.copy(
                            color = DarkGreen,
                            fontSize = 16.sp
                        ),
                        enabled = plants.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            Text("▼")
                        },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                if (plants.isNotEmpty()) {
                                    plantMenuOpen = true
                                }
                            }
                    )

                    DropdownMenu(
                        expanded = plantMenuOpen,
                        onDismissRequest = {
                            plantMenuOpen = false
                        }
                    ) {
                        plants.forEach { plant ->
                            DropdownMenuItem(
                                text = {
                                    Text(plant.name)
                                },
                                onClick = {
                                    selectedPlantId = plant.id
                                    plantMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    "Tinggi Tanaman (cm)",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = heightText,
                    onValueChange = {
                        heightText = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Contoh: 15.5",
                        color = Color.DarkGray
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // KONDISI DAUN
                Text(
                    "Kondisi Daun",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = leafCondition,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Pilih kondisi daun",
                                color = Color.DarkGray
                            ) },
                        trailingIcon = { Text("▼") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                leafMenuOpen = true
                            }
                    )

                    DropdownMenu(
                        expanded = leafMenuOpen,
                        onDismissRequest = { leafMenuOpen = false }
                    ) {
                        listOf(
                            "Sehat dan segar",
                            "Menguning",
                            "Layu",
                            "Kering",
                            "Bercak atau bintik"
                        ).forEach { condition ->
                            DropdownMenuItem(
                                text = { Text(condition) },
                                onClick = {
                                    leafCondition = condition
                                    leafMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

// KONDISI UMUM TANAMAN
                Text(
                    "Kondisi Umum Tanaman",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(6.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = generalCondition,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                "Pilih kondisi tanaman",
                                color = Color.DarkGray
                            ) },
                        trailingIcon = { Text("▼") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                generalMenuOpen = true
                            }
                    )

                    DropdownMenu(
                        expanded = generalMenuOpen,
                        onDismissRequest = { generalMenuOpen = false }
                    ) {
                        listOf(
                            "Baik",
                            "Kurang sehat",
                            "Sakit"
                        ).forEach { condition ->
                            DropdownMenuItem(
                                text = { Text(condition) },
                                onClick = {
                                    generalCondition = condition
                                    generalMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    "Catatan Tambahan",
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = {
                        notes = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Tulis perkembangan tanaman...",
                            color = Color.DarkGray
                        )
                    },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        errorMessage,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val height = heightText
                            .replace(",", ".")
                            .toDoubleOrNull()

                        when {
                            plants.isEmpty() -> {
                                errorMessage =
                                    "Tambahkan tanaman terlebih dahulu."
                            }

                            selectedPlant == null -> {
                                errorMessage =
                                    "Pilih tanaman terlebih dahulu."
                            }

                            height == null || height <= 0 -> {
                                errorMessage =
                                    "Masukkan tinggi tanaman yang valid."
                            }

                            leafCondition.isBlank() ||
                                    generalCondition.isBlank() -> {
                                errorMessage =
                                    "Lengkapi kondisi daun dan tanaman."
                            }

                            else -> {
                                errorMessage = ""

                                scope.launch {
                                    dao.insertMonitoring(
                                        MonitoringEntity(
                                            plantId = selectedPlantId,
                                            heightCm = height,
                                            leafCondition = leafCondition,
                                            generalCondition = generalCondition,
                                            notes = notes
                                        )
                                    )

                                    heightText = ""
                                    leafCondition = ""
                                    generalCondition = ""
                                    notes = ""
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green
                    )
                ) {
                    Text(
                        "Simpan Pemantauan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // SARAN PERAWATAN
        if (leafCondition.isNotBlank() || generalCondition.isNotBlank()) {

            val suggestion = getCareSuggestion(
                leafCondition = leafCondition,
                generalCondition = generalCondition
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Saran Perawatan 🌱",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = suggestion,
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Saran berdasarkan catatan kondisi, bukan hasil diagnosis AI.",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // RIWAYAT PEMANTAUAN
        Text(
            "Riwayat Pemantauan",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (monitoring.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📋", fontSize = 38.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        "Belum Ada Riwayat",
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        "Catatan pemantauan tanaman akan muncul di sini.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            monitoring
                .sortedByDescending { it.recordedAt }
                .forEach { record ->

                    val plantName = plants.firstOrNull {
                        it.id == record.plantId
                    }?.name ?: "Tanaman"

                    val dateText = SimpleDateFormat(
                        "dd MMM yyyy, HH:mm",
                        Locale("id", "ID")
                    ).format(Date(record.recordedAt))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                plantName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreen
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = dateText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.DarkGray
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Divider(
                                color = BackgroundGreen
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "📏 Tinggi: ${record.heightCm} cm",
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                "🍃 Kondisi daun: ${record.leafCondition}",
                                fontSize = 13.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                "🌱 Kondisi umum: ${record.generalCondition}",
                                fontSize = 13.sp
                            )

                            if (record.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    "Catatan: ${record.notes}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            Divider(color = BackgroundGreen)

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Saran Perawatan 🌱",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreen
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = getCareSuggestion(
                                    leafCondition = record.leafCondition,
                                    generalCondition = record.generalCondition
                                ),
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

fun getCareSuggestion(
    leafCondition: String,
    generalCondition: String
): String {

    val condition = (
            leafCondition + " " + generalCondition
            ).lowercase()

    return when {
        "kuning" in condition ||
                "menguning" in condition -> {
            "Daun terlihat menguning. Periksa kelembapan tanah, " +
                    "pola penyiraman, dan kondisi nutrisi tanaman."
        }

        "layu" in condition -> {
            "Tanaman terlihat layu. Periksa kelembapan tanah " +
                    "dan pastikan tanaman mendapatkan air yang cukup."
        }

        "bercak" in condition ||
                "bintik" in condition -> {
            "Ditemukan indikasi bercak pada daun. Periksa " +
                    "bagian daun dan pisahkan daun yang rusak jika diperlukan."
        }

        "kering" in condition -> {
            "Daun terlihat kering. Periksa penyiraman " +
                    "dan paparan sinar matahari."
        }

        "sakit" in condition -> {
            "Tanaman tercatat dalam kondisi sakit. Periksa " +
                    "bagian tanaman yang bermasalah dan lakukan pemantauan " +
                    "lebih lanjut. Jika perlu, konsultasikan kepada ahli tanaman."
        }

        "kurang sehat" in condition -> {
            "Tanaman menunjukkan kondisi kurang sehat. Periksa " +
                    "air, cahaya matahari, kondisi tanah, dan perubahan pada daun."
        }

        "segar" in condition ||
                "baik" in condition ||
                "normal" in condition -> {
            "Kondisi tanaman terlihat baik berdasarkan catatan. " +
                    "Pertahankan pola perawatan secara rutin."
        }

        else -> {
            "Belum ada saran khusus. Lengkapi catatan kondisi " +
                    "tanaman untuk mendapatkan rekomendasi."
        }
    }
}

@Composable
fun PhotoScreen(
    plants: List<PlantEntity>,
    modifier: Modifier = Modifier,
    onSavePhoto: (PlantEntity, String) -> Unit
) {
    val context = LocalContext.current

    var selectedPlant by remember {
        mutableStateOf<PlantEntity?>(null)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var photoStatus by remember {
        mutableStateOf("Belum ada foto yang diambil")
    }

    // Memperbarui pilihan tanaman
    LaunchedEffect(plants) {
        selectedPlant = plants.firstOrNull {
            it.id == selectedPlant?.id
        } ?: selectedPlant ?: plants.firstOrNull()
    }

    // Mengambil seluruh file foto berdasarkan ID tanaman
    val photoHistory = remember(
        selectedPlant?.id,
        photoStatus
    ) {
        selectedPlant?.let { plant ->
            context.filesDir.listFiles()
                ?.filter { file ->
                    file.name.startsWith("plant_${plant.id}_") &&
                            file.extension == "jpg"
                }
                ?.sortedByDescending { it.lastModified() }
                ?: emptyList()
        } ?: emptyList()
    }

    // Kamera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->

        if (bitmap != null && selectedPlant != null) {
            try {
                val plant = selectedPlant!!

                val photoFile = File(
                    context.filesDir,
                    "plant_${plant.id}_${System.currentTimeMillis()}.jpg"
                )

                FileOutputStream(photoFile).use { output ->
                    bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        90,
                        output
                    )
                }

                onSavePhoto(
                    plant,
                    photoFile.absolutePath
                )

                photoStatus = "Foto berhasil disimpan!"

                Toast.makeText(
                    context,
                    "Foto berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                photoStatus = "Gagal menyimpan foto"
            }
        }
    }

    // Izin kamera
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            if (granted) {
                cameraLauncher.launch(null)
            } else {
                photoStatus = "Izin kamera belum diberikan"
            }
        }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // HEADER
        Text(
            text = "Foto Tanaman 📷",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Text(
            text = "Dokumentasikan perkembangan tanaman dari waktu ke waktu.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        // KARTU PILIH TANAMAN
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "Pilih Tanaman",
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box {
                    OutlinedButton(
                        onClick = {
                            expanded = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = plants.isNotEmpty()
                    ) {
                        Text(
                            selectedPlant?.name
                                ?: "Belum ada tanaman"
                        )
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        }
                    ) {
                        plants.forEach { plant ->
                            DropdownMenuItem(
                                text = {
                                    Text(plant.name)
                                },
                                onClick = {
                                    selectedPlant = plant
                                    expanded = false
                                    photoStatus =
                                        "Tanaman dipilih: ${plant.name}"
                                }
                            )
                        }
                    }
                }
            }
        }

        // AREA KAMERA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(
                            Color(0xFFE2EBDD),
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📷\nAmbil foto tanamanmu",
                        color = DarkGreen,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (
                            context.checkSelfPermission(
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            cameraLauncher.launch(null)
                        } else {
                            permissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }
                    },
                    enabled = selectedPlant != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Green
                    )
                ) {
                    Text(
                        "📷 Ambil Foto Tanaman",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = photoStatus,
                    color = DarkGreen,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )

                if (plants.isEmpty()) {
                    Text(
                        "Tambahkan tanaman terlebih dahulu.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // RIWAYAT FOTO
        Text(
            text = "Riwayat Foto",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Text(
            text = selectedPlant?.name
                ?: "Pilih tanaman untuk melihat dokumentasi.",
            fontSize = 12.sp,
            color = Color.Gray
        )

        if (photoHistory.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🌱", fontSize = 40.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        "Belum Ada Riwayat Foto",
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen
                    )

                    Text(
                        "Foto yang kamu ambil akan muncul di sini.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        } else {
            photoHistory.forEachIndexed { index, file ->

                val bitmap = remember(file.absolutePath) {
                    BitmapFactory.decodeFile(file.absolutePath)
                }

                if (bitmap != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Foto tanaman ${index + 1}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Dokumentasi ${photoHistory.size - index}",
                                fontWeight = FontWeight.Bold,
                                color = DarkGreen
                            )

                            Text(
                                text = "Foto tanaman ${selectedPlant?.name}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}


@Composable
fun CareScreen(
    dao: GreenTrackDao,
    plants: List<PlantEntity>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
    }

    val reminders by dao.getAllReminders()
        .collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Jadwal Perawatan",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Text(
            text = "Atur jadwal perawatan tanamanmu",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Text("+ Tambah Jadwal")
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (reminders.isEmpty()) {
            Text(
                text = "Belum ada jadwal perawatan.",
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 20.dp)
            )
        } else {
            reminders.forEach { reminder ->
                val plant = plants.find {
                    it.id == reminder.plantId
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = reminder.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = DarkGreen
                        )

                        Text(
                            text = "Tanaman: ${plant?.name ?: "Tidak ditemukan"}"
                        )

                        Text(
                            text = reminder.description
                        )

                        Text(
                            text = "Tanggal: ${
                                SimpleDateFormat(
                                    "dd MMM yyyy, HH:mm",
                                    Locale("id", "ID")
                                ).format(Date(reminder.scheduledAt))
                            }",
                            color = Green
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        dao.insertCareRecord(
                                            CareRecordEntity(
                                                plantId = reminder.plantId,
                                                careType = reminder.title,
                                                description = reminder.description,
                                                recordedAt = System.currentTimeMillis()
                                            )
                                        )

                                        dao.deleteReminder(reminder)
                                    }
                                }
                            ) {
                                Text("Tandai Selesai")
                            }

                            TextButton(
                                onClick = {
                                    scope.launch {
                                        dao.deleteReminder(reminder)
                                    }
                                }
                            ) {
                                Text("Hapus")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddReminderDialog(
            plants = plants,
            onDismiss = { showDialog = false },
            onSave = { reminder ->

                // Simpan pengingat ke database
                scope.launch {
                    dao.insertReminder(reminder)
                }

                // Jadwalkan notifikasi HP
                schedulePlantReminder(
                    context = context,
                    title = reminder.title,
                    description = reminder.description,
                    scheduledAt = reminder.scheduledAt
                )

                showDialog = false
            }
        )
    }
}

@Composable
fun AddReminderDialog(
    plants: List<PlantEntity>,
    onDismiss: () -> Unit,
    onSave: (ReminderEntity) -> Unit
) {
    val context = LocalContext.current

    var selectedPlant by remember {
        mutableStateOf<PlantEntity?>(null)
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    var scheduledAt by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    val dateFormat = remember {
        SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
    }

    val timeFormat = remember {
        SimpleDateFormat("HH:mm", Locale("id", "ID"))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Tambah Jadwal Perawatan")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(
                    rememberScrollState()
                )
            ) {
                Text("Pilih Tanaman")

                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            selectedPlant?.name ?: "Pilih tanaman"
                        )
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        plants.forEach { plant ->
                            DropdownMenuItem(
                                text = { Text(plant.name) },
                                onClick = {
                                    selectedPlant = plant
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Jenis perawatan") },
                    placeholder = {
                        Text("Contoh: Menyiram tanaman")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Keterangan") },
                    placeholder = {
                        Text("Contoh: Siram secukupnya")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tanggal Perawatan",
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedButton(
                    onClick = {
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = scheduledAt
                        }

                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val updatedCalendar =
                                    Calendar.getInstance().apply {
                                        timeInMillis = scheduledAt
                                        set(
                                            year,
                                            month,
                                            day
                                        )
                                    }

                                scheduledAt =
                                    updatedCalendar.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        dateFormat.format(Date(scheduledAt))
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Waktu Perawatan",
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedButton(
                    onClick = {
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = scheduledAt
                        }

                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                val updatedCalendar =
                                    Calendar.getInstance().apply {
                                        timeInMillis = scheduledAt
                                        set(Calendar.HOUR_OF_DAY, hour)
                                        set(Calendar.MINUTE, minute)
                                        set(Calendar.SECOND, 0)
                                    }

                                scheduledAt =
                                    updatedCalendar.timeInMillis
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        timeFormat.format(Date(scheduledAt))
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val plant = selectedPlant

                    when {
                        plant == null -> {
                            Toast.makeText(
                                context,
                                "Pilih tanaman terlebih dahulu",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        title.isBlank() -> {
                            Toast.makeText(
                                context,
                                "Jenis perawatan harus diisi",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        scheduledAt <= System.currentTimeMillis() -> {
                            Toast.makeText(
                                context,
                                "Pilih waktu yang masih akan datang",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        else -> {
                            onSave(
                                ReminderEntity(
                                    plantId = plant.id,
                                    title = title,
                                    description = description,
                                    scheduledAt = scheduledAt
                                )
                            )
                        }
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
@Composable
fun ProfileScreen(
    dao: GreenTrackDao,
    plants: List<PlantEntity>,
    modifier: Modifier = Modifier
) {
    val monitoring by dao.getAllMonitoring()
        .collectAsState(initial = emptyList())

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Text(
            text = "Profil",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Green
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🌱",
                    fontSize = 48.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Pengguna PlantCare",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Pemantauan dan Perawatan Tanaman",
                    fontSize = 12.sp,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Ringkasan Aktivitas",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("🌿", fontSize = 25.sp)

                    Text(
                        plants.size.toString(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Green
                    )

                    Text(
                        "Total Tanaman",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("📊", fontSize = 25.sp)

                    Text(
                        monitoring.size.toString(),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Green
                    )

                    Text(
                        "Pemantauan",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Tentang Aplikasi",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreen
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "PlantCare",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreen
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "PlantCare merupakan aplikasi Android " +
                            "untuk membantu pengguna mengelola data tanaman, " +
                            "memantau kondisi dan perkembangan tanaman, " +
                            "mendokumentasikan foto, serta mengatur jadwal perawatan.",
                    fontSize = 13.sp,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(12.dp))

                Divider(color = BackgroundGreen)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Versi Aplikasi: 1.0",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}


@Composable
fun PlantCareSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🌿",
                fontSize = 76.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "PlantCare",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Plant Monitoring & Care",
                fontSize = 14.sp,
                color = Green
            )

            Spacer(modifier = Modifier.height(35.dp))

            CircularProgressIndicator(
                color = Green,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Menyiapkan aplikasi...",
                fontSize = 12.sp,
                color = DarkGreen
            )
        }
    }
}
