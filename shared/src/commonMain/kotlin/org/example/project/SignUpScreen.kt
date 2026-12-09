package org.example.project

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import formyvehiclesai.shared.generated.resources.Res
import formyvehiclesai.shared.generated.resources.ic_checkbox_check
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.example.project.viewmodel.PhoneNumberViewModel

/**
 * Premium Sign Up Screen styled to match design mockups.
 *
 * @param onNavigateToLogin Callback to navigate to the Login screen.
 * @param onSignUpSuccess Callback invoked when the user successfully registers.
 * @param onNavigateToTermsAndPrivacy Callback invoked when user clicks Terms or Privacy links.
 * @param modifier Layout modifier.
 */
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SignUpScreen(
    onNavigateToLogin: () -> Unit,
    onSignUpSuccess: (String) -> Unit,
    onNavigateToTermsAndPrivacy: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SignUpViewModel = org.koin.compose.koinInject(),
    phoneViewModel: PhoneNumberViewModel = org.koin.compose.koinInject()
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val selectedCountry by phoneViewModel.selectedCountry.collectAsState()
    val countriesState by phoneViewModel.countriesState.collectAsState()
    val searchQuery by phoneViewModel.searchQuery.collectAsState()
    val validationInfo by phoneViewModel.validationInfo.collectAsState()

    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.White
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = {
                            focusManager.clearFocus()
                        })
                    }
                    .padding(paddingValues)
                    .statusBarsPadding()
                    .padding(top = 56.dp)
                    .padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Sign Up",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.26.sp,
                    color = Color(0xFF1A232C)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val annotatedString = buildAnnotatedString {
                    append("Already have an account ? ")
                    withStyle(style = SpanStyle(color = Color(0xFF682BF7), fontWeight = FontWeight.SemiBold)) {
                        append("Login Now")
                    }
                }

                Text(
                    text = annotatedString,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 24.sp,
                    letterSpacing = 0.3.sp,
                    color = Color(0xFF1A232C),
                    modifier = Modifier.clickable { onNavigateToLogin() }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Name Field
                AppTextField(
                    value = uiState.name,
                    onValueChange = { viewModel.onNameChange(it) },
                    title = "Name",
                    isMandatory = false,
                    isSecure = false,
                    placeholder = "Enter Name"
                )

                Spacer(modifier = Modifier.height(20.dp))

                // State Dropdown
                AppDropdown(
                    value = uiState.selectedState ?: "",
                    onValueChange = { viewModel.onSelectState(it) },
                    title = "State",
                    options = uiState.states,
                    getLabel = { it.name },
                    isMandatory = true,
                    placeholder = "Select State"
                )

                Spacer(modifier = Modifier.height(20.dp))

                AppPhoneField(
                    mobileNumber = uiState.phone,
                    onMobileNumberChange = {
                        viewModel.onPhoneChange(it)
                    },
                    selectedCountry = selectedCountry,
                    onCountrySelected = {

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

                Spacer(modifier = Modifier.height(20.dp))

                // Terms and Privacy Checkbox Row (Figma 24dp x 24dp rounded 6dp checkbox)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (uiState.isTermsAccepted) Color(0xFF682BF7) else Color.White)
                            .border(
                                width = 1.5.dp,
                                color = if (uiState.isTermsAccepted) Color(0xFF682BF7) else Color(0xFFC5C6CC),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { viewModel.onTermsAcceptedChange(!uiState.isTermsAccepted) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (uiState.isTermsAccepted) {
                            Image(
                                painter = painterResource(Res.drawable.ic_checkbox_check),
                                contentDescription = "Accepted",
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    val termsText = remember {
                        buildAnnotatedString {
                            append("I've read and agree with the ")
                            pushStringAnnotation(tag = "TERMS", annotation = "terms")
                            withStyle(style = SpanStyle(color = Color(0xFF682BF7), fontWeight = FontWeight.Normal)) {
                                append("Terms and Conditions")
                            }
                            pop()
                            append(" and the ")
                            pushStringAnnotation(tag = "PRIVACY", annotation = "privacy")
                            withStyle(style = SpanStyle(color = Color(0xFF682BF7), fontWeight = FontWeight.Normal)) {
                                append("Privacy Policy.")
                            }
                            pop()
                        }
                    }
                    @Suppress("DEPRECATION")
                    ClickableText(
                        text = termsText,
                        style = TextStyle(
                            fontFamily = MaterialTheme.typography.bodySmall.fontFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.12.sp,
                            color = Color(0xFF1A232C)
                        ),
                        modifier = Modifier.weight(1f),
                        onClick = { offset ->
                            val termsClicked = termsText.getStringAnnotations(tag = "TERMS", start = offset, end = offset).isNotEmpty()
                            val privacyClicked = termsText.getStringAnnotations(tag = "PRIVACY", start = offset, end = offset).isNotEmpty()
                            if (termsClicked) {
                                onNavigateToTermsAndPrivacy("terms")
                            } else if (privacyClicked) {
                                onNavigateToTermsAndPrivacy("privacy")
                            } else {
                                viewModel.onTermsAcceptedChange(!uiState.isTermsAccepted)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))


                AppPrimaryButton(
                    title = "Send OTP",
                    enabled = !uiState.isLoading,
                    isLoading = uiState.isLoading,
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        viewModel.onSignUpClick(onSignUpSuccess)
                    }
                )
            }
        }

        BaseToastHost(viewModel = viewModel)
    }
}
