package com.kmp.imagegeneratorapp.core.ui

import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kmp.imagegeneratorapp.core.theme.GeniPicColors

/**
 * Верхняя панель из макета:
 * [опц. кнопка слева] заголовок ... [Add (фиолетовая)] [Notification] [Settings].
 */
@Composable
fun GeniPicTopBar(
    title: String,
    onAddClick: (() -> Unit)? = null,
    onNotificationClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(64.dp)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        // В макете заголовок центрирован по ширине экрана; компенсируем кнопками.
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = GeniPicColors.OnSurface,
            )
        }
        if (onAddClick != null) {
            HeaderActionButton(
                onClick = onAddClick,
                background = GeniPicColors.HeaderButtonBackground,
                contentDescription = "Add",
            ) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.Add,
                    contentDescription = null,
                    tint = GeniPicColors.HeaderButtonContent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
        }
        if (onNotificationClick != null) {
            HeaderActionButton(
                onClick = onNotificationClick,
                background = Color.Transparent,
                contentDescription = "Notifications",
            ) { AppIcon(AppIcons.Bell, null, tint = GeniPicColors.OnSurface, size = 24.dp) }
        }
        // Пункт меню Settings: иконка в правом верхнем углу после колокольчика.
        if (onSettingsClick != null) {
            Spacer(Modifier.width(8.dp))
            HeaderActionButton(
                onClick = onSettingsClick,
                background = Color.Transparent,
                contentDescription = "Settings",
            ) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = GeniPicColors.OnSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
fun HeaderActionButton(
    onClick: () -> Unit,
    background: Color,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
