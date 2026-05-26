package com.example.game.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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

@Composable
fun MemoriesScreen(
    onBackClick: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onUnlockablesClick: () -> Unit,
    modifier: Modifier = Modifier
){

    Column(
        modifier = modifier
            .background(Color(0xFFBDE7FF))
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Recuerdos",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF102A43)
        )

        Button(
            onClick = onCameraClick,
            modifier = Modifier
                .width(240.dp)
                .padding(top = 32.dp)
        ) {
            Text(text = "Cámara")
        }

        Button(
            onClick = onGalleryClick,
            modifier = Modifier
                .width(240.dp)
                .padding(top = 12.dp)
        ) {
            Text(text = "Galería")
        }

        Button(
            onClick = onUnlockablesClick,
            modifier = Modifier
                .width(240.dp)
                .padding(top = 12.dp)
        ) {
            Text(text = "Recuerdos desbloqueables")
        }

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .width(240.dp)
                .padding(top = 24.dp)
        ) {
            Text(text = "Volver")
        }
    }
}