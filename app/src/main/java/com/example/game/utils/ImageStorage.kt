package com.example.game.utils

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

fun saveMemoryImage(
    context: Context,
    bitmap: Bitmap
): String {

    val memoriesFolder = File(
        context.filesDir,
        "memories"
    )

    if (!memoriesFolder.exists()) {
        memoriesFolder.mkdirs()
    }

    val fileName =
        "memory_${System.currentTimeMillis()}.png"

    val imageFile = File(
        memoriesFolder,
        fileName
    )

    val outputStream =
        FileOutputStream(imageFile)

    bitmap.compress(
        Bitmap.CompressFormat.PNG,
        100,
        outputStream
    )

    outputStream.flush()
    outputStream.close()

    return imageFile.absolutePath
}