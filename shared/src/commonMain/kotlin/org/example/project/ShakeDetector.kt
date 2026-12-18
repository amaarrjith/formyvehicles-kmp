package org.example.project

import androidx.compose.runtime.Composable

/**
 * Listens for device shake gestures while [enabled] is true and invokes [onShake].
 */
@Composable
expect fun RememberShakeDetector(
    enabled: Boolean,
    onShake: () -> Unit
)

@Composable
expect fun rememberDialer(): (String) -> Unit

@Composable
expect fun rememberCallPermissionRequester(): () -> Unit

@Composable
expect fun rememberBackgroundShakeSosController(): (Boolean) -> Unit
