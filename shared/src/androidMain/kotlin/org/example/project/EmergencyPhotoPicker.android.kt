package org.example.project

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
internal actual fun rememberEmergencyPhotoPicker(
    onPhotoPicked: (ByteArray) -> Unit,
    onError: (String) -> Unit
): (EmergencyPhotoSource) -> Unit {
    val context = LocalContext.current
    val photoDirectory = File(context.cacheDir, "emergency-photos")
    val scope = rememberCoroutineScope()
    var pendingFileName by rememberSaveable { mutableStateOf<String?>(null) }
    var photoLoadJob by remember { mutableStateOf<Job?>(null) }

    fun loadPhoto(uri: Uri, capturedFile: File? = null) {
        photoLoadJob?.cancel()
        photoLoadJob = scope.launch {
            try {
                val photo = withContext(Dispatchers.IO) {
                    runCatching { readEmergencyPhoto(context.contentResolver, uri) }.getOrNull()
                }
                if (photo == null) {
                    onError("Could not open this photo.")
                } else {
                    onPhotoPicked(photo)
                }
            } finally {
                capturedFile?.delete()
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { loadPhoto(it) }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val file = pendingFileName?.let { File(photoDirectory, it) }
        pendingFileName = null
        if (file != null && saved) {
            loadPhoto(Uri.fromFile(file), capturedFile = file)
        } else {
            file?.delete()
        }
    }

    return { source ->
        when (source) {
            EmergencyPhotoSource.Camera -> {
                if (pendingFileName == null) {
                    val result = runCatching {
                        photoDirectory.mkdirs()
                        val file = File.createTempFile("capture-", ".jpg", photoDirectory)
                        pendingFileName = file.name
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.emergencyphotos", file)
                        cameraLauncher.launch(uri)
                    }
                    if (result.isFailure) {
                        pendingFileName?.let { File(photoDirectory, it).delete() }
                        pendingFileName = null
                        onError("Could not open the camera.")
                    }
                }
            }
            EmergencyPhotoSource.Gallery -> {
                val result = runCatching {
                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
                if (result.isFailure) {
                    onError("Could not open the gallery.")
                }
            }
        }
    }
}

private fun readEmergencyPhoto(resolver: ContentResolver, uri: Uri): ByteArray? {
    val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(resolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val scale = photoScale(info.size.width, info.size.height)
            if (scale < 1.0) {
                decoder.setTargetSize(
                    (info.size.width * scale).roundToInt().coerceAtLeast(1),
                    (info.size.height * scale).roundToInt().coerceAtLeast(1)
                )
            }
        }
    } else {
        decodeLegacyPhoto(resolver, uri) ?: return null
    }
    return ByteArrayOutputStream().use { output ->
        if (bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)) output.toByteArray() else null
    }
}

private fun photoScale(width: Int, height: Int): Double =
    (MAX_EMERGENCY_PHOTO_SIZE.toDouble() / maxOf(width, height)).coerceAtMost(1.0)

private fun decodeLegacyPhoto(resolver: ContentResolver, uri: Uri): Bitmap? {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    if (options.outWidth <= 0 || options.outHeight <= 0) return null

    options.inSampleSize = 1
    while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize >= MAX_EMERGENCY_PHOTO_SIZE * 2) {
        options.inSampleSize *= 2
    }
    options.inJustDecodeBounds = false
    val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
    val orientation = runCatching {
        resolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
    }.getOrNull()

    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.setRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.setRotate(270f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
    }
    val scale = photoScale(bitmap.width, bitmap.height).toFloat()
    matrix.postScale(scale, scale)
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}
