package com.pjs.dogbox.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.pjs.dogbox.BuildConfig
import top.yukonga.miuix.kmp.glass.GlassCard
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.glass.ChevronForward
import top.yukonga.miuix.kmp.icon.glass.Update
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText

@Composable
fun UpdateBottomSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    latestVersion: String,
    updateNote: String,
    downloadUrl: String,
) {
    val context = LocalContext.current
    AppBottomSheet(
        show = isOpen,
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(MiuixTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                MiuixIcon(
                    imageVector = MiuixIcons.Glass.Update,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            MiuixText(
                text = "发现新版本",
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    insideMargin = PaddingValues(12.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MiuixText(
                            "当前版本",
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        MiuixText(
                            "v${BuildConfig.VERSION_NAME}",
                            style = MiuixTheme.textStyles.title4,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                MiuixIcon(
                    imageVector = MiuixIcons.Glass.ChevronForward,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.secondary,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(28.dp),
                )
                GlassCard(
                    modifier = Modifier.weight(1f),
                    insideMargin = PaddingValues(12.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MiuixText(
                            "最新版本",
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onPrimaryContainer,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        MiuixText(
                            "v$latestVersion",
                            style = MiuixTheme.textStyles.title4,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                MiuixText(
                    "更新日志",
                    fontWeight = FontWeight.Bold,
                    style = MiuixTheme.textStyles.body1,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(222.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Column {
                        MiuixText(updateNote, style = MiuixTheme.textStyles.body1)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassDialogButton(
                    role = GlassDialogButtonRole.Normal,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                ) {
                    MiuixText("暂时忽略", style = MiuixTheme.textStyles.button)
                }
                GlassDialogButton(
                    role = GlassDialogButtonRole.Primary,
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, downloadUrl.toUri())
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    MiuixText("立即更新", style = MiuixTheme.textStyles.button)
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
