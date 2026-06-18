package com.example.openfin.ui.components

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.openfin.theme.AppIcon

data class NavItem(val id: String, val icon: String, val label: String, val badge: Boolean = false)

val NAV_ITEMS = listOf(
    NavItem("home", "home", "Home"),
    NavItem("activity", "receipt_long", "Activity"),
    NavItem("analytics", "bar_chart", "Analytics"),
    NavItem("budgets", "savings", "Budgets"),
    NavItem("assistant", "auto_awesome", "Fin", badge = true),
)

@Composable
fun OpenFinNavBar(active: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    NavigationBar(modifier = modifier, containerColor = cs.surfaceContainer) {
        NAV_ITEMS.forEach { item ->
            val selected = active == item.id
            NavigationBarItem(
                selected = selected,
                onClick = { onChange(item.id) },
                icon = {
                    if (item.badge) {
                        BadgedBox(badge = { Badge(containerColor = cs.error) }) {
                            AppIcon(item.icon, filled = selected)
                        }
                    } else {
                        AppIcon(item.icon, filled = selected)
                    }
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = cs.secondaryContainer,
                    selectedIconColor = cs.onSecondaryContainer,
                    selectedTextColor = cs.onSurface,
                    unselectedIconColor = cs.onSurfaceVariant,
                    unselectedTextColor = cs.onSurfaceVariant,
                ),
            )
        }
    }
}
