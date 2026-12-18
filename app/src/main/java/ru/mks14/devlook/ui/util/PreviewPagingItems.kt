package ru.mks14.devlook.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.flowOf

@Composable
internal fun <T : Any> previewPagingItems(items: List<T>): LazyPagingItems<T> {
    val flow = remember(items) { flowOf(PagingData.from(items)) }
    return flow.collectAsLazyPagingItems()
}
