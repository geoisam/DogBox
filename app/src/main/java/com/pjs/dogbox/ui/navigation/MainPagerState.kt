package com.pjs.dogbox.ui.navigation

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/**
 * 主页三 tab 的导航状态，参考 Mishka 的 MainPagerState 实现。
 *
 * 与普通 `pagerState.animateScrollToPage` 的区别：
 * - 点击底栏时 [selectedPage] 立即更新，选中态 / 顶栏标题零延迟切换，动画随后跟上；
 * - 切页使用 miuix 的 [springAnimateToPage] 弹簧动画，并以 `MutatePriority.UserInput`
 *   占住滚动，避免中途被其它滚动打断后卡在两页之间；
 * - 连续快速点击时取消上一次动画任务，始终以最后一次选择为准；
 * - 动画结束 / 被中断后用 [syncPage] 把状态对齐回 pager 的真实当前页。
 */
@Stable
class MainPagerState(
    val pagerState: PagerState,
    private val coroutineScope: CoroutineScope,
) {
    var selectedPage by mutableIntStateOf(pagerState.currentPage)
        private set

    var isNavigating by mutableStateOf(false)
        private set

    private var navJob: Job? = null
    private var navToken = 0

    /** 跳转到目标页：先更新选中态，再以弹簧动画滚动 pager。 */
    fun selectPage(targetIndex: Int) {
        if (targetIndex !in 0 until pagerState.pageCount || targetIndex == selectedPage) return
        navJob?.cancel()
        val token = ++navToken
        selectedPage = targetIndex
        isNavigating = true
        navJob = coroutineScope.launch {
            try {
                pagerState.springAnimateToPage(targetIndex)
            } finally {
                // 仅当本次任务仍是最后一次选择时才同步真实页，避免快速连点时被旧动画回写
                if (token == navToken) {
                    isNavigating = false
                    if (pagerState.currentPage != targetIndex) {
                        selectedPage = pagerState.currentPage
                    }
                }
            }
        }
    }

    /** pager 当前页由外部手势 / 系统恢复改变时，同步选中态（动画进行中不插入）。 */
    fun syncPage() {
        if (!isNavigating && selectedPage != pagerState.currentPage) {
            selectedPage = pagerState.currentPage
        }
    }
}

@Composable
fun rememberMainPagerState(pagerState: PagerState): MainPagerState {
    val scope = rememberCoroutineScope()
    return remember(pagerState, scope) { MainPagerState(pagerState, scope) }
}
