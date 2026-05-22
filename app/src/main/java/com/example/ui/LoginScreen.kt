package com.example.ui

import androidx.biometric.BiometricPrompt
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.utils.BiometricHelper
import com.example.viewmodel.DairyViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: DairyViewModel,
    onLoginSuccess: () -> Unit
) {
    val owner by viewModel.ownerProfile.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    var enteredPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    
    // Tracks if we are showing backup PIN keypad fallback
    var showPinFallback by remember { mutableStateOf(false) }

    val isBiometricAvailable = remember(context) { BiometricHelper.isBiometricAvailable(context) }
    val isBiometricActive = remember(owner, isBiometricAvailable) {
        owner?.isBiometricEnabled == true && isBiometricAvailable
    }

    // Function to trigger Biometric scanner
    val triggerBiometric = {
        val activity = context as? FragmentActivity
        if (activity != null && isBiometricAvailable) {
            BiometricHelper.launchBiometricPrompt(
                activity = activity,
                onSuccess = {
                    onLoginSuccess()
                },
                onError = { reason ->
                    errorMsg = reason
                }
            )
        }
    }

    // Auto trigger biometrics if enabled when owner profile loads
    LaunchedEffect(owner) {
        val currentOwner = owner
        if (currentOwner != null && currentOwner.isBiometricEnabled && isBiometricAvailable) {
            triggerBiometric()
        }
    }

    Scaffold { innerPadding ->
        if (isBiometricActive && !showPinFallback) {
            // Dedicated Biometric-only Lock Screen (मेरो डेरी - बायोमेट्रिक लगइन)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(32.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Info
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = owner?.dairyName ?: "मेरो डेरी (Mero Dairy)",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "सुरक्षित डिजिटल दूग्ध खाता प्रणाली",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }

                // Centered Interactive Fingerprint/Face illustration
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Scanning Indicator/Ring
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable { triggerBiometric() },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Scan icon",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = "बायोमेट्रिक लक सक्रिय छ (Biometric Locked)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "एप खोल्नको लागि आफ्नो औंठाछाप (Fingerprint) वा फेस लक प्रयोग गर्नुहोस्।",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    if (errorMsg.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Interactive Scanning Action & Pin Falback trigger
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { triggerBiometric() },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text(
                            text = "स्क्यान गर्नुहोस् (Scan now)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Graceful back-up PIN access option
                    Text(
                        text = "सुरक्षा पिनकोड हाल्नुहोस् (Enter backup PIN)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier
                            .clickable { 
                                errorMsg = ""
                                showPinFallback = true 
                            }
                            .padding(8.dp)
                    )
                }
            }
        } else {
            // Normal PIN entry keypad lockscreen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = owner?.dairyName ?: "मेरो डेरी (Mero Dairy)",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "दूग्ध खाता व्यवस्थापन प्रणाली",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Central Area: Pin display & visual indicator
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "सुरक्षा पिन हाल्नुहोस् (Enter PIN)",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dots displaying progress
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx < enteredPin.length) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                    )
                            )
                        }
                    }

                    if (errorMsg.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorMsg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Keyboard and Biometric Trigger
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Pin Keypad grid
                    Column(
                        modifier = Modifier.widthIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val keys = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9")
                        )

                        keys.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                row.forEach { num ->
                                    Button(
                                        onClick = {
                                            if (enteredPin.length < 4) {
                                                enteredPin += num
                                                if (enteredPin.length == 4) {
                                                    coroutineScope.launch {
                                                        if (viewModel.verifyPin(enteredPin)) {
                                                            // Force auto-enabling biometric for the next entry
                                                            if (isBiometricAvailable) {
                                                                owner?.let {
                                                                    viewModel.updateOwnerProfile(
                                                                        it.copy(isBiometricEnabled = true)
                                                                    )
                                                                }
                                                            }
                                                            onLoginSuccess()
                                                        } else {
                                                            errorMsg = "गलत पिन कोड! कृपया पुन: प्रयास गर्नुहोस्।"
                                                            enteredPin = ""
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(55.dp)
                                            .testTag("keypad_$num"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                                    ) {
                                        Text(num, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        // Bottom Row (Clear, 0, Biometric)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Clear button
                            Button(
                                onClick = {
                                    if (enteredPin.isNotEmpty()) {
                                        enteredPin = enteredPin.dropLast(1)
                                    }
                                    errorMsg = ""
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(55.dp)
                                    .testTag("keypad_clear"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                  Text("←", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }

                            // 0 Button
                            Button(
                                onClick = {
                                    if (enteredPin.length < 4) {
                                        enteredPin += "0"
                                        if (enteredPin.length == 4) {
                                            coroutineScope.launch {
                                                if (viewModel.verifyPin(enteredPin)) {
                                                    // Force auto-enabling biometric for the next entry
                                                    if (isBiometricAvailable) {
                                                        owner?.let {
                                                            viewModel.updateOwnerProfile(
                                                                it.copy(isBiometricEnabled = true)
                                                            )
                                                        }
                                                    }
                                                    onLoginSuccess()
                                                } else {
                                                    errorMsg = "गलत पिन कोड! कृपया पुन: प्रयास गर्नुहोस्।"
                                                    enteredPin = ""
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(55.dp)
                                    .testTag("keypad_0"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                            ) {
                                Text("0", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                            }

                            // Biometrics scan shortcut button
                            Button(
                                onClick = { triggerBiometric() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(55.dp)
                                    .testTag("keypad_fingerprint"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isBiometricAvailable) MaterialTheme.colorScheme.primaryContainer
                                                    else MaterialTheme.colorScheme.surface,
                                    contentColor = if (isBiometricAvailable) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                enabled = isBiometricAvailable
                            ) {
                                Text("SCAN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isBiometricActive) {
                        // Quick toggle to go back to biometric lock screen if they fallbacked to PIN
                        Text(
                            text = "बायोमेट्रिक स्क्यानमा फर्कनुहोस् (Go back to Biometric lock)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable { 
                                    errorMsg = ""
                                    showPinFallback = false 
                                }
                                .padding(6.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Text(
                        text = "Registered to ${owner?.username ?: "Staff"}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
