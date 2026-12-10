package org.example.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.uikit.LocalUIViewController
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSItemProvider
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
import platform.UIKit.UIModalPresentationFullScreen
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.darwin.NSObject
import platform.posix.memcpy
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun rememberEmergencyPhotoPicker(
    onPhotoPicked: (ByteArray) -> Unit,
    onError: (String) -> Unit
): (EmergencyPhotoSource) -> Unit {
    val controller = LocalUIViewController.current
    val scope = rememberCoroutineScope()
    val currentOnPhotoPicked = rememberUpdatedState(onPhotoPicked)
    val currentOnError = rememberUpdatedState(onError)
    val pickerDelegate = remember(scope) {
        object : NSObject(), UIImagePickerControllerDelegateProtocol,
            UINavigationControllerDelegateProtocol, PHPickerViewControllerDelegateProtocol {
            private var photoLoadJob: Job? = null

            override fun imagePickerController(
                picker: UIImagePickerController,
                didFinishPickingMediaWithInfo: Map<Any?, *>
            ) {
                picker.dismissViewControllerAnimated(true, completion = null)
                loadPhoto { didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage }
            }

            override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
                picker.dismissViewControllerAnimated(true, completion = null)
            }

            override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
                picker.dismissViewControllerAnimated(true, completion = null)
                val result = didFinishPicking.firstOrNull() as? PHPickerResult ?: return
                loadPhoto { result.itemProvider.loadPhoto() }
            }

            private fun loadPhoto(loadImage: suspend () -> UIImage?) {
                photoLoadJob?.cancel()
                photoLoadJob = scope.launch {
                    val photo = withContext(Dispatchers.Default) { loadImage()?.toEmergencyPhoto() }
                    if (photo == null) {
                        currentOnError.value("Could not open this photo.")
                    } else {
                        currentOnPhotoPicked.value(photo)
                    }
                }
            }
        }
    }

    return pickPhoto@{ source ->
        if (controller.presentedViewController != null) return@pickPhoto

        val picker = when (source) {
            EmergencyPhotoSource.Camera -> {
                if (!UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceTypeCamera)) {
                    onError("Camera is unavailable on this device.")
                    return@pickPhoto
                }
                val authorization = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
                if (authorization == AVAuthorizationStatusDenied || authorization == AVAuthorizationStatusRestricted) {
                    onError("Allow camera access in Settings to take a photo.")
                    return@pickPhoto
                }
                UIImagePickerController().apply {
                    sourceType = UIImagePickerControllerSourceTypeCamera
                    modalPresentationStyle = UIModalPresentationFullScreen
                    delegate = pickerDelegate
                }
            }
            EmergencyPhotoSource.Gallery -> {
                val configuration = PHPickerConfiguration().apply {
                    filter = PHPickerFilter.imagesFilter
                    selectionLimit = 1
                }
                PHPickerViewController(configuration).apply { delegate = pickerDelegate }
            }
        }
        controller.presentViewController(picker, animated = true, completion = null)
    }
}

@OptIn(ExperimentalForeignApi::class)
private suspend fun NSItemProvider.loadPhoto(): UIImage? = suspendCancellableCoroutine { continuation ->
    val progress = loadDataRepresentationForTypeIdentifier(UTTypeImage.identifier) { data, _ ->
        continuation.resume(data?.let { UIImage.imageWithData(it) })
    }
    continuation.invokeOnCancellation { progress.cancel() }
}

@OptIn(ExperimentalForeignApi::class)
private fun UIImage.toEmergencyPhoto(): ByteArray? = size.useContents {
    if (width <= 0.0 || height <= 0.0) return@useContents null
    val scale = (MAX_EMERGENCY_PHOTO_SIZE / maxOf(width, height)).coerceAtMost(1.0)
    val targetWidth = (width * scale).coerceAtLeast(1.0)
    val targetHeight = (height * scale).coerceAtLeast(1.0)
    val format = UIGraphicsImageRendererFormat().apply {
        this.scale = 1.0
        opaque = true
    }
    val renderer = UIGraphicsImageRenderer(CGSizeMake(targetWidth, targetHeight), format)
    val data = renderer.JPEGDataWithCompressionQuality(0.85) {
        drawInRect(CGRectMake(0.0, 0.0, targetWidth, targetHeight))
    }
    ByteArray(data.length.toInt()).also { bytes ->
        if (bytes.isNotEmpty()) {
            bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
        }
    }.takeIf { it.isNotEmpty() }
}
