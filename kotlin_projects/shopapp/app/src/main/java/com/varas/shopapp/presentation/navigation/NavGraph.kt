package com.varas.shopapp.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.varas.shopapp.presentation.components.LoadingScreen
import com.varas.shopapp.presentation.components.StudentBar
import com.varas.shopapp.presentation.ui.admin.AdminScaffold
import com.varas.shopapp.presentation.ui.admin.categories.CategoriesAdminScreen
import com.varas.shopapp.presentation.ui.admin.dashboard.DashboardScreen
import com.varas.shopapp.presentation.ui.admin.orders.OrderAdminDetailScreen
import com.varas.shopapp.presentation.ui.admin.orders.OrdersAdminScreen
import com.varas.shopapp.presentation.ui.admin.products.ProductsAdminScreen
import com.varas.shopapp.presentation.ui.admin.users.SendNotificationScreen
import com.varas.shopapp.presentation.ui.admin.users.UsersAdminScreen
import com.varas.shopapp.presentation.ui.auth.ForgotPasswordScreen
import com.varas.shopapp.presentation.ui.auth.LoginScreen
import com.varas.shopapp.presentation.ui.auth.RegisterScreen
import com.varas.shopapp.presentation.ui.auth.ResetPasswordConfirmScreen
import com.varas.shopapp.presentation.ui.uipublic.cart.CartBottomSheet
import com.varas.shopapp.presentation.ui.client.orders.OrderDetailScreen
import com.varas.shopapp.presentation.ui.client.orders.OrdersScreen
import com.varas.shopapp.presentation.ui.client.profile.ProfileScreen
import com.varas.shopapp.presentation.ui.uipublic.catalog.CatalogScreen
import com.varas.shopapp.presentation.ui.uipublic.home.HomeScreen
import com.varas.shopapp.presentation.ui.uipublic.product.ProductDetailScreen
import com.varas.shopapp.presentation.viewmodel.AuthViewModel
import com.varas.shopapp.presentation.viewmodel.CartViewModel
import com.varas.shopapp.presentation.viewmodel.OrdersAdminViewModel
import com.varas.shopapp.theme.Surface
import com.varas.shopapp.theme.TextSecondary

@Composable
fun NavGraph(
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel = hiltViewModel(),
) {
    val isCheckingSession by authViewModel.isCheckingSession.collectAsState()

    if (isCheckingSession) {
        LoadingScreen("Iniciando ShopApp...")
        return
    }

    NavGraphContent(
        authViewModel = authViewModel,
        cartViewModel = cartViewModel,
    )
}

@Composable
private fun NavGraphContent(
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
) {
    val navController   = rememberNavController()
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
    val isStaff         by authViewModel.isStaff.collectAsState()
    val cartCount       by cartViewModel.totalItems.collectAsState()

    var showCart by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmedOrderId by remember { mutableStateOf<Int?>(null) }

    // startDestination se fija UNA SOLA VEZ según el estado inicial de la sesión.
    val startDestination = remember {
        when {
            !isAuthenticated -> Screen.Login.route
            isStaff          -> Screen.AdminDashboard.route
            else             -> Screen.Home.route
        }
    }

    // Si la sesión se cierra, volver a Login.
    LaunchedEffect(isAuthenticated) {
        if (!isAuthenticated) {
            showCart = false
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Mensaje cuando el pedido se confirma
    LaunchedEffect(confirmedOrderId) {
        confirmedOrderId?.let {
            snackbarHostState.showSnackbar("✅ Pedido #$it confirmado")
            confirmedOrderId = null
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute      = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Catalog.route,
        Screen.Orders.route,
        Screen.Profile.route,
    )

    Scaffold(
        containerColor = Surface,
        // Nombre del estudiante en Inicio, Catálogo, Pedidos y Perfil
        topBar = { if (showBottomBar) StudentBar() },
        snackbarHost   = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    navController = navController,
                    cartCount     = cartCount,
                    onCartClick   = { showCart = true },   // abre el sheet, ya no navega
                )
            }
        },
    ) { innerPadding ->

        // ── Carrito como BottomSheet ──────────────────────────
        if (showCart) {
            CartBottomSheet(
                cartViewModel   = cartViewModel,
                isAuthenticated = isAuthenticated,
                onDismiss       = { showCart = false },
                onLoginRequired = {
                    showCart = false
                    navController.navigate(Screen.Login.route)
                },
                onOrderSuccess  = { orderId ->
                    confirmedOrderId = orderId
                    showCart         = false
                },
            )
        }

        NavHost(
            navController    = navController,
            startDestination = startDestination,
            modifier         = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        ) {

            // ── LOGIN ───────────────────────────────
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onForgotPassword     = { navController.navigate(Screen.ForgotPassword.route) },
                    viewModel            = authViewModel,
                )
            }

            // ── REGISTER ────────────────────────────
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterSuccess = { staff ->
                        val dest = if (staff) Screen.AdminDashboard.route else Screen.Home.route
                        navController.navigate(dest) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() },
                    viewModel         = authViewModel,
                )
            }

            // ── RECUPERACIÓN DE CONTRASEÑA ──────────
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onBack        = { navController.popBackStack() },
                    onGoToConfirm = { navController.navigate(Screen.ResetPasswordConfirm.route) },
                )
            }

            composable(Screen.ResetPasswordConfirm.route) {
                ResetPasswordConfirmScreen(
                    onBack         = { navController.popBackStack() },
                    onResetSuccess = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                )
            }

            // ── HOME ───────────────────────────────
            composable(Screen.Home.route) {
                HomeScreen(
                    onProductClick = { id -> navController.navigate("product/$id") },
                    onCatalogClick = { navController.navigate(Screen.Catalog.route) },
                )
            }

            // ── CATALOGO ───────────────────────────
            composable(Screen.Catalog.route) {
                CatalogScreen(
                    onProductClick = { id -> navController.navigate("product/$id") },
                )
            }

            // ── DETALLE PRODUCTO ───────────────────
            composable(
                route     = "product/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: return@composable
                ProductDetailScreen(
                    productId     = id,
                    onBack        = { navController.popBackStack() },
                    cartViewModel = cartViewModel,
                )
            }

            // ── PEDIDOS (requiere login) ───────────
            composable(Screen.Orders.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                } else {
                    OrdersScreen(
                        onOrderClick = { id -> navController.navigate("orders/$id") },
                    )
                }
            }

            // ── DETALLE DE PEDIDO ──────────────────
            composable(
                route     = Screen.OrderDetail().route,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: return@composable
                OrderDetailScreen(
                    orderId = id,
                    onBack  = { navController.popBackStack() },
                )
            }

            // ── PERFIL (requiere login) ────────────
            composable(Screen.Profile.route) {
                if (!isAuthenticated) {
                    LaunchedEffect(Unit) {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                } else {
                    ProfileScreen(
                        // logout() limpia la sesión; la navegación a Login la hace
                        // el LaunchedEffect(isAuthenticated) de este NavGraph.
                        onLogout           = { authViewModel.logout() },
                        onSendNotification = { navController.navigate(Screen.SendNotification.route) },
                    )
                }
            }

            // ── NOTIFICACIONES DE STAFF ────────────
            composable(Screen.SendNotification.route) {
                if (!isStaff) {
                    if (isAuthenticated) {
                        LaunchedEffect(Unit) { navController.popBackStack() }
                    }
                    return@composable
                }
                SendNotificationScreen(
                    onBack = { navController.popBackStack() },
                )
            }

            // ── ADMIN (requiere staff) ─────────────
            composable(Screen.AdminDashboard.route) {
                AdminRoute(
                    route           = Screen.AdminDashboard.route,
                    title           = "Dashboard",
                    isAuthenticated = isAuthenticated,
                    isStaff         = isStaff,
                    authViewModel   = authViewModel,
                    navController   = navController,
                ) {
                    DashboardScreen(
                        onNavigate = { route ->
                            navController.navigate(route) { launchSingleTop = true }
                        },
                    )
                }
            }

            // ── ADMIN · CATEGORÍAS (M8) ────────────
            composable(Screen.AdminCategories.route) {
                AdminRoute(
                    route           = Screen.AdminCategories.route,
                    title           = "Categorías",
                    isAuthenticated = isAuthenticated,
                    isStaff         = isStaff,
                    authViewModel   = authViewModel,
                    navController   = navController,
                ) {
                    CategoriesAdminScreen()
                }
            }

            // ── ADMIN · PRODUCTOS (M9) ─────────────
            composable(Screen.AdminProducts.route) {
                AdminRoute(
                    route           = Screen.AdminProducts.route,
                    title           = "Productos",
                    isAuthenticated = isAuthenticated,
                    isStaff         = isStaff,
                    authViewModel   = authViewModel,
                    navController   = navController,
                ) {
                    ProductsAdminScreen()
                }
            }

            // ── ADMIN · PEDIDOS (M10) ──────────────
            composable(Screen.AdminOrders.route) {
                AdminRoute(
                    route           = Screen.AdminOrders.route,
                    title           = "Pedidos",
                    isAuthenticated = isAuthenticated,
                    isStaff         = isStaff,
                    authViewModel   = authViewModel,
                    navController   = navController,
                ) {
                    OrdersAdminScreen(
                        onOrderDetail = { id -> navController.navigate("admin/orders/$id") },
                    )
                }
            }

            // ── ADMIN · DETALLE DE PEDIDO (M10) ────
            composable(
                route     = "admin/orders/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: return@composable

                if (!isStaff) {
                    if (isAuthenticated) {
                        LaunchedEffect(Unit) {
                            navController.navigate(Screen.Home.route) { popUpTo(0) }
                        }
                    }
                    return@composable
                }

                // Mismo ViewModel que la lista: el cambio de estado se refleja al volver
                val listEntry = remember(backStackEntry) {
                    runCatching { navController.getBackStackEntry(Screen.AdminOrders.route) }.getOrNull()
                }
                val ordersAdminVm: OrdersAdminViewModel = hiltViewModel(listEntry ?: backStackEntry)

                // El detalle trae su propia TopAppBar con botón atrás y selector de estado
                OrderAdminDetailScreen(
                    orderId        = id,
                    onBack         = { navController.popBackStack() },
                    onStatusChange = { orderId, newStatus, onDone ->
                        ordersAdminVm.changeStatus(orderId, newStatus, onDone)
                    },
                )
            }

            // ── ADMIN · USUARIOS (M11) ─────────────
            composable(Screen.AdminUsers.route) {
                AdminRoute(
                    route           = Screen.AdminUsers.route,
                    title           = "Usuarios",
                    isAuthenticated = isAuthenticated,
                    isStaff         = isStaff,
                    authViewModel   = authViewModel,
                    navController   = navController,
                ) {
                    val me by authViewModel.currentUser.collectAsState()
                    UsersAdminScreen(currentUserId = me?.id)
                }
            }
        }
    }
}

@Composable
fun ScreenWithLogout(
    title: String,
    onLogout: () -> Unit,
    content: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        content()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onLogout) {
            Text("Cerrar sesión")
        }
    }
}


/**
 * Pantalla del panel de administración: aplica el guard de staff y envuelve el
 * contenido con AdminScaffold (drawer + TopAppBar).
 */
@Composable
private fun AdminRoute(
    route:           String,
    title:           String,
    isAuthenticated: Boolean,
    isStaff:         Boolean,
    authViewModel:   AuthViewModel,
    navController:   NavHostController,
    content:         @Composable () -> Unit,
) {
    if (!isStaff) {
        // Solo redirige a Home si hay sesión (un cliente que entra a /admin).
        // Si la sesión se cerró, el efecto de NavGraph ya navega a Login.
        if (isAuthenticated) {
            LaunchedEffect(Unit) {
                navController.navigate(Screen.Home.route) { popUpTo(0) }
            }
        }
        return
    }

    val user by authViewModel.currentUser.collectAsState()

    AdminScaffold(
        currentRoute = route,
        user         = user,
        title        = title,
        onNavClick   = { target ->
            navController.navigate(target) {
                popUpTo(Screen.AdminDashboard.route) { saveState = true }
                launchSingleTop = true
                restoreState    = true
            }
        },
        onStoreClick = { navController.navigate(Screen.Home.route) },
        // La navegación a Login la hace el LaunchedEffect(isAuthenticated) de NavGraph.
        onLogout     = { authViewModel.logout() },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
            content()
        }
    }
}
