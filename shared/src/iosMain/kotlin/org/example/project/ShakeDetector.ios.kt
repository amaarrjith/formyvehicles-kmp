package org.example.project

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreMotion.CMMotionManager
import platform.Foundation.NSDate
import platform.Foundation.NSOperationQueue
import platform.Foundation.NSURL
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIApplication
import kotlin.math.sqrt

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun RememberShakeDetector(
    enabled: Boolean,
    onShake: () -> Unit
) {
    val currentOnShake = rememberUpdatedState(onShake)

    DisposableEffect(enabled) {
        if (!enabled) return@DisposableEffect onDispose {}

        val motionManager = CMMotionManager()
        if (!motionManager.isAccelerometerAvailable()) {
            return@DisposableEffect onDispose {}
        }

        var lastShakeTimeSec = 0.0
        motionManager.accelerometerUpdateInterval = 0.1
        motionManager.startAccelerometerUpdatesToQueue(NSOperationQueue.mainQueue) { data, _ ->
            val accel = data?.acceleration ?: return@startAccelerometerUpdatesToQueue
            val gForce = accel.useContents {
                sqrt(x * x + y * y + z * z)
            }
            if (gForce > 3.5) {
                val now = NSDate().timeIntervalSince1970
                if (now - lastShakeTimeSec > 1.5) {
                    lastShakeTimeSec = now
                    currentOnShake.value()
                }
            }
        }

        onDispose {
            motionManager.stopAccelerometerUpdates()
        }
    }
}

@Composable
actual fun rememberDialer(): (String) -> Unit = { phoneNumber ->
    val cleanNumber = phoneNumber.trim()
    if (cleanNumber.isNotEmpty()) {
        val url = NSURL.URLWithString("tel:$cleanNumber")
        if (url != null) {
            UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any?>(), null)
        }
    }
}

@Composable
actual fun rememberCallPermissionRequester(): () -> Unit = {}

@Composable
actual fun rememberBackgroundShakeSosController(): (Boolean) -> Unit = {}
