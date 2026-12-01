package com.kmp.imagegeneratorapp.core.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import imagegeneratorapp.shared.generated.resources.Res
import imagegeneratorapp.shared.generated.resources.icon_add
import imagegeneratorapp.shared.generated.resources.icon_arrow_down
import imagegeneratorapp.shared.generated.resources.icon_bell
import imagegeneratorapp.shared.generated.resources.icon_download_square
import imagegeneratorapp.shared.generated.resources.icon_forward
import imagegeneratorapp.shared.generated.resources.icon_raphael
import imagegeneratorapp.shared.generated.resources.icon_share
import imagegeneratorapp.shared.generated.resources.nav_discovery
import imagegeneratorapp.shared.generated.resources.nav_gallery
import imagegeneratorapp.shared.generated.resources.nav_image
import imagegeneratorapp.shared.generated.resources.nav_video
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Иконки приложения (vector drawable XML из макета Figma в composeResources; SVG на Android не поддерживается). */
object AppIcons {
    val Add: DrawableResource get() = Res.drawable.icon_add
    val Bell: DrawableResource get() = Res.drawable.icon_bell
    val Discovery: DrawableResource get() = Res.drawable.nav_discovery
    val Gallery: DrawableResource get() = Res.drawable.nav_gallery
    val Image: DrawableResource get() = Res.drawable.nav_image
    val Video: DrawableResource get() = Res.drawable.nav_video
    val DownloadSquare: DrawableResource get() = Res.drawable.icon_download_square
    val ArrowDown: DrawableResource get() = Res.drawable.icon_arrow_down
    val Forward: DrawableResource get() = Res.drawable.icon_forward
    val Share: DrawableResource get() = Res.drawable.icon_share
    val NoStyle: DrawableResource get() = Res.drawable.icon_raphael
}

@Composable
fun AppIcon(
    icon: DrawableResource,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    size: Dp = 24.dp,
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        tint = tint,
    )
}
