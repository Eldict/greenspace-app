package com.example.greenspace.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Makes an empty photo file inside the app and returns a Uri the camera app can write to.
// Each photo gets a new name (the time in milliseconds), so an old photo is never shown by mistake.
fun createPlantPhotoUri(context: Context): Uri {
    val photoFolder = File(context.filesDir, "plant_photos")
    photoFolder.mkdirs()
    val photoFile = File(photoFolder, "plant_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
}
