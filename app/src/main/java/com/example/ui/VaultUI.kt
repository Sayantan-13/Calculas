package com.example.ui

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.SavedPhoto
import java.io.File

// Custom Color Palette for the Professional Polish (Material 3 Light Theme Aesthetic)
val DeepBg = Color(0xFFFEF7FF)
val SurfaceCard = Color(0xFFF3EDF7)
val TextPrimary = Color(0xFF1D1B20)
val TextSecondary = Color(0xFF49454F)
val AccentLavender = Color(0xFF6750A4) // Primary Deep Violet
val AccentCoral = Color(0xFFB3261E) // Premium Warning/Error Coral Red
val AccentOchre = Color(0xFF21005D) // Deep Plum for text / accent
val NumberKeyBg = Color(0xFFF3EDF7) // Light neutral key bg
val SpecialKeyBg = Color(0xFFEADDFF) // Light lavender special key bg
val EqualKeyBg = Color(0xFFD0BCFF)  // Bright lavender for results / unlock

@Composable
fun VaultApp(viewModel: VaultViewModel) {
    val context = LocalContext.current
    val screenState by viewModel.currentScreen.collectAsState()

    // Handle toast events
    LaunchedEffect(Unit) {
        viewModel.uiEvents.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBg)
    ) {
        Crossfade(
            targetState = screenState,
            animationSpec = tween(400)
        ) { state ->
            when (state) {
                is VaultScreen.Calculator -> {
                    CalculatorScreen(viewModel)
                }
                is VaultScreen.SetupConfirmation -> {
                    SetupConfirmationOverlay(
                        passcode = state.pendingPasscode,
                        onConfirm = { viewModel.confirmSetupPasscode(state.pendingPasscode) },
                        onCancel = { viewModel.cancelSetup() }
                    )
                }
                is VaultScreen.VaultView -> {
                    VaultDashboardScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen(viewModel: VaultViewModel) {
    val expression by viewModel.expression.collectAsState()
    val calculatedResult by viewModel.calculatedResult.collectAsState()
    val savedPasscode by viewModel.savedPasscode.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Calculas",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            letterSpacing = 1.sp
                        )
                    )
                    Text(
                        text = "Everyday calculation & logic",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    )
                }
            }

            // Calculation Display
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom
            ) {
                // Large expression input
                Text(
                    text = expression.ifEmpty { "0" },
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Light,
                        color = TextPrimary,
                        textAlign = TextAlign.End,
                        fontFamily = FontFamily.Monospace
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculator_expression_display")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Calculated live answer display
                AnimatedVisibility(
                    visible = calculatedResult.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = calculatedResult,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Normal,
                            color = AccentLavender,
                            textAlign = TextAlign.End,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        ),
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_result_display")
                    )
                }
            }

            // Button Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val buttonRows = listOf(
                    listOf("C", "(", ")", "÷"),
                    listOf("7", "8", "9", "x"),
                    listOf("4", "5", "6", "−"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "⌫", "=")
                )

                buttonRows.forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowKeys.forEach { key ->
                            CalculatorButton(
                                text = key,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.onCalculatorChar(key) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    // Determine colors based on design guidelines
    val isOperator = "+−x÷".contains(text)
    val isSpecial = "C()⌫".contains(text)

    val containerColor = when {
        text == "=" -> EqualKeyBg
        isOperator -> AccentLavender
        isSpecial -> SpecialKeyBg
        else -> NumberKeyBg
    }

    val contentColor = when {
        text == "=" -> AccentOchre
        text == "C" || text == "⌫" -> AccentCoral
        isOperator -> Color.White
        isSpecial -> AccentOchre
        else -> TextPrimary
    }

    val isPressed = remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed.value) 0.93f else 1f)

    Box(
        modifier = modifier
            .height(72.dp)
            // Minimum Touch targets respected automatically by being 72dp tall
            .clip(RoundedCornerShape(22.dp))
            .background(containerColor)
            .clickable {
                onClick()
            }
            .testTag("calc_btn_$text"),
        contentAlignment = Alignment.Center
    ) {
        if (text == "⌫") {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Backspace",
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isOperator || isSpecial) 22.sp else 24.sp,
                    color = contentColor
                )
            )
        }
    }
}

@Composable
fun SetupConfirmationOverlay(
    passcode: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBg.copy(alpha = 0.9f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Setup Password",
                    tint = AccentLavender,
                    modifier = Modifier
                        .size(56.dp)
                        .padding(bottom = 12.dp)
                )

                Text(
                    text = "Aesthetic Folder Setup",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Do you want to secure your hidden gallery with the passcode code below?",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // passcode visualization block
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepBg)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    passcode.forEach { char ->
                        Text(
                            text = char.toString(),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = AccentOchre,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_setup_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentLavender),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        "Lock Vault with Code",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = DeepBg,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("cancel_setup_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Cancel Configuration")
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VaultDashboardScreen(viewModel: VaultViewModel) {
    val context = LocalContext.current
    val photos by viewModel.lockedPhotos.collectAsState()
    val isSavingPhoto by viewModel.isProcessingPhoto.collectAsState()

    var showPhotoDetails by remember { mutableStateOf<SavedPhoto?>(null) }
    var pendingPhotoTitle by remember { mutableStateOf("") }
    var showAddPhotoDialog by remember { mutableStateOf(false) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    // Visual Pick Media contract implementation
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedPhotoUri = uri
                showAddPhotoDialog = true
            }
        }
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepBg,
        topBar = {
            // High fidelity top action block
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Secret Folder",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                    Text(
                        text = "${photos.size} locked images encrypted",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary
                        )
                    )
                }

                Row {
                    IconButton(
                        onClick = { showSettingsDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SurfaceCard)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Vault Settings",
                            tint = AccentLavender
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { viewModel.lockVault() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .testTag("lock_vault_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Lock Folder",
                            tint = AccentCoral
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    mediaPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                containerColor = AccentLavender,
                contentColor = DeepBg,
                shape = CircleShape,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(12.dp)
                    .testTag("add_photo_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Hidden image",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (photos.isEmpty()) {
                // Warm empty states
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = "Empty folder",
                        tint = TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(72.dp)
                            .padding(bottom = 12.dp)
                    )

                    Text(
                        text = "Private Sanctuary",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Import pictures secretly away from your device camera roll. Tap the '+' button below to start building your gallery.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        ),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("locked_photos_grid"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 80.dp // extra spacing for FAB
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(photos, key = { it.id }) { photo ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .combinedClickable(
                                    onClick = { showPhotoDetails = photo },
                                    onLongClick = {
                                        // Auto trigger detail overlay so users have solid options to delete
                                        showPhotoDetails = photo
                                    }
                                )
                                .testTag("photo_item_${photo.id}"),
                            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                val file = File(photo.filePath)
                                if (file.exists()) {
                                    AsyncImage(
                                        model = file,
                                        contentDescription = photo.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    // Placeholder
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(SpecialKeyBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoLibrary,
                                            contentDescription = "Missing File",
                                            tint = AccentCoral
                                        )
                                    }
                                }

                                // Custom subtle title gradient backdrop
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                            )
                                        )
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = photo.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Global loading overlay
            if (isSavingPhoto) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AccentLavender)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Securing photo to encrypted cache...",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                        )
                    }
                }
            }
        }
    }

    // Detail modal overlay
    showPhotoDetails?.let { photo ->
        PhotoDetailsDialog(
            photo = photo,
            onDismiss = { showPhotoDetails = null },
            onDelete = {
                viewModel.deletePhoto(photo)
                showPhotoDetails = null
            }
        )
    }

    // Settings Modal Overlay
    if (showSettingsDialog) {
        SettingsDialog(
            viewModel = viewModel,
            onDismiss = { showSettingsDialog = false }
        )
    }

    // Add Photo Configuration dialogue
    if (showAddPhotoDialog && selectedPhotoUri != null) {
        Dialog(
            onDismissRequest = {
                showAddPhotoDialog = false
                selectedPhotoUri = null
                pendingPhotoTitle = ""
            }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Details to Hide",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "Assign a secret name or visual note to this newly locked asset.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Preview selected Image inline
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SpecialKeyBg)
                            .padding(2.dp)
                    ) {
                        AsyncImage(
                            model = selectedPhotoUri,
                            contentDescription = "Preview Image",
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = pendingPhotoTitle,
                        onValueChange = { pendingPhotoTitle = it },
                        label = { Text("Note (e.g., Hidden Selfie, Receipt)", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = AccentLavender,
                            unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("photo_title_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = {
                                showAddPhotoDialog = false
                                selectedPhotoUri = null
                                pendingPhotoTitle = ""
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Discard", color = AccentCoral)
                        }

                        Button(
                            onClick = {
                                val uri = selectedPhotoUri
                                if (uri != null) {
                                    context.contentResolver.openInputStream(uri)?.use { stream ->
                                        viewModel.securePhoto(stream, pendingPhotoTitle)
                                    }
                                }
                                showAddPhotoDialog = false
                                selectedPhotoUri = null
                                pendingPhotoTitle = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentLavender),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("photo_save_button")
                        ) {
                            Text("Lock and Secure", color = DeepBg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoDetailsDialog(
    photo: SavedPhoto,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    var showFullSize by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBg.copy(alpha = 0.95f))
                .clickable { onDismiss() }
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false, onClick = {}) // prevent close click propagation
                    .widthIn(max = 450.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Main Photo frame
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceCard)
                ) {
                    val file = File(photo.filePath)
                    if (file.exists()) {
                        AsyncImage(
                            model = file,
                            contentDescription = photo.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp, min = 200.dp)
                                .clip(RoundedCornerShape(24.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = photo.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Imported securely on: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(photo.timestamp)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                            ) {
                                Text("Close Screen")
                            }

                            Button(
                                onClick = onDelete,
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCoral),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("delete_photo_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = DeepBg,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Erase File", color = DeepBg, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Suppress("UnrememberedMutableState")
@Composable
fun SettingsDialog(
    viewModel: VaultViewModel,
    onDismiss: () -> Unit
) {
    var newPasscodeText by remember { mutableStateOf("") }
    var oldPassVerifyText by remember { mutableStateOf("") }
    var oldVerified by remember { mutableStateOf(false) }
    val correctPass by viewModel.savedPasscode.collectAsState()

    var showPasswordPlain by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Vault Protection",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )

                Text(
                    text = "Configure or override secure access credentials.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (!oldVerified && correctPass != null) {
                    // Requires user to verify old passcode before revealing reset options
                    Text(
                        text = "Enter current 4-digit passcode first:",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentOchre
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = oldPassVerifyText,
                        onValueChange = {
                            if (it.length <= 4 && it.all { ch -> ch.isDigit() }) {
                                oldPassVerifyText = it
                                if (it == correctPass) {
                                    oldVerified = true
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = AccentLavender,
                            unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("old_passcode_verify_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        placeholder = { Text("••••", color = TextSecondary.copy(alpha = 0.5f)) },
                        trailingIcon = {
                            IconButton(onClick = { showPasswordPlain = !showPasswordPlain }) {
                                Icon(
                                    imageVector = if (showPasswordPlain) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        }
                    )

                    if (oldPassVerifyText.length == 4 && oldPassVerifyText != correctPass) {
                        Text(
                            text = "Passcode does not match current",
                            color = AccentCoral,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    // Setup new passcode form since they verified or don't have one set yet
                    Text(
                        text = "Set New 4-Digit Passcode:",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentLavender
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = newPasscodeText,
                        onValueChange = { input ->
                            if (input.length <= 4 && input.all { it.isDigit() }) {
                                newPasscodeText = input
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = AccentLavender,
                            unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_passcode_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        placeholder = { Text("e.g. 1397", color = TextSecondary.copy(alpha = 0.5f)) }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (newPasscodeText.length == 4) {
                                viewModel.resetPasscode(newPasscodeText)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentLavender),
                        shape = RoundedCornerShape(12.dp),
                        enabled = newPasscodeText.length == 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_new_passcode_btn")
                    ) {
                        Text("Save Access Code", color = DeepBg, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Panel", color = TextSecondary)
                }
            }
        }
    }
}
