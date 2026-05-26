package com.example.game.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.game.utils.convertImageToJpg
import com.example.game.utils.convertImageToPng
import java.io.File
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Row


@Composable
fun GalleryScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    var selectedImagePath by remember {
        mutableStateOf<String?>(null)
    }

    val memoriesFolder = File(
        context.filesDir,
        "memories"
    )

    var refreshTrigger by remember {
        mutableStateOf(0)
    }

    val memoryFiles = remember(refreshTrigger) {

        if (memoriesFolder.exists()) {

            memoriesFolder.listFiles()?.toList()
                ?: emptyList()

        } else {

            emptyList()
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFBDE7FF))
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),

            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Galería de recuerdos",
                style = MaterialTheme.typography.headlineLarge,
                color = Color(0xFF102A43)
            )

            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .width(40.dp)
                    .aspectRatio(1f)
                    .background(
                        color = Color(0xFFCC4444),
                        shape = CircleShape
                    )
                    .clickable {

                        memoryFiles.forEach {

                            it.delete()
                        }

                        selectedImagePath = null

                        refreshTrigger++
                    },

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "🗑",
                    color = Color.White
                )
            }
        }

        if (memoryFiles.isEmpty()) {

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "Todavía no hay recuerdos guardados.",
                    color = Color(0xFF102A43)
                )
            }

        } else {

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),

                modifier = Modifier
                    .weight(1f)
                    .padding(top = 24.dp),

                contentPadding = PaddingValues(
                    bottom = 24.dp
                ),

                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                items(memoryFiles) { file ->

                    val bitmap =
                        BitmapFactory.decodeFile(file.absolutePath)

                    bitmap?.let {

                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = null,

                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {

                                    selectedImagePath =
                                        file.absolutePath
                                }
                        )
                    }
                }
            }
        }

        selectedImagePath?.let { imagePath ->

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {

                Text(
                    text = "Imagen seleccionada",
                    color = Color(0xFF102A43)
                )
                Button(
                    onClick = {

                        File(imagePath).delete()

                        selectedImagePath = null

                        refreshTrigger++
                    },

                    modifier = Modifier
                        .padding(top = 12.dp)
                        .width(220.dp)
                ) {

                    Text(text = "Borrar imagen")
                }

                Button(
                    onClick = {

                        convertImageToJpg(imagePath)

                        selectedImagePath = null

                        refreshTrigger++
                    },

                    modifier = Modifier
                        .padding(top = 12.dp)
                        .width(220.dp)
                ) {

                    Text(text = "Guardar como JPG")
                }

                Button(
                    onClick = {

                        convertImageToPng(imagePath)

                        selectedImagePath = null

                        refreshTrigger++
                    },

                    modifier = Modifier
                        .padding(top = 12.dp)
                        .width(220.dp)
                ) {

                    Text(text = "Guardar como PNG")
                }
            }
        }

        Button(
            onClick = onBackClick,

            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 16.dp)
                .width(220.dp)
        ) {

            Text(text = "Volver")
        }
    }
}