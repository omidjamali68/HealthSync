package com.example.healthsync.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.healthsync.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onOpenHealthProfile: () -> Unit = {},
    vm: ProfileViewModel = hiltViewModel()
) {
    val state by vm.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.profile_title),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_button),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!state.isLoggedIn) {
                NotLoggedInContent(
                    onNavigateToLogin = onNavigateToLogin,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                )
            } else if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Alert Banner
                    state.alertMessage?.let { alertText ->
                        val (bgColor, textColor) = when (state.alertType) {
                            AlertType.SUCCESS -> Pair(Color(0xFFE8F5E9), Color(0xFF2E7D32))
                            AlertType.DANGER -> Pair(Color(0xFFFFEBEE), Color(0xFFC62828))
                            AlertType.WARNING -> Pair(Color(0xFFFFF3E0), Color(0xFFE65100))
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = bgColor,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = alertText.asString(),
                                modifier = Modifier.padding(16.dp),
                                color = textColor,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Health Profile Card Button
                    OutlinedButton(
                        onClick = onOpenHealthProfile,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.health_profile_title),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    // Profile Panel Card
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            // Full Name Item
                            ProfileItem(
                                label = stringResource(R.string.full_name_label),
                                value = state.fullName,
                                onValueChange = vm::onFullNameChange,
                                placeholder = stringResource(R.string.full_name_placeholder),
                                isCompleted = state.isFullNameCompleted
                            )

                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                            // Email Item
                            ProfileItem(
                                label = stringResource(R.string.email_label),
                                value = state.email,
                                onValueChange = vm::onEmailChange,
                                placeholder = stringResource(R.string.email_placeholder),
                                isCompleted = state.isEmailCompleted,
                                keyboardType = KeyboardType.Email
                            )

                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                            // Password Item
                            ProfileItem(
                                label = stringResource(R.string.password_label),
                                value = state.password,
                                onValueChange = vm::onPasswordChange,
                                placeholder = stringResource(R.string.password_placeholder),
                                isCompleted = state.isPasswordCompleted,
                                isPassword = true,
                                isPasswordVisible = state.isPasswordVisible,
                                onTogglePasswordVisibility = vm::togglePasswordVisibility,
                                keyboardType = KeyboardType.Password
                            )

                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                            // Confirm Password Item
                            ProfileItem(
                                label = stringResource(R.string.confirm_password_label),
                                value = state.confirmPassword,
                                onValueChange = vm::onConfirmPasswordChange,
                                placeholder = stringResource(R.string.confirm_password_placeholder),
                                isCompleted = state.isConfirmPasswordCompleted,
                                isPassword = true,
                                isPasswordVisible = state.isConfirmPasswordVisible,
                                onTogglePasswordVisibility = vm::toggleConfirmPasswordVisibility,
                                keyboardType = KeyboardType.Password
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Save Button
                    Button(
                        onClick = vm::saveProfile,
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32),
                            contentColor = Color.White
                        )
                    ) {
                        if (state.isSaving) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = stringResource(R.string.saving_info),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.save_profile_info),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotLoggedInContent(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFFFFF3E0),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = stringResource(R.string.profile_must_login_warning),
                modifier = Modifier.padding(16.dp),
                color = Color(0xFFE65100),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onNavigateToLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = stringResource(R.string.login_to_account),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ProfileItem(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isCompleted: Boolean,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.Edit else Icons.Default.Add,
                    contentDescription = null,
                    tint = if (isCompleted) Color(0xFF2E7D32) else Color(0xFF757575),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Status Badge
                Surface(
                    color = if (isCompleted) Color(0xFFE8F5E9) else Color(0xFFF5F5F5),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = stringResource(if (isCompleted) R.string.status_verified else R.string.status_unverified),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) Color(0xFF2E7D32) else Color(0xFF757575)
                    )
                }

                if (isPassword && onTogglePasswordVisibility != null) {
                    IconButton(
                        onClick = onTogglePasswordVisibility,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = Color(0xFF757575),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = Color.Gray) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None
        )
    }
}
