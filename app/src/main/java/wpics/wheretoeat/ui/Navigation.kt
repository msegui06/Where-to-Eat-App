package wpics.wheretoeat.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

object Routes {
    const val DASHBOARD = "dashboard"
    const val SETTINGS = "settings"
    const val CONTEXT = "context"
    const val PRIVACY = "privacy"
}

sealed class NavigationItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : NavigationItem(Routes.DASHBOARD, "Dashboard", Icons.Default.Home)
    object Settings : NavigationItem(Routes.SETTINGS, "Settings", Icons.Default.Settings)
    object Context : NavigationItem(Routes.CONTEXT, "Context", Icons.Default.Star)
    object Privacy : NavigationItem(Routes.PRIVACY, "Privacy", Icons.Default.Info)
}