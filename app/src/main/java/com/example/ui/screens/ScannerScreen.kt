package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.model.VisionProvider
import com.example.ui.components.LiveBarcodeViewfinder
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.theme.BrandLime
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MutedCharcoal
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SageCanvas
import com.example.ui.theme.SageFraming
import com.example.ui.theme.SoftOnDark
import com.example.ui.viewmodel.ScannerUiState
import java.io.File

private enum class ScanPhotoSlot { FRONT, INGREDIENTS, NUTRITION }

@Composable
fun ScannerScreen(
    scannerState: ScannerUiState,
    visionProvider: VisionProvider,
    onSelectVisionProvider: (VisionProvider) -> Unit,
    onSetFrontUri: (Uri?) -> Unit,
    onSetIngredientsUri: (Uri?) -> Unit,
    onSetNutritionUri: (Uri?) -> Unit,
    onBarcodeInputChange: (String) -> Unit,
    onLookupBarcode: (String) -> Unit,
    onAnalyzePhotos: () -> Unit,
    onBack: () -> Unit,
    onProductReady: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Photo Label, 1 = Barcode
    var expandedStep by remember { mutableIntStateOf(0) }
    var activeCaptureSlot by remember { mutableStateOf<ScanPhotoSlot?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    LaunchedEffect(scannerState.navigatedProductId) {
        val id = scannerState.navigatedProductId
        if (id != null) {
            onProductReady(id)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            when (activeCaptureSlot) {
                ScanPhotoSlot.FRONT -> onSetFrontUri(uri)
                ScanPhotoSlot.INGREDIENTS -> onSetIngredientsUri(uri)
                ScanPhotoSlot.NUTRITION -> onSetNutritionUri(uri)
                null -> Unit
            }
        }
        activeCaptureSlot = null
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted && activeCaptureSlot != null) {
            val uri = createTempCaptureUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        }
    }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            when (activeCaptureSlot) {
                ScanPhotoSlot.FRONT -> onSetFrontUri(uri)
                ScanPhotoSlot.INGREDIENTS -> onSetIngredientsUri(uri)
                ScanPhotoSlot.NUTRITION -> onSetNutritionUri(uri)
                null -> Unit
            }
        }
        activeCaptureSlot = null
    }

    fun launchCameraFor(slot: ScanPhotoSlot) {
        activeCaptureSlot = slot
        if (hasCameraPermission) {
            val uri = createTempCaptureUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun launchGalleryFor(slot: ScanPhotoSlot) {
        activeCaptureSlot = slot
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SageCanvas)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Obsidian)
                        .clickable { onBack() }
                        .testTag("scanner_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite
                    )
                }

                Text(
                    text = "Package Scanner",
                    style = MaterialTheme.typography.titleLarge,
                    color = Obsidian
                )

                // Provider indicator chip
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SageFraming)
                        .clickable {
                            val next = if (visionProvider == VisionProvider.GROQ) {
                                VisionProvider.OCR_SPACE
                            } else {
                                VisionProvider.GROQ
                            }
                            onSelectVisionProvider(next)
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("scanner_provider_toggle")
                ) {
                    Text(
                        text = if (visionProvider == VisionProvider.GROQ) "Groq AI" else "OCR.space",
                        style = MaterialTheme.typography.labelMedium,
                        color = Obsidian
                    )
                }
            }

            // Segmented Toggle: Photo Label vs Barcode
            Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                SegmentedPillToggle(
                    leftLabel = stringResource(R.string.scanner_photo_tab),
                    rightLabel = stringResource(R.string.scanner_barcode_tab),
                    selectedIndex = modeIndex,
                    onSelect = { modeIndex = it },
                    leftTestTag = "scanner_tab_photo",
                    rightTestTag = "scanner_tab_barcode"
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Status / Error Banner
                if (scannerState.statusMessage != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(BrandLime)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Obsidian,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = scannerState.statusMessage,
                                style = MaterialTheme.typography.titleSmall,
                                color = Obsidian
                            )
                        }
                    }
                }

                if (scannerState.errorMessage != null) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(CoralRed)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Scan Notice",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                            Text(
                                text = scannerState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                        }
                    }
                }

                if (modeIndex == 0) {
                    // PHOTO LABEL MODE — 3 Stacked Dark Accordion Cards
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(PureWhite)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Snap 1 all-in-one photo or all 3 sides • ${visionProvider.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedCharcoal,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(SageFraming)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${scannerState.attachedPhotoCount}/3",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Obsidian
                                )
                            }
                        }
                    }

                    item {
                        ScannerStepAccordionCard(
                            stepBadge = "STEP 01: FRONT COVER",
                            title = "Brand, Veg Mark & Cover Claims",
                            subtitle = "Reads front buzzwords like \"No Added Sugar\" or \"Whole Wheat\" to fact-check against the back label.",
                            photoUri = scannerState.frontCoverUri,
                            expanded = expandedStep == 0,
                            onToggleExpand = { expandedStep = if (expandedStep == 0) -1 else 0 },
                            onTakePhoto = { launchCameraFor(ScanPhotoSlot.FRONT) },
                            onPickGallery = { launchGalleryFor(ScanPhotoSlot.FRONT) },
                            onClearPhoto = { onSetFrontUri(null) },
                            testTagPrefix = "step1"
                        )
                    }

                    item {
                        ScannerStepAccordionCard(
                            stepBadge = "STEP 02: INGREDIENTS",
                            title = "Ingredient Order & INS/E-Numbers",
                            subtitle = "Preserves exact ingredient order, percentage disclosures, hidden sugars, and INS/E additives.",
                            photoUri = scannerState.ingredientsUri,
                            expanded = expandedStep == 1,
                            onToggleExpand = { expandedStep = if (expandedStep == 1) -1 else 1 },
                            onTakePhoto = { launchCameraFor(ScanPhotoSlot.INGREDIENTS) },
                            onPickGallery = { launchGalleryFor(ScanPhotoSlot.INGREDIENTS) },
                            onClearPhoto = { onSetIngredientsUri(null) },
                            testTagPrefix = "step2"
                        )
                    }

                    item {
                        ScannerStepAccordionCard(
                            stepBadge = "STEP 03: NUTRITION TABLE",
                            title = "Per-100g Macros & FSSAI Number",
                            subtitle = "Extracts calories, protein, added sugar, saturated/trans fat, sodium, fibre, and 14-digit FSSAI ID.",
                            photoUri = scannerState.nutritionUri,
                            expanded = expandedStep == 2,
                            onToggleExpand = { expandedStep = if (expandedStep == 2) -1 else 2 },
                            onTakePhoto = { launchCameraFor(ScanPhotoSlot.NUTRITION) },
                            onPickGallery = { launchGalleryFor(ScanPhotoSlot.NUTRITION) },
                            onClearPhoto = { onSetNutritionUri(null) },
                            testTagPrefix = "step3"
                        )
                    }
                } else {
                    // BARCODE MODE — Live CameraX + ML Kit + Open Food Facts v2
                    item {
                        if (hasCameraPermission) {
                            LiveBarcodeViewfinder(
                                isScanningActive = !scannerState.isAnalyzing,
                                onBarcodeDetected = { detected -> onLookupBarcode(detected) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(230.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Obsidian)
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCodeScanner,
                                    contentDescription = "Camera barcode scan",
                                    tint = BrandLime,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "Enable Camera for Live EAN / UPC Scan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Instant zero-token lookup via Open Food Facts v2.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftOnDark
                                )
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(CircleShape)
                                        .background(BrandLime)
                                        .clickable {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                        .padding(horizontal = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Allow Camera",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Obsidian
                                    )
                                }
                            }
                        }
                    }

                    // Manual Barcode Entry + Quick Open Food Facts Test Barcodes
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(PureWhite)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Manual Barcode Lookup (Open Food Facts)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Obsidian
                            )
                            OutlinedTextField(
                                value = scannerState.barcodeInput,
                                onValueChange = onBarcodeInputChange,
                                placeholder = { Text("Enter EAN-13 or UPC-A barcode...") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Search
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = { onLookupBarcode(scannerState.barcodeInput) }
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Obsidian,
                                    unfocusedBorderColor = SageFraming,
                                    focusedContainerColor = SageCanvas,
                                    unfocusedContainerColor = SageCanvas
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("barcode_manual_input")
                            )

                            Text(
                                text = "Quick Test Barcodes (Live API & Local Cache):",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedCharcoal
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    "3017620422003" to "Nutella (Live OFF)",
                                    "8901063093119" to "Digestive Biscuits",
                                    "8906128100348" to "Rolled Oats Muesli",
                                    "5449000000996" to "Coca-Cola (Live OFF)"
                                ).forEach { (code, label) ->
                                    Box(
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 40.dp)
                                            .clip(CircleShape)
                                            .background(SageFraming)
                                            .clickable { onLookupBarcode(code) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Obsidian
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Sticky Full-Width Dark Pill Action Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SageCanvas)
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                val primaryLabel = if (modeIndex == 0) {
                    stringResource(R.string.scanner_analyze_cta)
                } else {
                    "Lookup Barcode"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(CircleShape)
                        .background(Obsidian)
                        .clickable(enabled = !scannerState.isAnalyzing) {
                            if (modeIndex == 0) {
                                onAnalyzePhotos()
                            } else {
                                onLookupBarcode(scannerState.barcodeInput)
                            }
                        }
                        .testTag("scanner_primary_action_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (scannerState.isAnalyzing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = BrandLime,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (modeIndex == 0) Icons.Rounded.CameraAlt else Icons.Rounded.Search,
                                contentDescription = primaryLabel,
                                tint = BrandLime,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = primaryLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerStepAccordionCard(
    stepBadge: String,
    title: String,
    subtitle: String,
    photoUri: Uri?,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickGallery: () -> Unit,
    onClearPhoto: () -> Unit,
    testTagPrefix: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Obsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpand() },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BrandLime)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = stepBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = Obsidian
                    )
                }
                if (photoUri != null) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Photo attached",
                        tint = BrandLime,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = "Toggle section",
                tint = SoftOnDark
            )
        }

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SoftOnDark
            )
        }

        AnimatedVisibility(visible = expanded || photoUri != null) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (photoUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, BrandLime, RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "$stepBadge preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Obsidian.copy(alpha = 0.85f))
                                .clickable { onClearPhoto() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove photo",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(BrandLime)
                            .clickable { onTakePhoto() }
                            .testTag("${testTagPrefix}_camera_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Capture with camera",
                                tint = Obsidian,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Camera",
                                style = MaterialTheme.typography.labelLarge,
                                color = Obsidian
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(ObsidianElevated)
                            .clickable { onPickGallery() }
                            .testTag("${testTagPrefix}_gallery_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = "Pick from gallery",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Gallery",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun createTempCaptureUri(context: Context): Uri {
    val capturesDir = File(context.cacheDir, "captures").apply { mkdirs() }
    val imageFile = File(capturesDir, "label_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile
    )
}
