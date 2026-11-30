package com.kmp.imagegeneratorapp.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors
import org.jetbrains.compose.resources.DrawableResource

/** Вкладка нижней навигации. */
data class BottomNavItem(
    val route: String,
    val icon: DrawableResource,
    val contentDescription: String,
)

/** Нижняя навигация из макета (белая панель + активный фиолетовый индикатор). */
@Composable
fun GeniPicBottomBar(
    items: List<BottomNavItem>,
    selectedRoute: String?,
    onItemClick: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(GeniPicColors.NavBackground, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .height(90.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val selected = item.route == selectedRoute
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(if (selected) 56.dp else 44.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(if (selected) GeniPicColors.NavActiveContainer else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onItemClick(item) },
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(
                    icon = item.icon,
                    contentDescription = item.contentDescription,
                    tint = if (selected) GeniPicColors.NavActive.let { androidx.compose.ui.graphics.Color.White } else GeniPicColors.NavInactive,
                    size = if (selected) 28.dp else 26.dp,
                )
            }
            Spacer(Modifier.weight(1f))
        }
    }
}
