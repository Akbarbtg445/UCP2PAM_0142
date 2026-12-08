package com.example.ucppam2.ui.screen

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucppam2.ui.viewmodel.HewanDetailState
import com.example.ucppam2.ui.viewmodel.HewanViewModel
import com.example.ucppam2.ui.viewmodel.OperationState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.material3.TopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    hewanId: Int?,
    hewanViewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != null
    val detailState by hewanViewModel.detailState.collectAsState()
    val operationState by hewanViewModel.operationState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var isInitialized by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val dateInteractionSource = remember { MutableInteractionSource() }

    LaunchedEffect(dateInteractionSource) {
        dateInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                showDatePicker = true
            }
        }
    }

    LaunchedEffect(hewanId) {
        if (hewanId != null) {
            hewanViewModel.loadHewanById(hewanId)
        } else {
            hewanViewModel.resetDetailState()
        }
    }

    LaunchedEffect(detailState) {
        if (isEditMode && !isInitialized && detailState is HewanDetailState.Success) {
            val data = (detailState as HewanDetailState.Success).hewan
            nama = data.nama
            jenis = data.jenis
            tanggalLahir = data.tanggalLahir ?: ""
            harga = data.harga.toString()
            status = data.status
            isInitialized = true
        }
    }

    LaunchedEffect(operationState) {
        when (val state = operationState) {
            is OperationState.Success -> {
                hewanViewModel.resetOperationState()
                onNavigateBack()
            }
            is OperationState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                hewanViewModel.resetOperationState()
            }
            else -> Unit
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalLahir = formatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Data Ternak" else "Tambah Data Ternak",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (isEditMode && detailState is HewanDetailState.Loading && !isInitialized) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Hewan *") },
                    placeholder = { Text("Contoh: Sapi Limosin 01") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis Hewan *") },
                    placeholder = { Text("Contoh: Sapi / Kambing / Ayam") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Lahir (Opsional)") },
                    placeholder = { Text("Pilih tanggal lahir") },
                    trailingIcon = {
                        Row {
                            if (tanggalLahir.isNotEmpty()) {
                                IconButton(onClick = { tanggalLahir = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Hapus tanggal")
                                }
                            }
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                            }
                        }
                    },
                    interactionSource = dateInteractionSource,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = harga,
                    onValueChange = { input -> harga = input.filter { it.isDigit() } },
                    label = { Text("Harga (Rp) *") },
                    placeholder = { Text("Contoh: 18500000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Status Ketersediaan",
                    style = MaterialTheme.typography.labelLarge
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(
                        selected = status == "tersedia",
                        onClick = { status = "tersedia" },
                        label = { Text("Tersedia") }
                    )
                    FilterChip(
                        selected = status == "terjual",
                        onClick = { status = "terjual" },
                        label = { Text("Terjual") }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (isEditMode && hewanId != null) {
                            hewanViewModel.updateHewan(hewanId, nama, jenis, tanggalLahir, harga, status)
                        } else {
                            hewanViewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
                        }
                    },
                    enabled = operationState !is OperationState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (operationState is OperationState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(if (isEditMode) "Simpan Perubahan" else "Simpan Data Ternak")
                    }
                }
            }
        }
    }
}