package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.MainActivityViewModel
import com.example.ui.screens.AddMediaScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.MediaDetailScreen
import com.example.ui.theme.MyApplicationTheme

// Simple, extremely robust Back stack sealed screen coordinate state
sealed class ShinobiScreen {
    object Gallery : ShinobiScreen()
    object Detail : ShinobiScreen()
    object AddMedia : ShinobiScreen()
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge to Edge capability is MANDATORY
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf<ShinobiScreen>(ShinobiScreen.Gallery) }
                
                // Track back actions easily
                BackHandler(enabled = currentScreen != ShinobiScreen.Gallery) {
                    currentScreen = ShinobiScreen.Gallery
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // High quality slide transitions between Shinobi screens
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                if (targetState == ShinobiScreen.Gallery) {
                                    (slideInHorizontally { width -> -width } + fadeIn())
                                        .togetherWith(slideOutHorizontally { width -> width } + fadeOut())
                                } else {
                                    (slideInHorizontally { width -> width } + fadeIn())
                                        .togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
                                }
                            },
                            label = "shinobi_navigation"
                        ) { screen ->
                            when (screen) {
                                is ShinobiScreen.Gallery -> {
                                    GalleryScreen(
                                        viewModel = viewModel,
                                        onMediaClick = { clickedItem ->
                                            viewModel.setActiveMediaItem(clickedItem)
                                            currentScreen = ShinobiScreen.Detail
                                        },
                                        onAddNewClick = {
                                            currentScreen = ShinobiScreen.AddMedia
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                is ShinobiScreen.Detail -> {
                                    MediaDetailScreen(
                                        viewModel = viewModel,
                                        onBackClick = {
                                            viewModel.setActiveMediaItem(null)
                                            currentScreen = ShinobiScreen.Gallery
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                is ShinobiScreen.AddMedia -> {
                                    AddMediaScreen(
                                        viewModel = viewModel,
                                        onBackClick = {
                                            currentScreen = ShinobiScreen.Gallery
                                        },
                                        modifier = Modifier.fillMaxSize()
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
