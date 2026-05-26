package com.example.game.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream

fun convertImageToJpg(
    imagePath: String
): String? {

    val originalFile = File(imagePath)

    if (!originalFile.exists()) {
        return null
    }

    val bitmap =
        BitmapFactory.decodeFile(originalFile.absolutePath)
            ?: return null

    val newFile = File(
        originalFile.parent,
        "converted_${System.currentTimeMillis()}.jpg"
    )

    val outputStream =
        FileOutputStream(newFile)

    bitmap.compress(
        Bitmap.CompressFormat.JPEG,
        90,
        outputStream
    )

    outputStream.flush()
    outputStream.close()

    return newFile.absolutePath
}

fun convertImageToPng(
    imagePath: String
): String? {

    val originalFile = File(imagePath)

    if (!originalFile.exists()) {
        return null
    }

    val bitmap =
        BitmapFactory.decodeFile(originalFile.absolutePath)
            ?: return null

    val newFile = File(
        originalFile.parent,
        "converted_${System.currentTimeMillis()}.png"
    )

    val outputStream =
        FileOutputStream(newFile)

    bitmap.compress(
        Bitmap.CompressFormat.PNG,
        100,
        outputStream
    )

    outputStream.flush()
    outputStream.close()

    return newFile.absolutePath
}