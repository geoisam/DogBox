package com.pjs.dogbox.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 语义色 token：规范规定页面内禁止散落 `Color(0xFF...)`，除
 * `MiuixTheme.colorScheme.*` 外的固定色只能来自这里。
 *
 * 只收录跨页面复用、且不属于 MIUIX 动态配色体系的语义色（榜单名次、图片遮罩等）；
 * 普通文本 / 容器 / 按钮 / 错误色一律使用 `MiuixTheme.colorScheme`。
 */
object StatusColors {
    /** 榜单前三名：金 / 银 / 铜，与 MIUIX 动态取色无关，保持跨主题一致。 */
    val RankFirst = Color(0xFFFF3B30)
    val RankSecond = Color(0xFFFF8A00)
    val RankThird = Color(0xFFFFB224)

    /** 封面图底部渐变遮罩及其上的文字。 */
    val CoverScrim = Color.Black
    val OnCoverScrim = Color.White

    /** 视频播放器遮罩层，播放器场景需要固定的黑底白字以保证对比度。 */
    val PlayerScrim = Color.Black
    val OnPlayerScrim = Color.White
}
