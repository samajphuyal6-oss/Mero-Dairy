package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.window.Dialog
import com.example.data.Farmer
import com.example.data.MilkRecord
import com.example.data.Payment
import com.example.utils.NepaliDateUtils
import com.example.viewmodel.DairyViewModel
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerManagementScreen(
    viewModel: DairyViewModel,
    onNavigateBack: () -> Unit
) {
    val farmers by viewModel.allFarmers.collectAsState()
    val milkRecords by viewModel.allMilkRecords.collectAsState()
    val payments by viewModel.allPayments.collectAsState()
    val owner by viewModel.ownerProfile.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showAddFarmerDialog by remember { mutableStateOf(false) }
    var selectedFarmerForLedger by remember { mutableStateOf<Farmer?>(null) }
    var showPayDialog by remember { mutableStateOf<Farmer?>(null) }

    val filteredFarmers = farmers.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
                it.farmerNo.toString().contains(searchQuery) ||
                it.phone.contains(searchQuery)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("किसान विवरण र खाता (Farmers Ledger)", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary, letterSpacing = (-0.5).sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddFarmerDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_farmer_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Farmer")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            // Search Input Box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("किसानको नाम वा नम्बर खोज्नुहोस् (Search Farmer)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .testTag("search_farmer_input"),
                singleLine = true
            )

            if (filteredFarmers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "No Farmers",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "कुनै पनि किसान फेला परेन।",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredFarmers) { farmer ->
                        val isExpanded = selectedFarmerForLedger?.id == farmer.id
                        val stats = viewModel.getFarmerStatistics(farmer.id, milkRecords, payments)
                        
                        FarmerCard(
                            farmer = farmer,
                            stats = stats,
                            isExpanded = isExpanded,
                            onClick = {
                                selectedFarmerForLedger = if (isExpanded) null else farmer
                            },
                            onPayClick = {
                                showPayDialog = farmer
                            },
                            onDeleteClick = {
                                viewModel.deleteFarmer(farmer)
                                if (isExpanded) selectedFarmerForLedger = null
                            },
                            farmerRecords = milkRecords.filter { it.farmerId == farmer.id },
                            farmerPayments = payments.filter { it.farmerId == farmer.id }
                        )
                    }
                }
            }
        }

        // Dialog for Adding Farmer
        if (showAddFarmerDialog) {
            AddFarmerDialog(
                onDismiss = { showAddFarmerDialog = false },
                onAdd = { fNo, name, phone, rateType, flatPrice ->
                    viewModel.addFarmer(
                        farmerNo = fNo,
                        name = name,
                        phone = phone,
                        customRateType = rateType,
                        customFlatRate = flatPrice,
                        onSuccess = { showAddFarmerDialog = false },
                        onError = {}
                    )
                }
            )
        }

        // Dialog for Making Payment
        showPayDialog?.let { farmer ->
            MakePaymentDialog(
                farmer = farmer,
                onDismiss = { showPayDialog = null },
                onPay = { amt, remarks ->
                    val today = NepaliDateUtils.getNepaliDate()
                    viewModel.addPayment(
                        farmerId = farmer.id,
                        dateBs = today,
                        amount = amt,
                        remarks = remarks,
                        onSuccess = { showPayDialog = null }
                    )
                }
            )
        }
    }
}

@Composable
fun FarmerCard(
    farmer: Farmer,
    stats: com.example.viewmodel.FarmerStats,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onPayClick: () -> Unit,
    onDeleteClick: () -> Unit,
    farmerRecords: List<MilkRecord>,
    farmerPayments: List<Payment>
) {
    val currencyFormat = remember { DecimalFormat("रू #,##0.00") }
    val literFormat = remember { DecimalFormat("#,##0.0 लिटर") }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Farmer ID & Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "नम्बर ${farmer.farmerNo}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = farmer.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (farmer.phone.isNotEmpty()) {
                            Text(
                                text = "फोन: ${farmer.phone}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
                
                Text(
                    text = if (isExpanded) "▲" else "▼",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Outstanding Summary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "कूल दूध (Total Liters)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Text(
                        text = literFormat.format(stats.totalLiters),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column {
                    Text(
                        text = "कूल बुक्तानी (Total Paid)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Text(
                        text = currencyFormat.format(stats.totalPaid),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "बाँकी तिर्नुपर्ने (Due)",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    Text(
                        text = currencyFormat.format(stats.dueAmount),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (stats.dueAmount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            // Expanded view containing full history ledger
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "खाताको सेटिङ (Account Details):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "हिसाब मोडल (Rate Scheme): ${if (farmer.customRateType == "FLAT") "निश्चित दर (Flat Rate) @ रू ${farmer.customFlatRate}" else "स्वचालित (Fat% & SNF%)"}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons (Pay out / Delete farmer)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPayClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Pay", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("भुक्तानी गर्नुहोस्", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = onDeleteClick,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("हटाउनुहोस्", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Ledger ledger history: records list
                    Text(
                        text = "नवीनतम डेलिभरी रेकردहरू (Recent Deliveries):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    if (farmerRecords.isEmpty()) {
                        Text(
                            text = "- कुनै दूध बुझाएको रेकर्ड छैन।",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    } else {
                        farmerRecords.take(5).forEach { rec ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${rec.dateBs} (${if (rec.shift == "Morning") "बिहान" else "बेलुका"})",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "${rec.liters}L @ रू ${rec.ratePerLiter} = रू ${rec.totalAmount}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Ledger ledger history: payments list
                    Text(
                        text = "नवीनतम भुक्तानी विवरण (Recent Cash Paid):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    if (farmerPayments.isEmpty()) {
                        Text(
                            text = "- हालसम्म कुनै भुक्तानी गरिएको छैन।",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    } else {
                        farmerPayments.take(3).forEach { p ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = p.dateBs,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "रू ${p.amountPaid} (${p.remarks.ifEmpty { "नगद भुक्तानी" }})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddFarmerDialog(
    onDismiss: () -> Unit,
    onAdd: (Int, String, String, String, Double) -> Unit
) {
    var farmerNo by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var rateType by remember { mutableStateOf("AUTO") } // "AUTO" for Fat/SNF, "FLAT" for override
    var flatPrice by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "नयाँ किसान थप्नुहोस् (Add Farmer)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = farmerNo,
                    onValueChange = { 
                        if (it.all { char -> char.isDigit() }) farmerNo = it
                    },
                    label = { Text("किसान नम्बर (Farmer ID / Code)*") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("dialog_farmer_no_input")
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("किसानको पूरा नाम (Farmer Full Name)*") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("dialog_farmer_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("मोबाइल नम्बर (Phone Number)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                )

                // Selection for calculations type: AUTO vs FLAT
                Text(
                    text = "हिसाब गणना विधी (Pricing Model):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Start)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = rateType == "AUTO",
                        onClick = { rateType = "AUTO" },
                        label = { Text("स्वचालन (Fat & SNF)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = rateType == "FLAT",
                        onClick = { rateType = "FLAT" },
                        label = { Text("निश्चित दर (Flat Rate)", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (rateType == "FLAT") {
                    OutlinedTextField(
                        value = flatPrice,
                        onValueChange = { 
                            if (it.isEmpty() || it.toDoubleOrNull() != null) flatPrice = it
                        },
                        label = { Text("निश्चित दर प्रति लिटर (Flat Rate / Liter)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    )
                }

                if (errorMsg.isNotEmpty()) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 10.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("रद्द गर्नुहोस्")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val fNoInt = farmerNo.toIntOrNull()
                            val flatVal = flatPrice.toDoubleOrNull() ?: 0.0
                            if (fNoInt == null || name.isBlank()) {
                                errorMsg = "कृपया आवश्यक क्षेत्रहरू (नम्बर र नाम) सहि भर्नुहोस्।"
                            } else if (rateType == "FLAT" && flatVal <= 0.0) {
                                errorMsg = "कृपया सहि दर उल्लेख गर्नुहोस्।"
                            } else {
                                onAdd(fNoInt, name, phone, rateType, flatVal)
                            }
                        },
                        modifier = Modifier.testTag("dialog_farmer_submit")
                    ) {
                        Text("सुरक्षित गर्नुहोस्")
                    }
                }
            }
        }
    }
}

@Composable
fun MakePaymentDialog(
    farmer: Farmer,
    onDismiss: () -> Unit,
    onPay: (Double, String) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "किसान भुक्तानी प्रविष्टि",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "Cash Payment to: ${farmer.name}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { 
                        if (it.isEmpty() || it.toDoubleOrNull() != null) amountText = it
                    },
                    label = { Text("भुक्तानी रकम (Amount to Pay रू)*") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .testTag("dialog_pay_amount_input")
                )

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("विवरण / कैफियत (Remarks / Note)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                )

                if (errorMsg.isNotEmpty()) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("रद्द गर्नुहोस्")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull()
                            if (amt == null || amt <= 0.0) {
                                errorMsg = "कृपया सहि भुक्तानी रकम हाल्नुहोस्।"
                            } else {
                                onPay(amt, remarks)
                            }
                        },
                        modifier = Modifier.testTag("dialog_pay_submit")
                    ) {
                        Text("भुक्तानी चुक्ता गर्नुहोस्")
                    }
                }
            }
        }
    }
}
