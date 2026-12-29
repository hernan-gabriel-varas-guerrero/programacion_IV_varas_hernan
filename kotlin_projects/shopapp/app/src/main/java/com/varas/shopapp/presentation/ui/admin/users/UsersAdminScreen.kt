package com.varas.shopapp.presentation.ui.admin.users

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.varas.shopapp.domain.model.User
import com.varas.shopapp.presentation.components.ErrorScreen
import com.varas.shopapp.presentation.components.LoadingScreen
import com.varas.shopapp.presentation.viewmodel.UserRoleFilter
import com.varas.shopapp.presentation.viewmodel.UsersAdminViewModel
import com.varas.shopapp.theme.*

@Composable
fun UsersAdminScreen(
    // Id del usuario con sesión iniciada: sus acciones se bloquean para no
    // quitarse el staff, desactivarse o borrarse a sí mismo.
    currentUserId: Int? = null,
    viewModel:     UsersAdminViewModel = hiltViewModel(),
) {
    val state     by viewModel.state.collectAsState()
    val filtered  by viewModel.filtered.collectAsState()
    val formState by viewModel.formState.collectAsState()

    var showForm     by remember { mutableStateOf(false) }
    var editTarget   by remember { mutableStateOf<User?>(null) }
    var deleteTarget by remember { mutableStateOf<User?>(null) }
    var snackMsg     by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackMsg) {
        snackMsg?.let {
            snackbarHostState.showSnackbar(it)
            snackMsg = null
        }
    }

    Scaffold(
        snackbarHost        = { SnackbarHost(snackbarHostState) },
        containerColor      = Background,
        // El AdminScaffold ya aplica los insets del sistema
        contentWindowInsets = WindowInsets(0.dp),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background),
        ) {
            // ── Header ────────────────────────────────────────────
            Surface(color = Surface, tonalElevation = 0.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                "Usuarios",
                                style      = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color      = TextPrimary,
                            )
                            Text(
                                "${state.total} usuarios",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = viewModel::load) {
                                Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = TextSecondary)
                            }
                            Button(
                                onClick        = { editTarget = null; showForm = true },
                                colors         = ButtonDefaults.buttonColors(
                                    containerColor = Accent,
                                    contentColor   = AccentOnDark,
                                ),
                                shape          = MaterialTheme.shapes.medium,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Nuevo", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Búsqueda
                    OutlinedTextField(
                        value         = state.search,
                        onValueChange = viewModel::setSearch,
                        placeholder   = { Text("Buscar usuario o email...", color = TextFaint) },
                        leadingIcon   = { Icon(Icons.Default.Search, null, tint = TextSecondary) },
                        singleLine    = true,
                        modifier      = Modifier.fillMaxWidth(),
                        shape         = MaterialTheme.shapes.medium,
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Accent,
                            unfocusedBorderColor = Border,
                            cursorColor          = Accent,
                        ),
                    )

                    Spacer(Modifier.height(10.dp))

                    // Filtros de rol
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(UserRoleFilter.entries) { filter ->
                            FilterChip(
                                selected = state.roleFilter == filter,
                                onClick  = { viewModel.setRoleFilter(filter) },
                                label    = { Text(filter.label, style = MaterialTheme.typography.labelSmall) },
                                colors   = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Accent,
                                    selectedLabelColor     = AccentOnDark,
                                    containerColor         = Surface2,
                                    labelColor             = TextSecondary,
                                ),
                            )
                        }
                    }
                }
            }

            // ── Contenido ─────────────────────────────────────────
            when {
                state.isLoading     -> LoadingScreen("Cargando usuarios...")
                state.error != null -> ErrorScreen(state.error!!, onRetry = viewModel::load)
                filtered.isEmpty()  -> {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("👤", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (state.search.isBlank() && state.roleFilter == UserRoleFilter.ALL)
                                    "Sin usuarios" else "Sin resultados",
                                style      = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color      = TextPrimary,
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier            = Modifier.fillMaxSize(),
                        contentPadding      = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filtered, key = { it.id }) { user ->
                            UserAdminCard(
                                user           = user,
                                isSelf         = user.id == currentUserId,
                                onToggleStaff  = { viewModel.toggleStaff(user.id, !user.isStaff) },
                                onToggleActive = { viewModel.toggleActive(user.id) },
                                onEdit         = { editTarget = user; showForm = true },
                                onDelete       = { deleteTarget = user },
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheet formulario
    if (showForm) {
        UserFormSheet(
            initial   = editTarget,
            formState = formState,
            onSave    = { payload ->
                val target = editTarget
                if (target != null) viewModel.updateUser(target.id, payload)
                else viewModel.createUser(payload)
            },
            onDismiss = {
                showForm   = false
                editTarget = null
                viewModel.resetFormState()
            },
        )
    }

    // Diálogo de eliminación
    deleteTarget?.let { user ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor   = Surface,
            shape            = MaterialTheme.shapes.large,
            title            = { Text("¿Eliminar usuario?", color = TextPrimary) },
            text             = {
                Text(
                    "\"${user.username}\" se eliminará permanentemente. Esta acción no se puede deshacer.",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteUser(user.id) { msg -> snackMsg = msg }
                    deleteTarget = null
                }) { Text("Eliminar", color = Error, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancelar", color = TextSecondary)
                }
            },
        )
    }
}

// ── UserAdminCard ─────────────────────────────────────────────

@Composable
private fun UserAdminCard(
    user:           User,
    isSelf:         Boolean,
    onToggleStaff:  () -> Unit,
    onToggleActive: () -> Unit,
    onEdit:         () -> Unit,
    onDelete:       () -> Unit,
) {
    Surface(
        shape    = MaterialTheme.shapes.large,
        color    = if (user.isActive) Surface else Surface.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier          = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        brush = if (user.isStaff)
                            androidx.compose.ui.graphics.Brush.linearGradient(listOf(Accent, AccentLight))
                        else
                            androidx.compose.ui.graphics.Brush.linearGradient(listOf(Surface2, Border)),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text       = user.username.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    color      = if (user.isStaff) AccentOnDark else TextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 18.sp,
                )
            }

            Spacer(Modifier.width(12.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text       = user.username,
                        style      = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color      = TextPrimary,
                        maxLines   = 1,
                        modifier   = Modifier.weight(1f, fill = false),
                    )
                    if (isSelf) {
                        Surface(
                            color = Info.copy(alpha = 0.15f),
                            shape = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                "Tú",
                                color      = Info,
                                fontSize   = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (user.isStaff) {
                        Surface(
                            color = Accent.copy(alpha = 0.15f),
                            shape = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                "Staff",
                                color      = Accent,
                                fontSize   = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (!user.isActive) {
                        Surface(
                            color = Error.copy(alpha = 0.12f),
                            shape = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                "Inactivo",
                                color      = Error,
                                fontSize   = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier   = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text     = user.email,
                    style    = MaterialTheme.typography.bodySmall,
                    color    = TextSecondary,
                    maxLines = 1,
                )
                Text(
                    text       = "${user.numOrders} pedido${if (user.numOrders != 1) "s" else ""}",
                    style      = MaterialTheme.typography.bodySmall,
                    color      = Accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            // Acciones (bloqueadas para el usuario con sesión iniciada)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = onToggleStaff, enabled = !isSelf, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (user.isStaff) Icons.Default.AdminPanelSettings
                                      else Icons.Default.PersonOutline,
                        contentDescription = if (user.isStaff) "Quitar staff" else "Dar staff",
                        tint     = if (user.isStaff) Accent else TextFaint,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onToggleActive, enabled = !isSelf, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (user.isActive) Icons.Default.ToggleOn
                                      else Icons.Default.ToggleOff,
                        contentDescription = if (user.isActive) "Desactivar" else "Activar",
                        tint     = if (user.isActive) Success else TextFaint,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(onClick = onEdit, enabled = !isSelf, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint     = TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onDelete, enabled = !isSelf, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.PersonRemove,
                        contentDescription = "Eliminar",
                        tint     = Error,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
