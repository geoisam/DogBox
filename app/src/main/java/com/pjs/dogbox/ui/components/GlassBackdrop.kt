package com.pjs.dogbox.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.pjs.dogbox.data.repository.AppRepository
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 全应用统一的 miuix 玻璃采样背板。
 *
 * 录制时先铺一层不透明 surface 再 `drawContent()`：背板只记录自身绘制的内容，
 * 若页面没有背景会被模糊成透明黑。设备不支持运行时着色器（Android 13 以下）时
 * 返回 null，页面据此自动回退平材质。
 *
 * 使用方仍需把内容根接上 `Modifier.layerBackdrop(backdrop)`，参见 [MiuixSubScreen]。
 *
 * @param enabled 是否需要录制背板。顶栏玻璃按钮用「高级材质」开关；悬浮玻璃底栏
 *                可在外部把多个条件合并后传入，避免每处重复判断设备能力。
 */
@Composable
fun rememberGlassBackdrop(enabled: Boolean): LayerBackdrop? {
    // 表面色必须在绘制 lambda 外捕获：rememberLayerBackdrop 的 lambda 非 @Composable。
    val surfaceColor = MiuixTheme.colorScheme.surface
    return if (enabled && isRuntimeShaderSupported()) {
        rememberLayerBackdrop {
            drawRect(surfaceColor)
            drawContent()
        }
    } else {
        null
    }
}

/** 按「高级材质」设置创建背板，页面无需自行读取 [AppRepository]。 */
@Composable
fun rememberAdvancedGlassBackdrop(): LayerBackdrop? =
    rememberGlassBackdrop(AppRepository.getAdvancedMaterial(LocalContext.current))
