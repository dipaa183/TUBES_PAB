package com.ikiloh.app.ui.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ikiloh.app.ui.components.IkilohBottomBar
import com.ikiloh.app.ui.components.NavTab
import com.ikiloh.app.ui.profile.EditProfileScreen
import com.ikiloh.app.ui.profile.ProfileScreen
import com.ikiloh.app.ui.theme.IceBackground

object AdminRoutes {
    // Tab bawah
    const val DASHBOARD = "a_dashboard"
    const val ORDERS = "a_orders"
    const val MENU = "a_menu"
    const val PROFILE = "a_profile"

    // Layar dalam
    const val ORDER_DETAIL = "a_order_detail/{orderId}"
    const val MENU_FORM = "a_menu_form/{menuId}"      // menuId = -1 berarti menu baru
    const val TOPPINGS = "a_toppings"
    const val REPORTS = "a_reports"
    const val EDIT_PROFILE = "a_edit_profile"

    fun orderDetail(id: Int) = "a_order_detail/$id"
    fun menuForm(id: Int?) = "a_menu_form/${id ?: -1}"
}

private val tabs = listOf(
    NavTab(AdminRoutes.DASHBOARD, "Dashboard", Icons.Filled.Dashboard),
    NavTab(AdminRoutes.ORDERS, "Pesanan", Icons.Filled.ReceiptLong),
    NavTab(AdminRoutes.MENU, "Menu", Icons.Filled.RestaurantMenu),
    NavTab(AdminRoutes.PROFILE, "Profil", Icons.Filled.Person),
)

@Composable
fun AdminShell(onLoggedOut: () -> Unit) {
    val nav = rememberNavController()
    val backEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backEntry?.destination?.route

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
            if (currentRoute in tabs.map { it.route }) {
                IkilohBottomBar(tabs, currentRoute, onSelect = goTab)
            }
        },
    ) { padding ->
        NavHost(nav, startDestination = AdminRoutes.DASHBOARD, modifier = Modifier.padding(padding)) {

            composable(AdminRoutes.DASHBOARD) {
                AdminDashboardScreen(
                    onOpenOrder = { nav.navigate(AdminRoutes.orderDetail(it)) },
                    onOpenOrdersTab = { goTab(AdminRoutes.ORDERS) },
                    onOpenReports = { nav.navigate(AdminRoutes.REPORTS) },
                )
            }
            composable(AdminRoutes.ORDERS) {
                AdminOrdersScreen(onOpenOrder = { nav.navigate(AdminRoutes.orderDetail(it)) })
            }
            composable(AdminRoutes.MENU) {
                AdminMenuScreen(
                    onAddMenu = { nav.navigate(AdminRoutes.menuForm(null)) },
                    onEditMenu = { nav.navigate(AdminRoutes.menuForm(it)) },
                    onOpenToppings = { nav.navigate(AdminRoutes.TOPPINGS) },
                )
            }
            composable(AdminRoutes.PROFILE) {
                ProfileScreen(
                    isAdmin = true,
                    onEditProfile = { nav.navigate(AdminRoutes.EDIT_PROFILE) },
                    onOpenReports = { nav.navigate(AdminRoutes.REPORTS) },
                    onOpenToppings = { nav.navigate(AdminRoutes.TOPPINGS) },
                    onLoggedOut = onLoggedOut,
                )
            }

            composable(
                AdminRoutes.ORDER_DETAIL,
                arguments = listOf(navArgument("orderId") { type = NavType.IntType }),
            ) { entry ->
                AdminOrderDetailScreen(
                    orderId = entry.arguments!!.getInt("orderId"),
                    onBack = { nav.popBackStack() },
                )
            }
            composable(
                AdminRoutes.MENU_FORM,
                arguments = listOf(navArgument("menuId") { type = NavType.IntType }),
            ) { entry ->
                val id = entry.arguments!!.getInt("menuId")
                AdminMenuFormScreen(
                    menuId = id.takeIf { it != -1 },      // null = tambah baru
                    onBack = { nav.popBackStack() },
                )
            }
            composable(AdminRoutes.TOPPINGS) { AdminToppingScreen(onBack = { nav.popBackStack() }) }
            composable(AdminRoutes.REPORTS) { AdminReportScreen(onBack = { nav.popBackStack() }) }
            composable(AdminRoutes.EDIT_PROFILE) { EditProfileScreen(onBack = { nav.popBackStack() }) }
        }
    }
}