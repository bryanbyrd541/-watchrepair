package com.example.watchrepair.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.watchrepair.model.MovementLayer
import com.example.watchrepair.model.MovementPart
import com.example.watchrepair.model.WatchCaliber
import com.example.watchrepair.model.rolexCaliber3135
import com.example.watchrepair.model.sampleAssemblySteps
import com.example.watchrepair.model.sampleCalibersList
import com.example.watchrepair.ui.theme.WatchrepairTheme
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class AppScreen { STARTER, EXPLORER, CAMERA_SCANNER }

@Composable
fun WatchMovementApp() {
    var currentScreen by remember { mutableStateOf(AppScreen.STARTER) }
    var selectedCaliber by remember { mutableStateOf<WatchCaliber?>(null) }

    when (currentScreen) {
        AppScreen.STARTER -> {
            CaliberStarterScreen(
                calibers = sampleCalibersList,
                onSelectCaliber = { caliber ->
                    selectedCaliber = caliber
                    currentScreen = AppScreen.EXPLORER
                },
                onOpenScanner = {
                    currentScreen = AppScreen.CAMERA_SCANNER
                }
            )
        }
        AppScreen.EXPLORER -> {
            MovementExplorerScreen(
                caliber = selectedCaliber ?: sampleCalibersList[0],
                onBack = { currentScreen = AppScreen.STARTER }
            )
        }
        AppScreen.CAMERA_SCANNER -> {
            CameraMovementScannerScreen(
                onBack = { currentScreen = AppScreen.STARTER },
                onCaliberIdentified = { caliber ->
                    selectedCaliber = caliber
                    currentScreen = AppScreen.EXPLORER
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaliberStarterScreen(
    calibers: List<WatchCaliber>,
    onSelectCaliber: (WatchCaliber) -> Unit,
    onOpenScanner: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Watch,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Watch Repair Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Movement & Layer Explorer",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Camera Scanner Hero Action
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenScanner() },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Scan Movement with Camera",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Point camera at any movement for instant optical ID & layer breakdown",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Or Select Sample Movement Caliber",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choose a mechanical watch movement below to explore split-screen movement photo diagrams on the left and expandable assembly layers with part numbers on the right.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(calibers, key = { it.id }) { caliber ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCaliber(caliber) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = caliber.brand,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = caliber.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = caliber.type,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = caliber.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                SpecChip(icon = Icons.Outlined.Diamond, text = "${caliber.jewels} Jewels")
                                SpecChip(icon = Icons.Outlined.Speed, text = caliber.frequency)
                                SpecChip(icon = Icons.Outlined.Timer, text = caliber.powerReserve)
                            }

                            Button(
                                onClick = { onSelectCaliber(caliber) },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(text = "Explore Layers")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementExplorerScreen(
    caliber: WatchCaliber,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Split View, 1: Exploded 3D View, 2: How to Build Guide
    var expandedLayerId by remember { mutableStateOf<String?>(caliber.layers[0].id) }
    var selectedPart by remember { mutableStateOf<MovementPart?>(null) }
    var activePopupPart by remember { mutableStateOf<MovementPart?>(null) }
    var isAllExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = caliber.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${caliber.brand} • ${caliber.frequency} • ${caliber.jewels} Jewels",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (selectedTab == 0) {
                            TextButton(onClick = { isAllExpanded = !isAllExpanded }) {
                                Text(text = if (isAllExpanded) "Collapse All" else "Expand All")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                )

                // View Mode Tabs: Split View | Exploded 3D View | How to Build Guide
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Interactive Split View")
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.UnfoldMore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Exploded 3D View")
                            }
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Construction, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("How to Build Guide")
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    // TAB 0: Interactive Split View (Diagram + Expandable Layers)
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWideScreen = maxWidth >= 700.dp

                        if (isWideScreen) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(0.45f).fillMaxHeight()) {
                                    MovementDiagramPane(
                                        caliber = caliber,
                                        activeLayerId = expandedLayerId,
                                        selectedPart = selectedPart,
                                        onLayerSelect = { expandedLayerId = it },
                                        onPartClick = { part ->
                                            selectedPart = part
                                            activePopupPart = part
                                        }
                                    )
                                }

                                VerticalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )

                                Box(modifier = Modifier.weight(0.55f).fillMaxHeight()) {
                                    MovementLayersPane(
                                        layers = caliber.layers,
                                        expandedLayerId = expandedLayerId,
                                        isAllExpanded = isAllExpanded,
                                        selectedPart = selectedPart,
                                        onLayerToggle = { layerId ->
                                            expandedLayerId = if (expandedLayerId == layerId) null else layerId
                                        },
                                        onPartSelect = { part ->
                                            selectedPart = part
                                            activePopupPart = part
                                        }
                                    )
                                }
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(0.42f).fillMaxWidth()) {
                                    MovementDiagramPane(
                                        caliber = caliber,
                                        activeLayerId = expandedLayerId,
                                        selectedPart = selectedPart,
                                        onLayerSelect = { expandedLayerId = it },
                                        onPartClick = { part ->
                                            selectedPart = part
                                            activePopupPart = part
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )

                                Box(modifier = Modifier.weight(0.58f).fillMaxWidth()) {
                                    MovementLayersPane(
                                        layers = caliber.layers,
                                        expandedLayerId = expandedLayerId,
                                        isAllExpanded = isAllExpanded,
                                        selectedPart = selectedPart,
                                        onLayerToggle = { layerId ->
                                            expandedLayerId = if (expandedLayerId == layerId) null else layerId
                                        },
                                        onPartSelect = { part ->
                                            selectedPart = part
                                            activePopupPart = part
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // TAB 1: Exploded 3D View Screen
                    ExplodedMovementViewPane()
                }
                2 -> {
                    // TAB 2: How to Build Movement Guide
                    MovementBuildGuidePane()
                }
            }
        }

        // Popup Dialog when an object on the movement photo/diagram is clicked
        if (activePopupPart != null) {
            val part = activePopupPart!!
            val parentLayer = caliber.layers.find { layer -> layer.parts.any { it.partNumber == part.partNumber } }

            PartDetailDialog(
                part = part,
                layerName = parentLayer?.name ?: "Movement Assembly",
                onFocusLayer = {
                    if (parentLayer != null) {
                        expandedLayerId = parentLayer.id
                    }
                    activePopupPart = null
                },
                onDismiss = { activePopupPart = null }
            )
        }
    }
}

@Composable
fun MovementDiagramPane(
    caliber: WatchCaliber,
    activeLayerId: String?,
    selectedPart: MovementPart?,
    onLayerSelect: (String) -> Unit,
    onPartClick: (MovementPart) -> Unit
) {
    val activeLayer = caliber.layers.find { it.id == activeLayerId } ?: caliber.layers[0]

    val allParts = remember(caliber) { caliber.layers.flatMap { it.parts } }
    val balancePart = allParts.find { it.partNumber == "#721" } ?: allParts.firstOrNull()
    val barrelPart = allParts.find { it.partNumber == "#180/1" }
    val jewelPart = allParts.find { it.partNumber == "#210" }
    val rotorPart = allParts.find { it.partNumber == "#1140" }
    val stemPart = allParts.find { it.partNumber == "#401" }

    val density = LocalDensity.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Caliber Schematic & Interactive Hotspots",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "Tap object for popup",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Watch Movement Canvas Visual Diagram
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val w = constraints.maxWidth.toFloat()
                val h = constraints.maxHeight.toFloat()
                val center = Offset(w / 2f, h / 2f)
                val outerRadius = minOf(w, h) / 2.3f

                val barrelCenter = Offset(center.x - outerRadius * 0.35f, center.y - outerRadius * 0.35f)
                val barrelRadius = outerRadius * 0.35f

                val balanceCenter = Offset(center.x + outerRadius * 0.3f, center.y + outerRadius * 0.25f)
                val balanceRadius = outerRadius * 0.38f

                val stemCenter = Offset(center.x + outerRadius * 0.9f, center.y)

                val centerThresholdPx = with(density) { 30.dp.toPx() }
                val stemThresholdPx = with(density) { 45.dp.toPx() }

                WatchMovementCanvas(
                    activeLayerColor = activeLayer.layerColor,
                    selectedPart = selectedPart,
                    onCanvasClick = { clickOffset ->
                        val distBalance = sqrt((clickOffset.x - balanceCenter.x)*(clickOffset.x - balanceCenter.x) + (clickOffset.y - balanceCenter.y)*(clickOffset.y - balanceCenter.y))
                        val distBarrel = sqrt((clickOffset.x - barrelCenter.x)*(clickOffset.x - barrelCenter.x) + (clickOffset.y - barrelCenter.y)*(clickOffset.y - barrelCenter.y))
                        val distCenter = sqrt((clickOffset.x - center.x)*(clickOffset.x - center.x) + (clickOffset.y - center.y)*(clickOffset.y - center.y))
                        val distStem = sqrt((clickOffset.x - stemCenter.x)*(clickOffset.x - stemCenter.x) + (clickOffset.y - stemCenter.y)*(clickOffset.y - stemCenter.y))
                        val distOuter = sqrt((clickOffset.x - center.x)*(clickOffset.x - center.x) + (clickOffset.y - center.y)*(clickOffset.y - center.y))

                        when {
                            distBalance <= balanceRadius -> balancePart?.let { onPartClick(it) }
                            distBarrel <= barrelRadius -> barrelPart?.let { onPartClick(it) }
                            distCenter <= centerThresholdPx -> jewelPart?.let { onPartClick(it) }
                            distStem <= stemThresholdPx -> stemPart?.let { onPartClick(it) }
                            distOuter <= outerRadius -> rotorPart?.let { onPartClick(it) }
                        }
                    }
                )

                // Interactive Hotspot Pins Overlay
                if (balancePart != null) {
                    PartHotspotPin(
                        offset = balanceCenter,
                        label = "#721 Balance",
                        isSelected = selectedPart?.partNumber == "#721",
                        onClick = { onPartClick(balancePart) }
                    )
                }
                if (barrelPart != null) {
                    PartHotspotPin(
                        offset = barrelCenter,
                        label = "#180/1 Barrel",
                        isSelected = selectedPart?.partNumber == "#180/1",
                        onClick = { onPartClick(barrelPart) }
                    )
                }
                if (jewelPart != null) {
                    PartHotspotPin(
                        offset = center,
                        label = "#210 Jewel",
                        isSelected = selectedPart?.partNumber == "#210",
                        onClick = { onPartClick(jewelPart) }
                    )
                }
                if (stemPart != null) {
                    PartHotspotPin(
                        offset = stemCenter,
                        label = "#401 Stem",
                        isSelected = selectedPart?.partNumber == "#401",
                        onClick = { onPartClick(stemPart) }
                    )
                }

                // Overlay Badge displaying selected part or layer
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = activeLayer.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = activeLayer.layerColor
                    )
                    if (selectedPart != null) {
                        Text(
                            text = "${selectedPart.partNumber}: ${selectedPart.name} (Tap object for popup)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Layer selection mini chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            caliber.layers.forEach { layer ->
                val isSelected = layer.id == activeLayerId
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onLayerSelect(layer.id) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) layer.layerColor else MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = layer.id,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WatchMovementCanvas(
    activeLayerColor: Color,
    selectedPart: MovementPart?,
    onCanvasClick: (Offset) -> Unit
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onCanvasClick(offset)
                }
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = minOf(size.width, size.height) / 2.3f

        val barrelCenter = Offset(center.x - outerRadius * 0.35f, center.y - outerRadius * 0.35f)
        val barrelRadius = outerRadius * 0.35f

        val balanceCenter = Offset(center.x + outerRadius * 0.3f, center.y + outerRadius * 0.25f)
        val balanceRadius = outerRadius * 0.38f

        val stemCenter = Offset(center.x + outerRadius * 0.9f, center.y)

        // Outer Platine / Baseplate
        val isRotorSelected = selectedPart?.partNumber == "#1140"
        drawCircle(
            color = Color(0xFFD4AF37).copy(alpha = if (isRotorSelected) 0.6f else 0.35f),
            radius = outerRadius,
            center = center
        )
        drawCircle(
            color = if (isRotorSelected) Color(0xFF2E7D32) else Color(0xFFB8860B),
            radius = outerRadius,
            center = center,
            style = Stroke(width = if (isRotorSelected) 6.dp.toPx() else 4.dp.toPx())
        )

        // Mainspring Barrel
        val isBarrelSelected = selectedPart?.partNumber == "#180/1"
        drawCircle(
            color = Color(0xFFC0C0C0),
            radius = barrelRadius,
            center = barrelCenter
        )
        drawCircle(
            color = if (isBarrelSelected) Color(0xFF0288D1) else Color(0xFF708090),
            radius = barrelRadius,
            center = barrelCenter,
            style = Stroke(width = if (isBarrelSelected) 4.dp.toPx() else 2.dp.toPx())
        )
        if (isBarrelSelected) {
            drawCircle(
                color = Color(0xFF0288D1),
                radius = barrelRadius + 6.dp.toPx(),
                center = barrelCenter,
                style = Stroke(width = 3.dp.toPx())
            )
        }

        // Balance Wheel with Spokes
        val isBalanceSelected = selectedPart?.partNumber == "#721" || selectedPart?.partNumber == "#722"
        val balanceColor = if (isBalanceSelected) Color(0xFFD81B60) else activeLayerColor
        drawCircle(
            color = balanceColor.copy(alpha = 0.4f),
            radius = balanceRadius,
            center = balanceCenter
        )
        drawCircle(
            color = balanceColor,
            radius = balanceRadius,
            center = balanceCenter,
            style = Stroke(width = if (isBalanceSelected) 5.dp.toPx() else 3.dp.toPx())
        )

        for (i in 0 until 3) {
            val angle = i * (2 * Math.PI / 3)
            val end = Offset(
                balanceCenter.x + balanceRadius * cos(angle).toFloat(),
                balanceCenter.y + balanceRadius * sin(angle).toFloat()
            )
            drawLine(
                color = balanceColor,
                start = balanceCenter,
                end = end,
                strokeWidth = 2.dp.toPx()
            )
        }
        if (isBalanceSelected) {
            drawCircle(
                color = Color(0xFFD81B60),
                radius = balanceRadius + 6.dp.toPx(),
                center = balanceCenter,
                style = Stroke(width = 3.dp.toPx())
            )
        }

        // Center Wheel Jewel (Ruby)
        val isJewelSelected = selectedPart?.partNumber == "#210" || selectedPart?.partNumber == "#100"
        drawCircle(
            color = Color(0xFFE91E63),
            radius = 12.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color(0xFF880E4F),
            radius = 12.dp.toPx(),
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        if (isJewelSelected) {
            drawCircle(
                color = Color(0xFF0288D1),
                radius = 18.dp.toPx(),
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
        }

        // Winding Stem
        val isStemSelected = selectedPart?.partNumber == "#401"
        drawLine(
            color = if (isStemSelected) Color(0xFFF57C00) else Color(0xFF708090),
            start = Offset(center.x + outerRadius * 0.7f, center.y),
            end = stemCenter,
            strokeWidth = if (isStemSelected) 8.dp.toPx() else 6.dp.toPx()
        )
        drawCircle(
            color = if (isStemSelected) Color(0xFFF57C00) else Color(0xFF708090),
            radius = 10.dp.toPx(),
            center = stemCenter
        )
        if (isStemSelected) {
            drawCircle(
                color = Color(0xFFF57C00),
                radius = 16.dp.toPx(),
                center = stemCenter,
                style = Stroke(width = 3.dp.toPx())
            )
        }
    }
}

@Composable
fun PartHotspotPin(
    offset: Offset,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = (offset.x / 2.8f).dp, y = (offset.y / 2.8f).dp)
            .clickable { onClick() }
    ) {
        Surface(
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            ),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Color.White else MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun PartDetailDialog(
    part: MovementPart,
    layerName: String,
    onFocusLayer: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Extension,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = part.partNumber,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = part.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = layerName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Part Description & Function",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = part.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Horological Lubricant",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = part.lubricant,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text(
                            text = "Condition Status",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = part.status,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onFocusLayer,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "Focus Layer Breakdown")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "Close")
            }
        }
    )
}

@Composable
fun MovementLayersPane(
    layers: List<MovementLayer>,
    expandedLayerId: String?,
    isAllExpanded: Boolean,
    selectedPart: MovementPart?,
    onLayerToggle: (String) -> Unit,
    onPartSelect: (MovementPart) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Movement Assembly Layers",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${layers.sumOf { it.parts.size }} Total Parts",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        items(layers, key = { it.id }) { layer ->
            val isExpanded = isAllExpanded || expandedLayerId == layer.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = if (isExpanded) BorderStroke(1.5.dp, layer.layerColor) else null
            ) {
                Column {
                    // Layer Accordion Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLayerToggle(layer.id) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(layer.layerColor)
                            )
                            Column {
                                Text(
                                    text = layer.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${layer.parts.size} Parts • ${layer.description}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Expandable Parts List Body
                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically(),
                        exit = shrinkVertically()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            layer.parts.forEach { part ->
                                val isSelected = selectedPart?.partNumber == part.partNumber

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPartSelect(part) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected)
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                    else
                                        MaterialTheme.colorScheme.surface,
                                    border = if (isSelected)
                                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                    else
                                        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = part.partNumber,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Monospace,
                                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Text(
                                                    text = part.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = part.status,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = part.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.WaterDrop,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Lubricant: ${part.lubricant}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpecChip(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(name = "Movement App - Tablet Split View", device = Devices.TABLET)
@Composable
fun WatchMovementAppTabletPreview() {
    WatchrepairTheme {
        MovementExplorerScreen(caliber = rolexCaliber3135, onBack = {})
    }
}

@Preview(name = "Movement App - Starter Screen", device = Devices.PHONE)
@Composable
fun CaliberStarterScreenPreview() {
    WatchrepairTheme {
        CaliberStarterScreen(calibers = sampleCalibersList, onSelectCaliber = {})
    }
}

@Composable
fun ExplodedMovementViewPane() {
    var explodeDistance by remember { mutableStateOf(0.6f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ExplodedMovementCanvas(explodeDistance = explodeDistance)

                // Exploded status badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (explodeDistance < 0.15f)
                            "Fully Assembled State"
                        else
                            "Exploded Assembly (${(explodeDistance * 100).toInt()}% Expansion)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Explosion Slider Controller
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.UnfoldMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Explosion Distance Control",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${(explodeDistance * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Slider(
                    value = explodeDistance,
                    onValueChange = { explodeDistance = it },
                    valueRange = 0f..1f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Assembled (0%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Full Explosion (100%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ExplodedMovementCanvas(explodeDistance: Float) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = minOf(size.width, size.height) / 3f
        val gap = explodeDistance * 80.dp.toPx()

        // Layer 4 (Bottom Baseplate)
        val l4Center = Offset(center.x, center.y + gap * 1.5f)
        drawCircle(color = Color(0xFFD4AF37).copy(alpha = 0.4f), radius = outerRadius, center = l4Center)
        drawCircle(color = Color(0xFFB8860B), radius = outerRadius, center = l4Center, style = Stroke(width = 3.dp.toPx()))

        // Layer 3 (Escapement & Balance)
        val l3Center = Offset(center.x, center.y + gap * 0.5f)
        drawCircle(color = Color(0xFFD81B60).copy(alpha = 0.35f), radius = outerRadius * 0.75f, center = l3Center)
        drawCircle(color = Color(0xFFD81B60), radius = outerRadius * 0.75f, center = l3Center, style = Stroke(width = 2.5.dp.toPx()))

        // Layer 2 (Barrel & Gear Train)
        val l2Center = Offset(center.x, center.y - gap * 0.5f)
        drawCircle(color = Color(0xFF0288D1).copy(alpha = 0.35f), radius = outerRadius * 0.65f, center = l2Center)
        drawCircle(color = Color(0xFF0288D1), radius = outerRadius * 0.65f, center = l2Center, style = Stroke(width = 2.5.dp.toPx()))

        // Layer 1 (Top Rotor Module)
        val l1Center = Offset(center.x, center.y - gap * 1.5f)
        drawCircle(color = Color(0xFF2E7D32).copy(alpha = 0.35f), radius = outerRadius * 0.85f, center = l1Center)
        drawCircle(color = Color(0xFF2E7D32), radius = outerRadius * 0.85f, center = l1Center, style = Stroke(width = 3.dp.toPx()))

        // Connecting Alignment Guide Lines
        if (explodeDistance > 0.05f) {
            drawLine(
                color = Color.LightGray.copy(alpha = 0.6f),
                start = l1Center,
                end = l4Center,
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun MovementBuildGuidePane() {
    var currentStepIndex by remember { mutableStateOf(0) }
    val step = com.example.watchrepair.model.sampleAssemblySteps[currentStepIndex]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Step Progress Banner
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Step ${step.stepNumber} of ${com.example.watchrepair.model.sampleAssemblySteps.size}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Text(
                        text = "${step.stepNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Assembly Instructions Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Watchmaker Assembly Instructions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step.instructions,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Construction,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "Tools Required",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = step.toolsRequired,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WaterDrop,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "Lubrication Protocol",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = step.lubricant,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                if (step.cautionNote != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Column {
                                    Text(
                                        text = "Watchmaker Caution Note",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = step.cautionNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Navigation Controls (Previous / Next)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { if (currentStepIndex > 0) currentStepIndex-- },
                enabled = currentStepIndex > 0,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Previous")
            }

            Button(
                onClick = { if (currentStepIndex < com.example.watchrepair.model.sampleAssemblySteps.size - 1) currentStepIndex++ },
                enabled = currentStepIndex < com.example.watchrepair.model.sampleAssemblySteps.size - 1,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(text = "Next Step")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null
                )
            }
        }
    }
}

