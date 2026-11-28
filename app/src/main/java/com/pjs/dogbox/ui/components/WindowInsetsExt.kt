package com.pjs.dogbox.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 横屏刘海 / 导航栏水平安全区。
 *
 * 必须放在 `layerBackdrop` **之后**：背板录制区保持全宽，只让可见内容避让缺口，
 * 否则横竖屏切换或侧栏展开时顶栏模糊采样层会被裁窄并偏移。
 */
@Composable
fun Modifier.horizontalCutoutPadding(): Modifier = this.windowInsetsPadding(
    WindowInsets.displayCutout
        .union(WindowInsets.navigationBars)
        .only(WindowInsetsSides.Horizontal),
)
