package com.pjs.dogbox.ui.screens



import androidx.compose.foundation.background

import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.PaddingValues

import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.verticalScroll

import androidx.compose.ui.input.nestedscroll.nestedScroll
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.utils.overScrollVertical

import top.yukonga.miuix.kmp.utils.scrollEndHaptic

import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.Dp

import androidx.compose.ui.unit.dp

import com.pjs.dogbox.R

import com.pjs.dogbox.ui.components.SheetSectionTitle

import top.yukonga.miuix.kmp.basic.Card

import top.yukonga.miuix.kmp.theme.MiuixTheme

import top.yukonga.miuix.kmp.icon.MiuixIcons

import top.yukonga.miuix.kmp.icon.glass.ChildSafetyMode

import top.yukonga.miuix.kmp.icon.glass.CinematicEffect

import top.yukonga.miuix.kmp.icon.glass.CoolFeatures

import top.yukonga.miuix.kmp.icon.glass.CoolingFan

import top.yukonga.miuix.kmp.icon.glass.Currency

import top.yukonga.miuix.kmp.icon.glass.GlobalVpn

import top.yukonga.miuix.kmp.icon.glass.InsuranceFinance

import top.yukonga.miuix.kmp.icon.glass.PlayCircleFill

import top.yukonga.miuix.kmp.icon.glass.Ppt

import top.yukonga.miuix.kmp.icon.glass.SharedMembers

import top.yukonga.miuix.kmp.icon.glass.Smile

import top.yukonga.miuix.kmp.icon.glass.Tv

import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon

import top.yukonga.miuix.kmp.basic.Text as MiuixText



enum class DiscoverPage {

    ANIME_RANK,

    BOX_OFFICE_REALTIME,

    BOX_OFFICE_TOTAL,

    HOT_NEWS_RANK,

    INVITE_MASTER,

    MEDIA_PLAYER,

    MEDIA_ANALYZE,

    MOVIE_RATING,

    MOVIE_WORLD,

    PROFILE_AVATAR,

    SCROLLING_TEXT,

    TV_LIVE,

}



private data class DiscoverItem(

    val title: String,

    val subtitle: String,

    val icon: ImageVector,

    val page: DiscoverPage,

)



private data class DiscoverGroup(

    val name: String,

    val items: List<DiscoverItem>,

)



private val groups = listOf(

    DiscoverGroup(

        "推荐", listOf(

            DiscoverItem(

                "电视直播",

                "全球电视直播网络直播",

                MiuixIcons.Glass.Tv,

                DiscoverPage.TV_LIVE

            ),

            DiscoverItem(

                "播放链接",

                "支持大部分点播和直播",

                MiuixIcons.Glass.PlayCircleFill,

                DiscoverPage.MEDIA_PLAYER

            ),

            DiscoverItem(

                "邀请达人",

                "每邀请一人得1次会员",

                MiuixIcons.Glass.SharedMembers,

                DiscoverPage.INVITE_MASTER

            ),

            DiscoverItem(

                "素材解析",

                "视频图文无水印保存",

                MiuixIcons.Glass.ChildSafetyMode,

                DiscoverPage.MEDIA_ANALYZE

            ),

        )

    ),

    DiscoverGroup(

        "榜单", listOf(

            DiscoverItem(

                "今日热榜",

                "热门平台实时热搜榜单",

                MiuixIcons.Glass.InsuranceFinance,

                DiscoverPage.HOT_NEWS_RANK

            ),

            DiscoverItem(

                "实时票房",

                "中国大陆实时电影票房",

                MiuixIcons.Glass.Currency,

                DiscoverPage.BOX_OFFICE_REALTIME

            ),

            DiscoverItem(

                "高分电影",

                "豆瓣高分与冷门佳片",

                MiuixIcons.Glass.CoolFeatures,

                DiscoverPage.MOVIE_RATING

            ),

            DiscoverItem(

                "全球票房",

                "全球电影票房TOP100",

                MiuixIcons.Glass.GlobalVpn,

                DiscoverPage.MOVIE_WORLD

            ),

            DiscoverItem(

                "大陆票房",

                "中国大陆电影票房总榜",

                MiuixIcons.Glass.CinematicEffect,

                DiscoverPage.BOX_OFFICE_TOTAL

            ),

            DiscoverItem(

                "哔哩番剧",

                "哔哩番剧分类索引",

                MiuixIcons.Glass.CoolingFan,

                DiscoverPage.ANIME_RANK

            ),

        )

    ),

    DiscoverGroup(

        "其他", listOf(

            DiscoverItem(

                "头像获取",

                "QQ头像与抖音头像",

                MiuixIcons.Glass.Smile,

                DiscoverPage.PROFILE_AVATAR

            ),

            DiscoverItem(

                "滚动字幕",

                "自定义循环滚动字幕",

                MiuixIcons.Glass.Ppt,

                DiscoverPage.SCROLLING_TEXT

            ),

        )

    ),

)



@Composable

fun DiscoverScreen(

    modifier: Modifier = Modifier,

    onNavigateToDetail: (DiscoverPage) -> Unit = {},

    contentBottomPadding: Dp = 0.dp,

    // 顶栏高度：作为首元素参与滚动，内容滚动到玻璃顶栏之下（miuix 标准穿透）
    contentTopPadding: Dp = 0.dp,

    // 主页玻璃顶栏滚动行为：接线后按钮材质随内容滚动浮现（miuix 标准）
    scrollBehavior: ScrollBehavior? = null,

) {

    Column(

        modifier = modifier

            .fillMaxSize()

            .scrollEndHaptic()

            .overScrollVertical(
                onOffsetChanged = { offset ->
                    scrollBehavior?.state?.let { it.overscrollOffset = offset }
                },
            )

            .then(
                if (scrollBehavior != null) {
                    Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                } else {
                    Modifier
                },
            )

            .verticalScroll(rememberScrollState())

            .padding(start = 12.dp, end = 12.dp),

        verticalArrangement = Arrangement.spacedBy(4.dp),

    ) {

        Spacer(modifier = Modifier.height(contentTopPadding))

        groups.forEach { group ->

            SheetSectionTitle(group.name)

            group.items.chunked(2).forEach { rowItems ->

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.spacedBy(12.dp),

                ) {

                    rowItems.forEach { it ->

                        Card(

                            modifier = Modifier.weight(1f),

                            onClick = { onNavigateToDetail(it.page) },

                            showIndication = true,

                            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),

                        ) {

                            Column(modifier = Modifier.fillMaxWidth()) {

                                Box(

                                    modifier = Modifier

                                        .size(56.dp)

                                        .background(

                                            MiuixTheme.colorScheme.primaryContainer,

                                            CircleShape

                                        ),

                                    contentAlignment = Alignment.Center,

                                ) {

                                    MiuixIcon(

                                        imageVector = it.icon,

                                        contentDescription = null,

                                        modifier = Modifier.size(28.dp),

                                        tint = MiuixTheme.colorScheme.onPrimaryContainer,

                                    )

                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                MiuixText(

                                    text = it.title,

                                    style = MiuixTheme.textStyles.title4,

                                    fontWeight = FontWeight.Bold,

                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                MiuixText(

                                    text = it.subtitle,

                                    style = MiuixTheme.textStyles.footnote1,

                                    color = MiuixTheme.colorScheme.onSurfaceSecondary,

                                )

                            }

                        }

                    }

                    // 补齐双列对齐

                    if (rowItems.size == 1) {

                        Spacer(modifier = Modifier.weight(1f))

                    }

                }

                Spacer(modifier = Modifier.height(8.dp))

            }

        }

        Spacer(Modifier.height(24.dp + contentBottomPadding))

    }

}
