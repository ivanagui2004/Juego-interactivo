package com.example.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.game.ui.theme.GameTheme
import androidx.compose.foundation.layout.width
import com.example.game.AppScreen.*
import com.example.game.screens.MainMenuScreen
import com.example.game.screens.PlatformerGameScreen
import com.example.game.screens.CameraScreen
import com.example.game.screens.MemoriesScreen
import com.example.game.screens.GalleryScreen
import com.example.game.screens.UnlockablesScreen
import com.example.game.screens.VideoMemoryScreen

private enum class AppScreen {
    MainMenu,
    Game,
    Skins,
    Memories,
    Camera,
    Gallery,
    Unlockables,
    VideoMemory
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GameTheme {
                var currentScreen by remember {
                    mutableStateOf(AppScreen.MainMenu)
                }
                val context = LocalContext.current

                var totalCoins by remember {
                    mutableStateOf(loadTotalCoins(context))
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    when (currentScreen) {
                        MainMenu -> {
                            MainMenuScreen(
                                totalCoins = totalCoins,
                                onPlayClick = {
                                    currentScreen = Game
                                },
                                onSkinsClick = {
                                    currentScreen = Skins
                                },
                                onMemoriesClick = {
                                    currentScreen = Memories
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }

                        Game -> {
                            PlatformerGameScreen(
                                onExitToMenu = {
                                    currentScreen = MainMenu
                                },
                                onCoinsEarned = { coinsEarned ->
                                    totalCoins += coinsEarned
                                    saveTotalCoins(context, totalCoins)
                                },

                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )

                        }

                        Skins -> {
                            SkinsScreen(
                                onBackClick = {
                                    currentScreen = MainMenu
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }
                        Memories -> {
                            MemoriesScreen(
                                onBackClick = {
                                    currentScreen = MainMenu
                                },
                                onCameraClick = {
                                    currentScreen = Camera
                                },
                                onGalleryClick = {
                                    currentScreen = Gallery
                                },
                                onUnlockablesClick = {
                                    currentScreen = Unlockables
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }
                        Camera -> {
                            CameraScreen(
                                onBackClick = {
                                    currentScreen = Memories
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }
                        Gallery -> {
                            GalleryScreen(
                                onBackClick = {
                                    currentScreen = Memories
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }

                        Unlockables -> {
                            UnlockablesScreen(
                                onBackClick = {
                                    currentScreen = Memories
                                },
                                onTutorialVideoClick = {
                                    currentScreen = VideoMemory
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }

                        VideoMemory -> {

                            VideoMemoryScreen(

                                onBackClick = {

                                    currentScreen = Unlockables
                                },

                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFFBDE7FF))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Skins",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF102A43)
        )

        Text(
            text = "Pronto desbloquearemos skins con monedas.",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF102A43),
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
        )

        Button(
            onClick = onBackClick
        ) {
            Text(text = "Volver")
        }
    }
}

private fun loadTotalCoins(context: Context): Int {
    val preferences = context.getSharedPreferences(
        "platformer_game",
        Context.MODE_PRIVATE
    )

    return preferences.getInt("total_coins", 0)
}

private fun saveTotalCoins(
    context: Context,
    totalCoins: Int
) {
    val preferences = context.getSharedPreferences(
        "platformer_game",
        Context.MODE_PRIVATE
    )

    preferences.edit()
        .putInt("total_coins", totalCoins)
        .apply()
}


