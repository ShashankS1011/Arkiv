package com.example.arkiv

import com.example.arkiv.ui.MainViewModel
import com.example.arkiv.ui.SearchUiState
import com.example.arkiv.ui.WaybackUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class MainViewModelTest {

    @Test
    fun testInitialViewModelState() {
        val viewModel = MainViewModel()
        assertEquals(SearchUiState.Idle, viewModel.searchState.value)
        assertEquals(WaybackUiState.Idle, viewModel.waybackState.value)
    }

    @Test
    fun testSetSortOrderUpdatesState() {
        val viewModel = MainViewModel()
        viewModel.setSortOrder("date desc")
        assertEquals(SearchUiState.Idle, viewModel.searchState.value)
    }

    @Test
    fun testBuildSearchQueryLogic() {
        val method = MainViewModel::class.java.getDeclaredMethod("buildSearchQuery", String::class.java, String::class.java)
        method.isAccessible = true
        val viewModel = MainViewModel()

        val simpleQuery = method.invoke(viewModel, "nasa", null) as String
        assertEquals("nasa", simpleQuery)

        val filteredQuery = method.invoke(viewModel, "nasa", "movies") as String
        assertEquals("(nasa) AND mediatype:(movies)", filteredQuery)
    }

    @Test
    fun testClearSearchErrorResetsIdleState() {
        val viewModel = MainViewModel()
        viewModel.clearSearchError()
        assertEquals(SearchUiState.Idle, viewModel.searchState.value)
    }
}
