package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OwnerProfile
import com.example.utils.BiometricHelper
import com.example.viewmodel.DairyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: DairyViewModel,
    onNavigateBack: () -> Unit
) {
    val owner by viewModel.ownerProfile.collectAsState()
    val isDark by viewModel.isDarkTheme.collectAsState()
    val isNepali by viewModel.isNepali.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Coefficients & profile update states
    var dairyNameText by remember { mutableStateOf("") }
    var fatFactorText by remember { mutableStateOf("") }
    var snfFactorText by remember { mutableStateOf("") }
    var defaultFlatRateText by remember { mutableStateOf("") }
    var actionMessage by remember { mutableStateOf("") }

    // Helper translation utility
    fun text(nep: String, eng: String): String {
        return if (isNepali) nep else eng
    }

    // Synchronize inputs when owner entity loaded
    LaunchedEffect(owner) {
        owner?.let {
            dairyNameText = it.dairyName
            fatFactorText = it.fatFactor.toString()
            snfFactorText = it.snfFactor.toString()
            defaultFlatRateText = it.defaultFlatRate.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = text("कारोबार र सुरक्षा सेटिङ (Settings)", "App Settings & Security"),
                        fontWeight = FontWeight.ExtraBold, 
                        fontSize = 20.sp, 
                        color = MaterialTheme.colorScheme.primary, 
                        letterSpacing = (-0.5).sp
                    ) 
                },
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
                .padding(16.dp)
        ) {
            // Success update indicator banner
            if (actionMessage.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = actionMessage,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Section 0: Dairy Identity Configuration (डेरी नाम राख्ने ठाउँ)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = text("डेरी पहिचान सेटिङ (Dairy Identity)", "Dairy Profile Identity"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = text("आफ्नो डेरीको नाम यहाँ सम्पादन गर्नुहोस्। यो नाम मुख्य ड्यासबोर्डमा देखिनेछ।", "Customize the name of your dairy farm below. This title will be shown on the home dashboard."),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = dairyNameText,
                        onValueChange = { dairyNameText = it },
                        label = { Text(text("डेरीको नाम (Dairy Name)*", "Enter Dairy Name*")) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("settings_dairy_name")
                    )

                    Button(
                        onClick = {
                            val currentOwner = owner
                            if (currentOwner != null) {
                                if (dairyNameText.isBlank()) {
                                    actionMessage = text("कृपया डेरीको नाम खाली नछोड्नुहोस्!", "Dairy name cannot be empty!")
                                } else {
                                    val updated = currentOwner.copy(dairyName = dairyNameText.trim())
                                    viewModel.updateOwnerProfile(updated)
                                    actionMessage = text("डेरीको नाम सफलतापूर्वक अपडेट भयो!", "Dairy identity updated successfully!")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_dairy_name_settings")
                    ) {
                        Text(text("पहिचान सुरक्षित गर्नुस्", "Save Dairy Name"))
                    }
                }
            }

            // Section 1: Rate Calculation Coefficients (दूधको हिसाब गणना सुत्र)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = text("दूधको दर मापन सेटिङ (Calculation Settings)", "Milk Rate Calculation Settings"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Text(
                        text = text(
                            "नेपालका दुग्ध सहकारीहरूले फ्याट तथा एसएनएफको प्रतिशतलाई निश्चित दर गुणाङ्कले गुणन गरेर मूल्य निर्धारण गर्दछन्। सुत्र: दर = (Fat * गुणाङ्क) + (SNF * गुणाङ्क)",
                            "Standard linear compound rating system in Nepal determines milk rates based on fat and solid-not-fat. Formula: Rate = (Fat * Factor) + (SNF * Factor)"
                        ),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = fatFactorText,
                        onValueChange = { fatFactorText = it },
                        label = { Text(text("फ्याट रेट गुणाङ्क (Fat Factor)*", "Fat Coefficient Rating*")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("settings_fat_factor")
                    )

                    OutlinedTextField(
                        value = snfFactorText,
                        onValueChange = { snfFactorText = it },
                        label = { Text(text("एस.एन.एफ गुणाङ्क (SNF Factor)*", "SNF Coefficient Rating*")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("settings_snf_factor")
                    )

                    OutlinedTextField(
                        value = defaultFlatRateText,
                        onValueChange = { defaultFlatRateText = it },
                        label = { Text(text("साधारण मूल्य प्रति लिटर (Fallback Flat Rate)*", "Fallback Price/Liter*")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .testTag("settings_flat_rate")
                    )

                    Button(
                        onClick = {
                            val fatF = fatFactorText.toDoubleOrNull() ?: 7.0
                            val snfF = snfFactorText.toDoubleOrNull() ?: 3.5
                            val flatR = defaultFlatRateText.toDoubleOrNull() ?: 45.0
                            val currentOwner = owner
                            if (currentOwner != null) {
                                val updated = currentOwner.copy(
                                    fatFactor = fatF,
                                    snfFactor = snfF,
                                    defaultFlatRate = flatR
                                )
                                viewModel.updateOwnerProfile(updated)
                                actionMessage = text("मूल्य गणना दर गुणाङ्क सफलतापुर्वक अपडेट भयो!", "Pricing configurations successfully updated!")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("save_coefficient_settings")
                    ) {
                        Text(text("दर गुणाङ्क सुरक्षित गर्नुहोस्", "Save Pricing Factors"))
                    }
                }
            }

            // Section 2: Personalization & Themes (पर्सनलाइजेसन सेटिङ: Dark Mode & Languages)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = text("भाषा र डिजाइन (Language & Theme Styles)", "App Styles & Personalization"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Language Toggle Selection Row (English or Nepali)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Settings, contentDescription = "Language", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text("भाषा (Choose Language)", "Application Language"), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(text("यहाँबाट भाषा परिवर्तन गर्नुहोस", "Toggle english or nepali language"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        
                        // Interactive Toggle Button Chips
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = !isNepali,
                                onClick = { viewModel.setNepaliLanguage(false) },
                                label = { Text("English", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                            FilterChip(
                                selected = isNepali,
                                onClick = { viewModel.setNepaliLanguage(true) },
                                label = { Text("नेपाली", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(vertical = 8.dp))

                    // Dark Mode Toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Refresh, contentDescription = "Dark Theme", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text("डार्क मोड (Dark Theme)", "Dark Display Theme"), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(text("प्रयोगकर्ता अनुकूल अँध्यारो स्क्रिन", "Use low lighting dark workspace"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = isDark,
                            onCheckedChange = { viewModel.toggleTheme() },
                            modifier = Modifier.testTag("settings_dark_switch")
                        )
                    }
                }
            }

            // Section 3: App Security & Fingerprints Lock (सुरक्षा र बायोमेट्रिक्स)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = text("सुरक्षा सेटिङ (Security Locks)", "App Access Security"),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val isBiometricAvailable = BiometricHelper.isBiometricAvailable(context)

                    if (!isBiometricAvailable) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Alert",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = text("यो डिभाइसमा औंठाछाप सुरक्षा उपलब्ध छैन।", "Biometric fingerprint sensors undetected on this hardware."),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = "Fingerprint Option", tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text("औंठाछाप प्रमाणीकरण (Unlock with Fingerprint)", "Biometric Security Unlock"), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(text("एप खोल्न बायोमेट्रिक लक सक्रिय पार्नुहोस्", "Enable fingerprint authorization to skip security PIN"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = owner?.isBiometricEnabled ?: false,
                                onCheckedChange = { checked ->
                                    val currentOwner = owner
                                    if (currentOwner != null) {
                                        val updated = currentOwner.copy(isBiometricEnabled = checked)
                                        viewModel.updateOwnerProfile(updated)
                                        actionMessage = if (checked) {
                                            text("औंठाछाप सुरक्षा सुचारु भयो!", "Fingerprint security successfully enabled!")
                                        } else {
                                            text("औंठाछाप सुरक्षा निष्क्रिय पारियो!", "Biometric protection deactivated.")
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("settings_biometric_switch")
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Core Account: ${owner?.username} via Cocobit Platform v1.2",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Light
                    )
                }
            }

            // Section 4: About Developer Info Card (मकवानपुर गढी ६, मकवानपुर, नेपाल)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Developer",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = text("एप प्रवर्द्धक र विकासकर्ता", "Developer Information"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Samaj Phuyal (समाज फुयाँल)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Address",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = text("ठेगाना: मकवानपुर गढी ६, मकवानपुर, नेपाल", "Address: Makwanpur Gadhi 6, Makwanpur, Nepal"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                    }

                    Row(
                        modifier = Modifier.padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Contact",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Email: samajphuyal6@gmail.com",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = text("मेरो डेरी - सफा, विश्वसनीय र गतिशिल हिसाब किताब।", "Mero Dairy - Clean, secure and automated dairy calculations."),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
