package com.example.game.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun UnlockablesScreen(
    onBackClick: () -> Unit,
    onTutorialVideoClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFBDE7FF))
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Recuerdos desbloqueables",
            style = MaterialTheme.typography.headlineLarge,
            color = Color(0xFF102A43),

            modifier = Modifier.padding(top = 16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp),

            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Fragmento 0 - Despertar",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Un recuerdo sobre cómo moverse por el mundo.",
                    modifier = Modifier.padding(top = 8.dp)
                )

                Button(
                    onClick = onTutorialVideoClick,

                    modifier = Modifier
                        .padding(top = 16.dp)
                        .width(220.dp)
                ) {

                    Text(text = "Reproducir recuerdo")
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),

            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "????",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Recuerdo bloqueado.",
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Button(
            onClick = onBackClick,

            modifier = Modifier
                .padding(top = 32.dp)
                .width(220.dp)
        ) {

            Text(text = "Volver")
        }
    }
}