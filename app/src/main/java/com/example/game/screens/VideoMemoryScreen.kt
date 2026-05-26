package com.example.game.screens

import android.net.Uri
import android.widget.VideoView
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.game.R

@Composable
fun VideoMemoryScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    val videoUri = remember {

        Uri.parse(
            "android.resource://${context.packageName}/${R.raw.tutorial_memory}"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Fragmento 0 - Despertar",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )

        AndroidView(
            factory = {

                VideoView(it).apply {

                    setVideoURI(videoUri)

                    start()
                }
            },

            modifier = Modifier
                .padding(top = 24.dp)
                .width(320.dp)
        )

        Button(
            onClick = onBackClick,

            modifier = Modifier
                .padding(top = 24.dp)
                .width(220.dp)
        ) {

            Text(text = "Volver")
        }
    }
}