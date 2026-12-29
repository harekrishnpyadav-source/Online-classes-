package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.Roles
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.components.BundledImage
import com.example.ui.components.LanguageTogglePill

private enum class AuthRoleTab { STUDENT, ADMIN }
private enum class StudentAuthMode { LOGIN, REGISTER, FORGOT_OTP }

@Composable
fun AuthScreen(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    val lang = state.language
    var roleTab by rememberSaveable { mutableStateOf(AuthRoleTab.STUDENT) }
    var studentMode by rememberSaveable { mutableStateOf(StudentAuthMode.LOGIN) }

    // Student fields
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var otpInput by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    // Admin fields
    var adminEmail by rememberSaveable { mutableStateOf(Roles.AUTHORIZED_ADMIN_EMAIL) }
    var adminPassword by rememberSaveable { mutableStateOf("") }
    var adminConfirm by rememberSaveable { mutableStateOf("") }
    var showAdminPassword by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar with language pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BundledImage(
                        resId = R.drawable.ic_launcher_art,
                        contentDescription = stringResource(R.string.brand_full_name),
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Column {
                        Text(
                            text = "Ideal Path",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = tr(lang, "Online Coaching", "ऑनलाइन कोचिंग"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
                LanguageTogglePill(
                    language = lang,
                    onToggle = viewModel::setLanguage,
                )
            }

            // Editorial header card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    BundledImage(
                        resId = R.drawable.img_auth_header,
                        contentDescription = "Academic path illustration",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = tr(lang, "Ideal Path Online Coaching", "आइडियल पाथ ऑनलाइन कोचिंग"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = tr(
                                lang,
                                "Bihar Board Class 10 • All 8 Subjects • Live, Recorded, Notes & Tests",
                                "बिहार बोर्ड कक्षा 10 • सभी 8 विषय • लाइव, रिकॉर्डेड, नोट्स और टेस्ट",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Role selector
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = roleTab == AuthRoleTab.STUDENT,
                    onClick = {
                        roleTab = AuthRoleTab.STUDENT
                        viewModel.clearAuthError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    icon = { Icon(Icons.Rounded.School, null, Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_student_auth"),
                ) {
                    Text(tr(lang, "Student Portal", "छात्र पोर्टल"))
                }
                SegmentedButton(
                    selected = roleTab == AuthRoleTab.ADMIN,
                    onClick = {
                        roleTab = AuthRoleTab.ADMIN
                        viewModel.clearAuthError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = { Icon(Icons.Rounded.AdminPanelSettings, null, Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_admin_auth"),
                ) {
                    Text(tr(lang, "Admin Login", "एडमिन लॉगिन"))
                }
            }

            // Main form card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (roleTab == AuthRoleTab.STUDENT) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            FilterChip(
                                selected = studentMode == StudentAuthMode.LOGIN,
                                onClick = {
                                    studentMode = StudentAuthMode.LOGIN
                                    viewModel.clearAuthError()
                                    viewModel.clearOtpHint()
                                },
                                label = { Text(tr(lang, "Login", "लॉगिन")) },
                                modifier = Modifier.testTag("student_mode_login"),
                            )
                            FilterChip(
                                selected = studentMode == StudentAuthMode.REGISTER,
                                onClick = {
                                    studentMode = StudentAuthMode.REGISTER
                                    viewModel.clearAuthError()
                                    viewModel.clearOtpHint()
                                },
                                label = { Text(tr(lang, "Register", "रजिस्टर")) },
                                modifier = Modifier.testTag("student_mode_register"),
                            )
                            FilterChip(
                                selected = studentMode == StudentAuthMode.FORGOT_OTP,
                                onClick = {
                                    studentMode = StudentAuthMode.FORGOT_OTP
                                    viewModel.clearAuthError()
                                },
                                label = { Text(tr(lang, "Reset OTP", "ओटीपी रीसेट")) },
                                modifier = Modifier.testTag("student_mode_otp"),
                            )
                        }

                        if (studentMode == StudentAuthMode.REGISTER) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text(tr(lang, "Full Name", "पूरा नाम")) },
                                leadingIcon = { Icon(Icons.Rounded.Person, null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_name_input"),
                            )
                        }

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
                            label = { Text(tr(lang, "10-digit Phone Number", "10 अंकों का मोबाइल नंबर")) },
                            leadingIcon = { Icon(Icons.Rounded.Phone, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_phone_input"),
                        )

                        if (studentMode != StudentAuthMode.FORGOT_OTP) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text(tr(lang, "Password", "पासवर्ड")) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = "Toggle password",
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_password_input"),
                            )
                        }

                        if (studentMode == StudentAuthMode.REGISTER) {
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text(tr(lang, "Confirm Password", "पासवर्ड की पुष्टि करें")) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_confirm_password_input"),
                            )
                        }

                        if (studentMode == StudentAuthMode.FORGOT_OTP) {
                            OutlinedButton(
                                onClick = { viewModel.requestResetOtp(phone) },
                                enabled = !state.authLoading,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(tr(lang, "Generate Verification OTP", "सत्यापन OTP बनाएँ"))
                            }

                            AnimatedVisibility(visible = state.activeOtpHint != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = tr(
                                            lang,
                                            "Local OTP (SMS gateway not connected): ${state.activeOtpHint}",
                                            "लोकल OTP (SMS सेवा जुड़ी नहीं है): ${state.activeOtpHint}",
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = otpInput,
                                onValueChange = { otpInput = it.filter(Char::isDigit).take(6) },
                                label = { Text(tr(lang, "Enter 6-digit OTP", "6 अंकों का OTP दर्ज करें")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text(tr(lang, "New Password", "नया पासवर्ड")) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text(tr(lang, "Confirm New Password", "नया पासवर्ड दोहराएँ")) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        if (state.authError != null) {
                            ErrorBanner(state.authError)
                        }

                        Button(
                            onClick = {
                                when (studentMode) {
                                    StudentAuthMode.LOGIN -> viewModel.studentLogin(phone, password)
                                    StudentAuthMode.REGISTER -> viewModel.studentRegister(
                                        fullName, phone, password, confirmPassword
                                    )
                                    StudentAuthMode.FORGOT_OTP -> viewModel.resetPassword(
                                        phone, otpInput, newPassword, confirmPassword
                                    ) {
                                        studentMode = StudentAuthMode.LOGIN
                                        otpInput = ""
                                        newPassword = ""
                                        confirmPassword = ""
                                    }
                                }
                            },
                            enabled = !state.authLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("student_auth_submit_button"),
                        ) {
                            if (state.authLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Text(
                                    when (studentMode) {
                                        StudentAuthMode.LOGIN -> tr(lang, "Login as Student", "छात्र लॉगिन")
                                        StudentAuthMode.REGISTER -> tr(lang, "Create Student Account", "खाता बनाएँ")
                                        StudentAuthMode.FORGOT_OTP -> tr(lang, "Verify OTP & Reset Password", "पासवर्ड रीसेट करें")
                                    }
                                )
                            }
                        }

                        if (studentMode == StudentAuthMode.LOGIN) {
                            TextButton(
                                onClick = {
                                    studentMode = StudentAuthMode.FORGOT_OTP
                                    viewModel.clearAuthError()
                                },
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            ) {
                                Text(tr(lang, "Forgot Password?", "पासवर्ड भूल गए?"))
                            }
                        }
                    } else {
                        // ADMIN PANEL LOGIN
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = tr(
                                        lang,
                                        "Restricted Admin Access",
                                        "सीमित एडमिन प्रवेश",
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Text(
                                    text = tr(
                                        lang,
                                        "Authorized Gmail only: ${Roles.AUTHORIZED_ADMIN_EMAIL}",
                                        "केवल अधिकृत ईमेल: ${Roles.AUTHORIZED_ADMIN_EMAIL}",
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        Text(
                            text = if (state.isAdminConfigured) {
                                tr(lang, "Sign in with your Admin password.", "अपने एडमिन पासवर्ड से लॉगिन करें।")
                            } else {
                                tr(
                                    lang,
                                    "First-time setup: create a secure password for the authorized admin account.",
                                    "प्रथम सेटअप: अधिकृत एडमिन खाते के लिए सुरक्षित पासवर्ड सेट करें।",
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        OutlinedTextField(
                            value = adminEmail,
                            onValueChange = { adminEmail = it },
                            label = { Text(tr(lang, "Authorized Admin Email", "अधिकृत एडमिन ईमेल")) },
                            leadingIcon = { Icon(Icons.Rounded.Email, null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_email_input"),
                        )

                        OutlinedTextField(
                            value = adminPassword,
                            onValueChange = { adminPassword = it },
                            label = {
                                Text(
                                    if (state.isAdminConfigured) tr(lang, "Admin Password", "एडमिन पासवर्ड")
                                    else tr(lang, "Create Admin Password", "एडमिन पासवर्ड बनाएँ")
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                            trailingIcon = {
                                IconButton(onClick = { showAdminPassword = !showAdminPassword }) {
                                    Icon(
                                        if (showAdminPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password",
                                    )
                                }
                            },
                            visualTransformation = if (showAdminPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_password_input"),
                        )

                        if (!state.isAdminConfigured) {
                            OutlinedTextField(
                                value = adminConfirm,
                                onValueChange = { adminConfirm = it },
                                label = { Text(tr(lang, "Confirm Admin Password", "पासवर्ड पुष्टि करें")) },
                                leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                                visualTransformation = if (showAdminPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_confirm_password_input"),
                            )
                        }

                        if (state.authError != null) {
                            ErrorBanner(state.authError)
                        }

                        Button(
                            onClick = {
                                viewModel.adminSubmit(adminEmail, adminPassword, adminConfirm)
                            },
                            enabled = !state.authLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admin_auth_submit_button"),
                        ) {
                            if (state.authLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Text(
                                    if (state.isAdminConfigured) tr(lang, "Login to Admin Panel", "एडमिन पैनल खोलें")
                                    else tr(lang, "Set Password & Open Admin Panel", "पासवर्ड सेट करें")
                                )
                            }
                        }
                    }
                }
            }

            // Local storage transparency notice
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (lang == AppLanguage.HINDI) {
                            stringResource(R.string.local_mode_notice_hi)
                        } else {
                            stringResource(R.string.local_mode_notice_en)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
        )
    }
}
