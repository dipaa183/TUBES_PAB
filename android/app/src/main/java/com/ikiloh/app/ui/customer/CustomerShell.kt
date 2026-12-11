package com.ikiloh.app.ui.customer

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ikiloh.app.ui.cart.CartViewModel
import com.ikiloh.app.ui.components.IkilohBottomBar
import com.ikiloh.app.ui.components.NavTab
import com.ikiloh.app.ui.profile.EditProfileScreen
import com.ikiloh.app.ui.profile.ProfileScreen
import com.ikiloh.app.ui.theme.IceBackground

object CustomerRoutes {
    // Tab bawah
    const val HOME = "c_home"
    const val MENU = "c_menu"
    const val ORDERS = "c_orders"
    const val PROFILE = "c_profile"

    // Layar dalam
    const val MENU_DETAIL = "c_menu_detail/{menuId}"
    const val CART = "c_cart"
    const val CHECKOUT = "c_checkout"
    const val ORDER_SUCCESS = "c_order_success/{orderId}"
    const val ORDER_DETAIL = "c_order_detail/{orderId}"
    const val EDIT_PROFILE = "c_edit_profile"

    fun menuDetail(id: Int) = "c_menu_detail/$id"
    fun orderSuccess(id: Int) = "c_order_success/$id"
    fun orderDetail(id: Int) = "c_order_detail/$id"
}

private val tabs = listOf(
    NavTab(CustomerRoutes.HOME, "Beranda", Icons.Filled.Home),
    NavTab(CustomerRoutes.MENU, "Menu", Icons.Filled.RestaurantMenu),
    NavTab(CustomerRoutes.ORDERS, "Pesanan", Icons.Filled.ReceiptLong),
    NavTab(CustomerRoutes.PROFILE, "Profil", Icons.Filled.Person),
)

@Composable
fun CustomerShell(
    onLoggedOut: () -> Unit,
    cartVm: CartViewModel = viewModel(),      // satu keranjang untuk semua layar pelanggan
) {
    val nav = rememberNavController()
    val backEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backEntry?.destination?.route

    // Pindah tab tanpa menumpuk riwayat
    val goTab: (String) -> Unit = { route ->
        nav.navigate(route) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = IceBackground,
        bottomBar = {
            // Bottom bar hanya tampil di 4 layar tab
            if (currentRoute in tabs.map { it.route }) {
                IkilohBottomBar(tabs, currentRoute, onSelect = goTab)
            }
        },
    ) { padding ->
        // Catatan: padding ini sudah memuat status bar & bottom bar.
        // Layar di dalam shell TIDAK perlu systemBarsPadding lagi.
        NavHost(nav, startDestination = CustomerRoutes.HOME, modifier = Modifier.padding(padding)) {

            composable(CustomerRoutes.HOME) {
                HomeScreen(
                    cartVm = cartVm,
                    onOpenMenu = { nav.navigate(CustomerRoutes.menuDetail(it)) },
                    onOpenMenuTab = { goTab(CustomerRoutes.MENU) },
                    onOpenCart = { nav.navigate(CustomerRoutes.CART) },
                    onOpenProfile = { goTab(CustomerRoutes.PROFILE) },
                )
            }
            composable(CustomerRoutes.MENU) {
                MenuScreen(
                    cartVm = cartVm,
                    onOpenMenu = { nav.navigate(CustomerRoutes.menuDetail(it)) },
                    onOpenCart = { nav.navigate(CustomerRoutes.CART) },
                )
            }
            composable(CustomerRoutes.ORDERS) {
                OrdersScreen(
                    onOpenOrder = { nav.navigate(CustomerRoutes.orderDetail(it)) },
                    onBrowseMenu = { goTab(CustomerRoutes.MENU) },
                )
            }
            composable(CustomerRoutes.PROFILE) {
                ProfileScreen(
                    isAdmin = false,
                    onEditProfile = { nav.navigate(CustomerRoutes.EDIT_PROFILE) },
                    onOpenOrders = { goTab(CustomerRoutes.ORDERS) },
                    onLoggedOut = onLoggedOut,
                )
            }

            composable(
                CustomerRoutes.MENU_DETAIL,
                arguments = listOf(navArgument("menuId") { type = NavType.IntType }),
            ) { entry ->
                MenuDetailScreen(
                    menuId = entry.arguments!!.getInt("menuId"),
                    cartVm = cartVm,
                    onBack = { nav.popBackStack() },
                    onOpenCart = { nav.navigate(CustomerRoutes.CART) },
                )
            }
            composable(CustomerRoutes.CART) {
                CartScreen(
                    cartVm = cartVm,
                    onBack = { nav.popBackStack() },
                    onCheckout = { nav.navigate(CustomerRoutes.CHECKOUT) },
                    onBrowseMenu = { goTab(CustomerRoutes.MENU) },
                )
            }
            composable(CustomerRoutes.CHECKOUT) {
                CheckoutScreen(
                    cartVm = cartVm,
                    onBack = { nav.popBackStack() },
                    onOrderCreated = { orderId ->
                        nav.navigate(CustomerRoutes.orderSuccess(orderId)) {
                            popUpTo(CustomerRoutes.CART) { inclusive = true }   // keranjang & checkout dibuang dari riwayat
                        }
                    },
                )
            }
            composable(
                CustomerRoutes.ORDER_SUCCESS,
                arguments = listOf(navArgument("orderId") { type = NavType.IntType }),
            ) { entry ->
                val orderId = entry.arguments!!.getInt("orderId")
                OrderSuccessScreen(
                    orderId = orderId,
                    onViewOrder = {
                        nav.navigate(CustomerRoutes.orderDetail(orderId)) {
                            popUpTo(CustomerRoutes.HOME)
                        }
                    },
                    onHome = { goTab(CustomerRoutes.HOME) },
                )
            }
            composable(
                CustomerRoutes.ORDER_DETAIL,
                arguments = listOf(navArgument("orderId") { type = NavType.IntType }),
            ) { entry ->
                OrderDetailScreen(
                    orderId = entry.arguments!!.getInt("orderId"),
                    onBack = { nav.popBackStack() },
                )
            }
            composable(CustomerRoutes.EDIT_PROFILE) {
                EditProfileScreen(onBack = { nav.popBackStack() })
            }
        }
    }
}