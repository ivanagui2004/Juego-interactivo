package com.example.game.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.game.utils.saveMemoryImage

@Composable
fun CameraScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var capturedImage by remember {
        mutableStateOf<Bitmap?>(null)
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            hasCameraPermission = isGranted
        }

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            capturedImage = bitmap
            if (bitmap != null) {

                saveMemoryImage(
                    context = context,
                    bitmap = bitmap
                )
            }
        }


    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFBDE7FF))
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.15f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Cámara de recuerdos",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF102A43)
            )

            Text(
                text = "Captura recuerdos del mundo real",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF102A43),
                modifier = Modifier.padding(top = 12.dp)
            )

            Box(
                modifier = Modifier
                    .padding(top = 32.dp)
                    .size(280.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.15f)),

                contentAlignment = Alignment.Center
            ) {

                if (capturedImage != null) {

                    Image(
                        bitmap = capturedImage!!.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )

                } else {

                    Text(
                        text = "No hay recuerdos capturados",
                        color = Color(0xFF102A43)
                    )
                }
            }

            Button(
                onClick = {

                    if (hasCameraPermission) {

                        cameraLauncher.launch(null)

                    } else {

                        permissionLauncher.launch(
                            Manifest.permission.CAMERA
                        )
                    }
                },

                modifier = Modifier
                    .padding(top = 32.dp)
                    .width(260.dp)
            ) {

                Text(text = "Capturar recuerdo")
            }

            Button(
                onClick = onBackClick,

                modifier = Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth(0.5f)
            ) {

                Text(text = "Volver")
            }
        }
    }
}