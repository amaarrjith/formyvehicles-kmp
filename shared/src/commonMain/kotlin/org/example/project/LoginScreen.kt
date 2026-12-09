package org.example.project

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.example.project.viewmodel.PhoneNumberViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import org.example.project.model.PhoneValidationState

/**
 * Premium Login Screen styled to match design mockups.
 *
 * @param onNavigateToSignUp Callback to navigate to the Sign Up screen.
 * @param onLoginSuccess Callback invoked when the user successfully submits mobile number.
 * @param modifier Layout modifier.
 */
@Composable
fun LoginScreen(
    onNavigateToSignUp: () -> Unit,
    onLoginSuccess: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = org.koin.compose.koinInject(),
    phoneViewModel: PhoneNumberViewModel = org.koin.compose.koinInject()
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val selectedCountry by phoneViewModel.selectedCountry.collectAsState()
    val countriesState by phoneViewModel.countriesState.collectAsState()
    val searchQuery by phoneViewModel.searchQuery.collectAsState()
    val validationInfo by phoneViewModel.validationInfo.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    // Disable back swipe / back press on LoginScreen
    AppBackHandler(enabled = true) {
        // Do nothing on back gesture to prevent returning to previous screen
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                }
                .padding(paddingValues)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 30.dp)
                .padding(top = 56.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Login",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.26.sp,
                color = Color(0xFF1A232C)
            )

            Spacer(modifier = Modifier.height(8.dp))

            val annotatedString = buildAnnotatedString {
                append("Don’t have an account? ")
                withStyle(style = SpanStyle(color = Color(0xFF682BF7), fontWeight = FontWeight.SemiBold)) {
                    append("Create Now")
                }
            }

            Text(
                text = annotatedString,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 24.sp,
                letterSpacing = 0.3.sp,
                color = Color(0xFF1A232C),
                modifier = Modifier.clickable { onNavigateToSignUp() }
            )

            Spacer(modifier = Modifier.height(36.dp))

            AppPhoneField(
                mobileNumber = viewModel.mobileNumber,
                onMobileNumberChange = {
                    viewModel.mobileNumber = it
                    phoneViewModel.onPhoneNumberChange(it)
                },
                selectedCountry = selectedCountry,
                onCountrySelected = {
                    phoneViewModel.selectCountry(it)
                    viewModel.selectedCountry = it
                },
                countriesState = countriesState,
                searchQuery = searchQuery,
                onSearchQueryChange = { phoneViewModel.onSearchQueryChange(it) },
                onRetry = { phoneViewModel.loadCountries() },
                validationInfo = validationInfo,
                title = "Mobile Number",
                isMandatory = false,
                placeholder = "0000000000"
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "We’ll send a one-time password (OTP) to your registered mobile number.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF607181),
                lineHeight = 22.sp,
                letterSpacing = 0.28.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            AppPrimaryButton(
                title = "Continue",
                enabled = !uiState.isLoading,
                isLoading = uiState.isLoading,
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    if (viewModel.mobileNumber.isBlank()) {
                        viewModel.showErrorToast("Please enter your mobile number.", "Login")
                    } else if (validationInfo.state != PhoneValidationState.Valid) {
                        viewModel.showErrorToast("Please enter a valid mobile number.", "Invalid Number")
                    } else {
                        viewModel.onContinueClick(onLoginSuccess)
                    }
                }
            )
            }

            BaseToastHost(
                viewModel
            )
        }
    }
}
