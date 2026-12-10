package org.example.project

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_chevron_left_figma
import formyvehiclesai.shared.generated.resources.ic_radio_checked
import formyvehiclesai.shared.generated.resources.ic_radio_unchecked
import org.example.project.data.model.UserVehicle
import org.example.project.data.model.VehicleImageRequest
import org.example.project.data.model.VehiclePhoto
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun VehicleSelectionCard(
    vehicle: UserVehicle,
    selected: Boolean,
    loadVehiclePhoto: (suspend (VehicleImageRequest) -> VehiclePhoto?)? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.8.dp,
            color = if (selected) Color(0xFF682BF7) else Color(0xFFC5C6CC)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 107.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SelectionRadioCircle(isSelected = selected)
            Spacer(modifier = Modifier.width(15.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vehicle.registrationNumber,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A232C)
                )
                Text(
                    text = "${vehicle.brand.name} ${vehicle.vehicleModel.name}",
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A232C)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = vehicle.brand.name,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.24.sp,
                    color = Color(0xFF1A232C)
                )
                Text(
                    text = "${vehicle.year}  ${vehicle.fuelType}  ${vehicle.gearType}",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.24.sp,
                    color = Color(0xFF1A232C)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))
            VehicleThumbnail(
                vehicle = vehicle,
                useBikePlaceholder = vehicle.isBike(),
                modifier = Modifier.size(width = 109.dp, height = 79.dp)
            )
        }
    }
}

@Composable
internal fun SelectionRadioCircle(
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(
            if (isSelected) Res.drawable.ic_radio_checked else Res.drawable.ic_radio_unchecked
        ),
        contentDescription = if (isSelected) "Selected" else "Unselected",
        modifier = modifier.size(20.dp)
    )
}

@Composable
internal fun SheetFooterBar(
    actionLabel: String,
    onBack: () -> Unit,
    actionEnabled: Boolean = true,
    onAction: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(Color(0xFFD3DAE0))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clickable { onBack() }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(Res.drawable.ic_chevron_left_figma),
                        contentDescription = "Back",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Back",
                        fontSize = 16.sp,
                        letterSpacing = 0.32.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A232C)
                    )
                }

                Button(
                    onClick = onAction,
                    enabled = actionEnabled,
                    modifier = Modifier
                        .height(48.dp)
                        .width(166.dp),
                    shape = RoundedCornerShape(30.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF682BF7),
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 0.32.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
