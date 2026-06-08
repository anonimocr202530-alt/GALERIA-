package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainActivityViewModel
import com.example.ui.theme.*
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddMediaScreen(
    viewModel: MainActivityViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Input States
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedLocation by remember { mutableStateOf("Aldea de la Hoja") }
    var selectedRank by remember { mutableStateOf("B-Rank") }
    var selectedUri by remember { mutableStateOf<String?>(null) }
    var isVideo by remember { mutableStateOf(false) }

    // Summoning Game States
    var summoningProgress by remember { mutableStateOf(0) } // 0 to 3
    var summonedSuccessfully by remember { mutableStateOf(false) }
    var summonPuffActive by remember { mutableStateOf(false) }
    var selectedSealName by remember { mutableStateOf("") }
    
    val sealCodes = listOf("Tigre", "Liebre", "Dragón")

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri.toString()
            isVideo = uri.toString().contains("video", ignoreCase = true)
            Toast.makeText(context, "¡Imagen cargada con éxito!", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // App top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .background(CharcoalBlue, CircleShape)
                    .testTag("add_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = "Back back",
                    tint = Color.White
                )
            }
            Text(
                text = "Invocación de Archivo",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = NarutoOrange
            )
            Box(modifier = Modifier.size(48.dp)) // spacer
        }

        // Subtext
        Text(
            text = "Escribe los detalles de la misión para archivar un pergamino ninja nuevo o invoca registros históricos usando sellos de manos.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            lineHeight = 17.sp
        )

        // Summon Scroll Container
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WoodenBrown.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Ficha de la Misión",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = NarutoOrange,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nombre del Registro", color = WoodenBrown) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NarutoOrange,
                        unfocusedBorderColor = WoodenBrown.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_title_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Bitácora de Sucesos", color = WoodenBrown) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NarutoOrange,
                        unfocusedBorderColor = WoodenBrown.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("add_desc_input"),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Location selector row
                Text("Área Geográfica de Konoha:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = WoodenBrown)
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val locations = listOf(
                        "Aldea de la Hoja",
                        "Monumento Hokage",
                        "Bosque de la Muerte",
                        "Valle del Fin",
                        "Ramen Ichiraku",
                        "Campo de Entrenamiento"
                    )
                    for (loc in locations) {
                        val isSel = selectedLocation == loc
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedLocation = loc },
                            label = { Text(loc, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NarutoOrange,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mission Rank
                Text("Nivel de Peligro (Mission Rank):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = WoodenBrown)
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val ranks = listOf("D-Rank", "C-Rank", "B-Rank", "A-Rank", "S-Rank")
                    for (rnk in ranks) {
                        val isSel = selectedRank == rnk
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedRank = rnk },
                            label = { Text(rnk, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CharcoalBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Media Selector Selector Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, WoodenBrown.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sello Fotográfico / Archivo Multimedia",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = NarutoOrange,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (selectedUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Ready", tint = KonohaGreen, modifier = Modifier.size(42.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Archivo cargado: ${if (selectedUri?.startsWith("img_") == true) "Sello de Invocación" else "Archivo Externo"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { selectedUri = null; summonedSuccessfully = false },
                                colors = ButtonDefaults.buttonColors(containerColor = SharinganRed)
                            ) {
                                Text("Quitar de la ranura", fontSize = 10.sp)
                            }
                        }
                    }
                } else {
                    // System File upload picker
                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = WoodenBrown, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_image_button")
                    ) {
                        Icon(imageVector = Icons.Outlined.Photo, contentDescription = "Camera")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Subir foto/video de Galería Local", fontSize = 13.sp)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("O TAMBIÉN:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = WoodenBrown.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(8.dp))

                    // THE KUCHIYOSE NO JUTSU MINI-GAME CENTER
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CharcoalBlue),
                        border = BorderStroke(1.5.dp, NarutoOrange),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "KUCHIYOSE NO JUTSU",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Toca sellos de manos en orden para invocar una ilustración de la Hoja",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 2.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Hand Seal Sequence buttons to tap-cast summoning jutsu!
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                val seals = listOf("Tigre", "Liebre", "Dragón")
                                for (index in seals.indices) {
                                    val seal = seals[index]
                                    val isPastPressed = summoningProgress > index
                                    val isCurrentActive = summoningProgress == index

                                    Button(
                                        onClick = {
                                            if (isCurrentActive) {
                                                summoningProgress++
                                                Toast.makeText(context, "¡Sello de $seal canalizado!", Toast.LENGTH_SHORT).show()
                                                if (summoningProgress == 3) {
                                                    // Instant summon smoke puff effect trigger!
                                                    summonPuffActive = true
                                                    
                                                    // Choose a random preseeded high-res anime illustration!
                                                    val randomImgIdx = Random.nextInt(4)
                                                    val chosenRes = when (randomImgIdx) {
                                                        0 -> "img_konoha_village"
                                                        1 -> "img_ichiraku_ramen"
                                                        2 -> "img_training_ground"
                                                        else -> "img_valley_of_end"
                                                     }
                                                    
                                                    selectedUri = chosenRes
                                                    summonedSuccessfully = true
                                                    summonPuffActive = false
                                                }
                                            } else {
                                                // Reset because clicked out of sequence!
                                                summoningProgress = 0
                                                Toast.makeText(context, "¡Secuencia interrumpida! El chakra se dispersó.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isPastPressed) NarutoOrange else if (isCurrentActive) ChakraBlue else Color.Black.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier.size(56.dp),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text(
                                            text = seal.substring(0, 3).uppercase(),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (summoningProgress == 0) "Comienza tocando el primer sello TIGRE..." 
                                       else "Siguiente sello: " + sealCodes.getOrNull(summoningProgress) + "...",
                                color = ChakraBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Trigger Final Submit Scroll Save!
        Button(
            onClick = {
                if (selectedUri == null) {
                    Toast.makeText(context, "Por favor inyecta una foto o realiza la invocación de sello.", Toast.LENGTH_LONG).show()
                } else {
                    // Save and cost CP
                    val calculatedChakraIncr = when(selectedRank) {
                        "S-Rank" -> 160
                        "A-Rank" -> 120
                        "B-Rank" -> 80
                        "C-Rank" -> 50
                        else -> 20
                    }
                    
                    viewModel.addMediaItem(
                        title = title,
                        description = description,
                        uri = selectedUri!!,
                        isVideo = isVideo,
                        location = selectedLocation,
                        rank = selectedRank,
                        jutsu = "None",
                        cost = calculatedChakraIncr
                    )
                    Toast.makeText(context, "¡Invocación completa! El pergamino se ha archivado.", Toast.LENGTH_LONG).show()
                    onBackClick()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NarutoOrange, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 48.dp)
                .height(48.dp)
                .testTag("submit_summon_button")
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = "Save scroll item")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Inscribir en los Registros de Konoha", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}
