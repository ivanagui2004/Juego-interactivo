package com.example.game.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.game.R

@Composable
fun MainMenuScreen(
    totalCoins: Int,
    onPlayClick: () -> Unit,
    onSkinsClick: () -> Unit,
    onMemoriesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var playerName by remember {
        mutableStateOf("")
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFBDE7FF))
    ) {
        Image(
            painter = painterResource(id = R.drawable.main_menu_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.18f))
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Monedas: $totalCoins",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF05070A)
            )
        }
        TextField(
            value = playerName,

            onValueChange = {
                playerName = it
            },
            singleLine = true,
            label = {
                Text("Jugador")
            },

            modifier = Modifier
                .width(150.dp)
                .align(Alignment.TopStart)
                .padding(
                    start = 16.dp,
                    top = 48.dp
                )
                .background(Color.White.copy(alpha = 0.85f))
        )

        Text(
            text = "Recuerdos Flotantes",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF05070A),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 260.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 24.dp, end = 24.dp, bottom = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Button(
                onClick = onPlayClick,
                modifier = Modifier
                    .width(220.dp)
                    .padding(bottom = 12.dp)
            ) {
                Text(text = "Jugar")
            }

            Button(
                onClick = onSkinsClick,
                modifier = Modifier.width(220.dp)
            ) {
                Text(text = "Skins")
            }
            Button(
                onClick = onMemoriesClick,
                modifier = Modifier
                    .width(220.dp)
                    .padding(top = 12.dp)
            ) {
                Text(text = "Recuerdos")
            }
        }
    }
}
