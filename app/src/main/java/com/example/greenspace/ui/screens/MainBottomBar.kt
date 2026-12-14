package com.example.greenspace.ui.screens

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.example.greenspace.R
import com.example.greenspace.navigation.Routes

// One tab in the bottom bar: its words, its icon and the route it opens.
data class BottomBarItem(val label: String, val iconId: Int, val route: String)

// The tabs, in the order they appear.
val bottomBarItems = listOf(
    BottomBarItem(label = "Home", iconId = R.drawable.ic_home, route = Routes.HOME),
    BottomBarItem(label = "Light", iconId = R.drawable.ic_sun, route = Routes.LIGHT_CHECK),
    BottomBarItem(label = "Settings", iconId = R.drawable.ic_settings, route = Routes.SETTINGS)
)

// The bar at the bottom of the main screens. The current tab is highlighted.
@Composable
fun MainBottomBar(currentRoute: String, onTabClick: (route: String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.primaryContainer) {
        bottomBarItems.forEach { item ->
            NavigationBarItem(
                selected = item.route == currentRoute,
                onClick = { onTabClick(item.route) },
                // The label already says what the tab is, so the icon needs no description.
                icon = { Icon(painter = painterResource(item.iconId), contentDescription = null) },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.secondary,
                    selectedIconColor = MaterialTheme.colorScheme.onSecondary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unselectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}
