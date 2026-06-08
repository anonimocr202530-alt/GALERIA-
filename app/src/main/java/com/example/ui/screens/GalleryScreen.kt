package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.MainActivity
import com.example.data.MediaItem
import com.example.ui.MainActivityViewModel
import com.example.ui.components.JutsuOverlayFilter
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    viewModel: MainActivityViewModel,
    onMediaClick: (MediaItem) -> Unit,
    onAddNewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items by viewModel.filteredMediaItems.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeJutsuFilter by viewModel.selectedJutsuFilter.collectAsState()
    val activeRankFilter by viewModel.selectedRankFilter.collectAsState()
    val onlyFavorites by viewModel.onlyFavorites.collectAsState()
    val chakraPool by viewModel.chakraPool.collectAsState()

    val localDeviceMedia by viewModel.localDeviceMedia.collectAsState()
    var activeTab by remember { mutableStateOf(0) } // 0 = Konoha database, 1 = Phone images

    val context = LocalContext.current
    val requiredPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, requiredPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
        if (isGranted) {
            viewModel.loadLocalDevicePhotos()
        }
    }

    LaunchedEffect(permissionGranted, activeTab) {
        if (activeTab == 1 && permissionGranted) {
            viewModel.loadLocalDevicePhotos()
        }
    }

    var showChakraDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (activeTab == 0) {
                FloatingActionButton(
                    onClick = onAddNewClick,
                    containerColor = NarutoOrange,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(8.dp)
                        .testTag("summon_scroll_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Summon scroll file",
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Leaf Shinobi Header with metal plate ornament & active Chakra Pool
            LeafVillageHeader(
                chakraPercent = chakraPool,
                onChakraClick = { showChakraDialog = true }
            )

            // Theme-inspired Shinobi Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .background(CharcoalBlue, RoundedCornerShape(10.dp))
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tab 0: Konoha Scrolls
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeTab == 0) NarutoOrange else Color.Transparent)
                        .clickable { activeTab = 0 }
                        .padding(vertical = 10.dp)
                        .testTag("tab_konoha_scrolls"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Archivos Konoha",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Tab 1: Device Gallery
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeTab == 1) NarutoOrange else Color.Transparent)
                        .clickable { activeTab = 1 }
                        .padding(vertical = 10.dp)
                        .testTag("tab_device_gallery"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Galería del Teléfono",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (activeTab == 0) {
                // Search scroll and ninja filters bar
                NinjaFiltersAndSearchSection(
                    searchQuery = searchQuery,
                    onSearchChange = { viewModel.setSearchQuery(it) },
                    activeJutsuFilter = activeJutsuFilter,
                    onJutsuSelect = { viewModel.setJutsuFilter(it) },
                    activeRankFilter = activeRankFilter,
                    onRankSelect = { viewModel.setRankFilter(it) },
                    onlyFavorites = onlyFavorites,
                    onToggleFavorites = { viewModel.toggleFavoritesFilter() }
                )

                // Empty State of scroll archives
                if (items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Canvas(modifier = Modifier.size(120.dp)) {
                                val scrollWidth = size.width
                                val scrollHeight = size.height * 0.4f
                                val centerOffset = Offset(0f, size.height * 0.3f)
                                
                                drawCircle(color = WoodenBrown, radius = 15f, center = Offset(20f, size.height / 2f))
                                drawCircle(color = WoodenBrown, radius = 15f, center = Offset(size.width - 20f, size.height / 2f))
                                
                                drawRoundRect(
                                    color = ScrollPaper,
                                    topLeft = Offset(30f, size.height * 0.35f),
                                    size = Size(size.width - 60f, size.height * 0.3f),
                                    cornerRadius = CornerRadius(20f, 20f),
                                    style = Fill
                                )
                                drawRoundRect(
                                    color = NarutoOrange,
                                    topLeft = Offset(50f, size.height * 0.35f),
                                    size = Size(size.width - 100f, size.height * 0.3f),
                                    cornerRadius = CornerRadius(10f, 10f),
                                    style = Stroke(width = 4f)
                                )
                                drawRect(color = SharinganRed, topLeft = Offset(size.width / 2f - 10f, size.height * 0.35f), size = Size(20f, size.height * 0.3f))
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "¡Archivos vacíos, Dattebayo!",
                                fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = NarutoOrange
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No hay registros ninja que coincidan con tus sellos de filtro. ¡Invocas un pergamino nuevo con el botón +!",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items, key = { it.id }) { item ->
                            val clonesCount = if (item.jutsufilter.equals("KageBunshin", ignoreCase = true)) 3 else 1
                            
                            MediaScrollCard(
                                item = item,
                                clonesCount = clonesCount,
                                onClick = { onMediaClick(item) },
                                onFavoriteToggle = { viewModel.toggleFavorite(item) }
                            )
                        }
                    }
                }
            } else {
                // Device local Photos / gallery tab!
                if (!permissionGranted) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(SharinganRed.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = SharinganRed,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Text(
                            text = "Acceso a tu Teléfono Requerido",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = NarutoOrange
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text(
                            text = "Para poder ver tus fotos reales de la galería del smartphone y dotarlas de increíbles filtros de Jutsus, necesitamos tu permiso del sistema para leer almacenamiento multimedia.",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { permissionLauncher.launch(requiredPermission) },
                            colors = ButtonDefaults.buttonColors(containerColor = NarutoOrange),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("grant_permissions_button")
                        ) {
                            Icon(Icons.Default.VpnKey, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Otorgar Permiso de Galería", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Permission Granted: Display Device media!
                    if (localDeviceMedia.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = WoodenBrown.copy(alpha = 0.6f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No se encontraron fotos en el Teléfono",
                                fontWeight = FontWeight.Bold,
                                color = NarutoOrange,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Asegúrate de tener imágenes/videos guardados en el almacenamiento de tu emulador o dispositivo real para visualizarlos aquí.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        // Display beautiful 3-column media feed!
                        Text(
                            text = "📸 Fotos encontradas en tu almacenamiento local:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = NarutoOrange,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        
                        Text(
                            text = "Selecciona cualquier foto para aplicarle Jutsus elemento fuego/rayo e inscribirla en tus registros ninja.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 100.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(localDeviceMedia, key = { it.id }) { photo ->
                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.05f))
                                        .clickable {
                                            val tempMediaItem = MediaItem(
                                                id = -(photo.id.coerceAtLeast(1).toInt()),
                                                title = photo.title.substringBeforeLast("."),
                                                description = "Fotografía extraída de la memoria de tu teléfono. Aplícale chakra ninja e inscribe el pergamino oficial.",
                                                mediaUri = photo.uriString,
                                                jutsufilter = "None",
                                                location = "Almacenamiento Local",
                                                ninjaRank = "C-Rank",
                                                isVideo = photo.isVideo,
                                                chakraCost = 35,
                                                timestamp = if (photo.dateAdded > 0) photo.dateAdded * 1000L else System.currentTimeMillis()
                                            )
                                            onMediaClick(tempMediaItem)
                                        }
                                        .testTag("local_photo_${photo.id}")
                                ) {
                                    AsyncImage(
                                        model = photo.uriString,
                                        contentDescription = photo.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        error = painterResource(id = android.R.drawable.ic_menu_gallery)
                                    )
                                    
                                    if (photo.isVideo) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .align(Alignment.BottomEnd)
                                                .padding(4.dp)
                                                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Video file",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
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

    // Chakra dialog allowing Concentration training to recharge energy immediately!
    if (showChakraDialog) {
        val infiniteTransition = rememberInfiniteTransition(label = "chakra_concentration")
        val glowScale by infiniteTransition.animateFloat(
            initialValue = 0.95f, targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow"
        )

        AlertDialog(
            onDismissRequest = { showChakraDialog = false },
            containerColor = CharcoalBlue,
            title = {
                Text(
                    text = "Concentración de Chakra",
                    fontWeight = FontWeight.Bold,
                    color = ChakraBlue,
                    fontSize = 22.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp * glowScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(ChakraBlue.copy(alpha = 0.6f), Color.Transparent),
                                    radius = 180f
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Chakra Bolt",
                            tint = Color.White,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Nivel de Chakra actual: $chakraPool%",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "El chakra se consume de tu flujo al aplicar poderosos Jutsus a los archivos fotográficos. Haz meditación gokyu para acumular energía elemental.",
                        color = ScrollPaper.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.chargeChakra()
                        showChakraDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChakraBlue, contentColor = Color.White)
                ) {
                    Text("¡Concentrar Chakra! (+35%)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChakraDialog = false }) {
                    Text("Cerrar", color = Color.White.copy(alpha = 0.6f))
                }
            }
        )
    }
}

@Composable
fun LeafVillageHeader(
    chakraPercent: Int,
    onChakraClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = CharcoalBlue),
        border = BorderStroke(2.dp, WoodenBrown),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left Title Element with custom Canvas drawn metal leaf insignia
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(36.dp)) {
                        val stroke = 4f
                        // Metal plate border
                        drawRoundRect(
                            color = ShurikenGray,
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        // Metal plate border line
                        drawRoundRect(
                            color = Color.Black,
                            cornerRadius = CornerRadius(6f, 6f),
                            style = Stroke(stroke)
                        )
                        // Three metal rivets (left & right)
                        drawCircle(color = Color.DarkGray, radius = 2.5f, center = Offset(6f, size.height / 2f))
                        drawCircle(color = Color.DarkGray, radius = 2.5f, center = Offset(size.width - 6f, size.height / 2f))
                        
                        // Hidden Leaf Village Swirl logo
                        val swirlPath = Path().apply {
                            moveTo(size.width / 2f - 4f, size.height / 2f - 2f)
                            // Draw an outward spiral curve ending with a leaf triangle
                            quadraticTo(
                                size.width / 2f - 2f, size.height / 2f - 7f,
                                size.width / 2f + 4f, size.height / 2f - 5f
                            )
                            quadraticTo(
                                size.width / 2f + 8f, size.height / 2f + 1f,
                                size.width / 2f + 1f, size.height / 2f + 5f
                            )
                            quadraticTo(
                                size.width / 2f - 6f, size.height / 2f + 4f,
                                size.width / 2f - 5f, size.height / 2f - 1f
                            )
                            // Leaf tip triangular wing
                            moveTo(size.width / 2f - 5f, size.height / 2f - 1f)
                            lineTo(size.width / 2f - 10f, size.height / 2f - 5f)
                            lineTo(size.width / 2f - 7f, size.height / 2f + 2f)
                        }
                        drawPath(path = swirlPath, color = Color.Black, style = Stroke(3f))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Konoha Archives",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = NarutoOrange
                        )
                        Text(
                            text = "Galería del Caminante Shinobi",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                // Playful Chakra Bar Status Indicator (clickable to recharge)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onChakraClick() }
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.3f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Chakra Pool indicator",
                        tint = ChakraBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "CHA: $chakraPercent%",
                        fontWeight = FontWeight.Bold,
                        color = ChakraBlue,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar showing real chakra level
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(chakraPercent / 100f)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ChakraBlue, Color(0xFF00E5FF))
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun NinjaFiltersAndSearchSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    activeJutsuFilter: String,
    onJutsuSelect: (String) -> Unit,
    activeRankFilter: String,
    onRankSelect: (String) -> Unit,
    onlyFavorites: Boolean,
    onToggleFavorites: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        // Scroll Paper Search Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, WoodenBrown.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Serch",
                tint = WoodenBrown,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar pergamino, lugar o jutsu...", color = WoodenBrown.copy(alpha = 0.6f), fontSize = 13.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("search_text_field")
            )
            
            // Heart Fav Toggle Button
            IconButton(
                onClick = onToggleFavorites,
                modifier = Modifier.testTag("fav_filter_button")
            ) {
                Icon(
                    imageVector = if (onlyFavorites) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Show favorites",
                    tint = if (onlyFavorites) SharinganRed else WoodenBrown,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Jutsu Filters list
        Text(
            text = "Filtro de Jutsus:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val jutsus = listOf(
                "Todos" to Icons.Default.GridOn,
                "Sharingan" to Icons.Default.Visibility,
                "Rasengan" to Icons.Default.Bolt,
                "Chidori" to Icons.Default.FlashOn,
                "Byakugan" to Icons.Default.Visibility,
                "Katon" to Icons.Default.Whatshot,
                "Mokuton" to Icons.Default.Yard,
                "KageBunshin" to Icons.Default.People
            )
            
            for ((jutsu, icon) in jutsus) {
                val isSelected = activeJutsuFilter == jutsu
                FilterChip(
                    selected = isSelected,
                    onClick = { onJutsuSelect(jutsu) },
                    label = { Text(if (jutsu == "Todos") "Varios" else jutsu, fontSize = 11.sp) },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NarutoOrange,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.testTag("jutsu_chip_$jutsu")
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Mission Rank line selector
        Text(
            text = "Rango de Archivos:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val ranks = listOf("Todos", "D-Rank", "C-Rank", "B-Rank", "A-Rank", "S-Rank")
            for (rank in ranks) {
                val isSelected = activeRankFilter == rank
                val color = when (rank) {
                    "S-Rank" -> Color(0xFFFFD700) // Golden
                    "A-Rank" -> Color(0xFFFF4081) // Deep pink
                    "B-Rank" -> ChakraBlue
                    "C-Rank" -> KonohaGreen
                    "D-Rank" -> Color(0xFFCD7F32) // Bronze
                    else -> MaterialTheme.colorScheme.onSurface
                }
                
                InputChip(
                    selected = isSelected,
                    onClick = { onRankSelect(rank) },
                    label = { Text(rank, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = InputChipDefaults.inputChipColors(
                        selectedContainerColor = if (rank == "Todos") MaterialTheme.colorScheme.primary else color.copy(alpha = 0.82f),
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = color
                    ),
                    modifier = Modifier.testTag("rank_chip_$rank")
                )
            }
        }
    }
}

@Composable
fun MediaScrollCard(
    item: MediaItem,
    clonesCount: Int,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    val rankColor = when (item.ninjaRank) {
        "S-Rank" -> Color(0xFFFFD700)
        "A-Rank" -> Color(0xFFFF4081)
        "B-Rank" -> ChakraBlue
        "C-Rank" -> KonohaGreen
        "D-Rank" -> Color(0xFFCD7F32)
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("media_card_${item.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, if (item.favorite) SharinganRed else rankColor.copy(alpha = 0.5f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .clip(RoundedCornerShape(topStart = 11.dp, topEnd = 11.dp))
                    .background(Color.Black.copy(alpha = 0.05f))
            ) {
                // Shadow Clone support: split viewport to display replicated items!
                if (clonesCount > 1) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        for (i in 0 until clonesCount) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(1.dp, SharinganRed.copy(alpha = 0.2f))
                            ) {
                                MediaCardImageWithFilters(item = item)
                            }
                        }
                    }
                    // Tiny overlay bubble indicating Clones Active!
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SharinganRed)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Clones x$clonesCount", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    MediaCardImageWithFilters(item = item)
                }

                // Favorite Love indicator
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(28.dp)
                        .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (item.favorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Fav heart",
                        tint = if (item.favorite) SharinganRed else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Location badge bottom end
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.location,
                        color = Color.White,
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // If it is a video, draw a glowing golden play icon!
                if (item.isVideo) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Video file indicator",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Media Text Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                // Title and Rank badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(rankColor.copy(alpha = 0.15f))
                            .border(1.dp, rankColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = item.ninjaRank.replace("-Rank", ""),
                            color = rankColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Short Description
                Text(
                    text = item.description,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 12.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Chakra and Jutsu status row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chakra Cost Badge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Chakra",
                            tint = ChakraBlue,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(1.dp))
                        Text(
                            text = "${item.chakraCost} CP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChakraBlue
                        )
                    }

                    // Applied filter badge
                    if (item.jutsufilter != "None") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NarutoOrange.copy(alpha = 0.12f))
                                .padding(horizontal = 3.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = item.jutsufilter,
                                color = NarutoOrange,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MediaCardImageWithFilters(item: MediaItem) {
    Box(modifier = Modifier.fillMaxSize()) {
        val context = LocalContext.current
        
        // Load drawable resource statically if it starts with "img_" and exists as a resource
        val drawableId = remember(item.mediaUri) {
            context.resources.getIdentifier(item.mediaUri, "drawable", context.packageName)
        }

        if (drawableId != 0) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Fallback load URI
            AsyncImage(
                model = item.mediaUri,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = painterResource(id = android.R.drawable.ic_menu_gallery)
            )
        }

        // Apply active premium visual Jutsu Overlay Filter
        JutsuOverlayFilter(
            jutsufilter = item.jutsufilter,
            modifier = Modifier.fillMaxSize(),
            scaleAmount = 0.55f // scale down for small card aspect layout
        )
    }
}
