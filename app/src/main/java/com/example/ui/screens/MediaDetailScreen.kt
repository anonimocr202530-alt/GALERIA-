package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaItem
import com.example.ui.MainActivityViewModel
import com.example.ui.components.NinjaHandSealSequence
import com.example.ui.components.JutsuOverlayFilter
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MediaDetailScreen(
    viewModel: MainActivityViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeItem by viewModel.activeMediaItem.collectAsState()
    val chakraPool by viewModel.chakraPool.collectAsState()
    val context = LocalContext.current

    // Hand seal casting game mini state
    var castingJutsuName by remember { mutableStateOf<String?>(null) }
    var castingChakraCost by remember { mutableStateOf(0) }
    var enteredSeals = remember { mutableStateListOf<String>() }
    var statusMessage by remember { mutableStateOf("¡Realiza el entrenamiento de Sellos de Manos para activar el Jutsu!") }

    val currentItem = activeItem ?: return

    val rankColor = when (currentItem.ninjaRank) {
        "S-Rank" -> Color(0xFFFFD700)
        "A-Rank" -> Color(0xFFFF4081)
        "B-Rank" -> ChakraBlue
        "C-Rank" -> KonohaGreen
        "D-Rank" -> Color(0xFFCD7F32)
        else -> MaterialTheme.colorScheme.outline
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Transparent themed Action bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .background(CharcoalBlue, CircleShape)
                    .testTag("detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = "Back back",
                    tint = Color.White
                )
            }
            Text(
                text = "Archivo Ninja #${currentItem.id}",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NarutoOrange
            )
            IconButton(
                onClick = { viewModel.toggleFavorite(currentItem) },
                modifier = Modifier
                    .background(CharcoalBlue, CircleShape)
                    .testTag("detail_fav_button")
            ) {
                Icon(
                    imageVector = if (currentItem.favorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Fav heart icon",
                    tint = if (currentItem.favorite) SharinganRed else Color.White
                )
            }
        }

        // Fullscreen dynamic viewport showing image and applied filters
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .padding(horizontal = 12.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, if (currentItem.favorite) SharinganRed else rankColor.copy(alpha = 0.6f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val drawableId = remember(currentItem.mediaUri) {
                    context.resources.getIdentifier(currentItem.mediaUri, "drawable", context.packageName)
                }

                // Support Shadow Clones visual layout multiplication!
                val hasKageBunshin = currentItem.jutsufilter.equals("KageBunshin", ignoreCase = true)
                if (hasKageBunshin) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        for (i in 0 until 3) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(1.dp, SharinganRed.copy(alpha = 0.2f))
                            ) {
                                SingleViewportMedia(currentItem = currentItem, drawableId = drawableId)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SharinganRed)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Kage Bunshin: Trío de Clones", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    SingleViewportMedia(currentItem = currentItem, drawableId = drawableId)
                }

                // Active Jutsu Tag overlay
                if (currentItem.jutsufilter != "None") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NarutoOrange)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Jutsu: ${currentItem.jutsufilter}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mission Log metadata Scroll card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = BorderStroke(1.dp, WoodenBrown.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentItem.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Rank label
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(rankColor.copy(alpha = 0.15f))
                            .border(1.5.dp, rankColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = currentItem.ninjaRank,
                            color = rankColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Location line
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Location", tint = NarutoOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = currentItem.location,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Scroll parchment description body
                Text(
                    text = currentItem.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Technical diagnostic data row
                Divider(color = WoodenBrown.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gasto Chakra de Invocación: ${currentItem.chakraCost} CP",
                        fontSize = 11.sp,
                        color = ChakraBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fecha: " + java.text.DateFormat.getDateInstance().format(currentItem.timestamp),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Interacting Jutsu Wheel / Casting center
        Text(
            text = "CANALIZACIÓN DE JUTSUS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = NarutoOrange,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            colors = CardDefaults.cardColors(containerColor = CharcoalBlue),
            border = BorderStroke(2.dp, WoodenBrown),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // If we are currently casting/playing a hand-seal sequences
                if (castingJutsuName != null) {
                    Text(
                        text = "Sellos para activar: $castingJutsuName (${castingChakraCost} CP)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = statusMessage,
                        fontSize = 12.sp,
                        color = ChakraBlue,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress displaying current typed seals
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val seqLen = 3
                        for (i in 0 until seqLen) {
                            val seal = enteredSeals.getOrNull(i)
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (seal != null) NarutoOrange else Color.Black.copy(alpha = 0.5f))
                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = seal?.first()?.toString()?.uppercase() ?: "",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Virtual Keyboard selector to tap-cast hand signs!
                    NinjaHandSealSequence(
                        activeSeals = enteredSeals,
                        onSealClick = { sealClicked ->
                            if (enteredSeals.size < 3) {
                                enteredSeals.add(sealClicked)
                                
                                // Perform a cute update check
                                val randomCorrectSeq = listOf("Liebre", "Carnero", "Pájaro", "Serpiente", "Tigre", "Dragón")
                                val formulaCheck = (sealClicked.length % 2 == 0) // random virtual check success
                                
                                if (enteredSeals.size == 3) {
                                    // Sequence complete, implement Jutsu application outcome!
                                    val success = viewModel.applyJutsuToActive(castingJutsuName!!, castingChakraCost)
                                    if (success) {
                                        Toast.makeText(context, "¡Jutsu de $castingJutsuName Activado!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "¡Chakra insuficiente! El jutsu falló.", Toast.LENGTH_SHORT).show()
                                    }
                                    // Reset cast state
                                    castingJutsuName = null
                                } else {
                                    statusMessage = "¡Concentrando energía! Sello ${enteredSeals.size}/3 canalizado..."
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = { castingJutsuName = null }
                        ) {
                            Text("Cancelar Invocación", color = SharinganRed)
                        }
                    }
                } else {
                    // Core Jutsu selector options
                    Text(
                        text = "Elige un Jutsu de filtro para inyectarle chakra al pergamino:",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 2x2 wrapping grid of beautiful Jutsu channelers
                    FlowRow(
                        maxItemsInEachRow = 3,
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val jutsuCatalog = listOf(
                            Triple("Sharingan", 40, Icons.Default.Visibility),
                            Triple("Rasengan", 55, Icons.Default.Loop),
                            Triple("Chidori", 50, Icons.Default.FlashOn),
                            Triple("Byakugan", 35, Icons.Default.RemoveRedEye),
                            Triple("Katon", 45, Icons.Default.Whatshot),
                            Triple("Mokuton", 30, Icons.Default.Yard),
                            Triple("KageBunshin", 65, Icons.Default.People)
                        )

                        for ((jName, cpCost, icon) in jutsuCatalog) {
                            val hasChakra = chakraPool >= cpCost
                            Button(
                                onClick = {
                                    castingJutsuName = jName
                                    castingChakraCost = cpCost
                                    enteredSeals.clear()
                                    statusMessage = "Toca 3 sellos en secuencia rápida para canalizar el Jutsu de $jName!"
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currentItem.jutsufilter == jName) NarutoOrange else MaterialTheme.colorScheme.primary,
                                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                                ),
                                enabled = hasChakra,
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .padding(4.dp)
                                    .testTag("apply_jutsu_button_$jName")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("$jName ($cpCost CP)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (currentItem.jutsufilter != "None") {
                        Button(
                            onClick = {
                                viewModel.updateMediaItem(currentItem.copy(jutsufilter = "None"))
                                Toast.makeText(context, "Filtro Jutsu Disipado", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.4f)),
                            modifier = Modifier.testTag("dispel_jutsu_button")
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Disipar Técnica (Gentrify)", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Actions: Save Temporary or Delete Permanent
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            if (currentItem.id < 0) {
                Button(
                    onClick = {
                        viewModel.saveTemporaryMediaItem(currentItem)
                        Toast.makeText(context, "¡Registro oficializado e inscripto en Konoha!", Toast.LENGTH_SHORT).show()
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KonohaGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                        .testTag("save_temp_media_button")
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = "Save", tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Inscribir Pergamino en Konoha", fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                Button(
                    onClick = {
                        viewModel.deleteMediaItem(currentItem)
                        Toast.makeText(context, "Archivo eliminado de los registros de Konoha", Toast.LENGTH_SHORT).show()
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SharinganRed),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                        .testTag("delete_media_button")
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Desintegrar Registro con Amaterasu", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun SingleViewportMedia(currentItem: MediaItem, drawableId: Int) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (drawableId != 0) {
            Image(
                painter = painterResource(id = drawableId),
                contentDescription = currentItem.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = currentItem.mediaUri,
                contentDescription = currentItem.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = painterResource(id = android.R.drawable.ic_menu_gallery)
            )
        }

        // Apply active premium visual Jutsu Overlay Filter
        JutsuOverlayFilter(
            jutsufilter = currentItem.jutsufilter,
            modifier = Modifier.fillMaxSize()
        )
    }
}
