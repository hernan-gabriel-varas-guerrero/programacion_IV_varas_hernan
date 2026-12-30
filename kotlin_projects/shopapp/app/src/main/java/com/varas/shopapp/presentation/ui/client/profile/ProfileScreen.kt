package com.varas.shopapp.presentation.ui.client.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.varas.shopapp.presentation.components.ErrorScreen
import com.varas.shopapp.presentation.components.LoadingScreen
import com.varas.shopapp.presentation.viewmodel.ProfileViewModel
import com.varas.shopapp.theme.*

@Composable
fun ProfileScreen(
    onLogout:           () -> Unit,
    onSendNotification: () -> Unit = {},
    viewModel:          ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbar.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost        = { SnackbarHost(snackbarHostState) },
        containerColor      = Background,
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        val profile = state.profile

        when {
            state.isLoading && profile == null ->
                Box(Modifier.padding(padding)) { LoadingScreen("Cargando perfil...") }

            state.error != null && profile == null ->
                Box(Modifier.padding(padding)) {
                    ErrorScreen(state.error!!, onRetry = viewModel::loadProfile)
                }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(Background)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                ) {
                    // ── Avatar y nombre ───────────────────────────────
                    Column(
                        modifier            = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AvatarSection(
                            avatarUrl       = state.avatarUrl,
                            username        = profile?.username ?: "",
                            isUploading     = state.isUploading,
                            onImageSelected = { uri -> viewModel.uploadAvatar(uri) },
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text       = profile?.username ?: "—",
                            style      = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color      = TextPrimary,
                        )
                        Text(
                            text  = profile?.email ?: "—",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        Spacer(Modifier.height(8.dp))
                        if (profile?.isStaff == true) {
                            Surface(
                                color = Accent.copy(alpha = 0.15f),
                                shape = MaterialTheme.shapes.extraSmall,
                            ) {
                                Text(
                                    text          = "Staff",
                                    color         = Accent,
                                    fontSize      = 11.sp,
                                    fontWeight    = FontWeight.Bold,
                                    modifier      = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    letterSpacing = 0.8.sp,
                                )
                            }
                        }
                    }

                    // ── Info del usuario ──────────────────────────────
                    Surface(
                        color    = Surface,
                        shape    = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text          = "Información de la cuenta",
                                style         = MaterialTheme.typography.labelSmall,
                                color         = TextSecondary,
                                letterSpacing = 0.8.sp,
                                modifier      = Modifier.padding(bottom = 12.dp),
                            )

                            listOf(
                                "ID de usuario" to (profile?.id?.toString() ?: "—"),
                                "Usuario"       to (profile?.username ?: "—"),
                                "Email"         to (profile?.email ?: "—"),
                                "Rol"           to (if (profile?.isStaff == true) "Administrador" else "Cliente"),
                            ).forEachIndexed { i, (label, value) ->
                                Row(
                                    modifier              = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text  = label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                    )
                                    Text(
                                        text       = value,
                                        style      = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color      = TextPrimary,
                                    )
                                }
                                if (i < 3) HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                            }
                        }
                    }

                    // ── Enviar notificación (solo staff) ──────────────
                    if (profile?.isStaff == true) {
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            color    = Surface,
                            shape    = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            ListItem(
                                headlineContent   = {
                                    Text("Enviar notificación", fontWeight = FontWeight.Medium, color = TextPrimary)
                                },
                                supportingContent = {
                                    Text("Envía un correo a uno o todos los usuarios", color = TextSecondary)
                                },
                                leadingContent    = {
                                    Icon(Icons.Default.Send, contentDescription = null, tint = Accent)
                                },
                                trailingContent   = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = TextFaint,
                                    )
                                },
                                colors   = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable(onClick = onSendNotification),
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // ── Botón cerrar sesión ───────────────────────────
                    OutlinedButton(
                        onClick  = { showConfirm = true },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors   = ButtonDefaults.outlinedButtonColors(contentColor = Error),
                        border   = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(Error.copy(alpha = 0.5f)),
                        ),
                        shape    = MaterialTheme.shapes.medium,
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Cerrar sesión", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title            = { Text("¿Cerrar sesión?", color = TextPrimary) },
            text             = { Text("Tu sesión se cerrará en este dispositivo.", color = TextSecondary) },
            confirmButton    = {
                TextButton(onClick = {
                    showConfirm = false
                    onLogout()
                }) {
                    Text("Cerrar sesión", color = Error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton    = {
                TextButton(onClick = { showConfirm = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
            containerColor   = Surface,
            shape            = MaterialTheme.shapes.large,
        )
    }
}
