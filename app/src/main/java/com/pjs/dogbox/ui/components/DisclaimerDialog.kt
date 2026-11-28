package com.pjs.dogbox.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.theme.MiuixTheme

const val DISCLAIMER_TITLE = "免责声明"
const val DISCLAIMER_MESSAGE =
    "本软件为开源免费软件，仅供个人学习与研究等非商业性个人测试使用，严禁用于任何非法用途。本软件仅提供资源聚合与展示功能，不参与任何内容的制作、上传、存储或下载，所有资源均来源于网络。对于使用本软件所产生的一切风险和后果与本软件无关，使用者责任自负。“同意”即表示您已阅读并完全理解本声明；如不同意，请退出并停止使用！"

@Composable
fun DisclaimerDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    // 拦截返回键/预测返回手势：弹窗只能通过“同意”或“退出”关闭，
    // 否则预测返回动画会启动但弹窗不消失，界面卡住
    BackHandler(enabled = isOpen) { }

    GlassDialog(
        show = isOpen,
        backdrop = null,
        title = DISCLAIMER_TITLE,
        summary = DISCLAIMER_MESSAGE,
        // 不响应外部点击与返回：只能选择“同意”或“退出”
        onDismissRequest = {},
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassDialogButton(
                role = GlassDialogButtonRole.Normal,
                onClick = { context.findActivity()?.finishAffinity() },
                modifier = Modifier.weight(1f),
            ) {
                Text("退出", style = MiuixTheme.textStyles.button)
            }
            GlassDialogButton(
                role = GlassDialogButtonRole.Primary,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            ) {
                Text("同意", style = MiuixTheme.textStyles.button)
            }
        }
    }
}

/** 沿 ContextWrapper 链查找宿主 Activity，用于“退出”按钮结束整个任务。 */
private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}
