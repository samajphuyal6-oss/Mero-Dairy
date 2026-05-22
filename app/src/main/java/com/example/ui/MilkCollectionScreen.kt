package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Farmer
import com.example.utils.NepaliDateUtils
import com.example.viewmodel.DairyViewModel
import java.text.DecimalFormat
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkCollectionScreen(
    viewModel: DairyViewModel,
    onNavigateBack: () -> Unit
) {
    val owner by viewModel.ownerProfile.collectAsState()
    val farmers by viewModel.allFarmers.collectAsState()

    val scrollState = rememberScrollState()
    val currencyFormat = remember { DecimalFormat("रू #,##0.00") }

    // Form states
    var farmerNoText by remember { mutableStateOf("") }
    var selectedFarmer by remember { mutableStateOf<Farmer?>(null) }
    var inputLiters by remember { mutableStateOf("") }
    var inputFat by remember { mutableStateOf("") }
    var inputSnf by remember { mutableStateOf("") }
    var selectedShift by remember { mutableStateOf("Morning") }
    
    // Default to correct shift based on current time
    LaunchedEffect(Unit) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        selectedShift = if (hour < 13) "Morning" else "Evening"
    }

    val todayBs = remember { NepaliDateUtils.getNepaliDate() }
    val formattedTodayBs = remember { NepaliDateUtils.formatNepaliDateString(todayBs, useNepaliFont = true) }

    // Look up farmer instantly as text changes
    LaunchedEffect(farmerNoText) {
        val fNo = farmerNoText.toIntOrNull()
        if (fNo != null) {
            selectedFarmer = farmers.find { it.farmerNo == fNo }
        } else {
            selectedFarmer = null
        }
    }

    // Mathematical Rates Calculations
    val fatValue = inputFat.toDoubleOrNull() ?: 0.0
    val snfValue = inputSnf.toDoubleOrNull() ?: 0.0
    val litersValue = inputLiters.toDoubleOrNull() ?: 0.0

    val calculatedRate = remember(selectedFarmer, fatValue, snfValue, owner) {
        val farmer = selectedFarmer
        if (farmer != null) {
            viewModel.calculateRate(farmer, fatValue, snfValue, owner)
        } else {
            0.0
        }
    }

    val calculatedTotal = litersValue * calculatedRate

    var saveSuccessMessage by remember { mutableStateOf("") }
    var saveErrorMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("दूध संकलन प्रविष्टि (Milk Entry)", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary, letterSpacing = (-0.5).sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Display alert banner when saved successfully
            if (saveSuccessMessage.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(saveSuccessMessage, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (saveErrorMessage.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(saveErrorMessage, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Central collection card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "दूग्ध संकलन फारम (Milk Collection Form)",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // 1. Enter Farmer Number / ID
                    OutlinedTextField(
                        value = farmerNoText,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() }) {
                                farmerNoText = it
                                saveSuccessMessage = ""
                                saveErrorMessage = ""
                            }
                        },
                        label = { Text("किसान नम्बर हाल्नुहोस् (Kisan Code)*") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Kisan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("collection_farmer_no_input"),
                        singleLine = true
                    )

                    // Verifying displaying farmer name instantly
                    selectedFarmer?.let { f ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                .padding(12.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${f.name} (फोन: ${f.phone.ifEmpty { "उल्लेख नभएको" }})",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    } ?: run {
                        if (farmerNoText.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                                    .padding(12.dp)
                                    .padding(bottom = 12.dp)
                            ) {
                                Text(
                                    text = "यस नम्बरको किसान फेला परेन! (Kisan Not Found)",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    // 2. Select Date & Shift
                    Text(
                        text = "नेपाली मिति: $formattedTodayBs",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Shift Filter Chip selection
                    Text(
                        text = "दूग्ध संकलन शिफ्ट (Collection Shift):",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedShift == "Morning",
                            onClick = { selectedShift = "Morning" },
                            label = { Text("बिहान (Morning - AM)", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).testTag("shift_morning")
                        )
                        FilterChip(
                            selected = selectedShift == "Evening",
                            onClick = { selectedShift = "Evening" },
                            label = { Text("बेलुका (Evening - PM)", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f).testTag("shift_evening")
                        )
                    }

                    // 3. Liters Quantity input
                    OutlinedTextField(
                        value = inputLiters,
                        onValueChange = { 
                            if (it.isEmpty() || it.toDoubleOrNull() != null) inputLiters = it
                        },
                        label = { Text("दूधको परिमाण लिटरमा (Quantity in Liters)*") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("collection_liters_input"),
                        singleLine = true
                    )

                    // 4. Input Fat and SNF (Disable custom entry fields if farmer is set to flat rate calculation scheme!)
                    val isFlatRate = selectedFarmer?.customRateType == "FLAT"

                    if (!isFlatRate) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = inputFat,
                                onValueChange = { 
                                    if (it.isEmpty() || it.toDoubleOrNull() != null) inputFat = it
                                },
                                label = { Text("फ्याट वसा (Fat %)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp)
                                    .testTag("collection_fat_input"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = inputSnf,
                                onValueChange = { 
                                    if (it.isEmpty() || it.toDoubleOrNull() != null) inputSnf = it
                                },
                                label = { Text("एस.एन.एफ. (SNF %)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 12.dp)
                                    .testTag("collection_snf_input"),
                                singleLine = true
                            )
                        }
                    } else {
                        // Display Flat rate information instead
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "निश्चित दर लागू (Flat Rate System Active):",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "यो किसानको खाता फ्याट/एसएनएफ बिना रू ${selectedFarmer?.customFlatRate}/लिटर फिक्स रेटमा जोडिएको छ।",
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Calculation dynamic preview panel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("दर प्रति लिटर (Rate/L):", fontSize = 13.sp)
                                Text(
                                    text = currencyFormat.format(calculatedRate),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("जम्मा रकम (Total Amount):", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = currencyFormat.format(calculatedTotal),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Button Click Save Account Record
                    Button(
                        onClick = {
                            val f = selectedFarmer
                            if (f == null) {
                                saveErrorMessage = "कृपया पहिले सूचीकृत किसान पहिचान गर्नुहोस्।"
                            } else if (litersValue <= 0.0) {
                                saveErrorMessage = "कृपया १ लिटर वा बढी दूध प्रविष्ट गर्नुहोस्।"
                            } else {
                                val currentAd = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                                viewModel.addMilkRecord(
                                    farmerId = f.id,
                                    farmerNo = f.farmerNo,
                                    dateBs = todayBs,
                                    dateAd = currentAd,
                                    shift = selectedShift,
                                    liters = litersValue,
                                    fat = fatValue,
                                    snf = snfValue,
                                    ratePerLiter = calculatedRate,
                                    totalAmount = calculatedTotal,
                                    onSuccess = {
                                        saveSuccessMessage = "किसान न. ${f.farmerNo} (${f.name}) को दूध विवरण सुरक्षित भयो!"
                                        saveErrorMessage = ""
                                        // Reset inputs for rapid sequential additions
                                        farmerNoText = ""
                                        selectedFarmer = null
                                        inputLiters = ""
                                        inputFat = ""
                                        inputSnf = ""
                                    }
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_milk_record"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = "संकलन विवरण थप्नुहोस् (Submit Record)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
