package org.example.project

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.img_bike_glamour
import formyvehiclesai.shared.generated.resources.img_car_swift
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.example.project.data.model.UserVehicle
import org.example.project.data.model.VehicleImageDto
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.model.VehiclePhoto
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.painterResource
import coil3.compose.AsyncImage
import formyvehiclesai.shared.generated.resources.bike_placeholder
import formyvehiclesai.shared.generated.resources.car_placeholder

internal fun UserVehicle.isBike() = vehicleType.name.let { type ->
    type.contains("Bike", ignoreCase = true) ||
        type.contains("Two", ignoreCase = true) ||
        type.contains("Scooter", ignoreCase = true)
}

@Composable
internal fun VehicleThumbnail(
    vehicle: UserVehicle,
    useBikePlaceholder: Boolean,
    modifier: Modifier = Modifier
) {
    val placeholder = painterResource(
        if (useBikePlaceholder)
            Res.drawable.bike_placeholder
        else
            Res.drawable.car_placeholder
    )

    AsyncImage(
        model = vehicle.imageUrl?.takeIf { it.isNotBlank() },
        contentDescription = vehicle.vehicleModel.name,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentScale = if (useBikePlaceholder)
            ContentScale.Fit
        else
            ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White)
    )
}
