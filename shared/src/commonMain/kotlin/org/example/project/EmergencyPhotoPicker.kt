package org.example.project

import androidx.compose.runtime.Composable

internal const val MAX_EMERGENCY_PHOTO_SIZE = 1200

internal enum class EmergencyPhotoSource {
    Camera,
    Gallery
}

@Composable
internal expect fun rememberEmergencyPhotoPicker(
    onPhotoPicked: (ByteArray) -> Unit,
    onError: (String) -> Unit
): (EmergencyPhotoSource) -> Unit
